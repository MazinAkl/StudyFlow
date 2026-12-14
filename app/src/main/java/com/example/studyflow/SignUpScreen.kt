package com.example.studyflow

import android.util.Patterns
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val PrimaryBlue = Color(0xFF1556C5)
private val FieldBorder = Color(0xFFE1E5EC)
private val HintGray = Color(0xFF9AA1AD)
private val IconGray = Color(0xFF5F6673)
private val TitleBlack = Color(0xFF111827)
private val SubtitleGray = Color(0xFF4B5563)
private val CircleBlue = Color(0xFFE8F0FE)

@Composable
fun SignUpScreen(
    onBackClick: () -> Unit = {},
    onCreateAccountClick: (name: String, email: String, password: String) -> Unit = { _, _, _ -> },
    onLoginClick: () -> Unit = {}
) {
    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var showErrors by remember { mutableStateOf(false) }


    val nameError: String? =
        if (fullName.isBlank()) "Please enter your full name" else null

    val emailError: String? = when {
        email.isBlank() -> "Please enter your email"
        !Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches() -> "Please enter a valid email"
        else -> null
    }

    val passwordError: String? = when {
        password.isBlank() -> "Please create a password"
        password.length < 6 -> "Password must be at least 6 characters"
        else -> null
    }

    val confirmError: String? = when {
        confirmPassword.isBlank() -> "Please confirm your password"
        confirmPassword != password -> "Passwords do not match"
        else -> null
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(24.dp))

        Row(modifier = Modifier.fillMaxWidth()) {
            IconButton(onClick = onBackClick) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = TitleBlack
                )
            }
        }

        Box(
            modifier = Modifier
                .size(76.dp)
                .background(CircleBlue, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.PersonAdd,
                contentDescription = null,
                tint = PrimaryBlue,
                modifier = Modifier.size(40.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Create Your Account",
            color = TitleBlack,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Join StudyFlow and stay organized",
            color = SubtitleGray,
            fontSize = 14.sp,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(24.dp))


        FieldLabel("Full Name")
        OutlinedTextField(
            value = fullName,
            onValueChange = { fullName = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Enter your full name", color = HintGray) },
            leadingIcon = {
                Icon(Icons.Outlined.Person, contentDescription = null, tint = IconGray)
            },
            singleLine = true,
            isError = showErrors && nameError != null,
            supportingText = {
                if (showErrors && nameError != null) Text(nameError)
            },
            shape = RoundedCornerShape(14.dp),
            colors = signUpFieldColors()
        )

        Spacer(modifier = Modifier.height(8.dp))


        FieldLabel("Email")
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Enter your email", color = HintGray) },
            leadingIcon = {
                Icon(Icons.Outlined.Email, contentDescription = null, tint = IconGray)
            },
            singleLine = true,
            isError = showErrors && emailError != null,
            supportingText = {
                if (showErrors && emailError != null) Text(emailError)
            },
            shape = RoundedCornerShape(14.dp),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            colors = signUpFieldColors()
        )

        Spacer(modifier = Modifier.height(8.dp))


        FieldLabel("Password")
        PasswordField(
            value = password,
            onValueChange = { password = it },
            placeholder = "Create a password",
            errorText = if (showErrors) passwordError else null
        )

        Spacer(modifier = Modifier.height(8.dp))


        FieldLabel("Confirm Password")
        PasswordField(
            value = confirmPassword,
            onValueChange = { confirmPassword = it },
            placeholder = "Confirm your password",
            errorText = if (showErrors) confirmError else null
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                showErrors = true
                if (nameError == null && emailError == null &&
                    passwordError == null && confirmError == null
                ) {
                    onCreateAccountClick(fullName.trim(), email.trim(), password)
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
        ) {
            Text(
                text = "Create Account",
                color = Color.White,
                fontSize = 17.sp,
                fontWeight = FontWeight.Medium
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Already have an account , ", color = TitleBlack, fontSize = 14.sp)
            Text(
                text = "Log In",
                color = PrimaryBlue,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable { onLoginClick() }
            )
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
private fun FieldLabel(text: String) {
    Text(
        text = text,
        color = TitleBlack,
        fontSize = 14.sp,
        fontWeight = FontWeight.Medium,
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp)
    )
}

@Composable
private fun PasswordField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    errorText: String?
) {
    var visible by remember { mutableStateOf(false) }

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        placeholder = { Text(placeholder, color = HintGray) },
        leadingIcon = {
            Icon(Icons.Outlined.Lock, contentDescription = null, tint = IconGray)
        },
        trailingIcon = {
            IconButton(onClick = { visible = !visible }) {
                Icon(
                    imageVector = if (visible) Icons.Outlined.VisibilityOff
                    else Icons.Outlined.Visibility,
                    contentDescription = "Toggle password visibility",
                    tint = IconGray
                )
            }
        },
        singleLine = true,
        isError = errorText != null,
        supportingText = {
            if (errorText != null) Text(errorText)
        },
        shape = RoundedCornerShape(14.dp),
        visualTransformation = if (visible) VisualTransformation.None
        else PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        colors = signUpFieldColors()
    )
}

@Composable
private fun signUpFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = PrimaryBlue,
    unfocusedBorderColor = FieldBorder,
    focusedContainerColor = Color.White,
    unfocusedContainerColor = Color.White,
    errorContainerColor = Color.White,
    cursorColor = PrimaryBlue
)

@Preview(showBackground = true, widthDp = 360, heightDp = 780)
@Composable
fun SignUpScreenPreview() {
    SignUpScreen()
}