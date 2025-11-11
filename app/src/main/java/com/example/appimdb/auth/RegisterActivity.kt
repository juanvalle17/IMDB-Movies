package com.example.appimdb.auth

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

class RegisterActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val store = LocalUserStore(this)
        val repo = LocalAuthRepository(store)
        val session = SessionManager(this)
        val vm = AuthViewModel(repo, session)

        setContent {
            MaterialTheme {
                var username by remember { mutableStateOf("") }
                var password by remember { mutableStateOf("") }
                val state = vm.loginState.collectAsState().value
                val snackbarHostState = remember { SnackbarHostState() }

                LaunchedEffect(state) {
                    when (state) {
                        is ResultState.Error -> snackbarHostState.showSnackbar(state.message)
                        is ResultState.Registered -> {
                            snackbarHostState.showSnackbar("Usuario creado, inicia sesión")
                            startActivity(Intent(this@RegisterActivity, LoginActivity::class.java))
                            finish()
                        }
                        else -> Unit
                    }
                }

                Column(
                    modifier = Modifier.fillMaxSize().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(text = "Crear cuenta")

                    OutlinedTextField(
                        value = username,
                        onValueChange = { username = it },
                        label = { Text("Usuario") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Contraseña") },
                        singleLine = true
                    )
                    Button(onClick = { vm.register(username, password) }) {
                        Text("Crear cuenta")
                    }

                    Button(onClick = {
                        startActivity(Intent(this@RegisterActivity, LoginActivity::class.java))
                        finish()
                    }) {
                        Text("Cancelar")
                    }

                    SnackbarHost(hostState = snackbarHostState)
                }
            }
        }
    }
}