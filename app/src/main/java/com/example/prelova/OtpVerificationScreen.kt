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

private val OtpCream = Color(0xFFF9F3EA)
private val OtpRose = Color(0xFF422922)
private val OtpDeep = Color(0xFF2B1B17)
private val OtpInk = Color(0xFF3B241E)
private val OtpLine = Color(0xFFE5D9CA)

@Composable
fun OtpVerificationScreen(
    email: String,
    isLoading: Boolean = false,
    errorMessage: String? = null,
    infoMessage: String? = null,
    onVerifyClick: (String) -> Unit,
    onResendClick: () -> Unit,
    onBackClick: () -> Unit
) {
    var otp by remember { mutableStateOf("") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(OtpCream)
            .imePadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 26.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Verifikasi Email",
                fontSize = 27.sp,
                fontWeight = FontWeight.Bold,
                color = OtpDeep
            )

            Spacer(Modifier.height(12.dp))

            Text(
                text = "Kode verifikasi 4 digit telah dikirim ke:",
                color = OtpInk,
                fontSize = 14.sp,
                textAlign = TextAlign.Center
            )

            Text(
                text = email,
                color = OtpRose,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(28.dp))

            OutlinedTextField(
                value = otp,
                onValueChange = {
                    if (it.length <= 4 && it.all(Char::isDigit)) {
                        otp = it
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Kode OTP") },
                placeholder = { Text("Masukkan 4 digit kode") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number
                ),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = OtpRose,
                    unfocusedBorderColor = OtpLine,
                    focusedLabelColor = OtpRose,
                    cursorColor = OtpRose,
                    focusedTextColor = OtpInk,
                    unfocusedTextColor = OtpInk
                )
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = "Kode berlaku selama 8 menit.",
                color = OtpInk.copy(alpha = 0.7f),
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
                enabled = !isLoading && otp.length == 4,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = OtpRose,
                    disabledContainerColor = OtpRose.copy(alpha = 0.5f)
                )
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(
                        text = "Verifikasi Sekarang",
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            TextButton(
                onClick = onResendClick,
                enabled = !isLoading
            ) {
                Text("Kirim ulang kode OTP", color = OtpDeep)
            }

            TextButton(
                onClick = onBackClick,
                enabled = !isLoading
            ) {
                Text("Kembali ke halaman daftar", color = OtpInk)
            }
        }
    }
}

