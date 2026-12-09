package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.ai.AiPriceSuggestion
import com.example.data.firebase.normalizeSouthAsiaPhoneE164
import com.example.data.model.AdminInvite
import com.example.data.model.ListingStatus
import com.example.data.model.MarketCountry
import com.example.data.model.PhoneListing
import com.example.data.model.UiState
import com.example.data.model.UserRole
import com.example.data.model.formatSouthAsianPrice
import com.example.ui.components.ConditionPill
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ListingImage
import com.example.ui.components.ListingStatusBadge
import com.example.ui.components.RegionCurrencyPill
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
import com.example.ui.theme.StatusRejectedBg
import com.example.ui.theme.StatusRejectedText
import com.example.ui.theme.TextMutedSlate
import com.example.ui.theme.TextPrimaryWhite
import com.example.ui.theme.WarmAmberPrice

private enum class AdminSubTab {
    PENDING, DEAD_PHONES, APPROVED, REJECTED, ALL, STAFF
}

@Composable
fun AdminApprovalsScreen(
    isAuthorizedAdmin: Boolean,
    activeRole: UserRole,
    adminListingsState: UiState<List<PhoneListing>>,
    adminInvitesState: UiState<List<AdminInvite>>,
    geminiSuggestionState: UiState<AiPriceSuggestion?>,
    chatgptSuggestionState: UiState<AiPriceSuggestion?>,
    isBusy: Boolean,
    onOpenListing: (String) -> Unit,
    onOpenSellerStudio: () -> Unit,
    onOpenOrders: () -> Unit,
    onStartInspection: (PhoneListing?) -> Unit,
    onRequestGeminiPrice: (PhoneListing, String?) -> Unit,
    onRequestChatGptPrice: (PhoneListing, String?) -> Unit,
    onSaveInspection: (
        listingId: String,
        physicalReceived: Boolean,
        ownershipVerified: Boolean,
        imeiVerified: Boolean,
        featured: Boolean,
        inspectionNotes: String?,
        finalApprovedPrice: Long,
        approve: Boolean,
        rejectionReason: String?,
        onDone: () -> Unit
    ) -> Unit,
    onAuthorizeAdminPhone: (String, String?) -> Unit,
    onRevokeAdminInvite: (String) -> Unit,
    onApprove: (String) -> Unit,
    onReject: (String, String) -> Unit,
    onDelete: (String) -> Unit
) {
    val s = LocalStrings.current

    if (!isAuthorizedAdmin) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = DeepBlackBackground
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = CardSlateSurface),
                    border = BorderStroke(1.dp, DarkCardBorder),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Lock,
                            contentDescription = null,
                            tint = WarmAmberPrice,
                            modifier = Modifier.size(40.dp)
                        )
                        Text(
                            text = s.adminRestrictedTitle,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimaryWhite
                        )
                        Text(
                            text = s.adminRestrictedBody,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextMutedSlate
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = onOpenOrders,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(s.tabOrders)
                            }
                            if (activeRole == UserRole.SELLER) {
                                Button(
                                    onClick = onOpenSellerStudio,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = OrangeSellFabBg,
                                        contentColor = OrangeSellFabText
                                    ),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Filled.Inventory2, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Text(s.tabStudio, modifier = Modifier.padding(start = 4.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
        return
    }

    var selectedTab by remember { mutableStateOf(AdminSubTab.PENDING) }
    var inspectingListing by remember { mutableStateOf<PhoneListing?>(null) }
    var rejectingListing by remember { mutableStateOf<PhoneListing?>(null) }
    var rejectionReasonText by remember { mutableStateOf("") }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = DeepBlackBackground
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, tint = MintBrandAccent)
                    Text(
                        text = s.adminQueueTitle,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimaryWhite
                    )
                }
                Text(
                    text = s.adminQueueSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMutedSlate
                )
            }

            // Sub-tabs
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedTab == AdminSubTab.PENDING,
                    onClick = { selectedTab = AdminSubTab.PENDING },
                    label = { Text(s.adminTabPending) },
                    modifier = Modifier.testTag("admin_tab_pending")
                )
                FilterChip(
                    selected = selectedTab == AdminSubTab.DEAD_PHONES,
                    onClick = { selectedTab = AdminSubTab.DEAD_PHONES },
                    label = { Text(s.adminTabDead) },
                    modifier = Modifier.testTag("admin_tab_dead")
                )
                FilterChip(
                    selected = selectedTab == AdminSubTab.APPROVED,
                    onClick = { selectedTab = AdminSubTab.APPROVED },
                    label = { Text(s.adminTabApproved) },
                    modifier = Modifier.testTag("admin_tab_approved")
                )
                FilterChip(
                    selected = selectedTab == AdminSubTab.REJECTED,
                    onClick = { selectedTab = AdminSubTab.REJECTED },
                    label = { Text(s.adminTabRejected) },
                    modifier = Modifier.testTag("admin_tab_rejected")
                )
                FilterChip(
                    selected = selectedTab == AdminSubTab.ALL,
                    onClick = { selectedTab = AdminSubTab.ALL },
                    label = { Text(s.adminTabAll) },
                    modifier = Modifier.testTag("admin_tab_all")
                )
                FilterChip(
                    selected = selectedTab == AdminSubTab.STAFF,
                    onClick = { selectedTab = AdminSubTab.STAFF },
                    label = { Text(s.adminTabStaff) },
                    leadingIcon = {
                        Icon(Icons.Filled.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                    },
                    modifier = Modifier.testTag("admin_tab_staff")
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (selectedTab == AdminSubTab.STAFF) {
                AdminStaffManagementSection(
                    adminInvitesState = adminInvitesState,
                    isBusy = isBusy,
                    onAuthorizeAdminPhone = onAuthorizeAdminPhone,
                    onRevokeAdminInvite = onRevokeAdminInvite
                )
            } else {
                when (adminListingsState) {
                    is UiState.Loading -> {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = MintBrandAccent)
                        }
                    }
                    is UiState.Error -> {
                        Box(modifier = Modifier.padding(16.dp)) {
                            EmptyStateCard(title = s.loadMarketError, subtitle = adminListingsState.message)
                        }
                    }
                    is UiState.Success -> {
                        val filtered = adminListingsState.data.filter { item ->
                            when (selectedTab) {
                                AdminSubTab.PENDING -> item.parsedStatus == ListingStatus.PENDING
                                AdminSubTab.DEAD_PHONES -> item.isDeadPhone
                                AdminSubTab.APPROVED -> item.parsedStatus == ListingStatus.APPROVED
                                AdminSubTab.REJECTED -> item.parsedStatus == ListingStatus.REJECTED
                                AdminSubTab.ALL, AdminSubTab.STAFF -> true
                            }
                        }

                        if (filtered.isEmpty()) {
                            Box(modifier = Modifier.padding(16.dp)) {
                                EmptyStateCard(
                                    title = if (selectedTab == AdminSubTab.PENDING) s.adminEmptyPendingTitle else s.adminEmptyOtherTitle,
                                    subtitle = if (selectedTab == AdminSubTab.PENDING) s.adminEmptyPendingSub else s.adminEmptyOtherSub
                                )
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .testTag("admin_listings_list"),
                                contentPadding = PaddingValues(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(items = filtered, key = { it.id }) { listing ->
                                    AdminListingModerationCard(
                                        listing = listing,
                                        isBusy = isBusy,
                                        onOpen = { onOpenListing(listing.id) },
                                        onInspect = {
                                            onStartInspection(listing)
                                            inspectingListing = listing
                                        },
                                        onApprove = { onApprove(listing.id) },
                                        onReject = {
                                            rejectionReasonText = ""
                                            rejectingListing = listing
                                        },
                                        onDelete = { onDelete(listing.id) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (inspectingListing != null) {
        val current = inspectingListing!!
        AdminInspectionDialog(
            listing = current,
            geminiState = geminiSuggestionState,
            chatgptState = chatgptSuggestionState,
            isBusy = isBusy,
            onDismiss = { inspectingListing = null },
            onRequestGemini = { notes -> onRequestGeminiPrice(current, notes) },
            onRequestChatGpt = { notes -> onRequestChatGptPrice(current, notes) },
            onSave = { phys, owner, imeiOk, featured, notes, price, approve, rejReason ->
                onSaveInspection(
                    current.id, phys, owner, imeiOk, featured, notes,
                    price, approve, rejReason
                ) {
                    inspectingListing = null
                }
            }
        )
    }

    if (rejectingListing != null) {
        val target = rejectingListing!!
        AlertDialog(
            onDismissRequest = { rejectingListing = null },
            title = { Text(s.rejectTitle) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(s.rejectPrompt, style = MaterialTheme.typography.bodySmall)
                    OutlinedTextField(
                        value = rejectionReasonText,
                        onValueChange = { rejectionReasonText = it },
                        label = { Text(s.rejectReasonField) },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (rejectionReasonText.isNotBlank()) {
                            onReject(target.id, rejectionReasonText.trim())
                            rejectingListing = null
                        }
                    },
                    enabled = rejectionReasonText.isNotBlank() && !isBusy,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text(s.rejectBtn)
                }
            },
            dismissButton = {
                TextButton(onClick = { rejectingListing = null }) {
                    Text(s.cancel)
                }
            }
        )
    }
}

@Composable
private fun AdminListingModerationCard(
    listing: PhoneListing,
    isBusy: Boolean,
    onOpen: () -> Unit,
    onInspect: () -> Unit,
    onApprove: () -> Unit,
    onReject: () -> Unit,
    onDelete: () -> Unit
) {
    val s = LocalStrings.current
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpen)
            .testTag("admin_card_${listing.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardSlateSurface),
        border = BorderStroke(1.dp, DarkCardBorder)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ListingImage(
                    thumbnailBase64 = listing.primaryThumbnail,
                    imagePreset = listing.parsedImagePreset,
                    contentDescription = listing.fullTitle,
                    modifier = Modifier
                        .size(76.dp)
                        .clip(RoundedCornerShape(12.dp))
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ConditionPill(
                            condition = listing.parsedCondition,
                            isDeadPhone = listing.isDeadPhone,
                            damageType = listing.parsedDamageType
                        )
                        ListingStatusBadge(status = listing.parsedStatus)
                        RegionCurrencyPill(country = listing.parsedCountry)
                    }
                    Text(
                        text = listing.fullTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimaryWhite
                    )
                    Text(
                        text = "${s.sellerPrefix}: ${listing.sellerName} · ${listing.city}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMutedSlate
                    )
                    if (!listing.imei.isNullOrBlank()) {
                        Text(
                            text = "${s.imeiDisplayLabel}: ${listing.imei}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MintBrandAccent
                        )
                    }
                    Text(
                        text = formatSouthAsianPrice(listing.displayPrice, listing.currency),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = WarmAmberPrice
                    )
                }
            }

            if (listing.isDeadPhone && listing.parsedDamageType != null) {
                StatusPill(
                    label = s.damageTypeLabel(listing.parsedDamageType!!),
                    bg = StatusRejectedBg,
                    fg = StatusRejectedText
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onInspect,
                    enabled = !isBusy,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = OrangeSellFabBg,
                        contentColor = OrangeSellFabText
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("admin_inspect_btn_${listing.id}")
                ) {
                    Icon(Icons.Filled.Build, contentDescription = null, modifier = Modifier.size(16.dp))
                    Text(
                        text = s.inspectAndPriceBtn,
                        modifier = Modifier.padding(start = 4.dp),
                        fontWeight = FontWeight.Bold
                    )
                }
                if (listing.parsedStatus != ListingStatus.APPROVED) {
                    OutlinedButton(
                        onClick = onApprove,
                        enabled = !isBusy
                    ) {
                        Text(s.approveBtn)
                    }
                }
                IconButton(onClick = onReject, enabled = !isBusy) {
                    Icon(Icons.Filled.Close, contentDescription = s.rejectBtn, tint = StatusRejectedText)
                }
                IconButton(onClick = onDelete, enabled = !isBusy) {
                    Icon(Icons.Filled.DeleteOutline, contentDescription = s.delete, tint = TextMutedSlate)
                }
            }
        }
    }
}

@Composable
private fun AdminStaffManagementSection(
    adminInvitesState: UiState<List<AdminInvite>>,
    isBusy: Boolean,
    onAuthorizeAdminPhone: (String, String?) -> Unit,
    onRevokeAdminInvite: (String) -> Unit
) {
    val s = LocalStrings.current
    var selectedCountry by remember { mutableStateOf(MarketCountry.BD) }
    var rawPhone by remember { mutableStateOf("") }
    var label by remember { mutableStateOf("") }
    var phoneError by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CardSlateSurface),
                border = BorderStroke(1.dp, DarkCardBorder),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = s.adminAuthSectionTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimaryWhite
                    )
                    Text(
                        text = s.adminAuthSectionSub,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMutedSlate
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MarketCountry.entries.forEach { country ->
                            FilterChip(
                                selected = selectedCountry == country,
                                onClick = { selectedCountry = country },
                                label = { Text(if (country == MarketCountry.BD) "BD (+880)" else "IN (+91)") }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = rawPhone,
                        onValueChange = {
                            rawPhone = it
                            phoneError = null
                        },
                        label = { Text(s.authPhoneLabel) },
                        placeholder = {
                            Text(if (selectedCountry == MarketCountry.BD) s.authPhonePlaceholderBd else s.authPhonePlaceholderIn)
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_invite_phone_input")
                    )
                    OutlinedTextField(
                        value = label,
                        onValueChange = { label = it },
                        label = { Text(s.adminAuthLabelField) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (phoneError != null) {
                        Text(phoneError!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                    Button(
                        onClick = {
                            val e164 = normalizeSouthAsiaPhoneE164(selectedCountry, rawPhone)
                            if (e164 == null) {
                                phoneError = s.authInvalidPhone
                            } else {
                                onAuthorizeAdminPhone(e164, label.trim().ifBlank { null })
                                rawPhone = ""
                                label = ""
                            }
                        },
                        enabled = !isBusy,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MintBrandAccent,
                            contentColor = DeepBlackBackground
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_authorize_btn")
                    ) {
                        Icon(Icons.Filled.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                        Text(s.authorizeAdminBtn, modifier = Modifier.padding(start = 6.dp), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        when (adminInvitesState) {
            is UiState.Loading -> {
                item {
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = MintBrandAccent)
                    }
                }
            }
            is UiState.Error -> {
                item {
                    EmptyStateCard(title = s.loadingAccountError, subtitle = adminInvitesState.message)
                }
            }
            is UiState.Success -> {
                val invites = adminInvitesState.data
                if (invites.isEmpty()) {
                    item {
                        EmptyStateCard(title = s.adminTabStaff, subtitle = s.adminInvitesEmpty)
                    }
                } else {
                    items(items = invites, key = { it.id }) { invite ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = CardSlateSurface),
                            border = BorderStroke(1.dp, DarkCardBorder),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = invite.phoneNumber,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimaryWhite
                                    )
                                    if (!invite.label.isNullOrBlank()) {
                                        Text(
                                            text = invite.label,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MintBrandAccent
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = { onRevokeAdminInvite(invite.phoneKey) },
                                    enabled = !isBusy
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.DeleteOutline,
                                        contentDescription = s.delete,
                                        tint = StatusRejectedText
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminInspectionDialog(
    listing: PhoneListing,
    geminiState: UiState<AiPriceSuggestion?>,
    chatgptState: UiState<AiPriceSuggestion?>,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onRequestGemini: (String?) -> Unit,
    onRequestChatGpt: (String?) -> Unit,
    onSave: (
        physicalReceived: Boolean,
        ownershipVerified: Boolean,
        imeiVerified: Boolean,
        featured: Boolean,
        inspectionNotes: String?,
        finalApprovedPrice: Long,
        approve: Boolean,
        rejectionReason: String?
    ) -> Unit
) {
    val s = LocalStrings.current
    var physicalReceived by remember(listing.id) { mutableStateOf(listing.physicalReceived) }
    var ownershipVerified by remember(listing.id) { mutableStateOf(listing.ownershipVerified) }
    var imeiVerified by remember(listing.id) { mutableStateOf(listing.imeiVerified) }
    var featured by remember(listing.id) { mutableStateOf(listing.featured) }
    var inspectionNotes by remember(listing.id) { mutableStateOf(listing.inspectionNotes.orEmpty()) }
    var finalPriceText by remember(listing.id) { mutableStateOf(listing.displayPrice.toString()) }
    var rejectReason by remember(listing.id) { mutableStateOf("") }
    var showRejectField by remember { mutableStateOf(false) }
    var validationError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(s.inspectionSheetTitle, fontWeight = FontWeight.Bold)
                Text(
                    text = "${listing.fullTitle} (${listing.currency})",
                    style = MaterialTheme.typography.bodySmall,
                    color = MintBrandAccent
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = s.inspectionChecklistTitle,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                ToggleRow(s.physicalReceivedToggle, physicalReceived) { physicalReceived = it }
                ToggleRow(s.ownershipVerifiedToggle, ownershipVerified) { ownershipVerified = it }
                ToggleRow(s.imeiVerifiedToggle, imeiVerified) { imeiVerified = it }
                ToggleRow(s.featuredToggleLabel, featured) { featured = it }

                OutlinedTextField(
                    value = inspectionNotes,
                    onValueChange = { inspectionNotes = it },
                    label = { Text(s.inspectionNotesField) },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = s.aiValuationTitle,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = WarmAmberPrice
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { onRequestGemini(inspectionNotes.trim().ifBlank { null }) },
                        enabled = geminiState !is UiState.Loading && !isBusy,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("btn_gemini_price")
                    ) {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(15.dp))
                        Text(s.getGeminiPriceBtn, modifier = Modifier.padding(start = 4.dp), maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = { onRequestChatGpt(inspectionNotes.trim().ifBlank { null }) },
                        enabled = chatgptState !is UiState.Loading && !isBusy,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("btn_chatgpt_price")
                    ) {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(15.dp))
                        Text(s.getChatGptPriceBtn, modifier = Modifier.padding(start = 4.dp), maxLines = 1)
                    }
                }

                AiSuggestionCard(
                    label = s.geminiPriceTag,
                    state = geminiState,
                    onApply = { price -> finalPriceText = price.toString() }
                )

                AiSuggestionCard(
                    label = s.chatgptPriceTag,
                    state = chatgptState,
                    onApply = { price -> finalPriceText = price.toString() }
                )

                OutlinedTextField(
                    value = finalPriceText,
                    onValueChange = { finalPriceText = it.filter { ch -> ch.isDigit() } },
                    label = { Text(s.finalApprovedPriceField(listing.currency)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_final_price_input")
                )

                if (showRejectField) {
                    OutlinedTextField(
                        value = rejectReason,
                        onValueChange = { rejectReason = it },
                        label = { Text(s.rejectReasonField) },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                if (validationError != null) {
                    Text(
                        text = validationError!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(
                    onClick = {
                        if (!showRejectField) {
                            showRejectField = true
                        } else if (rejectReason.isBlank()) {
                            validationError = s.valReasonRequired
                        } else {
                            val parsed = finalPriceText.toLongOrNull() ?: listing.displayPrice
                            onSave(
                                physicalReceived, ownershipVerified, imeiVerified, featured,
                                inspectionNotes.trim().ifBlank { null }, parsed, false, rejectReason.trim()
                            )
                        }
                    },
                    enabled = !isBusy
                ) {
                    Text(s.rejectBtn, color = MaterialTheme.colorScheme.error)
                }
                Button(
                    onClick = {
                        val parsed = finalPriceText.toLongOrNull()
                        if (parsed == null || parsed <= 0L) {
                            validationError = s.valEnterPrice
                        } else {
                            validationError = null
                            onSave(
                                physicalReceived, ownershipVerified, imeiVerified, featured,
                                inspectionNotes.trim().ifBlank { null }, parsed, true, null
                            )
                        }
                    },
                    enabled = !isBusy,
                    modifier = Modifier.testTag("admin_approve_publish_btn")
                ) {
                    Text(s.approveAndPublishBtn)
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(s.cancel)
            }
        }
    )
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.weight(1f)
        )
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun AiSuggestionCard(
    label: String,
    state: UiState<AiPriceSuggestion?>,
    onApply: (Long) -> Unit
) {
    val s = LocalStrings.current
    when (state) {
        is UiState.Loading -> {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = CardSlateElevated,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = MintBrandAccent)
                    Text("$label: ${s.aiLoadingText}", style = MaterialTheme.typography.bodySmall, color = TextPrimaryWhite)
                }
            }
        }
        is UiState.Error -> {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = StatusRejectedBg,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "$label: ${state.message}",
                    style = MaterialTheme.typography.bodySmall,
                    color = StatusRejectedText,
                    modifier = Modifier.padding(10.dp)
                )
            }
        }
        is UiState.Success -> {
            val suggestion = state.data ?: return
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = StatusApprovedBg.copy(alpha = 0.45f),
                border = BorderStroke(1.dp, DarkCardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(label, style = MaterialTheme.typography.labelSmall, color = MintBrandAccent)
                            Text(
                                text = formatSouthAsianPrice(suggestion.suggestedPrice, suggestion.currencyCode),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = WarmAmberPrice
                            )
                        }
                        TextButton(onClick = { onApply(suggestion.suggestedPrice) }) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(15.dp))
                            Text(s.applyPriceBtn, modifier = Modifier.padding(start = 4.dp))
                        }
                    }
                    if (suggestion.note.isNotBlank()) {
                        Text(
                            text = suggestion.note,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMutedSlate
                        )
                    }
                }
            }
        }
    }
}
