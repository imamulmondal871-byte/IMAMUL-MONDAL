package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.GST_RATE_OPTIONS
import com.example.data.model.InvoiceRecord
import com.example.data.model.ListingStatus
import com.example.data.model.MarketCountry
import com.example.data.model.POPULAR_PHONE_BRANDS
import com.example.data.model.PaymentMethod
import com.example.data.model.PaymentStatus
import com.example.data.model.PhoneListing
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.data.model.UserRole
import com.example.data.model.calculateBillTotals
import com.example.data.model.formatSouthAsianPrice
import com.example.data.pdf.InvoicePdfGenerator
import com.example.ui.components.EmptyStateCard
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
import com.example.ui.theme.StatusPendingBg
import com.example.ui.theme.StatusPendingText
import com.example.ui.theme.TextMutedSlate
import com.example.ui.theme.TextPrimaryWhite
import com.example.ui.theme.WarmAmberPrice
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InvoicesScreen(
    invoicesState: UiState<List<InvoiceRecord>>,
    inventoryListings: List<PhoneListing>,
    userProfile: UserProfile,
    activeRole: UserRole,
    currentUserId: String,
    isBusy: Boolean,
    onBack: () -> Unit,
    onCreateInvoice: (
        issuerName: String,
        shopName: String?,
        listing: PhoneListing?,
        brand: String,
        model: String,
        imei: String?,
        customerName: String,
        customerPhone: String,
        customerAddress: String?,
        country: MarketCountry,
        quantity: Long,
        purchasePrice: Long,
        unitPrice: Long,
        discountAmount: Long,
        gstRatePct: Long,
        paymentMethod: PaymentMethod,
        paymentStatus: PaymentStatus,
        paymentReference: String?,
        notes: String?,
        onCreated: (InvoiceRecord) -> Unit
    ) -> Unit,
    onDeleteInvoice: (String) -> Unit
) {
    BackHandler { onBack() }
    val s = LocalStrings.current

    var searchQuery by remember { mutableStateOf("") }
    var showCreateDialog by remember { mutableStateOf(false) }
    var previewInvoice by remember { mutableStateOf<InvoiceRecord?>(null) }
    var pendingDeleteId by remember { mutableStateOf<String?>(null) }

    val canCreateBill = activeRole == UserRole.SELLER || activeRole == UserRole.ADMIN

    Scaffold(
        containerColor = DeepBlackBackground,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = s.invoicesTitle,
                            color = TextPrimaryWhite,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = s.invoicesSubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMutedSlate,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("invoices_back_btn")) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = s.back,
                            tint = TextPrimaryWhite
                        )
                    }
                },
                actions = {
                    if (canCreateBill) {
                        Button(
                            onClick = { showCreateDialog = true },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = OrangeSellFabBg,
                                contentColor = OrangeSellFabText
                            ),
                            modifier = Modifier
                                .padding(end = 8.dp)
                                .testTag("create_invoice_btn")
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Text(
                                text = s.createBillBtn,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(start = 4.dp)
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DeepBlackBackground)
            )
        }
    ) { padding ->
        when (invoicesState) {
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
                    EmptyStateCard(title = s.invoicesTitle, subtitle = invoicesState.message)
                }
            }

            is UiState.Success -> {
                val q = searchQuery.trim().lowercase()
                val invoices = invoicesState.data.filter { inv ->
                    q.isEmpty() ||
                        inv.invoiceNumber.lowercase().contains(q) ||
                        inv.customerName.lowercase().contains(q) ||
                        inv.customerPhone.lowercase().contains(q) ||
                        inv.brand.lowercase().contains(q) ||
                        inv.model.lowercase().contains(q)
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                            .testTag("invoices_search_input"),
                        placeholder = { Text(s.searchInvoicesPlaceholder) },
                        leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp)
                    )

                    if (invoices.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp)
                        ) {
                            EmptyStateCard(
                                title = s.invoicesEmptyTitle,
                                subtitle = s.invoicesEmptySub,
                                action = if (canCreateBill) {
                                    {
                                        Button(
                                            onClick = { showCreateDialog = true },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = OrangeSellFabBg,
                                                contentColor = OrangeSellFabText
                                            )
                                        ) {
                                            Text(s.createBillBtn, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                } else null
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .testTag("invoices_list"),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(items = invoices, key = { it.id }) { inv ->
                                val isPaid = inv.parsedPaymentStatus == PaymentStatus.PAID ||
                                    inv.parsedPaymentStatus == PaymentStatus.REFUNDED
                                val isOwner = inv.issuerId == currentUserId || activeRole == UserRole.ADMIN
                                val dateStr = SimpleDateFormat("dd MMM yyyy", Locale.US)
                                    .format(inv.createdAt?.toDate() ?: Date())

                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { previewInvoice = inv }
                                        .testTag("invoice_card_${inv.id}"),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = CardSlateSurface),
                                    border = BorderStroke(1.dp, DarkCardBorder)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "#${inv.invoiceNumber}",
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold,
                                                color = MintBrandAccent
                                            )
                                            Row(
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                StatusPill(
                                                    label = s.paymentStatusLabel(inv.parsedPaymentStatus),
                                                    bg = if (isPaid) StatusApprovedBg else StatusPendingBg,
                                                    fg = if (isPaid) StatusApprovedText else StatusPendingText
                                                )
                                                RegionCurrencyPill(country = inv.parsedCountry)
                                            }
                                        }

                                        Text(
                                            text = "${inv.brand} ${inv.model} × ${inv.quantity}",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = TextPrimaryWhite
                                        )

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.Bottom
                                        ) {
                                            Text(
                                                text = formatSouthAsianPrice(inv.finalTotal, inv.currency),
                                                style = MaterialTheme.typography.titleLarge,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = WarmAmberPrice
                                            )
                                            Text(
                                                text = dateStr,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = TextMutedSlate
                                            )
                                        }

                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            SpecChip(icon = Icons.Outlined.Person, text = inv.customerName)
                                            SpecChip(icon = Icons.Outlined.Phone, text = inv.customerPhone)
                                        }

                                        Text(
                                            text = "${s.subtotalLabel}: ${formatSouthAsianPrice(inv.subtotal, inv.currency)} · " +
                                                "${s.discountLabel}: -${formatSouthAsianPrice(inv.discountAmount, inv.currency)} · " +
                                                "${s.gstLabel} (${inv.gstRatePct}%): +${formatSouthAsianPrice(inv.gstAmount, inv.currency)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextMutedSlate
                                        )

                                        if (isOwner && inv.profitMargin != 0L) {
                                            Text(
                                                text = "${s.profitMarginLabel}: ${formatSouthAsianPrice(inv.profitMargin, inv.currency)}",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = StatusApprovedText,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Button(
                                                onClick = { previewInvoice = inv },
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Icon(Icons.Filled.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Text(s.viewPdfBillBtn, modifier = Modifier.padding(start = 6.dp))
                                            }
                                            if (isOwner) {
                                                IconButton(
                                                    onClick = { pendingDeleteId = inv.id },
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
        }
    }

    if (showCreateDialog) {
        CreateInvoiceDialog(
            inventoryListings = inventoryListings.filter { it.parsedStatus == ListingStatus.APPROVED && it.stockQty > 0L },
            userProfile = userProfile,
            isBusy = isBusy,
            onDismiss = { showCreateDialog = false },
            onConfirm = { listing, brand, model, imei, custName, custPhone, custAddr, country, qty, buyPrice, unitPrice, discount, gstRate, payMethod, payStatus, payRef, notes ->
                onCreateInvoice(
                    userProfile.displayName.ifBlank { "Mobile Bazar" },
                    userProfile.shopName,
                    listing,
                    brand,
                    model,
                    imei,
                    custName,
                    custPhone,
                    custAddr,
                    country,
                    qty,
                    buyPrice,
                    unitPrice,
                    discount,
                    gstRate,
                    payMethod,
                    payStatus,
                    payRef,
                    notes
                ) { created ->
                    showCreateDialog = false
                    previewInvoice = created
                }
            }
        )
    }

    if (previewInvoice != null) {
        InvoicePreviewDialog(
            invoice = previewInvoice!!,
            onDismiss = { previewInvoice = null }
        )
    }

    if (pendingDeleteId != null) {
        AlertDialog(
            onDismissRequest = { pendingDeleteId = null },
            title = { Text(s.delete) },
            text = { Text("${s.invoiceLabel} — ${s.delete}?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        val id = pendingDeleteId!!
                        pendingDeleteId = null
                        onDeleteInvoice(id)
                    }
                ) {
                    Text(s.delete, color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteId = null }) { Text(s.cancel) }
            }
        )
    }
}

@Composable
private fun CreateInvoiceDialog(
    inventoryListings: List<PhoneListing>,
    userProfile: UserProfile,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (
        listing: PhoneListing?,
        brand: String,
        model: String,
        imei: String?,
        customerName: String,
        customerPhone: String,
        customerAddress: String?,
        country: MarketCountry,
        quantity: Long,
        purchasePrice: Long,
        unitPrice: Long,
        discountAmount: Long,
        gstRatePct: Long,
        paymentMethod: PaymentMethod,
        paymentStatus: PaymentStatus,
        paymentReference: String?,
        notes: String?
    ) -> Unit
) {
    val s = LocalStrings.current
    var selectedListing by remember { mutableStateOf<PhoneListing?>(null) }
    var country by remember { mutableStateOf(userProfile.parsedCountry) }
    var brand by remember { mutableStateOf("Apple") }
    var model by remember { mutableStateOf("") }
    var imei by remember { mutableStateOf("") }
    var purchasePriceText by remember { mutableStateOf("0") }
    var unitPriceText by remember { mutableStateOf("") }
    var qtyText by remember { mutableStateOf("1") }
    var discountText by remember { mutableStateOf("0") }
    var gstRatePct by remember { mutableStateOf(18L) }
    var customerName by remember { mutableStateOf("") }
    var customerPhone by remember { mutableStateOf("") }
    var customerAddress by remember { mutableStateOf("") }
    var paymentMethod by remember {
        mutableStateOf(if (country == MarketCountry.BD) PaymentMethod.BKASH else PaymentMethod.PHONEPE)
    }
    var paymentStatus by remember { mutableStateOf(PaymentStatus.PAID) }
    var paymentRef by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val parsedQty = (qtyText.toLongOrNull() ?: 1L).coerceIn(1L, 100L)
    val parsedUnit = unitPriceText.toLongOrNull() ?: 0L
    val parsedPurchase = purchasePriceText.toLongOrNull() ?: 0L
    val parsedDiscount = discountText.toLongOrNull() ?: 0L
    val bill = calculateBillTotals(parsedUnit, parsedQty, parsedDiscount, gstRatePct)
    val estProfit = if (parsedPurchase > 0L && parsedUnit > 0L) {
        (bill.subtotal - bill.discountAmount) - (parsedPurchase * parsedQty)
    } else 0L

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(s.createBillBtn, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (inventoryListings.isNotEmpty()) {
                    Text(
                        text = s.selectInventoryOptionalLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = MintBrandAccent,
                        fontWeight = FontWeight.Bold
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FilterChip(
                            selected = selectedListing == null,
                            onClick = { selectedListing = null },
                            label = { Text(s.manualEntryLabel) }
                        )
                        inventoryListings.forEach { item ->
                            FilterChip(
                                selected = selectedListing?.id == item.id,
                                onClick = {
                                    selectedListing = item
                                    brand = item.brand
                                    model = item.model
                                    imei = item.imei.orEmpty()
                                    country = item.parsedCountry
                                    purchasePriceText = item.purchasePrice.toString()
                                    unitPriceText = item.displayPrice.toString()
                                    discountText = item.discountAmount.toString()
                                    gstRatePct = item.gstRatePct
                                    qtyText = "1"
                                },
                                label = { Text("${item.brand} ${item.model} (${item.stockQty})") }
                            )
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MarketCountry.entries.forEach { c ->
                        FilterChip(
                            selected = country == c,
                            onClick = { country = c },
                            label = { Text("${s.countryName(c)} (${c.currency.symbol})") }
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    POPULAR_PHONE_BRANDS.forEach { b ->
                        FilterChip(
                            selected = brand.equals(b, ignoreCase = true),
                            onClick = { brand = b },
                            label = { Text(b) }
                        )
                    }
                }

                OutlinedTextField(
                    value = brand,
                    onValueChange = { brand = it },
                    label = { Text(s.brandLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("bill_brand_input")
                )
                OutlinedTextField(
                    value = model,
                    onValueChange = { model = it },
                    label = { Text(s.modelLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("bill_model_input")
                )
                OutlinedTextField(
                    value = imei,
                    onValueChange = { imei = it.filter { ch -> ch.isDigit() }.take(20) },
                    label = { Text("${s.imeiDisplayLabel} (${s.phoneOnly} / Optional)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = purchasePriceText,
                        onValueChange = { purchasePriceText = it.filter { ch -> ch.isDigit() } },
                        label = { Text(s.purchasePriceLabel(country.currency.code, country.currency.symbol)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = unitPriceText,
                        onValueChange = { unitPriceText = it.filter { ch -> ch.isDigit() } },
                        label = { Text(s.sellingPriceLabel(country.currency.code, country.currency.symbol)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f).testTag("bill_price_input")
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = qtyText,
                        onValueChange = { qtyText = it.filter { ch -> ch.isDigit() }.take(3) },
                        label = { Text(s.quantityLabel) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = discountText,
                        onValueChange = { discountText = it.filter { ch -> ch.isDigit() } },
                        label = { Text(s.discountInputLabel(country.currency.symbol)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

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

                // Live Auto GST Summary Card
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = CardSlateElevated,
                    border = BorderStroke(1.dp, DarkCardBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = s.autoGstPreviewTitle,
                            style = MaterialTheme.typography.labelLarge,
                            color = MintBrandAccent,
                            fontWeight = FontWeight.Bold
                        )
                        InvoiceSummaryRow(s.subtotalLabel, formatSouthAsianPrice(bill.subtotal, country.currency.code))
                        InvoiceSummaryRow(s.discountLabel, "- ${formatSouthAsianPrice(bill.discountAmount, country.currency.code)}")
                        InvoiceSummaryRow("${s.gstLabel} (${bill.gstRatePct}%)", "+ ${formatSouthAsianPrice(bill.gstAmount, country.currency.code)}")
                        HorizontalDivider(color = DarkCardBorder)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(s.finalTotalLabel, fontWeight = FontWeight.Bold, color = TextPrimaryWhite)
                            Text(
                                formatSouthAsianPrice(bill.finalTotal, country.currency.code),
                                fontWeight = FontWeight.ExtraBold,
                                color = WarmAmberPrice
                            )
                        }
                        if (estProfit != 0L) {
                            InvoiceSummaryRow(
                                s.profitMarginLabel,
                                formatSouthAsianPrice(estProfit, country.currency.code),
                                valueColor = StatusApprovedText
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = customerName,
                    onValueChange = { customerName = it },
                    label = { Text(s.customerNameLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("bill_customer_name_input")
                )
                OutlinedTextField(
                    value = customerPhone,
                    onValueChange = { customerPhone = it },
                    label = { Text(s.customerPhoneLabel) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("bill_customer_phone_input")
                )
                OutlinedTextField(
                    value = customerAddress,
                    onValueChange = { customerAddress = it },
                    label = { Text(s.customerAddressOptionalLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text(text = s.paymentMethodTitle, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    PaymentMethod.entries.forEach { method ->
                        FilterChip(
                            selected = paymentMethod == method,
                            onClick = { paymentMethod = method },
                            label = { Text(s.paymentMethodLabel(method), maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(PaymentStatus.PAID, PaymentStatus.PENDING).forEach { st ->
                        FilterChip(
                            selected = paymentStatus == st,
                            onClick = { paymentStatus = st },
                            label = { Text(s.paymentStatusLabel(st), maxLines = 1) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                if (paymentMethod != PaymentMethod.COD) {
                    OutlinedTextField(
                        value = paymentRef,
                        onValueChange = { paymentRef = it },
                        label = { Text(if (paymentMethod == PaymentMethod.BKASH) s.paymentRefLabelBkash else s.paymentRefLabelPhonePe) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text(s.billNotesOptionalLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                if (errorMsg != null) {
                    Text(text = errorMsg!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val unitVal = unitPriceText.toLongOrNull()
                    val qtyVal = qtyText.toLongOrNull() ?: 1L
                    val discVal = discountText.toLongOrNull() ?: 0L
                    val buyVal = purchasePriceText.toLongOrNull() ?: 0L

                    val err = when {
                        brand.isBlank() -> s.valEnterBrand
                        model.isBlank() -> s.valEnterModel
                        unitVal == null || unitVal <= 0L -> s.valEnterPrice
                        qtyVal !in 1L..100L -> s.valInvalidStock
                        discVal > unitVal * qtyVal -> s.valInvalidDiscount
                        customerName.isBlank() -> s.valNameRequired
                        customerPhone.trim().length < 6 -> s.valPhoneMin
                        else -> null
                    }
                    if (err != null) {
                        errorMsg = err
                    } else {
                        errorMsg = null
                        onConfirm(
                            selectedListing,
                            brand.trim(),
                            model.trim(),
                            imei.trim().ifBlank { null },
                            customerName.trim(),
                            customerPhone.trim(),
                            customerAddress.trim().ifBlank { null },
                            country,
                            qtyVal,
                            buyVal,
                            unitVal!!,
                            discVal,
                            gstRatePct,
                            paymentMethod,
                            paymentStatus,
                            paymentRef.trim().ifBlank { null },
                            notes.trim().ifBlank { null }
                        )
                    }
                },
                enabled = !isBusy,
                colors = ButtonDefaults.buttonColors(
                    containerColor = OrangeSellFabBg,
                    contentColor = OrangeSellFabText
                ),
                modifier = Modifier.testTag("confirm_create_bill_btn")
            ) {
                Text(s.createBillBtn, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(s.cancel) }
        }
    )
}

@Composable
fun InvoicePreviewDialog(
    invoice: InvoiceRecord,
    onDismiss: () -> Unit
) {
    val s = LocalStrings.current
    val context = LocalContext.current
    val dateStr = remember(invoice.createdAt) {
        SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.US)
            .format(invoice.createdAt?.toDate() ?: Date())
    }
    val taxable = (invoice.subtotal - invoice.discountAmount).coerceAtLeast(0L)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(
                    text = s.taxInvoiceHeader,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = MintBrandAccent
                )
                Text(
                    text = "#${invoice.invoiceNumber} · $dateStr",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMutedSlate
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = CardSlateElevated,
                    border = BorderStroke(1.dp, DarkCardBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = invoice.shopName?.takeIf { it.isNotBlank() } ?: s.appName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimaryWhite
                        )
                        Text(
                            text = "${s.sellerPrefix}: ${invoice.issuerName}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMutedSlate
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 4.dp),
                            color = DarkCardBorder
                        )
                        Text(
                            text = s.billToCustomerTitle,
                            style = MaterialTheme.typography.labelLarge,
                            color = MintBrandAccent,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${invoice.customerName} (${invoice.customerPhone})",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = TextPrimaryWhite
                        )
                        if (!invoice.customerAddress.isNullOrBlank()) {
                            Text(
                                text = invoice.customerAddress,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMutedSlate
                            )
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = CardSlateSurface,
                    border = BorderStroke(1.dp, DarkCardBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "${invoice.brand} ${invoice.model}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimaryWhite
                        )
                        if (!invoice.imei.isNullOrBlank()) {
                            Text(
                                text = "${s.imeiDisplayLabel}: ${invoice.imei}",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMutedSlate
                            )
                        }
                        InvoiceSummaryRow(
                            "${s.qtyShortLabel}: ${invoice.quantity} × ${formatSouthAsianPrice(invoice.unitPrice, invoice.currency)}",
                            formatSouthAsianPrice(invoice.subtotal, invoice.currency)
                        )
                        InvoiceSummaryRow(
                            s.discountLabel,
                            "- ${formatSouthAsianPrice(invoice.discountAmount, invoice.currency)}"
                        )
                        InvoiceSummaryRow(
                            s.taxableAmountLabel,
                            formatSouthAsianPrice(taxable, invoice.currency)
                        )
                        InvoiceSummaryRow(
                            "${s.gstLabel} (${invoice.gstRatePct}%)",
                            "+ ${formatSouthAsianPrice(invoice.gstAmount, invoice.currency)}"
                        )
                        HorizontalDivider(color = DarkCardBorder)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = s.finalTotalLabel,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimaryWhite
                            )
                            Text(
                                text = formatSouthAsianPrice(invoice.finalTotal, invoice.currency),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = WarmAmberPrice
                            )
                        }
                    }
                }

                Text(
                    text = "${s.paymentMethodLabel(invoice.parsedPaymentMethod)} · ${s.paymentStatusLabel(invoice.parsedPaymentStatus)}" +
                        (invoice.paymentReference?.takeIf { it.isNotBlank() }?.let { " ($it)" } ?: ""),
                    style = MaterialTheme.typography.bodySmall,
                    color = MintBrandAccent
                )
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = {
                        val res = InvoicePdfGenerator.openOrSharePdf(
                            context = context,
                            invoice = invoice,
                            strings = s,
                            shareDirectly = false
                        )
                        if (res.isFailure) {
                            Toast.makeText(context, res.exceptionOrNull()?.localizedMessage ?: "PDF error", Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier.height(48.dp)
                ) {
                    Icon(Icons.Filled.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                    Text(s.openInvoicePdf, modifier = Modifier.padding(start = 4.dp))
                }
                Button(
                    onClick = {
                        val res = InvoicePdfGenerator.openOrSharePdf(
                            context = context,
                            invoice = invoice,
                            strings = s,
                            shareDirectly = true
                        )
                        if (res.isFailure) {
                            Toast.makeText(context, res.exceptionOrNull()?.localizedMessage ?: "PDF error", Toast.LENGTH_SHORT).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = OrangeSellFabBg,
                        contentColor = OrangeSellFabText
                    ),
                    modifier = Modifier.height(48.dp)
                ) {
                    Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Text(s.shareInvoicePdf, modifier = Modifier.padding(start = 4.dp))
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(s.close) }
        }
    )
}

@Composable
private fun InvoiceSummaryRow(
    label: String,
    value: String,
    valueColor: androidx.compose.ui.graphics.Color = TextPrimaryWhite
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodySmall, color = TextMutedSlate)
        Text(text = value, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, color = valueColor)
    }
}
