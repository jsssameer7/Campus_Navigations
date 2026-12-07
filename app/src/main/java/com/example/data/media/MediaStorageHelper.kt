package com.example.data.media

import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

object MediaStorageHelper {

    fun saveEventPoster(context: Context, uri: Uri): String? {
        return runCatching {
            val dir = File(context.filesDir, "event_posters").apply { mkdirs() }
            val destFile = File(dir, "poster_${UUID.randomUUID().toString().take(8)}.jpg")
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(destFile).use { output ->
                    input.copyTo(output)
                }
            } ?: return null
            destFile.absolutePath
        }.getOrNull()
    }

    fun saveCampusPhoto(context: Context, uri: Uri): String? {
        return runCatching {
            val dir = File(context.filesDir, "campus_photos").apply { mkdirs() }
            val destFile = File(dir, "campus_${UUID.randomUUID().toString().take(8)}.jpg")
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(destFile).use { output ->
                    input.copyTo(output)
                }
            } ?: return null
            destFile.absolutePath
        }.getOrNull()
    }

    fun saveCustomBlueprint(context: Context, uri: Uri): Pair<String, Float>? {
        return runCatching {
            val dir = File(context.filesDir, "campus_maps").apply { mkdirs() }
            val destFile = File(dir, "blueprint_${System.currentTimeMillis()}.png")
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(destFile).use { output ->
                    input.copyTo(output)
                }
            } ?: return null

            val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(destFile.absolutePath, opts)
            val aspect = if (opts.outWidth > 0 && opts.outHeight > 0) {
                (opts.outWidth.toFloat() / opts.outHeight.toFloat()).coerceIn(0.4f, 2.2f)
            } else {
                1199f / 1312f
            }
            destFile.absolutePath to aspect
        }.getOrNull()
    }

    fun deleteFileIfExists(path: String?) {
        if (path.isNullOrBlank()) return
        runCatching {
            val f = File(path)
            if (f.exists()) f.delete()
        }
    }
}
