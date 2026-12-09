package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Receipt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLanguage
import com.example.data.model.MarketCountry
import com.example.data.model.UserProfile
import com.example.data.model.UserRole
import com.example.ui.components.LanguageToggleChips
import com.example.ui.components.StatusPill
import com.example.ui.i18n.LocalStrings
import com.example.ui.theme.CardSlateElevated
import com.example.ui.theme.CardSlateSurface
import com.example.ui.theme.DarkCardBorder
import com.example.ui.theme.DeepBlackBackground
import com.example.ui.theme.MintBrandAccent
import com.example.ui.theme.OrangeSellFabBg
import com.example.ui.theme.OrangeSellFabText
import com.example.ui.theme.StatusApprovedBg
import com.example.ui.theme.StatusApprovedText
import com.example.ui.theme.TextMutedSlate
import com.example.ui.theme.TextPrimaryWhite

@Composable
fun AccountScreen(
    profile: UserProfile,
    activeRole: UserRole,
    effectiveIsAdmin: Boolean,
    currentLanguage: AppLanguage,
    isBusy: Boolean,
    onSelectLanguage: (AppLanguage) -> Unit,
    onSwitchAdminWorkspace: (UserRole) -> Unit,
    onOpenSaved: () -> Unit,
    onOpenOrders: () -> Unit,
    onOpenInvoices: () -> Unit,
    onOpenSellerStudio: () -> Unit,
    onSaveProfile: (
        displayName: String,
        country: MarketCountry,
        city: String,
        phoneNumber: String?,
        shopName: String?
    ) -> Unit,
    onSignOut: () -> Unit
) {
    val s = LocalStrings.current

    var displayName by remember(profile.displayName) { mutableStateOf(profile.displayName) }
    var country by remember(profile.country) { mutableStateOf(profile.parsedCountry) }
    var city by remember(profile.city) { mutableStateOf(profile.city) }
    var phone by remember(profile.phoneNumber) { mutableStateOf(profile.phoneNumber.orEmpty()) }
    var shopName by remember(profile.shopName) { mutableStateOf(profile.shopName.orEmpty()) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = DeepBlackBackground
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier.widthIn(max = 580.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = s.accountTitle,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimaryWhite
                )

                // Profile Summary Card
                Card(
                    colors = CardDefaults.cardColors(containerColor = CardSlateSurface),
                    border = BorderStroke(1.dp, DarkCardBorder),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Person,
                                contentDescription = null,
                                tint = MintBrandAccent,
                                modifier = Modifier.size(34.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = profile.displayName,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimaryWhite
                                )
                                val identityLine = profile.phoneNumber?.takeIf { it.isNotBlank() }
                                    ?: profile.email.orEmpty()
                                if (identityLine.isNotBlank()) {
                                    Text(
                                        text = identityLine,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextMutedSlate
                                    )
                                }
                            }
                            StatusPill(
                                label = s.roleTitle(activeRole),
                                bg = StatusApprovedBg,
                                fg = StatusApprovedText
                            )
                        }
                        Text(
                            text = "${s.activeRegionLabel}: ${s.countryName(profile.parsedCountry)} (${profile.parsedCurrency.symbol} ${profile.parsedCurrency.code})",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MintBrandAccent
                        )
                    }
                }

                // Language Settings Card (Strictly Bengali default / English optional)
                Card(
                    colors = CardDefaults.cardColors(containerColor = CardSlateSurface),
                    border = BorderStroke(1.dp, DarkCardBorder),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Filled.Language, contentDescription = null, tint = MintBrandAccent)
                            Text(
                                text = s.appSettingsTitle,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimaryWhite
                            )
                        }
                        LanguageToggleChips(
                            currentLanguage = currentLanguage,
                            onSelectLanguage = onSelectLanguage
                        )
                        Text(
                            text = s.languageSwitchHint,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMutedSlate
                        )
                    }
                }

                // Quick Dashboards (Saved, Orders, Seller Studio)
                Card(
                    colors = CardDefaults.cardColors(containerColor = CardSlateSurface),
                    border = BorderStroke(1.dp, DarkCardBorder),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = s.accountShortcutsTitle,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimaryWhite
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = onOpenSaved,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("account_saved_btn")
                            ) {
                                Icon(Icons.Outlined.FavoriteBorder, contentDescription = null, modifier = Modifier.size(16.dp))
                                Text(s.tabSaved, modifier = Modifier.padding(start = 4.dp))
                            }
                            OutlinedButton(
                                onClick = onOpenOrders,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("account_orders_btn")
                            ) {
                                Icon(Icons.AutoMirrored.Outlined.ReceiptLong, contentDescription = null, modifier = Modifier.size(16.dp))
                                Text(s.tabOrders, modifier = Modifier.padding(start = 4.dp))
                            }
                        }
                        OutlinedButton(
                            onClick = onOpenInvoices,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("account_invoices_btn")
                        ) {
                            Icon(Icons.Outlined.Receipt, contentDescription = null, modifier = Modifier.size(16.dp))
                            Text(s.invoicesTitle, modifier = Modifier.padding(start = 6.dp))
                        }
                        if (activeRole == UserRole.SELLER || effectiveIsAdmin) {
                            Button(
                                onClick = onOpenSellerStudio,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = OrangeSellFabBg,
                                    contentColor = OrangeSellFabText
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("account_studio_btn")
                            ) {
                                Icon(Icons.Outlined.Inventory2, contentDescription = null, modifier = Modifier.size(16.dp))
                                Text(s.studioTitle, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 6.dp))
                            }
                        }
                    }
                }

                // Security & Account Recovery Card
                val verifiedPhone = profile.phoneNumber?.takeIf { it.isNotBlank() }
                Card(
                    colors = CardDefaults.cardColors(containerColor = CardSlateSurface),
                    border = BorderStroke(1.dp, DarkCardBorder),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Filled.VerifiedUser, contentDescription = null, tint = StatusApprovedText)
                            Text(
                                text = s.accountRecoveryTitle,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimaryWhite
                            )
                        }
                        if (verifiedPhone != null) {
                            Text(
                                text = s.accountRecoveryVerifiedSub(verifiedPhone),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MintBrandAccent
                            )
                        }
                        Text(
                            text = s.authRecoverDialogBody,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMutedSlate
                        )
                    }
                }

                // Admin Workspace Switcher (Only for verified Admins)
                if (effectiveIsAdmin) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CardSlateElevated),
                        border = BorderStroke(1.dp, DarkCardBorder),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, tint = MintBrandAccent)
                                Text(
                                    text = s.adminWorkspaceTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimaryWhite
                                )
                            }
                            Text(
                                text = s.adminWorkspaceSub,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMutedSlate
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                UserRole.entries.forEach { roleOption ->
                                    FilterChip(
                                        selected = activeRole == roleOption,
                                        onClick = { onSwitchAdminWorkspace(roleOption) },
                                        label = { Text(s.roleTitle(roleOption)) },
                                        modifier = Modifier.testTag("workspace_${roleOption.name}")
                                    )
                                }
                            }
                        }
                    }
                }

                // Edit Details
                Card(
                    colors = CardDefaults.cardColors(containerColor = CardSlateSurface),
                    border = BorderStroke(1.dp, DarkCardBorder),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = s.editDetailsTitle,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimaryWhite
                        )

                        OutlinedTextField(
                            value = displayName,
                            onValueChange = { displayName = it },
                            label = { Text(s.displayNameLabel) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        if (activeRole == UserRole.SELLER || !shopName.isBlank()) {
                            OutlinedTextField(
                                value = shopName,
                                onValueChange = { shopName = it },
                                label = { Text(s.shopNameLabel) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            MarketCountry.entries.forEach { c ->
                                FilterChip(
                                    selected = country == c,
                                    onClick = {
                                        country = c
                                        if (city.isBlank() || MarketCountry.entries.any { other -> other != c && city in other.cities }) {
                                            city = c.cities.first()
                                        }
                                    },
                                    label = { Text("${s.countryName(c)} (${c.currency.symbol})") }
                                )
                            }
                        }

                        OutlinedTextField(
                            value = city,
                            onValueChange = { city = it },
                            label = { Text(s.cityLabel) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = phone,
                            onValueChange = { phone = it },
                            label = { Text(s.phoneNumberLabel) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        if (errorMsg != null) {
                            Text(
                                text = errorMsg!!,
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }

                        Button(
                            onClick = {
                                when {
                                    displayName.isBlank() -> errorMsg = s.valNameRequired
                                    city.isBlank() -> errorMsg = s.valEnterCity
                                    else -> {
                                        errorMsg = null
                                        onSaveProfile(
                                            displayName.trim(),
                                            country,
                                            city.trim(),
                                            phone.trim().ifBlank { null },
                                            shopName.trim().ifBlank { null }
                                        )
                                    }
                                }
                            },
                            enabled = !isBusy,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("account_save_btn")
                        ) {
                            Text(s.saveChanges)
                        }
                    }
                }

                OutlinedButton(
                    onClick = onSignOut,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("sign_out_btn")
                ) {
                    Icon(Icons.AutoMirrored.Outlined.Logout, contentDescription = null)
                    Text(s.signOutAndSwitch, modifier = Modifier.padding(start = 8.dp))
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}
