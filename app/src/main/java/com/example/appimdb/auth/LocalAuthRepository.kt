package com.example.appimdb.auth

class LocalAuthRepository(private val store: LocalUserStore) {
    fun login(username: String, password: String): Boolean {
        val user = store.getUser(username) ?: return false
        val (salt, storedHash) = user
        return hashPassword(password, salt) == storedHash
    }

    fun register(username: String, password: String): Boolean {
        if (store.userExists(username)) return false
        store.createUser(username, password)
        return true
    }
}