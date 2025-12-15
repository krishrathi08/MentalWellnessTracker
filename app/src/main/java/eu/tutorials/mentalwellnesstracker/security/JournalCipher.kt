package com.example.mentalwellnesstracker.data.security

import android.content.Context
import androidx.security.crypto.EncryptedFile
import androidx.security.crypto.MasterKeys
import java.io.File
import java.nio.charset.StandardCharsets

class JournalCipher(private val context: Context) {

    private val masterKeyAlias = MasterKeys.getOrCreate(MasterKeys.AES256_GCM_SPEC)
    private val filesDir: File = context.filesDir

    private fun getEncryptedFile(dateId: String): EncryptedFile {
        val file = File(filesDir, "journal_entry_$dateId.txt")

        return EncryptedFile.Builder(
            file,
            context,
            masterKeyAlias,
            EncryptedFile.FileEncryptionScheme.AES256_GCM_HKDF_4KB
        ).build()
    }

    fun encryptAndSave(dateId: String, content: String) {
        val encryptedFile = getEncryptedFile(dateId)
        encryptedFile.openFileOutput().use { output ->
            output.write(content.toByteArray(StandardCharsets.UTF_8))
        }
    }

    fun readAndDecrypt(dateId: String): String {
        val encryptedFile = getEncryptedFile(dateId)
        return try {
            encryptedFile.openFileInput().bufferedReader(StandardCharsets.UTF_8).use {
                it.readText()
            }
        } catch (e: Exception) {
            ""
        }
    }
}
