package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLanguage
import com.example.data.model.MarketCountry
import com.example.data.model.UserRole
import com.example.ui.components.LanguageToggleChips
import com.example.ui.i18n.LocalStrings
import com.example.ui.theme.DeepBlackBackground

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingScreen(
    defaultDisplayName: String,
    userEmail: String?,
    verifiedPhoneNumber: String?,
    isVerifiedAdmin: Boolean,
    currentLanguage: AppLanguage,
    isBusy: Boolean,
    onSelectLanguage: (AppLanguage) -> Unit,
    onComplete: (
        displayName: String,
        role: UserRole,
        country: MarketCountry,
        city: String,
        phoneNumber: String?,
        shopName: String?
    ) -> Unit,
    onSignOut: () -> Unit
) {
    val s = LocalStrings.current

    // Admin role is NEVER publicly selectable — only shown when pre-authorized by an Admin
    val availableRoles = remember(isVerifiedAdmin) {
        if (isVerifiedAdmin) listOf(UserRole.BUYER, UserRole.SELLER, UserRole.ADMIN)
        else listOf(UserRole.BUYER, UserRole.SELLER)
    }

    val defaultCountry = remember(verifiedPhoneNumber) {
        if (verifiedPhoneNumber?.startsWith("+91") == true) MarketCountry.IN else MarketCountry.BD
    }

    var selectedRole by remember(isVerifiedAdmin) {
        mutableStateOf(if (isVerifiedAdmin) UserRole.ADMIN else UserRole.BUYER)
    }
    var selectedCountry by remember(defaultCountry) { mutableStateOf(defaultCountry) }
    var city by remember(defaultCountry) { mutableStateOf(defaultCountry.cities.first()) }
    var displayName by remember { mutableStateOf(defaultDisplayName) }
    var phoneNumber by remember(verifiedPhoneNumber) { mutableStateOf(verifiedPhoneNumber ?: "") }
    var shopName by remember { mutableStateOf("") }
    var validationError by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepBlackBackground)
            .systemBarsPadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                LanguageToggleChips(
                    currentLanguage = currentLanguage,
                    onSelectLanguage = onSelectLanguage
                )
                OutlinedButton(
                    onClick = onSignOut,
                    modifier = Modifier.testTag("onboarding_sign_out_btn")
                ) {
                    Text(s.switchAccount)
                }
            }

            Column {
                Text(
                    text = s.onboardingTitle,
                    style = MaterialTheme.typography.headlineMedium
                )
                if (!verifiedPhoneNumber.isNullOrBlank()) {
                    Text(
                        text = s.onboardingVerifiedPhone(verifiedPhoneNumber),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.secondary,
                        fontWeight = FontWeight.SemiBold
                    )
                } else if (!userEmail.isNullOrBlank()) {
                    Text(
                        text = userEmail,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Text(
                text = s.onboardingStepRole,
                style = MaterialTheme.typography.titleMedium
            )

            availableRoles.forEach { role ->
                val isSelected = selectedRole == role
                val icon = when (role) {
                    UserRole.BUYER -> Icons.Outlined.ShoppingBag
                    UserRole.SELLER -> Icons.Outlined.Storefront
                    UserRole.ADMIN -> Icons.Outlined.AdminPanelSettings
                }
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("role_option_${role.name}")
                        .clickable { selectedRole = role },
                    shape = MaterialTheme.shapes.medium,
                    color = if (isSelected) MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
                    else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        width = if (isSelected) 2.dp else 1.dp,
                        color = if (isSelected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = if (isSelected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = s.roleTitle(role),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = s.roleSubtitle(role),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Outlined.CheckCircle,
                                contentDescription = s.yesLabel,
                                tint = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }
                }
            }

            if (!isVerifiedAdmin) {
                Text(
                    text = s.onboardingAdminRestrictedHint,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(
                text = s.onboardingStepCountry,
                style = MaterialTheme.typography.titleMedium
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MarketCountry.entries.forEach { country ->
                    val selected = selectedCountry == country
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .testTag("country_option_${country.code}")
                            .clickable {
                                selectedCountry = country
                                city = country.cities.first()
                            },
                        shape = MaterialTheme.shapes.medium,
                        color = if (selected) MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f)
                        else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            if (selected) 2.dp else 1.dp,
                            if (selected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = s.countryName(country),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${country.currency.code} (${country.currency.symbol})",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            Text(
                text = s.onboardingStepProfile,
                style = MaterialTheme.typography.titleMedium
            )

            OutlinedTextField(
                value = displayName,
                onValueChange = { displayName = it.take(60) },
                label = { Text(s.onboardingFullName) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("onboarding_name_input")
            )

            if (selectedRole == UserRole.SELLER) {
                OutlinedTextField(
                    value = shopName,
                    onValueChange = { shopName = it.take(60) },
                    label = { Text(s.onboardingShopOptional) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("onboarding_shop_input")
                )
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                selectedCountry.cities.take(6).forEach { presetCity ->
                    FilterChip(
                        selected = city.equals(presetCity, ignoreCase = true),
                        onClick = { city = presetCity },
                        label = { Text(presetCity) }
                    )
                }
            }

            OutlinedTextField(
                value = city,
                onValueChange = { city = it.take(60) },
                label = { Text(s.onboardingCityIn(s.countryName(selectedCountry))) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("onboarding_city_input")
            )

            if (verifiedPhoneNumber.isNullOrBlank()) {
                OutlinedTextField(
                    value = phoneNumber,
                    onValueChange = { phoneNumber = it.take(24) },
                    label = { Text(s.onboardingPhoneOptional) },
                    placeholder = { Text(if (selectedCountry == MarketCountry.BD) "+8801..." else "+91...") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("onboarding_phone_input")
                )
            }

            if (validationError != null) {
                Text(
                    text = validationError!!,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Button(
                onClick = {
                    when {
                        displayName.trim().isEmpty() -> validationError = s.onboardingNameRequired
                        city.trim().isEmpty() -> validationError = s.onboardingCityRequired
                        else -> {
                            validationError = null
                            onComplete(
                                displayName.trim(),
                                selectedRole,
                                selectedCountry,
                                city.trim(),
                                (verifiedPhoneNumber ?: phoneNumber).trim().takeIf { it.isNotEmpty() },
                                shopName.trim().takeIf { it.isNotEmpty() }
                            )
                        }
                    }
                },
                enabled = !isBusy,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("onboarding_submit_button"),
                shape = RoundedCornerShape(16.dp)
            ) {
                if (isBusy) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(
                        text = s.onboardingEnterAs(s.roleTitle(selectedRole)),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
