package com.example.appimdb.auth

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.AnimationVector4D
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.TwoWayConverter
import androidx.compose.animation.core.animateValue
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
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
                var username by rememberSaveable { mutableStateOf("") }
                var password by rememberSaveable { mutableStateOf("") }
                var attempted by remember { mutableStateOf(false) }
                var passwordVisible by rememberSaveable { mutableStateOf(false) }
                val state = vm.loginState.collectAsState().value
                val snackbarHostState = remember { SnackbarHostState() }

                LaunchedEffect(state) {
                    when (state) {
                        is ResultState.Error -> snackbarHostState.showSnackbar(state.message)
                        is ResultState.Registered -> {
                            snackbarHostState.showSnackbar("Usuario creado correctamente")
                            startActivity(Intent(this@RegisterActivity, LoginActivity::class.java))
                            finish()
                        }
                        else -> Unit
                    }
                }

                // Fondo animado oscuro
                val transition = rememberInfiniteTransition(label = "bg")
                val colorConverter = remember {
                    TwoWayConverter<Color, AnimationVector4D>(
                        convertToVector = { color -> AnimationVector4D(color.red, color.green, color.blue, color.alpha) },
                        convertFromVector = { vector -> Color(vector.v1, vector.v2, vector.v3, vector.v4) }
                    )
                }
                val c1 by transition.animateValue(
                    initialValue = Color(0xFF3A1F2B),
                    targetValue = Color(0xFF512836),
                    typeConverter = colorConverter,
                    animationSpec = infiniteRepeatable(
                        animation = tween(6000, easing = LinearEasing),
                        repeatMode = RepeatMode.Reverse
                    ),
                    label = "c1"
                )
                val c2 by transition.animateValue(
                    initialValue = Color(0xFF6A3642),
                    targetValue = Color(0xFF532C36),
                    typeConverter = colorConverter,
                    animationSpec = infiniteRepeatable(
                        animation = tween(6000, easing = LinearEasing),
                        repeatMode = RepeatMode.Reverse
                    ),
                    label = "c2"
                )

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(c1, c2)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    AnimatedVisibility(
                        visible = true,
                        enter = fadeIn() + slideInVertically(initialOffsetY = { it / 8 })
                    ) {
                        ElevatedCard(
                            shape = RoundedCornerShape(24.dp),
                            elevation = CardDefaults.elevatedCardElevation(defaultElevation = 6.dp),
                            modifier = Modifier.padding(24.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                verticalArrangement = Arrangement.spacedBy(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f))
                                        .padding(16.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Person,
                                        contentDescription = "User",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }

                                Text(
                                    text = "Crear cuenta",
                                    style = MaterialTheme.typography.titleLarge
                                )

                                OutlinedTextField(
                                    value = username,
                                    onValueChange = { username = it },
                                    label = { Text("Usuario") },
                                    singleLine = true,
                                    leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null) },
                                    isError = attempted && username.isBlank(),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                                        focusedLabelColor = MaterialTheme.colorScheme.primary
                                    )
                                )

                                OutlinedTextField(
                                    value = password,
                                    onValueChange = { password = it },
                                    label = { Text("Contraseña") },
                                    singleLine = true,
                                    leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null) },
                                    isError = attempted && password.isBlank(),
                                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                    trailingIcon = {
                                        Icon(
                                            imageVector = if (passwordVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                            contentDescription = if (passwordVisible) "Ocultar contraseña" else "Mostrar contraseña",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.clickable { passwordVisible = !passwordVisible }
                                        )
                                    },
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                                        focusedLabelColor = MaterialTheme.colorScheme.primary
                                    )
                                )

                                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Button(
                                        onClick = {
                                            attempted = true
                                            vm.register(username, password)
                                        },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Color(0xFFBA6B6B)
                                        )
                                    ) {
                                        Text("Registrar")
                                    }
                                    TextButton(onClick = {
                                        startActivity(Intent(this@RegisterActivity, LoginActivity::class.java))
                                        finish()
                                    }) {
                                        Icon(Icons.Filled.ArrowBack, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Volver", color = MaterialTheme.colorScheme.primary)
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                SnackbarHost(
                                    hostState = snackbarHostState,
                                    snackbar = { data ->
                                        val isSuccess = data.visuals.message.contains("correctamente", ignoreCase = true)
                                        Snackbar(
                                            snackbarData = data,
                                            containerColor = if (isSuccess) Color(0xFF2E7D32) else Color(0xFFB00020),
                                            contentColor = Color.White
                                        )
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}