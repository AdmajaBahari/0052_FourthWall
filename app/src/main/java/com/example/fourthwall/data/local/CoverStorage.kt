package com.example.fourthwall.data.local

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.util.UUID

class CoverStorage(context: Context) {

    private val appContext = context.applicationContext

    // Menyalin gambar ke penyimpanan internal, mengembalikan nama file.
    suspend fun save(uri: Uri): String? = withContext(Dispatchers.IO) {
        val file = file(appContext, "${UUID.randomUUID()}.img")
        try {
            file.parentFile?.mkdirs()
            val input = appContext.contentResolver.openInputStream(uri)
                ?: return@withContext null
            input.use { source -> file.outputStream().use { source.copyTo(it) } }
            file.name
        } catch (e: IOException) {
            file.delete()
            null
        } catch (e: SecurityException) {
            null
        }
    }

    fun delete(name: String?) {
        if (!name.isNullOrBlank()) file(appContext, name).delete()
    }

    companion object {
        fun file(context: Context, name: String) =
            File(context.filesDir, "covers/${File(name).name}")
    }
}