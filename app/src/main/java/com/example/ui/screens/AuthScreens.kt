package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.BrandPrimaryButton
import com.example.ui.components.StayEaseImage
import com.example.ui.components.StayEaseTopBar
import com.example.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun LoginScreen(
    onSendOtp: (phone: String) -> Unit,
    onEmailLogin: (email: String) -> Unit,
    onGoogleLogin: () -> Unit,
    onOpenSignUp: () -> Unit,
    onOpenForgotPassword: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Mobile, 1 = Email
    var mobileNumber by remember { mutableStateOf("9876543210") }
    var email by remember { mutableStateOf("aarav.sharma@blissstays.in") }
    var password by remember { mutableStateOf("BlissStays@123") }
    var passwordVisible by remember { mutableStateOf(false) }
    var termsAccepted by remember { mutableStateOf(true) }
    var showTermsDialog by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
    ) {
        // Branded Header Banner
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp)
                .background(
                    Brush.verticalGradient(listOf(NavyDeep, NavyPrimary))
                )
                .statusBarsPadding()
                .padding(22.dp)
        ) {
            Column(modifier = Modifier.align(Alignment.BottomStart)) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = OrangeAccent
                ) {
                    Text(
                        text = "BLISS STAYS MEMBER",
                        style = MaterialTheme.typography.labelSmall,
                        color = PureWhite,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "Welcome Back!",
                    style = MaterialTheme.typography.headlineLarge,
                    color = PureWhite
                )
                Text(
                    text = "Sign in to unlock member-only hotel deals & instant check-in.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = PureWhite.copy(alpha = 0.8f)
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Mobile vs Email Login Tabs
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0; errorMsg = null },
                    shape = SegmentedButtonDefaults.itemShape(0, 2)
                ) {
                    Text("Mobile OTP")
                }
                SegmentedButton(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1; errorMsg = null },
                    shape = SegmentedButtonDefaults.itemShape(1, 2)
                ) {
                    Text("Email & Password")
                }
            }

            if (selectedTab == 0) {
                OutlinedTextField(
                    value = mobileNumber,
                    onValueChange = { if (it.length <= 10) mobileNumber = it.filter(Char::isDigit) },
                    label = { Text("Mobile Number") },
                    prefix = { Text("+91 ") },
                    leadingIcon = { Icon(Icons.Filled.PhoneAndroid, contentDescription = null) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("login_mobile_input")
                )
            } else {
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email Address") },
                    leadingIcon = { Icon(Icons.Filled.Email, contentDescription = null) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("login_email_input")
                )
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Password") },
                    leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null) },
                    trailingIcon = {
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(
                                imageVector = if (passwordVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                contentDescription = "Toggle password"
                            )
                        }
                    },
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("login_password_input")
                )
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                    TextButton(onClick = onOpenForgotPassword) {
                        Text("Forgot Password?", color = OrangeAccent)
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Checkbox(
                    checked = termsAccepted,
                    onCheckedChange = { termsAccepted = it }
                )
                Text(
                    text = "I agree to Bliss Stays Terms & Conditions and Privacy Policy",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.clickable { showTermsDialog = true }
                )
            }

            if (errorMsg != null) {
                Text(errorMsg!!, style = MaterialTheme.typography.bodySmall, color = CrimsonError)
            }

            BrandPrimaryButton(
                text = if (selectedTab == 0) "Send Verification OTP" else "Sign In",
                onClick = {
                    if (!termsAccepted) {
                        errorMsg = "Please accept the Terms & Conditions to continue."
                    } else if (selectedTab == 0) {
                        if (mobileNumber.length < 10) {
                            errorMsg = "Enter a valid 10-digit mobile number."
                        } else {
                            onSendOtp("+91 $mobileNumber")
                        }
                    } else {
                        if (!email.contains("@") || password.length < 4) {
                            errorMsg = "Enter a valid email and password."
                        } else {
                            onEmailLogin(email)
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("login_submit_button")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                HorizontalDivider(modifier = Modifier.weight(1f))
                Text(
                    text = "  OR CONTINUE WITH  ",
                    style = MaterialTheme.typography.labelSmall,
                    color = InkMuted
                )
                HorizontalDivider(modifier = Modifier.weight(1f))
            }

            OutlinedButton(
                onClick = onGoogleLogin,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .testTag("google_login_button")
            ) {
                Icon(Icons.Filled.AccountCircle, contentDescription = null, tint = NavyDeep)
                Spacer(Modifier.width(10.dp))
                Text("Continue with Google", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(top = 6.dp, bottom = 16.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("New to Bliss Stays?", style = MaterialTheme.typography.bodyMedium)
                TextButton(
                    onClick = onOpenSignUp,
                    modifier = Modifier.testTag("create_account_link")
                ) {
                    Text("Create Account", color = OrangeAccent, fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    if (showTermsDialog) {
        AlertDialog(
            onDismissRequest = { showTermsDialog = false },
            title = { Text("Terms & Conditions") },
            text = {
                Text(
                    "By using Bliss Stays, you agree to abide by hotel check-in ID verification policies, transparent cancellation windows, and fair loyalty program usage."
                )
            },
            confirmButton = {
                TextButton(onClick = { termsAccepted = true; showTermsDialog = false }) {
                    Text("Accept")
                }
            }
        )
    }
}

@Composable
fun OtpVerificationScreen(
    phoneNumber: String,
    onBack: () -> Unit,
    onVerified: () -> Unit
) {
    var otp by remember { mutableStateOf("4829") }
    var secondsLeft by remember { mutableIntStateOf(28) }

    LaunchedEffect(secondsLeft) {
        if (secondsLeft > 0) {
            delay(1000)
            secondsLeft--
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
    ) {
        StayEaseTopBar(title = "OTP Verification", onBack = onBack)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Surface(
                color = OrangeContainer,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.size(56.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Filled.Sms, contentDescription = null, tint = OrangeAccent, modifier = Modifier.size(28.dp))
                }
            }
            Text("Enter Verification Code", style = MaterialTheme.typography.headlineMedium)
            Text(
                text = "We sent a 4-digit OTP to $phoneNumber. Demo code pre-filled for quick sign-in.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            OutlinedTextField(
                value = otp,
                onValueChange = { if (it.length <= 4) otp = it.filter(Char::isDigit) },
                label = { Text("4-Digit OTP") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                singleLine = true,
                textStyle = MaterialTheme.typography.headlineMedium.copy(textAlign = TextAlign.Center),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("otp_input")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (secondsLeft > 0) "Resend code in 00:${secondsLeft.toString().padStart(2, '0')}" else "Didn't receive code?",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                TextButton(
                    enabled = secondsLeft == 0,
                    onClick = { secondsLeft = 30 }
                ) {
                    Text("Resend OTP", color = if (secondsLeft == 0) OrangeAccent else InkMuted)
                }
            }

            BrandPrimaryButton(
                text = "Verify & Continue",
                enabled = otp.length == 4,
                onClick = onVerified,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("verify_otp_button")
            )
        }
    }
}

@Composable
fun SignUpScreen(
    onBack: () -> Unit,
    onCreateAccount: (name: String, email: String, phone: String) -> Unit
) {
    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var acceptedTerms by remember { mutableStateOf(true) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
    ) {
        StayEaseTopBar(title = "Create Account", subtitle = "Join Bliss Gold Rewards", onBack = onBack)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            OutlinedTextField(
                value = fullName,
                onValueChange = { fullName = it },
                label = { Text("Full Name") },
                leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email Address") },
                leadingIcon = { Icon(Icons.Filled.Email, contentDescription = null) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = phone,
                onValueChange = { if (it.length <= 10) phone = it.filter(Char::isDigit) },
                label = { Text("Mobile Number") },
                prefix = { Text("+91 ") },
                leadingIcon = { Icon(Icons.Filled.Phone, contentDescription = null) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Create Password") },
                leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null) },
                trailingIcon = {
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(if (passwordVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility, contentDescription = "Toggle password")
                    }
                },
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = acceptedTerms, onCheckedChange = { acceptedTerms = it })
                Text("I agree to Bliss Stays Terms & Conditions", style = MaterialTheme.typography.bodySmall)
            }

            if (errorMsg != null) {
                Text(errorMsg!!, style = MaterialTheme.typography.bodySmall, color = CrimsonError)
            }

            BrandPrimaryButton(
                text = "Create Account",
                onClick = {
                    when {
                        fullName.isBlank() -> errorMsg = "Please enter your full name."
                        !email.contains("@") -> errorMsg = "Please enter a valid email address."
                        phone.length < 10 -> errorMsg = "Please enter a 10-digit mobile number."
                        password.length < 6 -> errorMsg = "Password must be at least 6 characters."
                        !acceptedTerms -> errorMsg = "Please accept Terms & Conditions."
                        else -> onCreateAccount(fullName, email, "+91 $phone")
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun ForgotPasswordScreen(
    onBack: () -> Unit
) {
    var contact by remember { mutableStateOf("aarav.sharma@blissstays.in") }
    var sent by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
    ) {
        StayEaseTopBar(title = "Reset Password", onBack = onBack)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (!sent) {
                Text("Forgot your password?", style = MaterialTheme.typography.headlineMedium)
                Text(
                    "Enter your registered email or mobile number and we'll send a password reset link.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = contact,
                    onValueChange = { contact = it },
                    label = { Text("Email or Mobile Number") },
                    leadingIcon = { Icon(Icons.Filled.MarkEmailRead, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                BrandPrimaryButton(
                    text = "Send Reset Instructions",
                    enabled = contact.isNotBlank(),
                    onClick = { sent = true },
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                Card(
                    colors = CardDefaults.cardColors(containerColor = EmeraldSoft),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = EmeraldSuccess, modifier = Modifier.size(36.dp))
                        Text("Reset Link Sent!", style = MaterialTheme.typography.titleLarge, color = NavyDeep)
                        Text("Check $contact for instructions to securely reset your Bliss Stays password.", style = MaterialTheme.typography.bodyMedium)
                    }
                }
                BrandPrimaryButton(text = "Back to Login", onClick = onBack, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}
