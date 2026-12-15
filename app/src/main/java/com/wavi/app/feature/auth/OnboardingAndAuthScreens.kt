package com.wavi.app.feature.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.wavi.app.ui.theme.*

private val SECRET_QUESTIONS = listOf(
    "What was the name of your first school?",
    "What was your childhood nickname?",
    "What is your favourite memory?"
)

@Composable
fun OnboardingScreen(
    deviceId: String,
    onGoRegister: () -> Unit,
    onGoLogin: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBackground)
            .padding(24.dp),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(24.dp))

        Surface(
            modifier = Modifier.fillMaxWidth().widthIn(max = 520.dp),
            shape = RoundedCornerShape(28.dp),
            color = FrostedSurface,
            border = BorderStroke(1.dp, FrostedBorder),
            shadowElevation = 4.dp
        ) {
            Column(
                modifier = Modifier.padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MehndiGreen,
                    modifier = Modifier.size(64.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("W", style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.onPrimary)
                    }
                }
                Text("WAVI", style = MaterialTheme.typography.headlineLarge)
                Text(
                    "Your Entire Digital World — Offline First • AI Powered • Privacy First",
                    style = MaterialTheme.typography.bodyMedium
                )
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = PetalGreen.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("WAVI Device ID (UUID)", style = MaterialTheme.typography.labelMedium)
                        Text(deviceId, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }

        Column(
            modifier = Modifier.fillMaxWidth().widthIn(max = 520.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = onGoRegister,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("Create WAVI Account", fontWeight = FontWeight.SemiBold)
            }
            OutlinedButton(
                onClick = onGoLogin,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MehndiGreen)
            ) {
                Text("Sign In", color = MehndiGreenDark, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(
    deviceId: String,
    errorMessage: String?,
    onRegister: (String, String, String, String, String, String) -> Unit,
    onBack: () -> Unit
) {
    var username by remember { mutableStateOf("") }
    var profileName by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var selectedQuestion by remember { mutableStateOf(SECRET_QUESTIONS.first()) }
    var secretAnswer by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBackground)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth().widthIn(max = 520.dp),
            shape = RoundedCornerShape(24.dp),
            color = FrostedSurface,
            border = BorderStroke(1.dp, FrostedBorder)
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Create WAVI Account", style = MaterialTheme.typography.headlineMedium)
                Text("Device ID: $deviceId", style = MaterialTheme.typography.bodyMedium)

                if (!errorMessage.isNullOrBlank()) {
                    Text(errorMessage, color = SoftError, style = MaterialTheme.typography.bodyMedium)
                }

                OutlinedTextField(value = profileName, onValueChange = { profileName = it }, label = { Text("Profile Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = username, onValueChange = { username = it }, label = { Text("Unique Username") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("Password") }, visualTransformation = PasswordVisualTransformation(), singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = confirmPassword, onValueChange = { confirmPassword = it }, label = { Text("Confirm Password") }, visualTransformation = PasswordVisualTransformation(), singleLine = true, modifier = Modifier.fillMaxWidth())

                ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
                    OutlinedTextField(
                        value = selectedQuestion,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Secret Recovery Question") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        SECRET_QUESTIONS.forEach { q ->
                            DropdownMenuItem(text = { Text(q) }, onClick = {
                                selectedQuestion = q
                                expanded = false
                            })
                        }
                    }
                }

                OutlinedTextField(
                    value = secretAnswer,
                    onValueChange = { secretAnswer = it },
                    label = { Text("Secret Answer (Hashed)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Button(
                    onClick = { onRegister(username, profileName, password, confirmPassword, selectedQuestion, secretAnswer) },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Complete Registration")
                }
                TextButton(onClick = onBack, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                    Text("Back")
                }
            }
        }
    }
}

@Composable
fun LoginScreen(
    errorMessage: String?,
    onLogin: (String, String, Boolean) -> Unit,
    onForgotPassword: () -> Unit,
    onBack: () -> Unit
) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var rememberMe by remember { mutableStateOf(true) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBackground)
            .padding(20.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth().widthIn(max = 520.dp),
            shape = RoundedCornerShape(24.dp),
            color = FrostedSurface,
            border = BorderStroke(1.dp, FrostedBorder)
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Sign In to WAVI", style = MaterialTheme.typography.headlineMedium)
                if (!errorMessage.isNullOrBlank()) {
                    Text(errorMessage, color = SoftError, style = MaterialTheme.typography.bodyMedium)
                }
                OutlinedTextField(value = username, onValueChange = { username = it }, label = { Text("Username") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("Password") }, visualTransformation = PasswordVisualTransformation(), singleLine = true, modifier = Modifier.fillMaxWidth())

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = rememberMe, onCheckedChange = { rememberMe = it })
                    Text("Remember Me", style = MaterialTheme.typography.bodyMedium)
                }

                Button(
                    onClick = { onLogin(username, password, rememberMe) },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Sign In")
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    TextButton(onClick = onForgotPassword) { Text("Forgot Password?") }
                    TextButton(onClick = onBack) { Text("Back") }
                }
            }
        }
    }
}

@Composable
fun ForgotPasswordScreen(
    fetchedQuestion: String?,
    errorMessage: String?,
    success: Boolean,
    onLookupQuestion: (String) -> Unit,
    onResetPassword: (String, String, String, String) -> Unit,
    onBack: () -> Unit
) {
    var username by remember { mutableStateOf("") }
    var answerOrCode by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBackground)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth().widthIn(max = 520.dp),
            shape = RoundedCornerShape(24.dp),
            color = FrostedSurface,
            border = BorderStroke(1.dp, FrostedBorder)
        ) {
            Column(modifier = Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Account Recovery", style = MaterialTheme.typography.headlineMedium)
                if (!errorMessage.isNullOrBlank()) {
                    Text(errorMessage, color = SoftError, style = MaterialTheme.typography.bodyMedium)
                }
                if (success) {
                    Text("Password updated! All previous sessions were signed out.", color = MehndiGreenDark)
                }
                OutlinedTextField(value = username, onValueChange = { username = it }, label = { Text("Username") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedButton(onClick = { onLookupQuestion(username) }, modifier = Modifier.fillMaxWidth()) {
                    Text("Load Secret Question")
                }
                if (!fetchedQuestion.isNullOrBlank()) {
                    Text("Question: $fetchedQuestion", style = MaterialTheme.typography.titleMedium)
                }
                OutlinedTextField(value = answerOrCode, onValueChange = { answerOrCode = it }, label = { Text("Secret Answer or Recovery Code") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = newPassword, onValueChange = { newPassword = it }, label = { Text("New Password") }, visualTransformation = PasswordVisualTransformation(), singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = confirmPassword, onValueChange = { confirmPassword = it }, label = { Text("Confirm New Password") }, visualTransformation = PasswordVisualTransformation(), singleLine = true, modifier = Modifier.fillMaxWidth())

                Button(
                    onClick = { onResetPassword(username, answerOrCode, newPassword, confirmPassword) },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Reset Password")
                }
                TextButton(onClick = onBack, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                    Text("Back to Sign In")
                }
            }
        }
    }
}
