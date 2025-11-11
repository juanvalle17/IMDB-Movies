package com.example.appimdb.auth

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

class LocalUserStore(context: Context) {
    private val masterKey = MasterKey.Builder(context)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()

    private val prefs = EncryptedSharedPreferences.create(
        context,
        "users_prefs",
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    fun seedDefaultUsers() {
        if (!userExists("admin")) createUser("admin", "admin123")
    }

    fun createUser(username: String, password: String) {
        val salt = generateSalt()
        val hash = hashPassword(password, salt)
        prefs.edit().putString("user_$username", "$salt:$hash").apply()
    }

    fun getUser(username: String): Pair<String, String>? =
        prefs.getString("user_$username", null)?.split(":")?.let { it[0] to it[1] }

    fun userExists(username: String): Boolean = prefs.contains("user_$username")
}