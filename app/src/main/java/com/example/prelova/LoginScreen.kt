package com.example.prelova

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Palet sama dengan RegisterScreen (Warm Cream + Mocha + Rose)
private val LogCream = Color(0xFFF7EEDD)
private val LogCardBg = Color(0xFFFFFCF8)
private val LogRoseDeep = Color(0xFF9E3F57)
private val LogRoseButton = Color(0xFFC8647B)
private val LogRoseSoft = Color(0xFFE59AA9)
private val LogRoseText = Color(0xFFA64960)
private val LogCocoaInk = Color(0xFF3E2922)
private val LogCocoaSubtle = Color(0xFF7A635A)
private val LogSoftLine = Color(0xFFE3D5C5)
private val LogError = Color(0xFFB91C1C)
private val LogSuccess = Color(0xFF1B7A43)

@Composable
private fun logFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = LogRoseButton,
    unfocusedBorderColor = LogSoftLine,
    errorBorderColor = LogError,
    focusedLabelColor = LogRoseText,
    unfocusedLabelColor = LogCocoaSubtle,
    cursorColor = LogRoseText,
    focusedLeadingIconColor = LogRoseButton,
    unfocusedLeadingIconColor = LogCocoaSubtle,
    errorLeadingIconColor = LogError,
    focusedContainerColor = Color.White,
    unfocusedContainerColor = Color(0xFFFBF7F1),
    errorContainerColor = Color.White,
    focusedTextColor = LogCocoaInk,
    unfocusedTextColor = LogCocoaInk
)

@Composable
private fun LogField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    icon: ImageVector,
    error: String?,
    keyboardType: KeyboardType,
    imeAction: ImeAction,
    trailing: (@Composable () -> Unit)? = null,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardActions: KeyboardActions = KeyboardActions.Default
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        placeholder = { Text(placeholder, color = LogCocoaSubtle.copy(alpha = 0.55f)) },
        leadingIcon = { Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp)) },
        trailingIcon = trailing,
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        colors = logFieldColors(),
        isError = error != null,
        supportingText = error?.let { msg -> { Text(msg) } },
        visualTransformation = visualTransformation,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType, imeAction = imeAction),
        keyboardActions = keyboardActions,
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun MessageBanner(text: String, color: Color) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(color.copy(alpha = 0.09f))
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Text(
            text = text,
            color = color,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun LoginScreen(
    isLoading: Boolean = false,
    errorMessage: String? = null,
    infoMessage: String? = null,
    emailAwal: String = "",
    onLoginClick: (email: String, password: String, rememberMe: Boolean) -> Unit = { _, _, _ -> },
    onGoogleLoginClick: () -> Unit = {},
    onAppleLoginClick: () -> Unit = {},
    onRegisterClick: () -> Unit = {},
    onForgotPasswordClick: () -> Unit = {}
) {
    var email by remember { mutableStateOf(emailAwal) }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var rememberMe by remember { mutableStateOf(false) }
    var emailError by remember { mutableStateOf<String?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }
    var visible by remember { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current

    LaunchedEffect(Unit) { visible = true }

    fun validasi(): Boolean {
        emailError = when {
            email.isBlank() -> "Email tidak boleh kosong"
            !android.util.Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches() -> "Format email tidak valid"
            else -> null
        }
        passwordError = when {
            password.isBlank() -> "Password tidak boleh kosong"
            password.length < 6 -> "Password minimal 6 karakter"
            else -> null
        }
        return emailError == null && passwordError == null
    }

    fun kirim() {
        focusManager.clearFocus()
        if (validasi()) {
            onLoginClick(email.trim(), password, rememberMe)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(LogCream)
            .imePadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // ===== Hero gradient rose dengan logo di badge putih =====
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(270.dp)
                    .clip(RoundedCornerShape(bottomStart = 44.dp, bottomEnd = 44.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(LogRoseDeep, LogRoseButton, LogRoseSoft)
                        )
                    )
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 50.dp, y = (-40).dp)
                        .size(180.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.12f))
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .offset(x = (-60).dp, y = 50.dp)
                        .size(160.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.10f))
                )

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .padding(horizontal = 24.dp)
                        .padding(bottom = 40.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color.White,
                        shadowElevation = 8.dp,
                        modifier = Modifier.size(92.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Image(
                                painter = painterResource(id = R.drawable.logo_prelova_transparan),
                                contentDescription = "Logo Prelova",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.size(70.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Prelova",
                        fontSize = 30.sp,
                        fontWeight = FontWeight.ExtraBold,
                        fontFamily = FontFamily.Serif,
                        letterSpacing = 0.5.sp,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Selamat datang kembali. Masuk untuk lanjut belanja dan jualan.",
                        fontSize = 13.sp,
                        color = Color.White.copy(alpha = 0.88f),
                        textAlign = TextAlign.Center
                    )
                }
            }

            // ===== Kartu form menimpa hero =====
            AnimatedVisibility(
                visible = visible,
                enter = fadeIn(tween(550)) + slideInVertically(tween(550)) { it / 8 },
                modifier = Modifier
                    .padding(horizontal = 20.dp)
                    .offset(y = (-34).dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = LogCardBg,
                    shadowElevation = 14.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        LogField(
                            value = email,
                            onValueChange = { email = it; emailError = null },
                            label = "Email",
                            placeholder = "nama@email.com",
                            icon = Icons.Filled.Email,
                            error = emailError,
                            keyboardType = KeyboardType.Email,
                            imeAction = ImeAction.Next
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        LogField(
                            value = password,
                            onValueChange = { password = it; passwordError = null },
                            label = "Password",
                            placeholder = "Minimal 6 karakter",
                            icon = Icons.Filled.Lock,
                            error = passwordError,
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Done,
                            trailing = {
                                TextButton(
                                    onClick = { showPassword = !showPassword },
                                    contentPadding = PaddingValues(horizontal = 8.dp)
                                ) {
                                    Text(
                                        text = if (showPassword) "Sembunyi" else "Lihat",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = LogRoseText
                                    )
                                }
                            },
                            visualTransformation = if (showPassword) {
                                VisualTransformation.None
                            } else {
                                PasswordVisualTransformation()
                            },
                            keyboardActions = KeyboardActions(onDone = { kirim() })
                        )

                        Spacer(modifier = Modifier.height(2.dp))

                        // Remember me + Lupa password
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { rememberMe = !rememberMe }
                                    .padding(end = 6.dp)
                            ) {
                                Checkbox(
                                    checked = rememberMe,
                                    onCheckedChange = { rememberMe = it },
                                    colors = CheckboxDefaults.colors(
                                        checkedColor = LogRoseButton,
                                        uncheckedColor = LogCocoaSubtle,
                                        checkmarkColor = Color.White
                                    )
                                )
                                Text("Ingat saya", fontSize = 12.5.sp, color = LogCocoaSubtle)
                            }

                            TextButton(
                                onClick = onForgotPasswordClick,
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "Lupa password?",
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = LogRoseText
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        if (infoMessage != null) MessageBanner(infoMessage, LogSuccess)
                        if (errorMessage != null) MessageBanner(errorMessage, LogError)

                        // Tombol Login gradient
                        Button(
                            onClick = { kirim() },
                            enabled = !isLoading,
                            shape = RoundedCornerShape(16.dp),
                            contentPadding = PaddingValues(0.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.Transparent,
                                contentColor = Color.White,
                                disabledContainerColor = Color.Transparent,
                                disabledContentColor = Color.White
                            ),
                            elevation = ButtonDefaults.buttonElevation(
                                defaultElevation = 0.dp,
                                pressedElevation = 0.dp,
                                disabledElevation = 0.dp
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .alpha(if (isLoading) 0.65f else 1f)
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(LogRoseDeep, LogRoseButton)
                                        )
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isLoading) {
                                    CircularProgressIndicator(
                                        color = Color.White,
                                        strokeWidth = 2.5.dp,
                                        modifier = Modifier.size(22.dp)
                                    )
                                } else {
                                    Text(
                                        text = "Masuk",
                                        fontSize = 15.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 0.4.sp
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            HorizontalDivider(modifier = Modifier.weight(1f), color = LogSoftLine)
                            Text(
                                text = "Atau masuk dengan",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = LogCocoaSubtle,
                                modifier = Modifier.padding(horizontal = 12.dp)
                            )
                            HorizontalDivider(modifier = Modifier.weight(1f), color = LogSoftLine)
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            SocialPillButton(
                                label = "Google",
                                isApple = false,
                                onClick = onGoogleLoginClick,
                                modifier = Modifier.weight(1f)
                            )
                            SocialPillButton(
                                label = "Apple",
                                isApple = true,
                                onClick = onAppleLoginClick,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // ===== Belum punya akun? =====
            AnimatedVisibility(
                visible = visible,
                enter = fadeIn(tween(800)),
                modifier = Modifier.offset(y = (-18).dp)
            ) {
                val daftarText = buildAnnotatedString {
                    withStyle(SpanStyle(color = LogCocoaSubtle)) { append("Belum punya akun? ") }
                    withStyle(SpanStyle(color = LogRoseText, fontWeight = FontWeight.Bold)) {
                        append("Daftar di sini")
                    }
                }
                Text(
                    text = daftarText,
                    fontSize = 13.5.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onRegisterClick() }
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun SocialPillButton(
    label: String,
    isApple: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        border = BorderStroke(1.dp, LogSoftLine),
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 12.dp)
        ) {
            if (isApple) AppleMark(Modifier.size(18.dp)) else GmailMark(Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(label, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = LogCocoaInk)
        }
    }
}

@Composable
private fun GmailMark(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val padX = w * 0.14f
        val padY = h * 0.22f
        val boxW = w - padX * 2
        val boxH = h - padY * 2

        drawRoundRect(
            color = LogRoseText,
            topLeft = Offset(padX, padY),
            size = Size(boxW, boxH),
            cornerRadius = CornerRadius(w * 0.08f, w * 0.08f),
            style = Stroke(width = w * 0.09f)
        )
        val path = Path().apply {
            moveTo(padX, padY + boxH * 0.12f)
            lineTo(w * 0.5f, padY + boxH * 0.58f)
            lineTo(padX + boxW, padY + boxH * 0.12f)
        }
        drawPath(path, color = LogRoseText, style = Stroke(width = w * 0.09f, cap = StrokeCap.Round))
    }
}

@Composable
private fun AppleMark(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        drawOval(
            color = LogCocoaInk,
            topLeft = Offset(w * 0.50f, h * 0.08f),
            size = Size(w * 0.20f, h * 0.14f),
            style = Fill
        )
        val applePath = Path().apply {
            moveTo(w * 0.50f, h * 0.30f)
            cubicTo(w * 0.34f, h * 0.22f, w * 0.16f, h * 0.38f, w * 0.22f, h * 0.64f)
            cubicTo(w * 0.26f, h * 0.80f, w * 0.38f, h * 0.90f, w * 0.46f, h * 0.88f)
            cubicTo(w * 0.49f, h * 0.87f, w * 0.50f, h * 0.85f, w * 0.50f, h * 0.85f)
            cubicTo(w * 0.50f, h * 0.85f, w * 0.52f, h * 0.87f, w * 0.55f, h * 0.88f)
            cubicTo(w * 0.64f, h * 0.90f, w * 0.76f, h * 0.79f, w * 0.79f, h * 0.65f)
            cubicTo(w * 0.68f, h * 0.62f, w * 0.68f, h * 0.44f, w * 0.79f, h * 0.40f)
            cubicTo(w * 0.73f, h * 0.29f, w * 0.60f, h * 0.25f, w * 0.50f, h * 0.30f)
            close()
        }
        drawPath(path = applePath, color = LogCocoaInk, style = Fill)
    }
}

@Preview(showBackground = true)
@Composable
fun LoginScreenPreview() {
    PrelovaAppTheme {
        LoginScreen()
    }
}