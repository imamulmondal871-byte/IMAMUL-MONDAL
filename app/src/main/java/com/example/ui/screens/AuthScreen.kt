package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material.icons.outlined.Sms
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.data.firebase.findActivity
import com.example.data.firebase.normalizeSouthAsiaPhoneE164
import com.example.data.firebase.onGoogleSignInClicked
import com.example.data.firebase.sendPhoneOtp
import com.example.data.firebase.verifyOtpCode
import com.example.data.model.AppLanguage
import com.example.data.model.MarketCountry
import com.example.ui.components.LanguageToggleChips
import com.example.ui.i18n.LocalStrings
import com.example.ui.theme.CardSlateSurface
import com.example.ui.theme.DarkCardBorder
import com.example.ui.theme.DeepBlackBackground
import com.example.ui.theme.OrangeSellFabBg
import com.example.ui.theme.OrangeSellFabText
import com.google.firebase.auth.PhoneAuthProvider

@Composable
fun AuthScreen(
    currentLanguage: AppLanguage,
    onSelectLanguage: (AppLanguage) -> Unit,
    onAuthSuccess: () -> Unit
) {
    val s = LocalStrings.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var selectedCountry by remember { mutableStateOf(MarketCountry.BD) }
    var phoneInput by remember { mutableStateOf("") }
    var otpCode by remember { mutableStateOf("") }
    var verificationId by remember { mutableStateOf<String?>(null) }
    var resendToken by remember { mutableStateOf<PhoneAuthProvider.ForceResendingToken?>(null) }
    var verifiedE164 by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var showRecoveryDialog by remember { mutableStateOf(false) }

    val sendOtpAction: (Boolean) -> Unit = { isResend ->
        val activity = context.findActivity()
        val normalized = normalizeSouthAsiaPhoneE164(selectedCountry, phoneInput)
        if (activity == null) {
            errorMessage = "Activity unavailable for SMS verification."
        } else if (normalized == null) {
            errorMessage = s.authInvalidPhone
        } else {
            errorMessage = null
            isLoading = true
            verifiedE164 = normalized
            sendPhoneOtp(
                activity = activity,
                e164PhoneNumber = normalized,
                resendToken = if (isResend) resendToken else null,
                onCodeSent = { vId, token ->
                    isLoading = false
                    verificationId = vId
                    resendToken = token
                },
                onInstantVerified = {
                    isLoading = false
                    onAuthSuccess()
                },
                onError = { msg ->
                    isLoading = false
                    errorMessage = msg
                }
            )
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepBlackBackground)
            .systemBarsPadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Language selector row (Bengali default / English optional)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                LanguageToggleChips(
                    currentLanguage = currentLanguage,
                    onSelectLanguage = onSelectLanguage
                )
            }

            // Hero Showcase Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(185.dp)
                    .clip(MaterialTheme.shapes.extraLarge)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_bazar_hero),
                    contentDescription = s.appName,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = 0.25f),
                                    Color.Black.copy(alpha = 0.85f)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MarketTag(s.authBadgeBd)
                        MarketTag(s.authBadgeIn)
                    }
                    Text(
                        text = s.appName,
                        style = MaterialTheme.typography.headlineLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = s.authSubtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                }
            }

            // Phone OTP Authentication Card
            Surface(
                shape = MaterialTheme.shapes.large,
                color = CardSlateSurface,
                border = BorderStroke(1.dp, DarkCardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = if (verificationId == null) Icons.Outlined.PhoneAndroid else Icons.Outlined.Sms,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary
                        )
                        Text(
                            text = s.authPhoneSectionTitle,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Country dial code chips (+880 BD / +91 IN)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = selectedCountry == MarketCountry.BD,
                            onClick = {
                                selectedCountry = MarketCountry.BD
                                verificationId = null
                                errorMessage = null
                            },
                            label = { Text("${s.countryName(MarketCountry.BD)} (+880)") },
                            modifier = Modifier.testTag("auth_country_BD")
                        )
                        FilterChip(
                            selected = selectedCountry == MarketCountry.IN,
                            onClick = {
                                selectedCountry = MarketCountry.IN
                                verificationId = null
                                errorMessage = null
                            },
                            label = { Text("${s.countryName(MarketCountry.IN)} (+91)") },
                            modifier = Modifier.testTag("auth_country_IN")
                        )
                    }

                    if (verificationId == null) {
                        OutlinedTextField(
                            value = phoneInput,
                            onValueChange = { input ->
                                phoneInput = input.filter { it.isDigit() }.take(13)
                            },
                            label = { Text(s.authPhoneLabel) },
                            placeholder = {
                                Text(
                                    if (selectedCountry == MarketCountry.BD) s.authPhonePlaceholderBd
                                    else s.authPhonePlaceholderIn
                                )
                            },
                            prefix = {
                                Text(
                                    text = if (selectedCountry == MarketCountry.BD) "+880 " else "+91 ",
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("auth_phone_input")
                        )

                        Button(
                            onClick = { sendOtpAction(false) },
                            enabled = !isLoading,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = OrangeSellFabBg,
                                contentColor = OrangeSellFabText
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("send_otp_btn")
                        ) {
                            if (isLoading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = OrangeSellFabText,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Text(s.authSendOtpBtn, fontWeight = FontWeight.Bold)
                            }
                        }
                    } else {
                        Text(
                            text = s.authOtpSentTo(verifiedE164.orEmpty()),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.secondary
                        )

                        OutlinedTextField(
                            value = otpCode,
                            onValueChange = { input -> otpCode = input.filter { it.isDigit() }.take(6) },
                            label = { Text(s.authOtpCodeLabel) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("auth_otp_input")
                        )

                        Button(
                            onClick = {
                                val vId = verificationId ?: return@Button
                                if (otpCode.length != 6) {
                                    errorMessage = s.authInvalidOtp
                                    return@Button
                                }
                                errorMessage = null
                                isLoading = true
                                verifyOtpCode(
                                    verificationId = vId,
                                    smsCode = otpCode,
                                    scope = scope,
                                    onSuccess = {
                                        isLoading = false
                                        onAuthSuccess()
                                    },
                                    onError = { msg ->
                                        isLoading = false
                                        errorMessage = msg
                                    }
                                )
                            },
                            enabled = !isLoading,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = OrangeSellFabBg,
                                contentColor = OrangeSellFabText
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("verify_otp_btn")
                        ) {
                            if (isLoading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = OrangeSellFabText,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Text(s.authVerifyOtpBtn, fontWeight = FontWeight.Bold)
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            TextButton(
                                onClick = {
                                    verificationId = null
                                    otpCode = ""
                                    errorMessage = null
                                },
                                enabled = !isLoading
                            ) {
                                Text(s.authChangePhoneBtn)
                            }
                            TextButton(
                                onClick = { sendOtpAction(true) },
                                enabled = !isLoading && resendToken != null
                            ) {
                                Text(s.authResendOtpBtn)
                            }
                        }
                    }

                    if (errorMessage != null) {
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = MaterialTheme.colorScheme.errorContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = errorMessage!!,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }
            }

            // Account Recovery & Admin Login Options
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { showRecoveryDialog = true },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("account_recovery_btn")
                ) {
                    Icon(Icons.Outlined.HelpOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.size(6.dp))
                    Text(s.authRecoverAccountBtn, maxLines = 1)
                }
            }

            OutlinedButton(
                onClick = {
                    errorMessage = null
                    isLoading = true
                    onGoogleSignInClicked(
                        context = context,
                        credentialManager = credentialManager,
                        onAuthSuccess = {
                            isLoading = false
                            onAuthSuccess()
                        },
                        onAuthError = { msg ->
                            isLoading = false
                            errorMessage = msg
                        },
                        scope = scope,
                        onAuthCancelled = { isLoading = false }
                    )
                },
                enabled = !isLoading,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
                    .testTag("google_sign_in_button")
            ) {
                Icon(Icons.Outlined.AdminPanelSettings, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.size(8.dp))
                Text(s.authGoogleAdminRecoveryBtn)
            }

            Text(
                text = s.authSecurityFooter,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        }
    }

    if (showRecoveryDialog) {
        AlertDialog(
            onDismissRequest = { showRecoveryDialog = false },
            title = { Text(s.authRecoverDialogTitle) },
            text = { Text(s.authRecoverDialogBody) },
            confirmButton = {
                TextButton(onClick = { showRecoveryDialog = false }) {
                    Text(s.close)
                }
            }
        )
    }
}

@Composable
private fun MarketTag(label: String) {
    Surface(
        shape = RoundedCornerShape(50),
        color = Color.White.copy(alpha = 0.18f)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = Color.White,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}
