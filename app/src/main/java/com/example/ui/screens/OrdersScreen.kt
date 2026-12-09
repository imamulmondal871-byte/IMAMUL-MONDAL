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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Payment
import androidx.compose.material.icons.outlined.Receipt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.InvoiceRecord
import com.example.data.model.MarketplaceOrder
import com.example.data.model.OrderStatus
import com.example.data.model.PaymentStatus
import com.example.data.model.UiState
import com.example.data.model.UserRole
import com.example.data.model.formatSouthAsianPrice
import com.example.data.pdf.InvoicePdfGenerator
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.OrderStatusBadge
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrdersScreen(
    role: UserRole,
    ordersState: UiState<List<MarketplaceOrder>>,
    currentUserId: String,
    isBusy: Boolean,
    onBack: () -> Unit,
    onOpenInvoices: () -> Unit,
    onOpenListing: (String) -> Unit,
    onUpdateOrderStatus: (String, OrderStatus, String?) -> Unit,
    onRequestReturn: (String, String) -> Unit,
    onIssueRefund: (String, Long, String) -> Unit
) {
    BackHandler { onBack() }
    val s = LocalStrings.current

    var shippingOrder by remember { mutableStateOf<MarketplaceOrder?>(null) }
    var trackingText by remember { mutableStateOf("") }
    var returningOrder by remember { mutableStateOf<MarketplaceOrder?>(null) }
    var returnReason by remember { mutableStateOf("") }
    var refundingOrder by remember { mutableStateOf<MarketplaceOrder?>(null) }
    var refundAmountText by remember { mutableStateOf("") }
    var refundNote by remember { mutableStateOf("") }
    var previewInvoice by remember { mutableStateOf<InvoiceRecord?>(null) }

    val titleText = when (role) {
        UserRole.BUYER -> s.ordersBuyerTitle
        UserRole.SELLER -> s.ordersSellerTitle
        UserRole.ADMIN -> s.ordersAdminTitle
    }
    val subText = when (role) {
        UserRole.BUYER -> s.ordersBuyerSub
        UserRole.SELLER -> s.ordersSellerSub
        UserRole.ADMIN -> s.ordersAdminSub
    }

    Scaffold(
        containerColor = DeepBlackBackground,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(titleText, color = TextPrimaryWhite, fontWeight = FontWeight.Bold)
                        Text(subText, style = MaterialTheme.typography.bodySmall, color = TextMutedSlate)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("orders_back_btn")) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = s.back,
                            tint = TextPrimaryWhite
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onOpenInvoices, modifier = Modifier.testTag("orders_invoices_btn")) {
                        Icon(
                            imageVector = Icons.Outlined.Receipt,
                            contentDescription = s.invoicesTitle,
                            tint = MintBrandAccent
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DeepBlackBackground)
            )
        }
    ) { padding ->
        when (ordersState) {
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
                    EmptyStateCard(title = s.ordersLoadError, subtitle = ordersState.message)
                }
            }

            is UiState.Success -> {
                val orders = ordersState.data
                if (orders.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(padding)
                            .padding(16.dp)
                    ) {
                        val emptySub = when (role) {
                            UserRole.BUYER -> s.ordersEmptyBuyerSub
                            UserRole.SELLER -> s.ordersEmptySellerSub
                            UserRole.ADMIN -> s.ordersEmptyAdminSub
                        }
                        EmptyStateCard(title = s.ordersEmptyTitle, subtitle = emptySub)
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(padding)
                            .testTag("orders_list"),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(items = orders, key = { it.id }) { order ->
                            val isBuyer = order.buyerId == currentUserId
                            val isSeller = order.sellerId == currentUserId
                            val payPaid = order.parsedPaymentStatus == PaymentStatus.PAID ||
                                order.parsedPaymentStatus == PaymentStatus.REFUNDED

                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onOpenListing(order.listingId) }
                                    .testTag("order_card_${order.id}"),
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
                                        OrderStatusBadge(status = order.parsedStatus)
                                        RegionCurrencyPill(country = order.parsedCountry)
                                    }

                                    Text(
                                        text = if (order.quantity > 1L) "${order.listingTitle} × ${order.quantity}" else order.listingTitle,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimaryWhite
                                    )

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = formatSouthAsianPrice(order.effectiveFinalTotal, order.currency),
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = WarmAmberPrice
                                        )
                                        OutlinedButton(
                                            onClick = { previewInvoice = InvoicePdfGenerator.fromOrder(order) },
                                            modifier = Modifier.testTag("order_pdf_btn_${order.id}")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.PictureAsPdf,
                                                contentDescription = null,
                                                tint = MintBrandAccent
                                            )
                                            Text(s.viewPdfBillBtn, modifier = Modifier.padding(start = 6.dp))
                                        }
                                    }

                                    if (order.gstRatePct > 0L || order.discountAmount > 0L) {
                                        Text(
                                            text = buildString {
                                                append("${s.qtyShortLabel}: ${order.quantity}")
                                                if (order.discountAmount > 0L) {
                                                    append(" · ${s.discountLabel}: -${formatSouthAsianPrice(order.discountAmount, order.currency)}")
                                                }
                                                if (order.gstRatePct > 0L) {
                                                    append(" · ${s.gstLabel} (${order.gstRatePct}%): +${formatSouthAsianPrice(order.gstAmount, order.currency)}")
                                                }
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TextMutedSlate
                                        )
                                    }

                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        StatusPill(
                                            label = s.paymentMethodLabel(order.parsedPaymentMethod),
                                            bg = CardSlateElevated,
                                            fg = MintBrandAccent
                                        )
                                        StatusPill(
                                            label = s.paymentStatusLabel(order.parsedPaymentStatus),
                                            bg = if (payPaid) StatusApprovedBg else StatusPendingBg,
                                            fg = if (payPaid) StatusApprovedText else StatusPendingText
                                        )
                                    }

                                    if (!order.paymentReference.isNullOrBlank()) {
                                        SpecChip(
                                            icon = Icons.Outlined.Payment,
                                            text = "${s.paymentRefPrefix}: ${order.paymentReference}"
                                        )
                                    }

                                    SpecChip(
                                        icon = Icons.Outlined.LocationOn,
                                        text = buildString {
                                            append(order.deliveryCity)
                                            if (!order.deliveryAddress.isNullOrBlank()) {
                                                append(" · ${order.deliveryAddress}")
                                            }
                                            append(" · ${order.contactPhone}")
                                        }
                                    )

                                    Text(
                                        text = "${s.buyerPrefix}: ${order.buyerName} · ${s.sellerPrefix}: ${order.sellerName}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextMutedSlate
                                    )

                                    if (!order.trackingNote.isNullOrBlank()) {
                                        SpecChip(
                                            icon = Icons.Outlined.LocalShipping,
                                            text = "${s.trackingPrefix}: ${order.trackingNote}"
                                        )
                                    }

                                    if (!order.returnReason.isNullOrBlank()) {
                                        Text(
                                            text = "${s.returnReasonPrefix}: ${order.returnReason}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = WarmAmberPrice
                                        )
                                    }

                                    if (order.refundAmount != null && order.refundAmount > 0L) {
                                        Text(
                                            text = "${s.refundPrefix}: ${formatSouthAsianPrice(order.refundAmount, order.currency)} (${order.refundNote.orEmpty()})",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = StatusApprovedText
                                        )
                                    }

                                    // Seller / Buyer / Admin Workflow Buttons
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        if (isSeller && order.parsedStatus == OrderStatus.REQUESTED) {
                                            Button(
                                                onClick = { onUpdateOrderStatus(order.id, OrderStatus.CONFIRMED, null) },
                                                enabled = !isBusy,
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Text(s.orderConfirmBtn)
                                            }
                                        }

                                        if (isSeller && (order.parsedStatus == OrderStatus.CONFIRMED || order.parsedStatus == OrderStatus.REQUESTED)) {
                                            FilledTonalButton(
                                                onClick = {
                                                    trackingText = ""
                                                    shippingOrder = order
                                                },
                                                enabled = !isBusy,
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Text(s.orderShipBtn)
                                            }
                                        }

                                        if (isBuyer && order.parsedStatus == OrderStatus.SHIPPED) {
                                            Button(
                                                onClick = { onUpdateOrderStatus(order.id, OrderStatus.DELIVERED, null) },
                                                enabled = !isBusy,
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Text(s.orderMarkDeliveredBtn)
                                            }
                                        }

                                        if (isBuyer && (order.parsedStatus == OrderStatus.DELIVERED || order.parsedStatus == OrderStatus.COMPLETED)) {
                                            OutlinedButton(
                                                onClick = {
                                                    returnReason = ""
                                                    returningOrder = order
                                                },
                                                enabled = !isBusy,
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Text(s.orderRequestReturnBtn)
                                            }
                                        }

                                        if (isSeller && order.parsedStatus == OrderStatus.RETURN_REQUESTED) {
                                            FilledTonalButton(
                                                onClick = { onUpdateOrderStatus(order.id, OrderStatus.RETURN_APPROVED, null) },
                                                enabled = !isBusy,
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Text(s.orderApproveReturnBtn)
                                            }
                                        }

                                        if ((isSeller || role == UserRole.ADMIN) &&
                                            (order.parsedStatus == OrderStatus.RETURN_REQUESTED || order.parsedStatus == OrderStatus.RETURN_APPROVED)
                                        ) {
                                            Button(
                                                onClick = {
                                                    refundAmountText = order.price.toString()
                                                    refundNote = ""
                                                    refundingOrder = order
                                                },
                                                enabled = !isBusy,
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Text(s.orderIssueRefundBtn)
                                            }
                                        }

                                        if ((isBuyer || isSeller || role == UserRole.ADMIN) &&
                                            (order.parsedStatus == OrderStatus.REQUESTED || order.parsedStatus == OrderStatus.CONFIRMED)
                                        ) {
                                            TextButton(
                                                onClick = { onUpdateOrderStatus(order.id, OrderStatus.CANCELLED, null) },
                                                enabled = !isBusy
                                            ) {
                                                Text(
                                                    text = if (role == UserRole.ADMIN && !isBuyer && !isSeller) s.orderAdminCancelBtn else s.orderCancelBtn,
                                                    color = MaterialTheme.colorScheme.error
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

    if (shippingOrder != null) {
        val target = shippingOrder!!
        AlertDialog(
            onDismissRequest = { shippingOrder = null },
            title = { Text(s.shipDialogTitle) },
            text = {
                OutlinedTextField(
                    value = trackingText,
                    onValueChange = { trackingText = it },
                    label = { Text(s.trackingNumberLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (trackingText.isNotBlank()) {
                            onUpdateOrderStatus(target.id, OrderStatus.SHIPPED, trackingText.trim())
                            shippingOrder = null
                        }
                    },
                    enabled = trackingText.isNotBlank() && !isBusy
                ) {
                    Text(s.orderShipBtn)
                }
            },
            dismissButton = {
                TextButton(onClick = { shippingOrder = null }) { Text(s.cancel) }
            }
        )
    }

    if (returningOrder != null) {
        val target = returningOrder!!
        AlertDialog(
            onDismissRequest = { returningOrder = null },
            title = { Text(s.returnDialogTitle) },
            text = {
                OutlinedTextField(
                    value = returnReason,
                    onValueChange = { returnReason = it },
                    label = { Text(s.returnReasonLabel) },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (returnReason.isNotBlank()) {
                            onRequestReturn(target.id, returnReason.trim())
                            returningOrder = null
                        }
                    },
                    enabled = returnReason.isNotBlank() && !isBusy
                ) {
                    Text(s.submit)
                }
            },
            dismissButton = {
                TextButton(onClick = { returningOrder = null }) { Text(s.cancel) }
            }
        )
    }

    if (refundingOrder != null) {
        val target = refundingOrder!!
        AlertDialog(
            onDismissRequest = { refundingOrder = null },
            title = { Text(s.refundDialogTitle) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = refundAmountText,
                        onValueChange = { refundAmountText = it.filter { ch -> ch.isDigit() } },
                        label = { Text(s.refundAmountLabel) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = refundNote,
                        onValueChange = { refundNote = it },
                        label = { Text(s.refundNoteLabel) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val amt = refundAmountText.toLongOrNull() ?: 0L
                        if (amt > 0L && refundNote.isNotBlank()) {
                            onIssueRefund(target.id, amt, refundNote.trim())
                            refundingOrder = null
                        }
                    },
                    enabled = (refundAmountText.toLongOrNull() ?: 0L) > 0L && refundNote.isNotBlank() && !isBusy,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = OrangeSellFabBg,
                        contentColor = OrangeSellFabText
                    )
                ) {
                    Text(s.orderIssueRefundBtn)
                }
            },
            dismissButton = {
                TextButton(onClick = { refundingOrder = null }) { Text(s.cancel) }
            }
        )
    }

    if (previewInvoice != null) {
        InvoicePreviewDialog(
            invoice = previewInvoice!!,
            onDismiss = { previewInvoice = null }
        )
    }
}
