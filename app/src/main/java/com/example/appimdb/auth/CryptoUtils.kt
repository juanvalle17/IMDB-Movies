package com.example.appimdb.auth

import java.security.MessageDigest
import java.security.SecureRandom

fun sha256(text: String): String =
    MessageDigest.getInstance("SHA-256")
        .digest(text.toByteArray())
        .joinToString("") { "%02x".format(it) }

fun generateSalt(): String =
    SecureRandom().let { random ->
        val bytes = ByteArray(16)
        random.nextBytes(bytes)
        bytes.joinToString("") { "%02x".format(it) }
    }

fun hashPassword(password: String, salt: String): String =
    sha256("$salt:$password")