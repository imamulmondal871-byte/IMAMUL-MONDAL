package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.ai.AiPriceSuggestion
import com.example.data.model.GST_RATE_OPTIONS
import com.example.data.model.ListingStatus
import com.example.data.model.MarketCurrency
import com.example.data.model.PaymentMethod
import com.example.data.model.PhoneListing
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.data.model.calculateBillTotals
import com.example.data.model.formatApproxCrossCurrency
import com.example.data.model.formatSouthAsianPrice
import com.example.data.model.maskImei
import com.example.ui.components.ConditionPill
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.FeaturedBadgePill
import com.example.ui.components.ListingImage
import com.example.ui.components.ListingStatusBadge
import com.example.ui.components.RegionCurrencyPill
import com.example.ui.components.SpecChip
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListingDetailScreen(
    listingState: UiState<PhoneListing?>,
    userProfile: UserProfile,
    currentUserId: String,
    isAdmin: Boolean,
    displayCurrency: MarketCurrency,
    isSaved: Boolean,
    geminiSuggestionState: UiState<AiPriceSuggestion?>,
    chatgptSuggestionState: UiState<AiPriceSuggestion?>,
    isBusy: Boolean,
    onBack: () -> Unit,
    onToggleSave: (PhoneListing, Boolean) -> Unit,
    onPlaceOrder: (
        listing: PhoneListing,
        buyerName: String,
        deliveryCity: String,
        deliveryAddress: String,
        contactPhone: String,
        quantity: Long,
        discountAmount: Long,
        gstRatePct: Long,
        paymentMethod: PaymentMethod,
        paymentReference: String?,
        buyerNote: String?,
        onDone: () -> Unit
    ) -> Unit,
    onEditListing: (PhoneListing) -> Unit,
    onMarkSold: (String) -> Unit,
    onDeleteListing: (String, () -> Unit) -> Unit,
    onReviewListing: (String, Boolean, String?) -> Unit,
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
    ) -> Unit
) {
    BackHandler { onBack() }
    val s = LocalStrings.current

    var showOrderDialog by remember { mutableStateOf(false) }
    var showInspectionDialog by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    val loadedListing = (listingState as? UiState.Success)?.data

    Scaffold(
        containerColor = DeepBlackBackground,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = loadedListing?.fullTitle ?: s.detailTitle,
                        maxLines = 1,
                        color = TextPrimaryWhite,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("detail_back_btn")) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = s.back,
                            tint = TextPrimaryWhite
                        )
                    }
                },
                actions = {
                    if (loadedListing != null) {
                        IconButton(
                            onClick = { onToggleSave(loadedListing, isSaved) },
                            modifier = Modifier.testTag("detail_save_btn")
                        ) {
                            Icon(
                                imageVector = if (isSaved) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                contentDescription = if (isSaved) s.savedRemoveDesc else s.tabSaved,
                                tint = if (isSaved) WarmAmberPrice else TextPrimaryWhite
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DeepBlackBackground)
            )
        }
    ) { padding ->
        when (listingState) {
            is UiState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = MintBrandAccent)
                }
            }

            is UiState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(16.dp)
                ) {
                    EmptyStateCard(title = s.detailLoadError, subtitle = listingState.message)
                }
            }

            is UiState.Success -> {
                val listing = listingState.data
                if (listing == null) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(padding)
                            .padding(16.dp)
                    ) {
                        EmptyStateCard(
                            title = s.detailUnavailableTitle,
                            subtitle = s.detailUnavailableSub
                        )
                    }
                } else {
                    val isOwner = listing.sellerId == currentUserId
                    val photos = listing.effectivePhotos
                    val pageCount = if (photos.isEmpty()) 1 else photos.size
                    val pagerState = rememberPagerState(pageCount = { pageCount })
                    val approx = formatApproxCrossCurrency(listing.displayPrice, listing.currency, displayCurrency.code)

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(padding)
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Column(
                            modifier = Modifier.widthIn(max = 620.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            // Photo Carousel
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(260.dp)
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(CardSlateSurface)
                            ) {
                                HorizontalPager(
                                    state = pagerState,
                                    modifier = Modifier.fillMaxSize()
                                ) { page ->
                                    ListingImage(
                                        thumbnailBase64 = photos.getOrNull(page),
                                        imagePreset = listing.parsedImagePreset,
                                        contentDescription = listing.fullTitle,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }

                                Row(
                                    modifier = Modifier
                                        .align(Alignment.TopStart)
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    ConditionPill(
                                        condition = listing.parsedCondition,
                                        isDeadPhone = listing.isDeadPhone,
                                        damageType = listing.parsedDamageType
                                    )
                                    if (listing.showFeaturedLabel) {
                                        FeaturedBadgePill()
                                    }
                                    if (isOwner || isAdmin || listing.parsedStatus != ListingStatus.APPROVED) {
                                        ListingStatusBadge(status = listing.parsedStatus)
                                    }
                                }

                                RegionCurrencyPill(
                                    country = listing.parsedCountry,
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .padding(12.dp)
                                )

                                if (pageCount > 1) {
                                    Row(
                                        modifier = Modifier
                                            .align(Alignment.BottomCenter)
                                            .padding(bottom = 12.dp),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        repeat(pageCount) { index ->
                                            Box(
                                                modifier = Modifier
                                                    .size(if (pagerState.currentPage == index) 10.dp else 7.dp)
                                                    .clip(CircleShape)
                                                    .background(
                                                        if (pagerState.currentPage == index) WarmAmberPrice
                                                        else Color.White.copy(alpha = 0.45f)
                                                    )
                                            )
                                        }
                                    }
                                }
                            }

                            // Title, Price, Fault Badge & Location
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = listing.brand.uppercase(),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MintBrandAccent,
                                        fontWeight = FontWeight.Bold
                                    )
                                    if (listing.isDeadPhone && listing.parsedDamageType != null) {
                                        StatusPill(
                                            label = s.damageTypeLabel(listing.parsedDamageType!!),
                                            bg = StatusRejectedBg,
                                            fg = StatusRejectedText
                                        )
                                    }
                                }

                                Text(
                                    text = listing.fullTitle,
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimaryWhite
                                )

                                Row(
                                    verticalAlignment = Alignment.Bottom,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = formatSouthAsianPrice(listing.netSellingPricePerUnit, listing.currency),
                                        style = MaterialTheme.typography.headlineMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = WarmAmberPrice
                                    )
                                    if (approx != null) {
                                        Text(
                                            text = approx,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = TextMutedSlate,
                                            modifier = Modifier.padding(bottom = 4.dp)
                                        )
                                    }
                                }

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    StatusPill(
                                        label = if (listing.isOutOfStock) s.outOfStockBadge else s.inStockLabel(listing.stockQty),
                                        bg = if (listing.isOutOfStock) StatusRejectedBg else StatusApprovedBg,
                                        fg = if (listing.isOutOfStock) StatusRejectedText else StatusApprovedText
                                    )
                                    if (listing.discountAmount > 0L) {
                                        StatusPill(
                                            label = "${s.discountLabel}: -${formatSouthAsianPrice(listing.discountAmount, listing.currency)}",
                                            bg = CardSlateElevated,
                                            fg = MintBrandAccent
                                        )
                                    }
                                    StatusPill(
                                        label = "${s.gstLabel} ${listing.gstRatePct}%",
                                        bg = CardSlateElevated,
                                        fg = TextPrimaryWhite
                                    )
                                }

                                if (listing.adminApprovedPrice != null && listing.adminApprovedPrice > 0L) {
                                    Text(
                                        text = s.adminApprovedPriceNote,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = StatusApprovedText
                                    )
                                }

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    SpecChip(
                                        icon = Icons.Outlined.LocationOn,
                                        text = "${listing.city}, ${s.countryName(listing.parsedCountry)}"
                                    )
                                    SpecChip(
                                        icon = Icons.Outlined.Person,
                                        text = listing.sellerName
                                    )
                                }
                            }

                            // Rejection Feedback Banner (for Owner / Admin)
                            if (listing.parsedStatus == ListingStatus.REJECTED && !listing.rejectionReason.isNullOrBlank()) {
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = StatusRejectedBg),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = s.adminFeedbackTitle,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = StatusRejectedText
                                        )
                                        Text(
                                            text = listing.rejectionReason,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = TextPrimaryWhite
                                        )
                                    }
                                }
                            }

                            // Admin Inspection & AI Valuation Card
                            if (listing.isDeadPhone || listing.physicalReceived || listing.ownershipVerified || listing.imeiVerified ||
                                listing.geminiSuggestedPrice != null || listing.chatgptSuggestedPrice != null || !listing.imei.isNullOrBlank()
                            ) {
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = CardSlateSurface),
                                    border = BorderStroke(1.dp, DarkCardBorder),
                                    shape = RoundedCornerShape(16.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.VerifiedUser,
                                                contentDescription = null,
                                                tint = MintBrandAccent
                                            )
                                            Text(
                                                text = s.inspectionReportTitle,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = TextPrimaryWhite
                                            )
                                        }

                                        VerificationRow(s.physicalReceivedLabel, listing.physicalReceived, s.yesLabel, s.pendingLabel)
                                        VerificationRow(s.ownershipVerifiedLabel, listing.ownershipVerified, s.yesLabel, s.pendingLabel)
                                        VerificationRow(s.imeiVerifiedLabel, listing.imeiVerified, s.yesLabel, s.pendingLabel)

                                        if (!listing.imei.isNullOrBlank()) {
                                            val imeiDisplay = if (isAdmin || isOwner) listing.imei else maskImei(listing.imei)
                                            DetailSpecLine(s.imeiDisplayLabel, imeiDisplay)
                                        }
                                        if (!listing.inspectionNotes.isNullOrBlank()) {
                                            DetailSpecLine(s.adminNotesLabel, listing.inspectionNotes)
                                        }
                                        if (listing.geminiSuggestedPrice != null && listing.geminiSuggestedPrice > 0L) {
                                            DetailSpecLine(
                                                s.geminiPriceTag,
                                                formatSouthAsianPrice(listing.geminiSuggestedPrice, listing.currency)
                                            )
                                        }
                                        if (listing.chatgptSuggestedPrice != null && listing.chatgptSuggestedPrice > 0L) {
                                            DetailSpecLine(
                                                s.chatgptPriceTag,
                                                formatSouthAsianPrice(listing.chatgptSuggestedPrice, listing.currency)
                                            )
                                        }
                                    }
                                }
                            }

                            // Specs Card
                            Card(
                                colors = CardDefaults.cardColors(containerColor = CardSlateSurface),
                                border = BorderStroke(1.dp, DarkCardBorder),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = s.deviceSpecsTitle,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimaryWhite
                                    )
                                    DetailSpecLine(s.specStorage, "${listing.storageGb} GB")
                                    DetailSpecLine(s.specRam, "${listing.ramGb} GB")
                                    DetailSpecLine(s.specColor, listing.color)
                                    if (listing.batteryHealthPct != null) {
                                        DetailSpecLine(s.specBattery, "${listing.batteryHealthPct}%")
                                    }
                                    DetailSpecLine(
                                        s.specWarranty,
                                        if (listing.warrantyMonths > 0) "${listing.warrantyMonths}m" else s.specWarrantyNone
                                    )
                                    DetailSpecLine(
                                        s.specBox,
                                        if (listing.boxIncluded) s.boxIncludedShort else s.phoneOnly
                                    )
                                    DetailSpecLine(
                                        s.specPriceType,
                                        if (listing.negotiable) s.negotiable else s.fixedPrice
                                    )
                                    if ((isOwner || isAdmin) && listing.purchasePrice > 0L) {
                                        DetailSpecLine(
                                            s.purchasePriceLabel(listing.currency, listing.parsedCurrency.symbol),
                                            formatSouthAsianPrice(listing.purchasePrice, listing.currency)
                                        )
                                        DetailSpecLine(
                                            s.profitMarginLabel,
                                            formatSouthAsianPrice(listing.unitProfitMargin, listing.currency)
                                        )
                                    }
                                }
                            }

                            // Description Card
                            Card(
                                colors = CardDefaults.cardColors(containerColor = CardSlateSurface),
                                border = BorderStroke(1.dp, DarkCardBorder),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = s.specConditionDescTitle,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimaryWhite
                                    )
                                    Text(
                                        text = listing.description,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextMutedSlate
                                    )
                                }
                            }

                            // Action Buttons: Buyer Order / Seller Manage / Admin Inspect
                            if (!isOwner && listing.parsedStatus == ListingStatus.APPROVED) {
                                val billPreview = calculateBillTotals(
                                    unitPrice = listing.displayPrice,
                                    quantity = 1L,
                                    discountAmount = listing.discountAmount,
                                    gstRatePct = listing.gstRatePct
                                )
                                Button(
                                    onClick = { showOrderDialog = true },
                                    enabled = !isBusy && !listing.isOutOfStock,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = OrangeSellFabBg,
                                        contentColor = OrangeSellFabText
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(54.dp)
                                        .testTag("order_now_btn")
                                ) {
                                    Text(
                                        text = if (listing.isOutOfStock) s.outOfStockBadge
                                        else s.requestPurchaseBtn(formatSouthAsianPrice(billPreview.finalTotal, listing.currency)),
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            if (isOwner) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = { onEditListing(listing) },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(s.editAndResubmit)
                                    }
                                    if (listing.parsedStatus == ListingStatus.APPROVED) {
                                        Button(
                                            onClick = { onMarkSold(listing.id) },
                                            enabled = !isBusy,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text(s.markSold)
                                        }
                                    }
                                }
                                TextButton(
                                    onClick = { showDeleteConfirm = true },
                                    modifier = Modifier.align(Alignment.End)
                                ) {
                                    Text(s.delete, color = MaterialTheme.colorScheme.error)
                                }
                            }

                            if (isAdmin) {
                                Button(
                                    onClick = {
                                        onStartInspection(listing)
                                        showInspectionDialog = true
                                    },
                                    enabled = !isBusy,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = CardSlateElevated,
                                        contentColor = MintBrandAccent
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
                                        .testTag("detail_admin_inspect_btn")
                                ) {
                                    Text(s.inspectAndPriceBtn, fontWeight = FontWeight.Bold)
                                }
                            }

                            Spacer(modifier = Modifier.height(20.dp))
                        }
                    }

                    if (showOrderDialog) {
                        CheckoutOrderDialog(
                            listing = listing,
                            userProfile = userProfile,
                            isBusy = isBusy,
                            onDismiss = { showOrderDialog = false },
                            onConfirm = { name, city, address, phone, qty, disc, gst, method, ref, note ->
                                onPlaceOrder(listing, name, city, address, phone, qty, disc, gst, method, ref, note) {
                                    showOrderDialog = false
                                }
                            }
                        )
                    }

                    if (showInspectionDialog) {
                        AdminInspectionDialog(
                            listing = listing,
                            geminiState = geminiSuggestionState,
                            chatgptState = chatgptSuggestionState,
                            isBusy = isBusy,
                            onDismiss = { showInspectionDialog = false },
                            onRequestGemini = { notes -> onRequestGeminiPrice(listing, notes) },
                            onRequestChatGpt = { notes -> onRequestChatGptPrice(listing, notes) },
                            onSave = { phys, owner, imeiOk, featured, notes, price, approve, rejReason ->
                                onSaveInspection(
                                    listing.id, phys, owner, imeiOk, featured, notes,
                                    price, approve, rejReason
                                ) {
                                    showInspectionDialog = false
                                }
                            }
                        )
                    }

                    if (showDeleteConfirm) {
                        AlertDialog(
                            onDismissRequest = { showDeleteConfirm = false },
                            title = { Text(s.delete) },
                            text = { Text("${listing.fullTitle} — ${s.delete}?") },
                            confirmButton = {
                                TextButton(
                                    onClick = {
                                        showDeleteConfirm = false
                                        onDeleteListing(listing.id) { onBack() }
                                    }
                                ) {
                                    Text(s.delete, color = MaterialTheme.colorScheme.error)
                                }
                            },
                            dismissButton = {
                                TextButton(onClick = { showDeleteConfirm = false }) {
                                    Text(s.cancel)
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun VerificationRow(label: String, verified: Boolean, yesText: String, pendingText: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium, color = TextMutedSlate)
        Surface(
            shape = RoundedCornerShape(50),
            color = if (verified) StatusApprovedBg else CardSlateElevated
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = if (verified) Icons.Filled.CheckCircle else Icons.Outlined.Schedule,
                    contentDescription = null,
                    tint = if (verified) StatusApprovedText else TextMutedSlate,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = if (verified) yesText else pendingText,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (verified) StatusApprovedText else TextMutedSlate,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun DetailSpecLine(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium, color = TextMutedSlate)
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = TextPrimaryWhite
        )
    }
}

@Composable
private fun CheckoutOrderDialog(
    listing: PhoneListing,
    userProfile: UserProfile,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (
        buyerName: String,
        city: String,
        address: String,
        phone: String,
        quantity: Long,
        discountAmount: Long,
        gstRatePct: Long,
        paymentMethod: PaymentMethod,
        paymentRef: String?,
        note: String?
    ) -> Unit
) {
    val s = LocalStrings.current
    var name by remember { mutableStateOf(userProfile.displayName) }
    var city by remember { mutableStateOf(userProfile.city) }
    var address by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf(userProfile.phoneNumber.orEmpty()) }
    val maxQty = listing.stockQty.coerceIn(1L, 100L)
    var qtyText by remember { mutableStateOf("1") }
    var paymentMethod by remember {
        mutableStateOf(
            if (listing.country == "BD") PaymentMethod.BKASH else PaymentMethod.PHONEPE
        )
    }
    var paymentRef by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val parsedQty = (qtyText.toLongOrNull() ?: 1L).coerceIn(1L, maxQty)
    val bill = calculateBillTotals(
        unitPrice = listing.displayPrice,
        quantity = parsedQty,
        discountAmount = listing.discountAmount * parsedQty,
        gstRatePct = listing.gstRatePct
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(s.orderDialogTitle, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "${listing.fullTitle} · ${formatSouthAsianPrice(listing.displayPrice, listing.currency)}",
                    style = MaterialTheme.typography.titleSmall,
                    color = WarmAmberPrice,
                    fontWeight = FontWeight.Bold
                )

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = CardSlateElevated,
                    border = BorderStroke(1.dp, DarkCardBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        DetailSpecLine(s.subtotalLabel, formatSouthAsianPrice(bill.subtotal, listing.currency))
                        if (bill.discountAmount > 0L) {
                            DetailSpecLine(s.discountLabel, "- ${formatSouthAsianPrice(bill.discountAmount, listing.currency)}")
                        }
                        DetailSpecLine("${s.gstLabel} (${bill.gstRatePct}%)", "+ ${formatSouthAsianPrice(bill.gstAmount, listing.currency)}")
                        DetailSpecLine(s.finalTotalLabel, formatSouthAsianPrice(bill.finalTotal, listing.currency))
                    }
                }

                OutlinedTextField(
                    value = qtyText,
                    onValueChange = { qtyText = it.filter { ch -> ch.isDigit() }.take(3) },
                    label = { Text("${s.quantityLabel} (1–$maxQty)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(s.orderNameLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = city,
                    onValueChange = { city = it },
                    label = { Text(s.orderCityLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text(s.orderAddressLabel) },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text(s.orderPhoneLabel) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = s.paymentMethodTitle,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    PaymentMethod.entries.forEach { method ->
                        FilterChip(
                            selected = paymentMethod == method,
                            onClick = { paymentMethod = method },
                            label = { Text(s.paymentMethodLabel(method), maxLines = 1) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                if (paymentMethod == PaymentMethod.COD) {
                    Text(
                        text = s.paymentCodHelper,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMutedSlate
                    )
                } else {
                    OutlinedTextField(
                        value = paymentRef,
                        onValueChange = { paymentRef = it },
                        label = {
                            Text(
                                if (paymentMethod == PaymentMethod.BKASH) s.paymentRefLabelBkash
                                else s.paymentRefLabelPhonePe
                            )
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text(s.orderNoteLabel) },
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
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val qtyVal = qtyText.toLongOrNull() ?: 0L
                    val err = when {
                        qtyVal !in 1L..maxQty -> s.valInvalidStock
                        name.isBlank() -> s.valNameRequired
                        city.isBlank() -> s.valEnterCity
                        address.trim().length < 5 -> s.valAddressRequired
                        phone.trim().length < 6 -> s.valPhoneMin
                        paymentMethod != PaymentMethod.COD && paymentRef.trim().length < 4 -> s.valPaymentRefRequired
                        else -> null
                    }
                    if (err != null) {
                        errorMsg = err
                    } else {
                        errorMsg = null
                        val confirmedBill = calculateBillTotals(
                            unitPrice = listing.displayPrice,
                            quantity = qtyVal,
                            discountAmount = listing.discountAmount * qtyVal,
                            gstRatePct = listing.gstRatePct
                        )
                        onConfirm(
                            name.trim(),
                            city.trim(),
                            address.trim(),
                            phone.trim(),
                            confirmedBill.quantity,
                            confirmedBill.discountAmount,
                            confirmedBill.gstRatePct,
                            paymentMethod,
                            paymentRef.trim().ifBlank { null },
                            note.trim().ifBlank { null }
                        )
                    }
                },
                enabled = !isBusy
            ) {
                Text(s.sendOrderBtn)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(s.cancel)
            }
        }
    )
}
