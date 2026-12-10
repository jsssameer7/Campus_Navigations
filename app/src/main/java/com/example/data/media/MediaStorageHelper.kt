package com.example.data.media

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.util.Base64
import com.example.data.cloud.DATA_BASE64_PREFIX
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

object MediaStorageHelper {

    private const val MAX_FIRESTORE_BASE64_LENGTH = 360_000

    fun encodeUriToBase64(
        context: Context,
        uri: Uri,
        maxDimension: Int = 720,
        maxBytes: Int = 210_000
    ): Pair<String, Float>? {
        return runCatching {
            val decoded = decodeBitmapFromUri(context, uri, maxDimension) ?: return null
            val rawW = decoded.width.coerceAtLeast(1)
            val rawH = decoded.height.coerceAtLeast(1)
            val aspect = (rawW.toFloat() / rawH.toFloat()).coerceIn(0.4f, 2.2f)

            var current = scaleBitmapDown(decoded, maxDimension)
            if (current !== decoded) decoded.recycle()

            val targetByteCap = maxBytes.coerceAtMost(240_000)
            var compressed = compressToCap(current, targetByteCap)

            // Step down dimensions progressively if Base64 still exceeds Firestore limits
            val fallbackDimensions = listOf(560, 440, 320)
            for (dim in fallbackDimensions) {
                val estB64Len = ((compressed.size + 2) / 3) * 4
                if (estB64Len <= MAX_FIRESTORE_BASE64_LENGTH) break
                val smaller = scaleBitmapDown(current, dim)
                if (smaller !== current) {
                    current.recycle()
                    current = smaller
                }
                compressed = compressToCap(current, targetByteCap)
            }
            current.recycle()

            val encoded = Base64.encodeToString(compressed, Base64.NO_WRAP)
            if (encoded.isBlank() || encoded.length > 440_000) return null
            "${DATA_BASE64_PREFIX}$encoded" to aspect
        }.getOrNull()
    }

    private fun decodeBitmapFromUri(context: Context, uri: Uri, maxDimension: Int): Bitmap? {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val modern = runCatching {
                val source = ImageDecoder.createSource(context.contentResolver, uri)
                ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                    decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                    val w = info.size.width
                    val h = info.size.height
                    val longest = maxOf(w, h)
                    if (longest > maxDimension * 2) {
                        val ratio = (maxDimension * 2).toFloat() / longest.toFloat()
                        decoder.setTargetSize(
                            (w * ratio).toInt().coerceAtLeast(1),
                            (h * ratio).toInt().coerceAtLeast(1)
                        )
                    }
                }
            }.getOrNull()
            if (modern != null) return modern
        }

        // Single-read fallback so non-seekable Photo Picker / DocumentProvider streams always work
        val rawBytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
            ?: return null
        if (rawBytes.isEmpty()) return null

        val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, boundsOpts)
        val rawW = boundsOpts.outWidth
        val rawH = boundsOpts.outHeight
        if (rawW <= 0 || rawH <= 0) return null

        var sampleSize = 1
        while (rawW / sampleSize > maxDimension * 2 || rawH / sampleSize > maxDimension * 2) {
            sampleSize *= 2
        }
        val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        return BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, decodeOpts)
    }

    private fun scaleBitmapDown(bitmap: Bitmap, maxDimension: Int): Bitmap {
        val w = bitmap.width
        val h = bitmap.height
        val longest = maxOf(w, h)
        if (longest <= maxDimension) return bitmap
        val ratio = maxDimension.toFloat() / longest.toFloat()
        val targetW = (w * ratio).toInt().coerceAtLeast(1)
        val targetH = (h * ratio).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(bitmap, targetW, targetH, true)
    }

    private fun compressToCap(bitmap: Bitmap, maxBytes: Int): ByteArray {
        val out = ByteArrayOutputStream()
        var quality = 84
        while (quality >= 24) {
            out.reset()
            bitmap.compress(Bitmap.CompressFormat.JPEG, quality, out)
            if (out.size() <= maxBytes) {
                return out.toByteArray()
            }
            quality -= 10
        }
        return out.toByteArray()
    }

    fun decodeImageModel(path: String?): Any? {
        if (path.isNullOrBlank()) return null
        if (path.startsWith(DATA_BASE64_PREFIX)) {
            val rawB64 = path.removePrefix(DATA_BASE64_PREFIX).trim()
            if (rawB64.isEmpty()) return null
            if (rawB64.startsWith("/")) {
                return File(rawB64).takeIf { it.exists() }
            }
            return runCatching { Base64.decode(rawB64, Base64.DEFAULT) }
                .getOrNull()
                ?.takeIf { it.isNotEmpty() }
        }
        if (path.startsWith("content://") || path.startsWith("file://")) {
            return Uri.parse(path)
        }
        return File(path).takeIf { it.exists() }
    }

    fun saveEventPoster(context: Context, uri: Uri): String? {
        val encoded = encodeUriToBase64(context, uri, maxDimension = 760, maxBytes = 210_000)?.first
        if (encoded != null) return encoded
        val localCopy = saveRawCopy(context, uri, "event_posters", "poster_${UUID.randomUUID().toString().take(8)}.jpg")
            ?: return null
        return encodeUriToBase64(context, Uri.fromFile(File(localCopy)), maxDimension = 640, maxBytes = 190_000)?.first
            ?: localCopy
    }

    fun saveCampusPhoto(context: Context, uri: Uri): String? {
        val encoded = encodeUriToBase64(context, uri, maxDimension = 760, maxBytes = 210_000)?.first
        if (encoded != null) return encoded
        val localCopy = saveRawCopy(context, uri, "campus_photos", "campus_${UUID.randomUUID().toString().take(8)}.jpg")
            ?: return null
        return encodeUriToBase64(context, Uri.fromFile(File(localCopy)), maxDimension = 640, maxBytes = 190_000)?.first
            ?: localCopy
    }

    fun saveCustomBlueprint(context: Context, uri: Uri): Pair<String, Float>? {
        return encodeUriToBase64(context, uri, maxDimension = 1080, maxBytes = 240_000)
            ?: runCatching {
                val path = saveRawCopy(context, uri, "campus_maps", "blueprint_${System.currentTimeMillis()}.png")
                    ?: return null
                val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeFile(path, opts)
                val aspect = if (opts.outWidth > 0 && opts.outHeight > 0) {
                    (opts.outWidth.toFloat() / opts.outHeight.toFloat()).coerceIn(0.4f, 2.2f)
                } else {
                    1199f / 1312f
                }
                path to aspect
            }.getOrNull()
    }

    private fun saveRawCopy(context: Context, uri: Uri, subDir: String, fileName: String): String? {
        return runCatching {
            val dir = File(context.filesDir, subDir).apply { mkdirs() }
            val destFile = File(dir, fileName)
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(destFile).use { output ->
                    input.copyTo(output)
                }
            } ?: return null
            destFile.absolutePath
        }.getOrNull()
    }

    fun deleteFileIfExists(path: String?) {
        if (path.isNullOrBlank() || path.startsWith(DATA_BASE64_PREFIX)) return
        runCatching {
            val f = File(path)
            if (f.exists()) f.delete()
        }
    }
}
