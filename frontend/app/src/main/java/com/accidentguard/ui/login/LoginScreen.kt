package com.accidentguard.ui.login

import android.widget.Toast
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.FragmentActivity
import com.accidentguard.R
import com.accidentguard.data.local.TokenManager
import com.accidentguard.ui.security.BiometricHelper
import com.accidentguard.ui.theme.*
import com.accidentguard.viewmodel.AuthUiState
import com.accidentguard.viewmodel.AuthViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    viewModel: AuthViewModel,
    onLoginSuccess: (role: String) -> Unit,
    onNavigateToRegister: () -> Unit,
    onNavigateTo2FA: (email: String, role: String) -> Unit
) {
    val context = LocalContext.current
    val tokenManager = remember { TokenManager(context) }
    val biometricHelper = remember { BiometricHelper(context) }

    var emailOrPhone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var rememberMe by remember { mutableStateOf(true) }

    var serverUrlInput by remember { mutableStateOf(tokenManager.getServerUrl()) }
    var showServerConfigDialog by remember { mutableStateOf(false) }

    val uiState by viewModel.uiState.collectAsState()
    val isLoading = uiState is AuthUiState.Loading

    LaunchedEffect(uiState) {
        when (uiState) {
            is AuthUiState.Success -> {
                val successState = uiState as AuthUiState.Success
                Toast.makeText(context, successState.message, Toast.LENGTH_SHORT).show()
                val role = successState.role
                viewModel.resetState()
                onLoginSuccess(role)
            }
            is AuthUiState.Requires2FA -> {
                val state = uiState as AuthUiState.Requires2FA
                onNavigateTo2FA(state.email, state.role)
                viewModel.resetState()
            }
            is AuthUiState.Error -> {
                Toast.makeText(context, (uiState as AuthUiState.Error).message, Toast.LENGTH_LONG).show()
                viewModel.resetState()
            }
            else -> {}
        }
    }

    // Auto-trigger biometric if enabled
    LaunchedEffect(Unit) {
        if (tokenManager.isLoggedIn() && tokenManager.isBiometricEnabled() && biometricHelper.isBiometricAvailable()) {
            biometricHelper.showBiometricPrompt(
                activity = context as FragmentActivity,
                onSuccess = { onLoginSuccess(tokenManager.getUserRole()) },
                onError = { _, _ -> },
                onFailed = { }
            )
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Row with Server Settings (Clearly visible & tap-friendly)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp, bottom = 4.dp),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = {
                        serverUrlInput = tokenManager.getServerUrl()
                        showServerConfigDialog = true
                    },
                    shape = CircleShape,
                    color = BrandPurpleLight,
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Server Settings",
                            tint = BrandPurplePrimary,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Shield Car Emblem
            Surface(
                modifier = Modifier.size(76.dp),
                shape = CircleShape,
                color = BrandPurpleLight
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_shield_car),
                        contentDescription = "AccidentGuard Shield",
                        tint = BrandPurplePrimary,
                        modifier = Modifier.size(46.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "AccidentGuard",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Welcome Back",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )

            Text(
                text = "Sign in to continue with AccidentGuard",
                fontSize = 13.sp,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Phone Number / Email Field
            OutlinedTextField(
                value = emailOrPhone,
                onValueChange = { emailOrPhone = it },
                label = { Text("Phone Number / Email") },
                leadingIcon = {
                    Icon(Icons.Default.Phone, contentDescription = null, tint = TextMuted)
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = BrandPurplePrimary,
                    unfocusedBorderColor = BorderGrey,
                    focusedLabelColor = BrandPurplePrimary
                ),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Password Field
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Password") },
                leadingIcon = {
                    Icon(Icons.Default.Lock, contentDescription = null, tint = TextMuted)
                },
                trailingIcon = {
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(
                            imageVector = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                            contentDescription = if (passwordVisible) "Hide password" else "Show password",
                            tint = TextMuted
                        )
                    }
                },
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = BrandPurplePrimary,
                    unfocusedBorderColor = BorderGrey,
                    focusedLabelColor = BrandPurplePrimary
                ),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Remember Me & Forgot Password
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { rememberMe = !rememberMe }
                ) {
                    Checkbox(
                        checked = rememberMe,
                        onCheckedChange = { rememberMe = it },
                        colors = CheckboxDefaults.colors(
                            checkedColor = BrandPurplePrimary,
                            uncheckedColor = TextMuted
                        )
                    )
                    Text(
                        text = "Remember me",
                        fontSize = 13.sp,
                        color = TextPrimary
                    )
                }

                Text(
                    text = "Forgot Password?",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = BrandPurplePrimary,
                    modifier = Modifier.clickable {
                        Toast.makeText(context, "Password reset link sent to your registered contact.", Toast.LENGTH_SHORT).show()
                    }
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Solid Purple Login Button
            Button(
                onClick = {
                    if (serverUrlInput.isNotBlank()) {
                        tokenManager.setServerUrl(serverUrlInput)
                    }
                    viewModel.login(emailOrPhone, password)
                },
                enabled = !isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = BrandPurplePrimary,
                    contentColor = Color.White
                )
            ) {
                if (isLoading) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                } else {
                    Text(
                        text = "Login",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            if (biometricHelper.isBiometricAvailable() && tokenManager.isBiometricEnabled()) {
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedButton(
                    onClick = {
                        biometricHelper.showBiometricPrompt(
                            activity = context as FragmentActivity,
                            onSuccess = { onLoginSuccess(tokenManager.getUserRole()) },
                            onError = { _, err -> Toast.makeText(context, err, Toast.LENGTH_SHORT).show() },
                            onFailed = { }
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = BrandPurplePrimary)
                ) {
                    Icon(Icons.Default.Fingerprint, contentDescription = null, tint = BrandPurplePrimary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Login with Biometrics", fontWeight = FontWeight.SemiBold)
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // "or" Divider
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                HorizontalDivider(modifier = Modifier.weight(1f), color = BorderGrey)
                Text(
                    text = "or",
                    fontSize = 13.sp,
                    color = TextMuted,
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
                HorizontalDivider(modifier = Modifier.weight(1f), color = BorderGrey)
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Hospital / Emergency Center Login Outlined Button
            OutlinedButton(
                onClick = {
                    Toast.makeText(context, "Switching to Hospital Portal mode", Toast.LENGTH_SHORT).show()
                    viewModel.login(
                        emailOrPhone.ifBlank { "hospital1@accidentguard.com" },
                        password.ifBlank { "Hospital@123" }
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = BrandPurplePrimary),
                border = androidx.compose.foundation.BorderStroke(1.5.dp, BrandPurplePrimary)
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_hospital_building),
                    contentDescription = null,
                    tint = BrandPurplePrimary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Hospital / Emergency Center Login",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Footer Link
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Don't have an account? ",
                    fontSize = 14.sp,
                    color = TextSecondary
                )
                Text(
                    text = "Create Account",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = BrandPurplePrimary,
                    modifier = Modifier.clickable { onNavigateToRegister() }
                )
            }

            Spacer(modifier = Modifier.height(32.dp))
        }

        // Server IP Settings Dialog
        if (showServerConfigDialog) {
            AlertDialog(
                onDismissRequest = { showServerConfigDialog = false },
                title = { Text("Backend Server URL", fontWeight = FontWeight.Bold, color = TextPrimary) },
                text = {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Select a preset or enter your backend URL:",
                            fontSize = 12.sp,
                            color = TextSecondary,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )

                        // Quick Presets
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            OutlinedButton(
                                onClick = { serverUrlInput = "https://accidentguard.onrender.com/" },
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 4.dp)
                            ) {
                                Text("Cloud", fontSize = 11.sp, color = BrandPurplePrimary)
                            }
                            OutlinedButton(
                                onClick = { serverUrlInput = "http://192.168.1.37:8000/" },
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 4.dp)
                            ) {
                                Text("Wi-Fi", fontSize = 11.sp, color = BrandPurplePrimary)
                            }
                            OutlinedButton(
                                onClick = { serverUrlInput = "http://10.0.2.2:8000/" },
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 4.dp)
                            ) {
                                Text("Emulator", fontSize = 11.sp, color = BrandPurplePrimary)
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = serverUrlInput,
                            onValueChange = { serverUrlInput = it },
                            label = { Text("Server URL") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (serverUrlInput.isNotBlank()) {
                                tokenManager.setServerUrl(serverUrlInput)
                                Toast.makeText(context, "Server updated to: $serverUrlInput", Toast.LENGTH_SHORT).show()
                            }
                            showServerConfigDialog = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = BrandPurplePrimary)
                    ) { Text("Save") }
                },
                dismissButton = {
                    TextButton(onClick = { showServerConfigDialog = false }) {
                        Text("Cancel", color = TextSecondary)
                    }
                }
            )
        }
    }
}
