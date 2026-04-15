package com.portosdev.geocapturecelya.core.storage

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Encargado de persistir imágenes capturadas dentro del almacenamiento privado de la app.
 */
@Singleton
class ImageStorageManager @Inject constructor(
    @ApplicationContext private val context: Context,
) {

    fun saveBitmap(bitmap: Bitmap): String {
        val directory = File(context.filesDir, IMAGE_DIRECTORY).apply {
            if (!exists()) mkdirs()
        }

        val file = File(directory, "${UUID.randomUUID()}.jpg")

        FileOutputStream(file).use { outputStream ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, outputStream)
            outputStream.flush()
        }

        return file.absolutePath
    }

    fun getImageUriFromPath(path: String): Uri {
        return Uri.fromFile(File(path))
    }

    companion object {
        private const val IMAGE_DIRECTORY = "evidences"
        private const val JPEG_QUALITY = 95
    }
}