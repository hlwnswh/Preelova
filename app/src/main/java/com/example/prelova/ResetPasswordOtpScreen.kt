package com.example.prelova

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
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

private val ResetOtpCream = Color(0xFFF9F3EA)
private val ResetOtpMahogany = Color(0xFF422922)
private val ResetOtpDeep = Color(0xFF2B1B17)
private val ResetOtpInk = Color(0xFF3B241E)
private val ResetOtpLine = Color(0xFFE5D9CA)

@Composable
fun ResetPasswordOtpScreen(
    email: String,
    isLoading: Boolean = false,
    errorMessage: String? = null,
    infoMessage: String? = null,
    onVerifyClick: (String) -> Unit,
    onBackClick: () -> Unit
) {
    var otp by remember { mutableStateOf("") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ResetOtpCream)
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
                text = "Reset Password",
                fontSize = 27.sp,
                fontWeight = FontWeight.Bold,
                color = ResetOtpDeep
            )

            Spacer(Modifier.height(12.dp))

            Text(
                text = "Masukkan kode OTP 6 digit yang telah dikirim ke:",
                color = ResetOtpInk,
                fontSize = 14.sp,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(6.dp))

            Text(
                text = email,
                color = ResetOtpMahogany,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(28.dp))

            OutlinedTextField(
                value = otp,
                onValueChange = {
                    if (it.length <= 6 && it.all(Char::isDigit)) {
                        otp = it
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Kode OTP") },
                placeholder = { Text("Masukkan 6 digit kode") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number
                ),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ResetOtpMahogany,
                    unfocusedBorderColor = ResetOtpLine,
                    focusedLabelColor = ResetOtpMahogany,
                    cursorColor = ResetOtpMahogany,
                    focusedTextColor = ResetOtpInk,
                    unfocusedTextColor = ResetOtpInk
                )
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = "Kode berlaku selama 8 menit.",
                color = ResetOtpInk.copy(alpha = 0.7f),
                fontSize = 12.sp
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

            if (infoMessage != null) {
                Spacer(Modifier.height(12.dp))
                Text(
                    text = infoMessage,
                    color = Color(0xFF4C9A6A),
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(Modifier.height(22.dp))

            Button(
                onClick = { onVerifyClick(otp) },
                enabled = !isLoading && otp.length == 6,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ResetOtpMahogany,
                    disabledContainerColor = ResetOtpMahogany.copy(alpha = 0.5f)
                )
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(
                        text = "Verifikasi Kode",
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
                    color = ResetOtpDeep
                )
            }
        }
    }
}
