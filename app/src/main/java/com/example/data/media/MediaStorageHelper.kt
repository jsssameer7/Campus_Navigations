package com.example.data.media

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.util.Base64
import com.example.data.cloud.DATA_BASE64_PREFIX
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.security.MessageDigest
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

object MediaStorageHelper {

    private const val MAX_FIRESTORE_BASE64_LENGTH = 360_000
    private const val MEDIA_CACHE_DIR = "media_cache"
    private val resolvedModelCache = ConcurrentHashMap<String, Any>()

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

            var current = flattenAlphaIfNeeded(scaleBitmapDown(decoded, maxDimension))
            if (current !== decoded && !decoded.isRecycled) decoded.recycle()

            val targetByteCap = maxBytes.coerceAtMost(240_000)
            var compressed = compressToCap(current, targetByteCap)

            // Step down dimensions progressively if Base64 still exceeds Firestore limits
            val fallbackDimensions = listOf(560, 440, 320, 240)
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
            if (!current.isRecycled) current.recycle()

            val encoded = Base64.encodeToString(compressed, Base64.NO_WRAP)
            if (encoded.isBlank() || encoded.length > 440_000) return null
            "${DATA_BASE64_PREFIX}$encoded" to aspect
        }.getOrNull()
    }

    private fun flattenAlphaIfNeeded(bitmap: Bitmap): Bitmap {
        if (!bitmap.hasAlpha()) return bitmap
        val opaque = Bitmap.createBitmap(
            bitmap.width.coerceAtLeast(1),
            bitmap.height.coerceAtLeast(1),
            Bitmap.Config.RGB_565
        )
        val canvas = Canvas(opaque)
        canvas.drawColor(Color.WHITE)
        canvas.drawBitmap(bitmap, 0f, 0f, null)
        bitmap.recycle()
        return opaque
    }

    private fun decodeBitmapFromUri(context: Context, uri: Uri, maxDimension: Int): Bitmap? {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val modern = runCatching {
                val source = ImageDecoder.createSource(context.contentResolver, uri)
                ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                    decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                    decoder.setOnPartialImageListener { true }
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
        val rawBytes = runCatching {
            context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
        }.getOrNull()?.takeIf { it.isNotEmpty() }
            ?: runCatching {
                context.contentResolver.openFileDescriptor(uri, "r")?.use { pfd ->
                    FileInputStream(pfd.fileDescriptor).use { it.readBytes() }
                }
            }.getOrNull()?.takeIf { it.isNotEmpty() }
            ?: return null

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
        while (quality >= 16) {
            out.reset()
            bitmap.compress(Bitmap.CompressFormat.JPEG, quality, out)
            if (out.size() <= maxBytes) {
                return out.toByteArray()
            }
            quality -= 10
        }
        return out.toByteArray()
    }

    fun hasCustomImage(path: String?): Boolean {
        if (path.isNullOrBlank()) return false
        if (path.startsWith(DATA_BASE64_PREFIX)) {
            return path.removePrefix(DATA_BASE64_PREFIX).trim().isNotEmpty()
        }
        if (path.startsWith("content://") || path.startsWith("file://")) return true
        return path.startsWith("/")
    }

    private fun cacheFileForBase64(context: Context, rawB64: String): File {
        val digest = MessageDigest.getInstance("SHA-256").digest(rawB64.toByteArray(Charsets.UTF_8))
        val key = digest.take(16).joinToString("") { "%02x".format(it) }
        val dir = File(context.cacheDir, MEDIA_CACHE_DIR).apply { mkdirs() }
        return File(dir, "$key.img")
    }

    /**
     * Pure in-memory fast-path check for Coil model resolution (zero main-thread disk I/O).
     */
    fun peekCachedImageModel(context: Context, path: String?): Any? {
        if (path.isNullOrBlank()) return null
        resolvedModelCache[path]?.let { return it }
        if (path.startsWith("content://") || path.startsWith("file://")) {
            return Uri.parse(path).also { resolvedModelCache[path] = it }
        }
        return null
    }

    /**
     * Resolves any stored image reference (base64, content URI, file URI, or disk path)
     * into a File or Uri that Coil 2.x natively decodes and caches reliably.
     * Intended to run on Dispatchers.IO.
     */
    fun resolveImageModel(context: Context, path: String?): Any? {
        if (path.isNullOrBlank()) return null
        resolvedModelCache[path]?.let { cached ->
            if (cached !is File || (cached.exists() && cached.length() > 0L)) {
                return cached
            }
            resolvedModelCache.remove(path)
        }
        if (path.startsWith(DATA_BASE64_PREFIX)) {
            val rawB64 = path.removePrefix(DATA_BASE64_PREFIX).trim()
            if (rawB64.isEmpty()) return null
            if (rawB64.startsWith("/")) {
                return File(rawB64).takeIf { it.exists() }?.also { resolvedModelCache[path] = it }
            }
            return runCatching {
                val dest = cacheFileForBase64(context, rawB64)
                if (dest.exists() && dest.length() > 0L) {
                    resolvedModelCache[path] = dest
                    return@runCatching dest
                }
                val bytes = decodeBase64Bytes(rawB64) ?: return@runCatching null
                val tmp = File(dest.parentFile, "${dest.name}.tmp_${System.nanoTime()}")
                FileOutputStream(tmp).use { it.write(bytes) }
                if (!tmp.renameTo(dest)) {
                    FileOutputStream(dest).use { it.write(bytes) }
                    tmp.delete()
                }
                dest.takeIf { it.exists() && it.length() > 0L }?.also {
                    resolvedModelCache[path] = it
                }
            }.getOrNull()
        }
        if (path.startsWith("content://") || path.startsWith("file://")) {
            return Uri.parse(path).also { resolvedModelCache[path] = it }
        }
        return File(path).takeIf { it.exists() }?.also { resolvedModelCache[path] = it }
    }

    private fun decodeBase64Bytes(rawB64: String): ByteArray? {
        val cleaned = rawB64
            .substringAfter("base64,", rawB64)
            .replace("\n", "")
            .replace("\r", "")
            .trim()
        if (cleaned.isEmpty()) return null
        return runCatching { Base64.decode(cleaned, Base64.DEFAULT) }
            .getOrNull()
            ?.takeIf { it.isNotEmpty() }
            ?: runCatching { Base64.decode(cleaned, Base64.URL_SAFE) }
                .getOrNull()
                ?.takeIf { it.isNotEmpty() }
    }

    fun decodeImageModel(path: String?): Any? {
        if (path.isNullOrBlank()) return null
        if (path.startsWith(DATA_BASE64_PREFIX)) {
            val rawB64 = path.removePrefix(DATA_BASE64_PREFIX).trim()
            if (rawB64.isEmpty()) return null
            if (rawB64.startsWith("/")) {
                return File(rawB64).takeIf { it.exists() }
            }
            return decodeBase64Bytes(rawB64)
        }
        if (path.startsWith("content://") || path.startsWith("file://")) {
            return Uri.parse(path)
        }
        return File(path).takeIf { it.exists() }
    }

    fun saveEventPoster(context: Context, uri: Uri): String? {
        val encoded = encodeUriToBase64(context, uri, maxDimension = 760, maxBytes = 210_000)?.first
        if (encoded != null) {
            resolveImageModel(context, encoded)
            return encoded
        }
        val localCopy = saveRawCopy(context, uri, "event_posters", "poster_${UUID.randomUUID().toString().take(8)}.jpg")
            ?: return null
        val reEncoded = encodeUriToBase64(context, Uri.fromFile(File(localCopy)), maxDimension = 640, maxBytes = 190_000)?.first
        if (reEncoded != null) {
            resolveImageModel(context, reEncoded)
            return reEncoded
        }
        return localCopy
    }

    fun saveCampusPhoto(context: Context, uri: Uri): String? {
        val encoded = encodeUriToBase64(context, uri, maxDimension = 760, maxBytes = 210_000)?.first
        if (encoded != null) {
            resolveImageModel(context, encoded)
            return encoded
        }
        val localCopy = saveRawCopy(context, uri, "campus_photos", "campus_${UUID.randomUUID().toString().take(8)}.jpg")
            ?: return null
        val reEncoded = encodeUriToBase64(context, Uri.fromFile(File(localCopy)), maxDimension = 640, maxBytes = 190_000)?.first
        if (reEncoded != null) {
            resolveImageModel(context, reEncoded)
            return reEncoded
        }
        return localCopy
    }

    fun saveCustomBlueprint(context: Context, uri: Uri): Pair<String, Float>? {
        val encoded = encodeUriToBase64(context, uri, maxDimension = 1080, maxBytes = 240_000)
        if (encoded != null) {
            resolveImageModel(context, encoded.first)
            return encoded
        }
        return runCatching {
            val path = saveRawCopy(context, uri, "campus_maps", "blueprint_${System.currentTimeMillis()}.png")
                ?: return null
            val reEncoded = encodeUriToBase64(context, Uri.fromFile(File(path)), maxDimension = 900, maxBytes = 220_000)
            if (reEncoded != null) {
                resolveImageModel(context, reEncoded.first)
                return@runCatching reEncoded
            }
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
            val copied = context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(destFile).use { output ->
                    input.copyTo(output) > 0L
                }
            } ?: context.contentResolver.openFileDescriptor(uri, "r")?.use { pfd ->
                FileInputStream(pfd.fileDescriptor).use { input ->
                    FileOutputStream(destFile).use { output ->
                        input.copyTo(output) > 0L
                    }
                }
            } ?: false
            if (!copied || !destFile.exists() || destFile.length() == 0L) return null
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
