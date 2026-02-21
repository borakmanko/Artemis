package com.example.monthlyevaluation.backup

import android.content.Context
import android.net.Uri
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class BackupManager(
    private val context: Context
) {
    private val gson = Gson()

    suspend fun exportToUri(uri: Uri, backup: ArtemisBackup) = withContext(Dispatchers.IO) {
        context.contentResolver.openOutputStream(uri)?.use { output ->
            output.write(gson.toJson(backup).toByteArray())
        } ?: error("Unable to open output stream for backup.")
    }

    suspend fun importFromUri(uri: Uri): ArtemisBackup = withContext(Dispatchers.IO) {
        val json = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
            ?: error("Unable to open backup file.")
        gson.fromJson(json, ArtemisBackup::class.java)
    }
}
