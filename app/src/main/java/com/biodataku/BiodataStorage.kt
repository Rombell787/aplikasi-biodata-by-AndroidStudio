package com.biodataku

import android.content.Context
import org.json.JSONObject
import java.io.File

class BiodataStorage(context: Context) {

    private val file = File(context.filesDir, FILE_NAME)

    fun load(): Biodata {
        if (!file.exists()) return Biodata()
        return try {
            val json = JSONObject(file.readText())
            Biodata(
                nama = json.optString(KEY_NAMA),
                email = json.optString(KEY_EMAIL),
                telepon = json.optString(KEY_TELEPON),
                alamat = json.optString(KEY_ALAMAT),
                bio = json.optString(KEY_BIO),
                foto = json.optString(KEY_FOTO)
            )
        } catch (e: Exception) {
            Biodata()
        }
    }

    fun save(data: Biodata) {
        val content = JSONObject()
            .put(KEY_NAMA, data.nama)
            .put(KEY_EMAIL, data.email)
            .put(KEY_TELEPON, data.telepon)
            .put(KEY_ALAMAT, data.alamat)
            .put(KEY_BIO, data.bio)
            .put(KEY_FOTO, data.foto)
            .toString(2)
        val temp = File(file.parentFile, "$FILE_NAME.tmp")
        temp.writeText(content)
        if (!temp.renameTo(file)) {
            file.writeText(content)
            temp.delete()
        }
    }

    private companion object {
        const val FILE_NAME = "biodata.json"
        const val KEY_NAMA = "nama"
        const val KEY_EMAIL = "email"
        const val KEY_TELEPON = "telepon"
        const val KEY_ALAMAT = "alamat"
        const val KEY_BIO = "bio"
        const val KEY_FOTO = "foto"
    }
}
