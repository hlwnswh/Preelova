package com.example.prelova

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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

// Palet Dark Mahogany Wood + Warm Cream (Sesuai referensi tekstur kayu mahoni tua)
private val RegCream = Color(0xFFF9F3EA)
private val RegCardBg = Color(0xFFFFFEFB)
private val RegAccentDeep = Color(0xFF2B1B17)    // Dark Mahogany Wood
private val RegAccentMain = Color(0xFF422922)    // Rich Mahogany Brown
private val RegAccentSoft = Color(0xFF5D3C32)    // Warm Mahogany Glow
private val RegAccentText = Color(0xFF3B241E)    // Teks & fokus mahoni pekat
private val RegCocoaInk = Color(0xFF3E2922)
private val RegCocoaSubtle = Color(0xFF7A635A)
private val RegSoftLine = Color(0xFFE5D9CA)
private val RegError = Color(0xFFB91C1C)
private val RegWarn = Color(0xFFD98A1C)
private val RegGood = Color(0xFF5C7A56)

@Composable
private fun regFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = RegAccentMain,
    unfocusedBorderColor = RegSoftLine,
    errorBorderColor = RegError,
    focusedLabelColor = RegAccentText,
    unfocusedLabelColor = RegCocoaSubtle,
    cursorColor = RegAccentText,
    focusedLeadingIconColor = RegAccentMain,
    unfocusedLeadingIconColor = RegCocoaSubtle,
    errorLeadingIconColor = RegError,
    focusedContainerColor = Color.White,
    unfocusedContainerColor = Color(0xFFFCF9F4),
    errorContainerColor = Color.White,
    focusedTextColor = RegCocoaInk,
    unfocusedTextColor = RegCocoaInk
)

@Composable
private fun RegField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    icon: ImageVector,
    error: String?,
    keyboardType: KeyboardType,
    imeAction: ImeAction,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardActions: KeyboardActions = KeyboardActions.Default
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        placeholder = { Text(placeholder, color = RegCocoaSubtle.copy(alpha = 0.55f)) },
        leadingIcon = { Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp)) },
        trailingIcon = trailing,
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        colors = regFieldColors(),
        isError = error != null,
        supportingText = error?.let { msg -> { Text(msg) } },
        visualTransformation = visualTransformation,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType, imeAction = imeAction),
        keyboardActions = keyboardActions,
        modifier = modifier.fillMaxWidth()
    )
}

private fun passwordScore(p: String): Int {
    if (p.isEmpty()) return 0
    var s = 0
    if (p.length >= 6) s++
    if (p.length >= 10) s++
    if (p.any { it.isDigit() } && p.any { it.isLetter() }) s++
    if (p.any { it.isUpperCase() } || p.any { !it.isLetterOrDigit() }) s++
    return s
}

@Composable
private fun PasswordStrength(password: String) {
    val score = passwordScore(password)
    val targetColor = when {
        score <= 1 -> RegError
        score == 2 -> RegWarn
        else -> RegGood
    }
    val color by animateColorAsState(targetColor, tween(300), label = "strengthColor")
    val label = when {
        score <= 1 -> "Lemah"
        score == 2 -> "Cukup"
        score == 3 -> "Kuat"
        else -> "Sangat kuat"
    }
    Column(modifier = Modifier.fillMaxWidth().padding(top = 2.dp, bottom = 6.dp)) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            repeat(4) { index ->
                val fill by animateFloatAsState(
                    if (index < score) 1f else 0f, tween(300), label = "seg$index"
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(5.dp)
                        .clip(CircleShape)
                        .background(RegSoftLine)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(fill)
                            .height(5.dp)
                            .background(color)
                    )
                }
            }
        }
        Text(
            text = "Kekuatan password: $label",
            fontSize = 11.5.sp,
            color = color,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(top = 4.dp, start = 2.dp)
        )
    }
}

@Composable
fun RegisterScreen(
    isLoading: Boolean = false,
    errorMessage: String? = null,
    onRegisterClick: (nama: String, email: String, password: String) -> Unit = { _, _, _ -> },
    onLoginClick: () -> Unit = {}
) {
    var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }

    var usernameError by remember { mutableStateOf<String?>(null) }
    var emailError by remember { mutableStateOf<String?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }
    var confirmError by remember { mutableStateOf<String?>(null) }

    var visible by remember { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current

    LaunchedEffect(Unit) { visible = true }

    fun validasi(): Boolean {
        usernameError = when {
            username.isBlank() -> "Username tidak boleh kosong"
            username.trim().length < 3 -> "Username minimal 3 karakter"
            else -> null
        }
        emailError = when {
            email.isBlank() -> "Email tidak boleh kosong"
            !android.util.Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches() -> "Format email tidak valid"
            else -> null
        }
        passwordError = when {
            password.isBlank() -> "Password tidak boleh kosong"
            password.length < 8 -> "Password minimal 8 karakter"
            else -> null
        }
        confirmError = when {
            confirmPassword.isBlank() -> "Ulangi password kamu"
            confirmPassword != password -> "Password tidak sama"
            else -> null
        }
        return usernameError == null && emailError == null &&
                passwordError == null && confirmError == null
    }

    fun kirim() {
        focusManager.clearFocus()
        if (validasi()) {
            onRegisterClick(username.trim(), email.trim(), password)
        }
    }

    val togglePassword: @Composable () -> Unit = {
        TextButton(
            onClick = { showPassword = !showPassword },
            contentPadding = PaddingValues(horizontal = 8.dp)
        ) {
            Text(
                text = if (showPassword) "Sembunyi" else "Lihat",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = RegAccentText
            )
        }
    }
    val visualTrans = if (showPassword) VisualTransformation.None else PasswordVisualTransformation()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(RegCream)
            .imePadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // ===== Hero: gradasi Dark Mahogany Wood =====
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp)
                    .clip(RoundedCornerShape(bottomStart = 44.dp, bottomEnd = 44.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(RegAccentDeep, RegAccentMain, RegAccentSoft)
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
                        color = RegCardBg,
                        shadowElevation = 8.dp,
                        modifier = Modifier.size(82.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Image(
                                painter = painterResource(id = R.drawable.logo_prelova_transparan),
                                contentDescription = "Logo Prelova",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.size(62.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Buat akun Prelova",
                        fontSize = 26.sp,
                        fontWeight = FontWeight.ExtraBold,
                        fontFamily = FontFamily.Serif,
                        letterSpacing = 0.3.sp,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Jual dan temukan barang preloved favoritmu.",
                        fontSize = 13.sp,
                        color = Color.White.copy(alpha = 0.90f),
                        textAlign = TextAlign.Center
                    )
                }
            }

            AnimatedVisibility(
                visible = visible,
                enter = fadeIn(tween(550)) + slideInVertically(tween(550)) { it / 8 },
                modifier = Modifier
                    .padding(horizontal = 20.dp)
                    .offset(y = (-34).dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = RegCardBg,
                    shadowElevation = 14.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 22.dp)
                    ) {
                        RegField(
                            value = username,
                            onValueChange = {
                                username = it
                                usernameError = null
                            },
                            label = "Username",
                            placeholder = "Masukkan username",
                            icon = Icons.Filled.Person,
                            error = usernameError,
                            keyboardType = KeyboardType.Text,
                            imeAction = ImeAction.Next
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        RegField(
                            value = email,
                            onValueChange = {
                                email = it
                                emailError = null
                            },
                            label = "Email",
                            placeholder = "nama@email.com",
                            icon = Icons.Filled.Email,
                            error = emailError,
                            keyboardType = KeyboardType.Email,
                            imeAction = ImeAction.Next
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        RegField(
                            value = password,
                            onValueChange = {
                                password = it
                                passwordError = null
                                if (confirmError != null) confirmError = null
                            },
                            label = "Password",
                            placeholder = "Minimal 6 karakter",
                            icon = Icons.Filled.Lock,
                            error = passwordError,
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Next,
                            trailing = togglePassword,
                            visualTransformation = visualTrans
                        )

                        AnimatedVisibility(visible = password.isNotEmpty()) {
                            PasswordStrength(password)
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        RegField(
                            value = confirmPassword,
                            onValueChange = {
                                confirmPassword = it
                                confirmError = null
                            },
                            label = "Konfirmasi password",
                            placeholder = "Ulangi password",
                            icon = Icons.Filled.Lock,
                            error = confirmError,
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Done,
                            trailing = togglePassword,
                            visualTransformation = visualTrans,
                            keyboardActions = KeyboardActions(onDone = { kirim() })
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        if (errorMessage != null) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 12.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(RegError.copy(alpha = 0.08f))
                                    .padding(horizontal = 14.dp, vertical = 10.dp)
                            ) {
                                Text(
                                    text = errorMessage,
                                    color = RegError,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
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
                                            listOf(RegAccentDeep, RegAccentMain)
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
                                        text = "Daftar sekarang",
                                        fontSize = 15.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 0.4.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }

            AnimatedVisibility(
                visible = visible,
                enter = fadeIn(tween(800)),
                modifier = Modifier.offset(y = (-18).dp)
            ) {
                val masukText = buildAnnotatedString {
                    withStyle(SpanStyle(color = RegCocoaSubtle)) { append("Sudah punya akun? ") }
                    withStyle(SpanStyle(color = RegAccentText, fontWeight = FontWeight.Bold)) {
                        append("Masuk di sini")
                    }
                }
                Text(
                    text = masukText,
                    fontSize = 13.5.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onLoginClick() }
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Preview(showBackground = true)
@Composable
fun RegisterScreenPreview() {
    PrelovaAppTheme {
        RegisterScreen()
    }
}
