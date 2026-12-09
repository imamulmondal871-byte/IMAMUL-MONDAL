package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PhoneAndroid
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
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.firebase.ImageUtils
import com.example.data.model.DeadDamageType
import com.example.data.model.GST_RATE_OPTIONS
import com.example.data.model.ImagePreset
import com.example.data.model.ListingCategory
import com.example.data.model.MarketCountry
import com.example.data.model.POPULAR_PHONE_BRANDS
import com.example.data.model.PhoneCondition
import com.example.data.model.PhoneListing
import com.example.data.model.UserProfile
import com.example.data.model.calculateBillTotals
import com.example.data.model.formatSouthAsianPrice
import com.example.ui.i18n.LocalStrings
import com.example.ui.theme.CardSlateElevated
import com.example.ui.theme.CardSlateSurface
import com.example.ui.theme.DarkCardBorder
import com.example.ui.theme.DeepBlackBackground
import com.example.ui.theme.MintBrandAccent
import com.example.ui.theme.OrangeSellFabBg
import com.example.ui.theme.OrangeSellFabText
import com.example.ui.theme.StatusApprovedText
import com.example.ui.theme.TextMutedSlate
import com.example.ui.theme.TextPrimaryWhite
import com.example.ui.theme.WarmAmberPrice
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubmitListingScreen(
    existingListing: PhoneListing?,
    userProfile: UserProfile,
    isBusy: Boolean,
    onBack: () -> Unit,
    onSubmit: (
        editingListingId: String?,
        sellerName: String,
        brand: String,
        model: String,
        condition: PhoneCondition,
        listingCategory: ListingCategory,
        damageType: DeadDamageType?,
        imei: String?,
        country: MarketCountry,
        price: Long,
        purchasePrice: Long,
        discountAmount: Long,
        gstRatePct: Long,
        stockQty: Long,
        lowStockThreshold: Long,
        storageGb: Long,
        ramGb: Long,
        color: String,
        city: String,
        batteryHealthPct: Long?,
        warrantyMonths: Long,
        boxIncluded: Boolean,
        negotiable: Boolean,
        description: String,
        imagePreset: ImagePreset,
        photosBase64: List<String>
    ) -> Unit
) {
    BackHandler { onBack() }

    val s = LocalStrings.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var category by remember(existingListing) {
        mutableStateOf(existingListing?.parsedCategory ?: ListingCategory.STANDARD)
    }
    var damageType by remember(existingListing) {
        mutableStateOf(existingListing?.parsedDamageType ?: DeadDamageType.COMPLETELY_DEAD)
    }
    var imei by remember(existingListing) { mutableStateOf(existingListing?.imei.orEmpty()) }
    var brand by remember(existingListing) { mutableStateOf(existingListing?.brand ?: "Apple") }
    var model by remember(existingListing) { mutableStateOf(existingListing?.model.orEmpty()) }
    var condition by remember(existingListing) {
        mutableStateOf(existingListing?.parsedCondition ?: PhoneCondition.USED)
    }
    var country by remember(existingListing, userProfile) {
        mutableStateOf(existingListing?.parsedCountry ?: userProfile.parsedCountry)
    }
    var priceText by remember(existingListing) {
        mutableStateOf(existingListing?.price?.toString().orEmpty())
    }
    var purchasePriceText by remember(existingListing) {
        mutableStateOf(existingListing?.purchasePrice?.toString() ?: "0")
    }
    var discountText by remember(existingListing) {
        mutableStateOf(existingListing?.discountAmount?.toString() ?: "0")
    }
    var gstRatePct by remember(existingListing) {
        mutableStateOf(existingListing?.gstRatePct ?: 18L)
    }
    var stockQtyText by remember(existingListing) {
        mutableStateOf(existingListing?.stockQty?.toString() ?: "1")
    }
    var lowStockText by remember(existingListing) {
        mutableStateOf(existingListing?.lowStockThreshold?.toString() ?: "2")
    }
    var storageText by remember(existingListing) {
        mutableStateOf(existingListing?.storageGb?.toString() ?: "128")
    }
    var ramText by remember(existingListing) {
        mutableStateOf(existingListing?.ramGb?.toString() ?: "8")
    }
    var color by remember(existingListing) {
        mutableStateOf(existingListing?.color ?: "Black")
    }
    var city by remember(existingListing, userProfile) {
        mutableStateOf(existingListing?.city ?: userProfile.city)
    }
    var batteryText by remember(existingListing) {
        mutableStateOf(existingListing?.batteryHealthPct?.toString().orEmpty())
    }
    var warrantyText by remember(existingListing) {
        mutableStateOf(existingListing?.warrantyMonths?.toString() ?: "0")
    }
    var boxIncluded by remember(existingListing) {
        mutableStateOf(existingListing?.boxIncluded ?: false)
    }
    var negotiable by remember(existingListing) {
        mutableStateOf(existingListing?.negotiable ?: true)
    }
    var description by remember(existingListing) {
        mutableStateOf(existingListing?.description.orEmpty())
    }
    var imagePreset by remember(existingListing) {
        mutableStateOf(existingListing?.parsedImagePreset ?: ImagePreset.FLAGSHIP)
    }
    var photosBase64 by remember(existingListing) {
        mutableStateOf(existingListing?.effectivePhotos ?: emptyList())
    }
    var isProcessingPhoto by remember { mutableStateOf(false) }
    var validationError by remember { mutableStateOf<String?>(null) }

    val multiPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(4)
    ) { uris ->
        if (uris.isNotEmpty()) {
            isProcessingPhoto = true
            validationError = null
            scope.launch {
                val newlyEncoded = mutableListOf<String>()
                for (uri in uris) {
                    val encoded = ImageUtils.encodeUriToBoundedBase64(context, uri)
                    if (!encoded.isNullOrBlank()) {
                        newlyEncoded.add(encoded)
                    }
                }
                isProcessingPhoto = false
                if (newlyEncoded.isEmpty()) {
                    validationError = s.photoProcessingError
                } else {
                    photosBase64 = (photosBase64 + newlyEncoded).distinct().take(4)
                }
            }
        }
    }

    Scaffold(
        containerColor = DeepBlackBackground,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (existingListing == null) s.submitTitleNew else s.submitTitleEdit,
                        color = TextPrimaryWhite,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("submit_back_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = s.back,
                            tint = TextPrimaryWhite
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DeepBlackBackground)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier.widthIn(max = 620.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 1. Listing Category: Standard vs Dead Phone Buy & Sell
                Text(
                    text = s.listingCategoryTitle,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimaryWhite
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CategoryOptionCard(
                        selected = category == ListingCategory.STANDARD,
                        title = s.standardCategoryTitle,
                        subtitle = s.standardCategorySub,
                        icon = Icons.Filled.PhoneAndroid,
                        onClick = { category = ListingCategory.STANDARD },
                        tag = "cat_standard",
                        modifier = Modifier.weight(1f)
                    )
                    CategoryOptionCard(
                        selected = category == ListingCategory.DEAD_PHONE,
                        title = s.deadCategoryTitle,
                        subtitle = s.deadCategorySub,
                        icon = Icons.Filled.Build,
                        onClick = {
                            category = ListingCategory.DEAD_PHONE
                            condition = PhoneCondition.USED
                        },
                        tag = "cat_dead_phone",
                        modifier = Modifier.weight(1f)
                    )
                }

                // 2. Dead Phone Damage Type & IMEI
                if (category == ListingCategory.DEAD_PHONE) {
                    Text(
                        text = s.damageTypeTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = WarmAmberPrice
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        DeadDamageType.entries.forEach { dmg ->
                            FilterChip(
                                selected = damageType == dmg,
                                onClick = { damageType = dmg },
                                label = { Text(s.damageTypeLabel(dmg)) },
                                modifier = Modifier.testTag("damage_chip_${dmg.name}")
                            )
                        }
                    }

                    OutlinedTextField(
                        value = imei,
                        onValueChange = { imei = it.filter { ch -> ch.isDigit() }.take(20) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("submit_imei_input"),
                        label = { Text(s.imeiLabel) },
                        supportingText = { Text(s.imeiHelper, color = TextMutedSlate) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                } else {
                    OutlinedTextField(
                        value = imei,
                        onValueChange = { imei = it.filter { ch -> ch.isDigit() }.take(20) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("submit_imei_optional_input"),
                        label = { Text("${s.imeiDisplayLabel} (${s.phoneOnly} / Optional)") },
                        supportingText = { Text(s.imeiHelper, color = TextMutedSlate) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                }

                // 3. Multiple Device Photos (up to 4)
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
                            text = s.devicePhotosTitle,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimaryWhite
                        )

                        if (photosBase64.isNotEmpty()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                photosBase64.forEachIndexed { index, b64 ->
                                    val bmp = remember(b64) { ImageUtils.decodeBase64ToImageBitmap(b64) }
                                    Box(
                                        modifier = Modifier
                                            .size(92.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(DeepBlackBackground)
                                    ) {
                                        if (bmp != null) {
                                            Image(
                                                bitmap = bmp,
                                                contentDescription = null,
                                                modifier = Modifier.fillMaxSize(),
                                                contentScale = ContentScale.Crop
                                            )
                                        }
                                        Surface(
                                            shape = CircleShape,
                                            color = DeepBlackBackground.copy(alpha = 0.85f),
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .padding(4.dp)
                                        ) {
                                            IconButton(
                                                onClick = {
                                                    photosBase64 = photosBase64.filterIndexed { i, _ -> i != index }
                                                },
                                                modifier = Modifier.size(26.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.Close,
                                                    contentDescription = s.delete,
                                                    tint = TextPrimaryWhite,
                                                    modifier = Modifier.size(15.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedButton(
                                onClick = {
                                    multiPhotoPicker.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                enabled = !isProcessingPhoto && photosBase64.size < 4,
                                modifier = Modifier.testTag("pick_photos_btn")
                            ) {
                                if (isProcessingPhoto) {
                                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                } else {
                                    Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null)
                                }
                                Text(
                                    text = s.addPhotosCount(photosBase64.size),
                                    modifier = Modifier.padding(start = 6.dp)
                                )
                            }

                            if (category == ListingCategory.STANDARD && photosBase64.isEmpty()) {
                                FilterChip(
                                    selected = imagePreset == ImagePreset.FLAGSHIP,
                                    onClick = { imagePreset = ImagePreset.FLAGSHIP },
                                    label = { Text(s.useStudioPreset) }
                                )
                            }
                        }
                    }
                }

                // 4. Market Country & Condition
                Text(
                    text = s.marketAndCondition,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimaryWhite
                )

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
                            label = { Text("${s.countryName(c)} (${c.currency.symbol})") },
                            modifier = Modifier.testTag("submit_country_${c.code}")
                        )
                    }
                }

                if (category == ListingCategory.STANDARD) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PhoneCondition.entries.forEach { cond ->
                            FilterChip(
                                selected = condition == cond,
                                onClick = { condition = cond },
                                label = { Text(s.conditionLabel(cond)) },
                                modifier = Modifier.testTag("submit_cond_${cond.name}")
                            )
                        }
                    }
                }

                // 5. Brand & Model
                Text(
                    text = s.brandTitle,
                    style = MaterialTheme.typography.titleSmall,
                    color = TextMutedSlate
                )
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
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("submit_brand_input"),
                    label = { Text(s.brandLabel) },
                    singleLine = true
                )

                OutlinedTextField(
                    value = model,
                    onValueChange = { model = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("submit_model_input"),
                    label = { Text(s.modelLabel) },
                    singleLine = true
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = purchasePriceText,
                        onValueChange = { purchasePriceText = it.filter { ch -> ch.isDigit() } },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("submit_purchase_price_input"),
                        label = { Text(s.purchasePriceLabel(country.currency.code, country.currency.symbol)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = priceText,
                        onValueChange = { priceText = it.filter { ch -> ch.isDigit() } },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("submit_price_input"),
                        label = { Text(s.sellingPriceLabel(country.currency.code, country.currency.symbol)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = discountText,
                        onValueChange = { discountText = it.filter { ch -> ch.isDigit() } },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("submit_discount_input"),
                        label = { Text(s.discountInputLabel(country.currency.symbol)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = stockQtyText,
                        onValueChange = { stockQtyText = it.filter { ch -> ch.isDigit() }.take(5) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("submit_stock_input"),
                        label = { Text(s.stockQtyLabel) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                }

                Text(
                    text = s.gstRateTitle,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimaryWhite
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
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

                val liveSell = priceText.toLongOrNull() ?: 0L
                val liveBuy = purchasePriceText.toLongOrNull() ?: 0L
                val liveDisc = discountText.toLongOrNull() ?: 0L
                if (liveSell > 0L) {
                    val previewBill = calculateBillTotals(liveSell, 1L, liveDisc, gstRatePct)
                    val margin = if (liveBuy > 0L) (previewBill.taxableAmount - liveBuy) else 0L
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
                                text = s.autoGstPreviewTitle,
                                style = MaterialTheme.typography.labelLarge,
                                color = MintBrandAccent,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${s.finalTotalLabel} (incl. $gstRatePct% GST): ${formatSouthAsianPrice(previewBill.finalTotal, country.currency.code)}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = WarmAmberPrice,
                                fontWeight = FontWeight.Bold
                            )
                            if (liveBuy > 0L) {
                                Text(
                                    text = "${s.profitMarginLabel}: ${formatSouthAsianPrice(margin, country.currency.code)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = StatusApprovedText
                                )
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = ramText,
                        onValueChange = { ramText = it.filter { ch -> ch.isDigit() } },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("submit_ram_input"),
                        label = { Text(s.ramLabel) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = storageText,
                        onValueChange = { storageText = it.filter { ch -> ch.isDigit() } },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("submit_storage_input"),
                        label = { Text(s.storageLabel) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = color,
                        onValueChange = { color = it },
                        modifier = Modifier.weight(1f),
                        label = { Text(s.colorLabel) },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = city,
                        onValueChange = { city = it },
                        modifier = Modifier.weight(1f),
                        label = { Text(s.sellerCityLabel(s.countryName(country))) },
                        singleLine = true
                    )
                }

                if (category == ListingCategory.STANDARD) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = batteryText,
                            onValueChange = { batteryText = it.filter { ch -> ch.isDigit() } },
                            modifier = Modifier.weight(1f),
                            label = { Text(s.batteryHealthLabel) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = warrantyText,
                            onValueChange = { warrantyText = it.filter { ch -> ch.isDigit() } },
                            modifier = Modifier.weight(1f),
                            label = { Text(s.warrantyLabel) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(s.boxSwitchLabel, color = TextPrimaryWhite, style = MaterialTheme.typography.bodyLarge)
                    Switch(checked = boxIncluded, onCheckedChange = { boxIncluded = it })
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(s.negotiableSwitchLabel, color = TextPrimaryWhite, style = MaterialTheme.typography.bodyLarge)
                    Switch(checked = negotiable, onCheckedChange = { negotiable = it })
                }

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("submit_description_input"),
                    label = {
                        Text(
                            if (category == ListingCategory.DEAD_PHONE) s.descriptionLabelDead
                            else s.descriptionLabelStandard
                        )
                    },
                    minLines = 3
                )

                if (validationError != null) {
                    Text(
                        text = validationError!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                Button(
                    onClick = {
                        val parsedPrice = priceText.toLongOrNull()
                        val parsedPurchase = purchasePriceText.toLongOrNull() ?: 0L
                        val parsedDiscount = discountText.toLongOrNull() ?: 0L
                        val parsedStock = stockQtyText.toLongOrNull() ?: 1L
                        val parsedLowStock = lowStockText.toLongOrNull() ?: 2L
                        val parsedRam = ramText.toLongOrNull()
                        val parsedStorage = storageText.toLongOrNull()
                        val parsedBattery = if (batteryText.isBlank()) null else batteryText.toLongOrNull()
                        val parsedWarranty = warrantyText.toLongOrNull() ?: 0L
                        val trimmedImei = imei.trim()

                        val err = when {
                            brand.isBlank() -> s.valEnterBrand
                            model.isBlank() -> s.valEnterModel
                            parsedPrice == null || parsedPrice <= 0L -> s.valEnterPrice
                            parsedDiscount > parsedPrice -> s.valInvalidDiscount
                            parsedStock !in 0L..10_000L -> s.valInvalidStock
                            parsedRam == null || parsedRam !in 1L..64L -> s.valRamRange
                            parsedStorage == null || parsedStorage !in 16L..2048L -> s.valStorageRange
                            color.isBlank() -> s.valEnterColor
                            city.isBlank() -> s.valEnterCity
                            parsedBattery != null && parsedBattery !in 1L..100L -> s.valBatteryRange
                            parsedWarranty !in 0L..60L -> s.valWarrantyRange
                            category == ListingCategory.DEAD_PHONE && trimmedImei.length !in 8..20 -> s.valImeiRequired
                            category == ListingCategory.DEAD_PHONE && photosBase64.isEmpty() -> s.valDeadPhotoRequired
                            description.trim().length < 10 -> s.valDescMinLength
                            else -> null
                        }
                        if (err != null) {
                            validationError = err
                            return@Button
                        }
                        validationError = null
                        onSubmit(
                            existingListing?.id,
                            userProfile.displayName.ifBlank { "Seller" },
                            brand.trim(),
                            model.trim(),
                            if (category == ListingCategory.DEAD_PHONE) PhoneCondition.USED else condition,
                            category,
                            if (category == ListingCategory.DEAD_PHONE) damageType else null,
                            trimmedImei.ifBlank { null },
                            country,
                            parsedPrice!!,
                            parsedPurchase,
                            parsedDiscount,
                            gstRatePct,
                            parsedStock,
                            parsedLowStock.coerceIn(0L, 1_000L),
                            parsedStorage!!,
                            parsedRam!!,
                            color.trim(),
                            city.trim(),
                            parsedBattery,
                            parsedWarranty,
                            boxIncluded,
                            negotiable,
                            description.trim(),
                            imagePreset,
                            photosBase64
                        )
                    },
                    enabled = !isBusy && !isProcessingPhoto,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = OrangeSellFabBg,
                        contentColor = OrangeSellFabText
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("submit_listing_btn")
                ) {
                    if (isBusy) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = OrangeSellFabText,
                            strokeWidth = 2.dp
                        )
                    } else {
                        val btnText = when {
                            existingListing != null -> s.updateAndResubmitBtn
                            category == ListingCategory.DEAD_PHONE -> s.submitForInspectionBtn
                            else -> s.submitForApprovalBtn
                        }
                        Text(text = btnText, fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun CategoryOptionCard(
    selected: Boolean,
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    tag: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .testTag(tag)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = CardSlateSurface),
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) MintBrandAccent else DarkCardBorder
        )
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) MintBrandAccent else TextMutedSlate
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = TextPrimaryWhite
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = TextMutedSlate
            )
        }
    }
}
