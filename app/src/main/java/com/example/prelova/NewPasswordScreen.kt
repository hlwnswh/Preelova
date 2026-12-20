package com.example.prelova

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val NewPassCream = Color(0xFFF9F3EA)
private val NewPassMahogany = Color(0xFF422922)
private val NewPassDeep = Color(0xFF2B1B17)
private val NewPassInk = Color(0xFF3B241E)
private val NewPassLine = Color(0xFFE5D9CA)

@Composable
fun NewPasswordScreen(
    isLoading: Boolean = false,
    errorMessage: String? = null,
    onResetClick: (String) -> Unit,
    onBackClick: () -> Unit
) {
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var confirmVisible by remember { mutableStateOf(false) }
    var validationError by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NewPassCream)
            .imePadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 26.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Buat Password Baru",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = NewPassDeep,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(12.dp))

            Text(
                text = "Buat password baru untuk akun Preelova kamu.",
                color = NewPassInk,
                fontSize = 14.sp,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(28.dp))

            OutlinedTextField(
                value = password,
                onValueChange = {
                    password = it
                    validationError = null
                },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Password Baru") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                visualTransformation = if (passwordVisible) {
                    VisualTransformation.None
                } else {
                    PasswordVisualTransformation()
                },
                trailingIcon = {
                    IconButton(
                        onClick = { passwordVisible = !passwordVisible }
                    ) {
                        Icon(
                            imageVector = if (passwordVisible) {
                                Icons.Filled.VisibilityOff
                            } else {
                                Icons.Filled.Visibility
                            },
                            contentDescription = "Tampilkan password"
                        )
                    }
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password
                ),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = NewPassMahogany,
                    unfocusedBorderColor = NewPassLine,
                    focusedLabelColor = NewPassMahogany,
                    cursorColor = NewPassMahogany,
                    focusedTextColor = NewPassInk,
                    unfocusedTextColor = NewPassInk
                )
            )

            Spacer(Modifier.height(14.dp))

            OutlinedTextField(
                value = confirmPassword,
                onValueChange = {
                    confirmPassword = it
                    validationError = null
                },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Konfirmasi Password Baru") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                visualTransformation = if (confirmVisible) {
                    VisualTransformation.None
                } else {
                    PasswordVisualTransformation()
                },
                trailingIcon = {
                    IconButton(
                        onClick = { confirmVisible = !confirmVisible }
                    ) {
                        Icon(
                            imageVector = if (confirmVisible) {
                                Icons.Filled.VisibilityOff
                            } else {
                                Icons.Filled.Visibility
                            },
                            contentDescription = "Tampilkan konfirmasi password"
                        )
                    }
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password
                ),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = NewPassMahogany,
                    unfocusedBorderColor = NewPassLine,
                    focusedLabelColor = NewPassMahogany,
                    cursorColor = NewPassMahogany,
                    focusedTextColor = NewPassInk,
                    unfocusedTextColor = NewPassInk
                )
            )

            if (validationError != null || errorMessage != null) {
                Spacer(Modifier.height(12.dp))
                Text(
                    text = validationError ?: errorMessage.orEmpty(),
                    color = Color(0xFFB91C1C),
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(Modifier.height(22.dp))

            Button(
                onClick = {
                    validationError = when {
                        password.isBlank() ->
                            "Password baru tidak boleh kosong."
                        password.length < 8 ->
                            "Password minimal 8 karakter."
                        confirmPassword.isBlank() ->
                            "Konfirmasi password tidak boleh kosong."
                        password != confirmPassword ->
                            "Konfirmasi password tidak cocok."
                        else -> null
                    }

                    if (validationError == null) {
                        onResetClick(password)
                    }
                },
                enabled = !isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = NewPassMahogany,
                    disabledContainerColor = NewPassMahogany.copy(alpha = 0.5f)
                )
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(
                        text = "Simpan Password Baru",
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            TextButton(
                onClick = onBackClick,
                enabled = !isLoading
            ) {
                Text(
                    text = "Kembali",
                    color = NewPassDeep
                )
            }
        }
    }
}
