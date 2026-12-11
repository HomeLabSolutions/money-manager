package com.d9tilov.moneymanager.shared.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp

private const val SMS_CODE_LENGTH = 6

private enum class SignInStep {
    Method,
    Email,
    Phone,
    SmsCode,
}

@Composable
internal fun SignInScreen(actions: SignInActions) {
    var step by remember { mutableStateOf(SignInStep.Method) }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    fun submit(
        onSuccess: () -> Unit = {},
        action: ((String?) -> Unit) -> Unit,
    ) {
        busy = true
        error = null
        action { message ->
            busy = false
            error = message
            if (message == null) onSuccess()
        }
    }

    Column(
        modifier =
            Modifier
                .safeDrawingPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Sign in to Money Manager", style = MaterialTheme.typography.headlineSmall)
        when (step) {
            SignInStep.Method -> {
                SignInMethods(
                    busy = busy,
                    onGoogle = { submit(action = actions::signInWithGoogle) },
                    onEmail = { step = SignInStep.Email },
                    onPhone = { step = SignInStep.Phone },
                )
            }

            SignInStep.Email -> {
                EmailForm(busy) { email, password ->
                    submit { actions.signInWithEmail(email, password, it) }
                }
            }

            SignInStep.Phone -> {
                PhoneForm(busy) { phone ->
                    submit({ step = SignInStep.SmsCode }) { actions.sendSmsCode(phone, it) }
                }
            }

            SignInStep.SmsCode -> {
                SmsCodeForm(busy) { code ->
                    submit { actions.verifySmsCode(code, it) }
                }
            }
        }

        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        if (step != SignInStep.Method) {
            TextButton(
                onClick = {
                    error = null
                    step = SignInStep.Method
                },
                enabled = !busy,
            ) {
                Text("Use another sign-in method")
            }
        }
    }
}

@Composable
private fun SignInMethods(
    busy: Boolean,
    onGoogle: () -> Unit,
    onEmail: () -> Unit,
    onPhone: () -> Unit,
) {
    Button(onClick = onGoogle, enabled = !busy, modifier = Modifier.fillMaxWidth()) {
        Text("Continue with Google")
    }
    OutlinedButton(onClick = onEmail, enabled = !busy, modifier = Modifier.fillMaxWidth()) {
        Text("Use email and password")
    }
    OutlinedButton(onClick = onPhone, enabled = !busy, modifier = Modifier.fillMaxWidth()) {
        Text("Use phone number")
    }
}

@Composable
private fun EmailForm(
    busy: Boolean,
    submit: (String, String) -> Unit,
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    OutlinedTextField(
        value = email,
        onValueChange = { email = it },
        label = { Text("Email address") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
        enabled = !busy,
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
    )
    OutlinedTextField(
        value = password,
        onValueChange = { password = it },
        label = { Text("Password") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        visualTransformation = PasswordVisualTransformation(),
        enabled = !busy,
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
    )
    Button(
        onClick = { submit(email.trim(), password) },
        enabled = !busy && email.isNotBlank() && password.isNotEmpty(),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text("Sign in")
    }
}

@Composable
private fun PhoneForm(
    busy: Boolean,
    submit: (String) -> Unit,
) {
    var phone by remember { mutableStateOf("") }
    OutlinedTextField(
        value = phone,
        onValueChange = { phone = it },
        label = { Text("Phone number") },
        supportingText = { Text("Include the country code, for example +1.") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
        enabled = !busy,
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
    )
    Button(
        onClick = { submit(phone.trim()) },
        enabled = !busy && phone.trim().startsWith('+') && phone.any(Char::isDigit),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text("Send code")
    }
}

@Composable
private fun SmsCodeForm(
    busy: Boolean,
    submit: (String) -> Unit,
) {
    var code by remember { mutableStateOf("") }
    OutlinedTextField(
        value = code,
        onValueChange = { code = it },
        label = { Text("SMS code") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        enabled = !busy,
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
    )
    Button(
        onClick = { submit(code) },
        enabled = !busy && code.length == SMS_CODE_LENGTH && code.all(Char::isDigit),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text("Verify code")
    }
}
