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
import androidx.compose.material3.OutlinedButton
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

// Palet sama dengan RegisterScreen (Dark Mahogany Wood + Warm Cream)
private val LogCream = Color(0xFFF9F3EA)
private val LogCardBg = Color(0xFFFFFEFB)
private val LogAccentDeep = Color(0xFF2B1B17)    // Dark Mahogany Wood
private val LogAccentMain = Color(0xFF422922)    // Rich Mahogany Brown
private val LogAccentSoft = Color(0xFF5D3C32)    // Warm Mahogany Glow
private val LogAccentText = Color(0xFF3B241E)    // Teks & fokus mahoni pekat
private val LogCocoaInk = Color(0xFF3E2922)
private val LogCocoaSubtle = Color(0xFF7A635A)
private val LogSoftLine = Color(0xFFE5D9CA)
private val LogError = Color(0xFFB91C1C)
private val LogSuccess = Color(0xFF1B7A43)

@Composable
private fun logFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = LogAccentMain,
    unfocusedBorderColor = LogSoftLine,
    errorBorderColor = LogError,
    focusedLabelColor = LogAccentText,
    unfocusedLabelColor = LogCocoaSubtle,
    cursorColor = LogAccentText,
    focusedLeadingIconColor = LogAccentMain,
    unfocusedLeadingIconColor = LogCocoaSubtle,
    errorLeadingIconColor = LogError,
    focusedContainerColor = Color.White,
    unfocusedContainerColor = Color(0xFFFCF9F4),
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
private fun GoogleMark(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(18.dp)) {
        val stroke = size.minDimension * 0.18f
        val inset = stroke / 2f
        val arcSize = Size(size.width - stroke, size.height - stroke)
        val topLeft = Offset(inset, inset)

        drawArc(
            color = Color(0xFF4285F4),
            startAngle = -35f,
            sweepAngle = 95f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = stroke, cap = StrokeCap.Butt)
        )
        drawArc(
            color = Color(0xFF34A853),
            startAngle = 60f,
            sweepAngle = 80f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = stroke, cap = StrokeCap.Butt)
        )
        drawArc(
            color = Color(0xFFFBBC05),
            startAngle = 140f,
            sweepAngle = 70f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = stroke, cap = StrokeCap.Butt)
        )
        drawArc(
            color = Color(0xFFEA4335),
            startAngle = 210f,
            sweepAngle = 115f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = stroke, cap = StrokeCap.Butt)
        )
        drawLine(
            color = Color(0xFF4285F4),
            start = Offset(size.width * 0.52f, size.height * 0.5f),
            end = Offset(size.width - inset, size.height * 0.5f),
            strokeWidth = stroke,
            cap = StrokeCap.Butt
        )
    }
}

@Composable
private fun AppleMark(modifier: Modifier = Modifier, tint: Color = LogCocoaInk) {
    Canvas(modifier = modifier.size(18.dp)) {
        val w = size.width
        val h = size.height

        val body = Path().apply {
            moveTo(w * 0.50f, h * 0.30f)
            cubicTo(w * 0.38f, h * 0.20f, w * 0.16f, h * 0.28f, w * 0.18f, h * 0.54f)
            cubicTo(w * 0.20f, h * 0.76f, w * 0.34f, h * 0.92f, w * 0.44f, h * 0.90f)
            cubicTo(w * 0.48f, h * 0.89f, w * 0.49f, h * 0.86f, w * 0.50f, h * 0.86f)
            cubicTo(w * 0.51f, h * 0.86f, w * 0.52f, h * 0.89f, w * 0.56f, h * 0.90f)
            cubicTo(w * 0.66f, h * 0.92f, w * 0.80f, h * 0.76f, w * 0.82f, h * 0.56f)
            cubicTo(w * 0.71f, h * 0.52f, w * 0.69f, h * 0.36f, w * 0.79f, h * 0.31f)
            cubicTo(w * 0.72f, h * 0.22f, w * 0.58f, h * 0.23f, w * 0.50f, h * 0.30f)
            close()
        }
        drawPath(path = body, color = tint, style = Fill)

        val leaf = Path().apply {
            moveTo(w * 0.52f, h * 0.21f)
            cubicTo(w * 0.53f, h * 0.09f, w * 0.64f, h * 0.05f, w * 0.68f, h * 0.06f)
            cubicTo(w * 0.69f, h * 0.15f, w * 0.60f, h * 0.22f, w * 0.52f, h * 0.21f)
            close()
        }
        drawPath(path = leaf, color = tint, style = Fill)

        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.46f, h * 0.18f),
            size = Size(w * 0.08f, h * 0.12f),
            cornerRadius = CornerRadius(w * 0.04f, w * 0.04f),
            style = Fill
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

    LaunchedEffect(emailAwal) {
        if (emailAwal.isNotBlank()) {
            email = emailAwal
            emailError = null
        }
    }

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
            // ===== Hero gradasi Mahogany dengan logo di badge krem =====
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(270.dp)
                    .clip(RoundedCornerShape(bottomStart = 44.dp, bottomEnd = 44.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(LogAccentDeep, LogAccentMain, LogAccentSoft)
                        )
                    )
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 50.dp, y = (-40).dp)
                        .size(170.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.08f))
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .offset(x = (-60).dp, y = 50.dp)
                        .size(150.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.06f))
                )

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .padding(horizontal = 24.dp)
                        .padding(bottom = 36.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(
                        shape = CircleShape,
                        color = LogCardBg,
                        shadowElevation = 8.dp,
                        modifier = Modifier.size(84.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Image(
                                painter = painterResource(id = R.drawable.logo_prelova_transparan),
                                contentDescription = "Logo Prelova",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.size(64.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Prelova",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.ExtraBold,
                        fontFamily = FontFamily.Serif,
                        letterSpacing = 0.4.sp,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Ruang hangat untuk barang preloved pilihan.",
                        fontSize = 13.sp,
                        color = Color.White.copy(alpha = 0.90f),
                        textAlign = TextAlign.Center
                    )
                }
            }

            // ===== Kartu form =====
            AnimatedVisibility(
                visible = visible,
                enter = fadeIn(tween(550)) + slideInVertically(tween(550)) { it / 8 },
                modifier = Modifier
                    .padding(horizontal = 20.dp)
                    .offset(y = (-36).dp)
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
                            .padding(horizontal = 20.dp, vertical = 22.dp)
                    ) {
                        if (infoMessage != null) {
                            MessageBanner(text = infoMessage, color = LogSuccess)
                        }
                        if (errorMessage != null) {
                            MessageBanner(text = errorMessage, color = LogError)
                        }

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
                                        color = LogAccentText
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

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 2.dp, bottom = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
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
                                        checkedColor = LogAccentMain,
                                        uncheckedColor = LogCocoaSubtle,
                                        checkmarkColor = Color.White
                                    ),
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Ingat saya",
                                    fontSize = 12.5.sp,
                                    color = LogCocoaInk
                                )
                            }

                            Text(
                                text = "Lupa password?",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = LogAccentText,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { onForgotPasswordClick() }
                                    .padding(horizontal = 6.dp, vertical = 4.dp)
                            )
                        }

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
                                            listOf(LogAccentDeep, LogAccentMain)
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

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            HorizontalDivider(
                                modifier = Modifier.weight(1f),
                                color = LogSoftLine
                            )
                            Text(
                                text = "atau masuk dengan",
                                fontSize = 12.sp,
                                color = LogCocoaSubtle,
                                modifier = Modifier.padding(horizontal = 12.dp)
                            )
                            HorizontalDivider(
                                modifier = Modifier.weight(1f),
                                color = LogSoftLine
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedButton(
                                onClick = onGoogleLoginClick,
                                enabled = !isLoading,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, LogSoftLine),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = Color.White,
                                    contentColor = LogCocoaInk
                                ),
                                contentPadding = PaddingValues(vertical = 12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                GoogleMark()
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Google",
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            OutlinedButton(
                                onClick = onAppleLoginClick,
                                enabled = !isLoading,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, LogSoftLine),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = Color.White,
                                    contentColor = LogCocoaInk
                                ),
                                contentPadding = PaddingValues(vertical = 12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                AppleMark(tint = LogCocoaInk)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Apple",
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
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
                    withStyle(SpanStyle(color = LogAccentText, fontWeight = FontWeight.Bold)) {
                        append("Daftar sekarang")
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

@Preview(showBackground = true)
@Composable
fun LoginScreenPreview() {
    PrelovaAppTheme {
        LoginScreen()
    }
}