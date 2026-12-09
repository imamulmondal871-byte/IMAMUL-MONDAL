package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.GST_RATE_OPTIONS
import com.example.data.model.ListingStatus
import com.example.data.model.PhoneListing
import com.example.data.model.UiState
import com.example.data.model.formatSouthAsianPrice
import com.example.ui.components.ConditionPill
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ListingImage
import com.example.ui.components.ListingStatusBadge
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
import com.example.ui.theme.StatusPendingBg
import com.example.ui.theme.StatusPendingText
import com.example.ui.theme.StatusRejectedBg
import com.example.ui.theme.StatusRejectedText
import com.example.ui.theme.TextMutedSlate
import com.example.ui.theme.TextPrimaryWhite
import com.example.ui.theme.WarmAmberPrice

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SellerStudioScreen(
    sellerListingsState: UiState<List<PhoneListing>>,
    isBusy: Boolean,
    onBack: () -> Unit,
    onCreateNew: () -> Unit,
    onOpenInvoices: () -> Unit,
    onOpenListing: (String) -> Unit,
    onEditListing: (PhoneListing) -> Unit,
    onAdjustStock: (PhoneListing, Long) -> Unit,
    onUpdateStockAndPricing: (
        listingId: String,
        stockQty: Long,
        purchasePrice: Long,
        sellingPrice: Long,
        discountAmount: Long,
        gstRatePct: Long,
        lowStockThreshold: Long,
        onDone: () -> Unit
    ) -> Unit,
    onMarkSold: (String) -> Unit,
    onDeleteListing: (String) -> Unit
) {
    BackHandler { onBack() }
    val s = LocalStrings.current
    var pendingDeleteId by remember { mutableStateOf<String?>(null) }
    var stockEditListing by remember { mutableStateOf<PhoneListing?>(null) }

    Scaffold(
        containerColor = DeepBlackBackground,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(s.studioTitle, color = TextPrimaryWhite, fontWeight = FontWeight.Bold)
                        Text(s.studioSubtitle, style = MaterialTheme.typography.bodySmall, color = TextMutedSlate)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("studio_back_btn")) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = s.back,
                            tint = TextPrimaryWhite
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onOpenInvoices, modifier = Modifier.testTag("studio_invoices_btn")) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ReceiptLong,
                            contentDescription = s.invoicesTitle,
                            tint = MintBrandAccent
                        )
                    }
                    Button(
                        onClick = onCreateNew,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = OrangeSellFabBg,
                            contentColor = OrangeSellFabText
                        ),
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .testTag("studio_add_btn")
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Text(
                            text = s.studioSubmitPhoneBtn,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(start = 4.dp)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DeepBlackBackground)
            )
        }
    ) { padding ->
        when (sellerListingsState) {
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
                    EmptyStateCard(title = s.loadMarketError, subtitle = sellerListingsState.message)
                }
            }

            is UiState.Success -> {
                val list = sellerListingsState.data
                val liveCount = list.count { it.parsedStatus == ListingStatus.APPROVED }
                val pendingCount = list.count { it.parsedStatus == ListingStatus.PENDING }
                val rejectedCount = list.count { it.parsedStatus == ListingStatus.REJECTED }
                val soldCount = list.count { it.parsedStatus == ListingStatus.SOLD }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .testTag("studio_list"),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MetricBox(s.metricLive, liveCount, StatusApprovedText, Modifier.weight(1f))
                            MetricBox(s.metricPending, pendingCount, StatusPendingText, Modifier.weight(1f))
                            MetricBox(s.metricRejected, rejectedCount, StatusRejectedText, Modifier.weight(1f))
                            MetricBox(s.metricSold, soldCount, TextMutedSlate, Modifier.weight(1f))
                        }
                    }

                    if (list.isEmpty()) {
                        item {
                            EmptyStateCard(
                                title = s.studioEmptyTitle,
                                subtitle = s.studioEmptySub,
                                action = {
                                    Button(onClick = onCreateNew) {
                                        Text(s.studioSubmitPhoneBtn)
                                    }
                                }
                            )
                        }
                    } else {
                        items(items = list, key = { it.id }) { listing ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onOpenListing(listing.id) }
                                    .testTag("studio_card_${listing.id}"),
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
                                            }
                                            Text(
                                                text = listing.fullTitle,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = TextPrimaryWhite
                                            )
                                            if (listing.isDeadPhone && listing.parsedDamageType != null) {
                                                Text(
                                                    text = s.damageTypeLabel(listing.parsedDamageType!!),
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = MintBrandAccent
                                                )
                                            }
                                            Text(
                                                text = formatSouthAsianPrice(listing.netSellingPricePerUnit, listing.currency),
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = WarmAmberPrice
                                            )
                                        }
                                    }

                                    // Stock & Pricing Summary Strip
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = CardSlateElevated,
                                        border = BorderStroke(1.dp, DarkCardBorder)
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 10.dp, vertical = 8.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                                StatusPill(
                                                    label = when {
                                                        listing.isOutOfStock -> s.outOfStockBadge
                                                        listing.isLowStock -> s.lowStockBadge(listing.stockQty)
                                                        else -> s.inStockLabel(listing.stockQty)
                                                    },
                                                    bg = when {
                                                        listing.isOutOfStock -> StatusRejectedBg
                                                        listing.isLowStock -> StatusPendingBg
                                                        else -> StatusApprovedBg
                                                    },
                                                    fg = when {
                                                        listing.isOutOfStock -> StatusRejectedText
                                                        listing.isLowStock -> StatusPendingText
                                                        else -> StatusApprovedText
                                                    }
                                                )
                                                Text(
                                                    text = "${s.gstLabel}: ${listing.gstRatePct}% · ${s.discountLabel}: ${formatSouthAsianPrice(listing.discountAmount, listing.currency)}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = TextMutedSlate
                                                )
                                                if (listing.purchasePrice > 0L) {
                                                    Text(
                                                        text = "${s.profitMarginLabel}: ${formatSouthAsianPrice(listing.unitProfitMargin, listing.currency)}",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = StatusApprovedText
                                                    )
                                                }
                                            }
                                            if (listing.parsedStatus == ListingStatus.APPROVED) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    IconButton(
                                                        onClick = { onAdjustStock(listing, -1L) },
                                                        enabled = !isBusy && listing.stockQty > 0L,
                                                        modifier = Modifier.size(38.dp)
                                                    ) {
                                                        Icon(Icons.Filled.Remove, contentDescription = "-", tint = TextPrimaryWhite)
                                                    }
                                                    Text(
                                                        text = listing.stockQty.toString(),
                                                        style = MaterialTheme.typography.titleMedium,
                                                        fontWeight = FontWeight.Bold,
                                                        color = TextPrimaryWhite,
                                                        modifier = Modifier.padding(horizontal = 6.dp)
                                                    )
                                                    IconButton(
                                                        onClick = { onAdjustStock(listing, 1L) },
                                                        enabled = !isBusy,
                                                        modifier = Modifier.size(38.dp)
                                                    ) {
                                                        Icon(Icons.Filled.Add, contentDescription = "+", tint = MintBrandAccent)
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    val feedbackNote = listing.rejectionReason?.takeIf { it.isNotBlank() }
                                        ?: listing.inspectionNotes?.takeIf { it.isNotBlank() }
                                    if (feedbackNote != null) {
                                        Text(
                                            text = "${s.feedbackPrefix}: $feedbackNote",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = if (listing.parsedStatus == ListingStatus.REJECTED) StatusRejectedText else TextMutedSlate
                                        )
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        if (listing.parsedStatus == ListingStatus.APPROVED) {
                                            OutlinedButton(
                                                onClick = { stockEditListing = listing },
                                                enabled = !isBusy,
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Icon(Icons.Outlined.Inventory2, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Text(s.manageStockPricingBtn, modifier = Modifier.padding(start = 4.dp), maxLines = 1)
                                            }
                                            FilledTonalButton(
                                                onClick = { onMarkSold(listing.id) },
                                                enabled = !isBusy,
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Icon(Icons.Outlined.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Text(s.markSold, modifier = Modifier.padding(start = 4.dp), maxLines = 1)
                                            }
                                        } else {
                                            OutlinedButton(
                                                onClick = { onEditListing(listing) },
                                                enabled = !isBusy,
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Icon(Icons.Outlined.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Text(s.edit, modifier = Modifier.padding(start = 4.dp))
                                            }
                                        }
                                        IconButton(
                                            onClick = { pendingDeleteId = listing.id },
                                            enabled = !isBusy
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.DeleteOutline,
                                                contentDescription = s.delete,
                                                tint = MaterialTheme.colorScheme.error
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
    }

    if (stockEditListing != null) {
        val target = stockEditListing!!
        StockAndPricingDialog(
            listing = target,
            isBusy = isBusy,
            onDismiss = { stockEditListing = null },
            onSave = { stockQty, purchasePrice, sellingPrice, discountAmount, gstRatePct, lowStockThreshold ->
                onUpdateStockAndPricing(
                    target.id, stockQty, purchasePrice, sellingPrice,
                    discountAmount, gstRatePct, lowStockThreshold
                ) {
                    stockEditListing = null
                }
            }
        )
    }

    if (pendingDeleteId != null) {
        AlertDialog(
            onDismissRequest = { pendingDeleteId = null },
            title = { Text(s.delete) },
            text = { Text(s.sellerEmptyDeleteConfirm(s.appName)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        val id = pendingDeleteId!!
                        pendingDeleteId = null
                        onDeleteListing(id)
                    }
                ) {
                    Text(s.delete, color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteId = null }) {
                    Text(s.cancel)
                }
            }
        )
    }
}

private fun com.example.ui.i18n.AppStrings.sellerEmptyDeleteConfirm(appName: String): String =
    "$appName — ${this.delete}?"

@Composable
private fun MetricBox(
    label: String,
    count: Int,
    accent: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = CardSlateSurface,
        border = BorderStroke(1.dp, DarkCardBorder)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = accent
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = TextMutedSlate
            )
        }
    }
}

@Composable
private fun StockAndPricingDialog(
    listing: PhoneListing,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onSave: (
        stockQty: Long,
        purchasePrice: Long,
        sellingPrice: Long,
        discountAmount: Long,
        gstRatePct: Long,
        lowStockThreshold: Long
    ) -> Unit
) {
    val s = LocalStrings.current
    var stockText by remember { mutableStateOf(listing.stockQty.toString()) }
    var lowStockText by remember { mutableStateOf(listing.lowStockThreshold.toString()) }
    var purchaseText by remember { mutableStateOf(listing.purchasePrice.toString()) }
    var sellingText by remember { mutableStateOf(listing.displayPrice.toString()) }
    var discountText by remember { mutableStateOf(listing.discountAmount.toString()) }
    var gstRatePct by remember { mutableStateOf(listing.gstRatePct) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("${listing.fullTitle} — ${s.manageStockPricingBtn}", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = stockText,
                        onValueChange = { stockText = it.filter { ch -> ch.isDigit() }.take(5) },
                        label = { Text(s.stockQtyLabel) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = lowStockText,
                        onValueChange = { lowStockText = it.filter { ch -> ch.isDigit() }.take(4) },
                        label = { Text(s.lowStockAlertLabel) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = purchaseText,
                    onValueChange = { purchaseText = it.filter { ch -> ch.isDigit() } },
                    label = { Text(s.purchasePriceLabel(listing.currency, listing.parsedCurrency.symbol)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = sellingText,
                    onValueChange = { sellingText = it.filter { ch -> ch.isDigit() } },
                    label = { Text(s.sellingPriceLabel(listing.currency, listing.parsedCurrency.symbol)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = discountText,
                    onValueChange = { discountText = it.filter { ch -> ch.isDigit() } },
                    label = { Text(s.discountInputLabel(listing.parsedCurrency.symbol)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text(text = s.gstRateTitle, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    GST_RATE_OPTIONS.forEach { rate ->
                        FilterChip(
                            selected = gstRatePct == rate,
                            onClick = { gstRatePct = rate },
                            label = { Text("$rate%") },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                if (errorMsg != null) {
                    Text(text = errorMsg!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val st = stockText.toLongOrNull()
                    val low = lowStockText.toLongOrNull() ?: 2L
                    val buy = purchaseText.toLongOrNull() ?: 0L
                    val sell = sellingText.toLongOrNull()
                    val disc = discountText.toLongOrNull() ?: 0L
                    val err = when {
                        st == null || st !in 0L..10_000L -> s.valInvalidStock
                        sell == null || sell <= 0L -> s.valEnterPrice
                        disc > sell -> s.valInvalidDiscount
                        else -> null
                    }
                    if (err != null) {
                        errorMsg = err
                    } else {
                        errorMsg = null
                        onSave(st!!, buy, sell!!, disc, gstRatePct, low.coerceIn(0L, 1_000L))
                    }
                },
                enabled = !isBusy
            ) {
                Text(s.saveChanges)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(s.cancel) }
        }
    )
}
