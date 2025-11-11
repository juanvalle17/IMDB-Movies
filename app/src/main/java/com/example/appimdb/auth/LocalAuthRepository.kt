package com.example.appimdb.auth

import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64

class LocalAuthRepository(private val store: LocalUserStore) {

    private fun hashPassword(password: String, salt: ByteArray): String {
        val md = MessageDigest.getInstance("SHA-512")
        md.update(salt)
        val hashedPassword = md.digest(password.toByteArray())
        return Base64.getEncoder().encodeToString(hashedPassword)
    }

    fun login(username: String, password: String): Boolean {
        val storedData = store.getUser(username) ?: return false
        return try {
            val parts = storedData.split(":")
            if (parts.size != 2) return false // Malformed data
            val salt = Base64.getDecoder().decode(parts[0])
            val storedHash = parts[1]
            val newHash = hashPassword(password, salt)
            newHash == storedHash
        } catch (e: IllegalArgumentException) {
            // Handle Base64 decoding errors
            false
        }
    }

    fun register(username: String, password: String): Boolean {
        if (store.userExists(username)) return false
        val salt = SecureRandom().generateSeed(16)
        val hashedPassword = hashPassword(password, salt)
        val saltString = Base64.getEncoder().encodeToString(salt)
        // Store salt and hash together, separated by a colon
        store.saveUser(username, "$saltString:$hashedPassword")
        return true
    }
}