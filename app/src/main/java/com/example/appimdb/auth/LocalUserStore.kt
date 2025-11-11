package com.example.appimdb.auth

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKeys
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64

class LocalUserStore(private val context: Context) {

    private val masterKeyAlias = MasterKeys.getOrCreate(MasterKeys.AES256_GCM_SPEC)

    private val sharedPreferences = EncryptedSharedPreferences.create(
        "secret_user_prefs",
        masterKeyAlias,
        context,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    // Stores the salted hash for the user
    fun saveUser(username: String, saltedHash: String) {
        sharedPreferences.edit()
            .putString(username, saltedHash)
            .apply()
    }

    // Retrieves the salted hash for the user
    fun getUser(username: String): String? {
        return sharedPreferences.getString(username, null)
    }

    fun userExists(username: String): Boolean {
        return sharedPreferences.contains(username)
    }

    fun seedDefaultUsers() {
        if (!userExists("admin")) {
            val salt = SecureRandom().generateSeed(16)
            val hashedPassword = hashPassword("password", salt)
            val saltString = Base64.getEncoder().encodeToString(salt)
            saveUser("admin", "$saltString:$hashedPassword")
        }
    }

    private fun hashPassword(password: String, salt: ByteArray): String {
        val md = MessageDigest.getInstance("SHA-512")
        md.update(salt)
        val hashedPassword = md.digest(password.toByteArray())
        return Base64.getEncoder().encodeToString(hashedPassword)
    }
}