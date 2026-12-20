package com.example.prelova

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val ForgotCream = Color(0xFFF9F3EA)
private val ForgotMahogany = Color(0xFF422922)
private val ForgotDeep = Color(0xFF2B1B17)
private val ForgotInk = Color(0xFF3B241E)
private val ForgotLine = Color(0xFFE5D9CA)

@Composable
fun ForgotPasswordScreen(
    isLoading: Boolean = false,
    errorMessage: String? = null,
    onSendClick: (String) -> Unit,
    onBackClick: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var emailError by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ForgotCream)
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
                text = "Lupa Password?",
                fontSize = 27.sp,
                fontWeight = FontWeight.Bold,
                color = ForgotDeep
            )

            Spacer(Modifier.height(12.dp))

            Text(
                text = "Masukkan email yang terdaftar. Kami akan mengirimkan kode OTP untuk mengatur ulang password kamu.",
                color = ForgotInk,
                fontSize = 14.sp,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(28.dp))

            OutlinedTextField(
                value = email,
                onValueChange = {
                    email = it
                    emailError = null
                },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Email") },
                placeholder = { Text("nama@email.com") },
                leadingIcon = {
                    Icon(Icons.Filled.Email, contentDescription = null)
                },
                singleLine = true,
                isError = emailError != null,
                supportingText = {
                    if (emailError != null) {
                        Text(emailError!!)
                    }
                },
                shape = RoundedCornerShape(16.dp),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email
                ),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ForgotMahogany,
                    unfocusedBorderColor = ForgotLine,
                    focusedLabelColor = ForgotMahogany,
                    cursorColor = ForgotMahogany,
                    focusedTextColor = ForgotInk,
                    unfocusedTextColor = ForgotInk
                )
            )

            if (errorMessage != null) {
                Spacer(Modifier.height(12.dp))
                Text(
                    text = errorMessage,
                    color = Color(0xFFB91C1C),
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(Modifier.height(22.dp))

            Button(
                onClick = {
                    emailError = when {
                        email.isBlank() -> "Email tidak boleh kosong."
                        !android.util.Patterns.EMAIL_ADDRESS
                            .matcher(email.trim()).matches() ->
                            "Format email tidak valid."
                        else -> null
                    }

                    if (emailError == null) {
                        onSendClick(email.trim())
                    }
                },
                enabled = !isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ForgotMahogany,
                    disabledContainerColor = ForgotMahogany.copy(alpha = 0.5f)
                )
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(
                        text = "Kirim Kode OTP",
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            TextButton(
                onClick = onBackClick,
                enabled = !isLoading
            ) {
                Text(
                    text = "Kembali ke Login",
                    color = ForgotDeep
                )
            }
        }
    }
}
