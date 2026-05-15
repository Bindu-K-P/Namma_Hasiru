package com.bindu.nammahasiru

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import java.io.File
import java.io.FileOutputStream
import java.util.*

object ImageStorageManager {
    fun saveToInternalStorage(context: Context, bitmap: Bitmap): String {
        val filename = "${UUID.randomUUID()}.jpg"
        val file = File(context.filesDir, filename)
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, out)
        }
        return file.absolutePath
    }

    fun loadFromInternalStorage(path: String): Bitmap? {
        return BitmapFactory.decodeFile(path)
    }
}
