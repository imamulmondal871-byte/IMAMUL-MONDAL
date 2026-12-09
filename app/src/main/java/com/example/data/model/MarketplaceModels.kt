package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

const val BOOTSTRAPPED_ADMIN_EMAIL = "imamulmondal871@gmail.com"

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

/**
 * Mobile Bazar supports strictly two languages: Bengali (default) and English.
 */
enum class AppLanguage(val code: String, val nativeName: String) {
    BN("BN", "বাংলা"),
    EN("EN", "English");

    companion object {
        fun fromRaw(raw: String?): AppLanguage =
            entries.firstOrNull { it.code.equals(raw, ignoreCase = true) } ?: BN
    }
}

enum class UserRole(val title: String, val subtitle: String) {
    BUYER("Buyer", "Browse verified phones, save favorites & request purchases"),
    SELLER("Seller", "List new, used & dead phones, track orders & shipping"),
    ADMIN("Admin", "Inspect phones, verify IMEI/ownership, run AI pricing & approve");

    companion object {
        fun fromRaw(raw: String?): UserRole =
            entries.firstOrNull { it.name == raw } ?: BUYER
    }
}

enum class MarketCurrency(val code: String, val symbol: String, val displayName: String) {
    BDT("BDT", "৳", "Bangladeshi Taka (৳)"),
    INR("INR", "₹", "Indian Rupee (₹)");

    companion object {
        fun fromRaw(raw: String?): MarketCurrency =
            entries.firstOrNull { it.name == raw } ?: BDT
    }
}

enum class MarketCountry(
    val code: String,
    val displayName: String,
    val shortTag: String,
    val currency: MarketCurrency,
    val cities: List<String>
) {
    BD(
        code = "BD",
        displayName = "Bangladesh",
        shortTag = "BD",
        currency = MarketCurrency.BDT,
        cities = listOf("Dhaka", "Chattogram", "Sylhet", "Rajshahi", "Khulna", "Cumilla", "Gazipur", "Narayanganj", "Rangpur", "Barishal")
    ),
    IN(
        code = "IN",
        displayName = "India",
        shortTag = "IN",
        currency = MarketCurrency.INR,
        cities = listOf("Kolkata", "Mumbai", "Delhi", "Bengaluru", "Hyderabad", "Chennai", "Pune", "Ahmedabad", "Jaipur", "Lucknow")
    );

    companion object {
        fun fromRaw(raw: String?): MarketCountry =
            entries.firstOrNull { it.name == raw } ?: BD
    }
}

enum class PhoneCondition(val label: String) {
    NEW("Brand New"),
    USED("Pre-Owned");

    companion object {
        fun fromRaw(raw: String?): PhoneCondition =
            entries.firstOrNull { it.name == raw } ?: USED
    }
}

enum class ListingCategory {
    STANDARD,
    DEAD_PHONE;

    companion object {
        fun fromRaw(raw: String?): ListingCategory =
            entries.firstOrNull { it.name == raw } ?: STANDARD
    }
}

enum class DeadDamageType {
    COMPLETELY_DEAD,
    MOTHERBOARD_FAULT,
    DISPLAY_BROKEN,
    WATER_DAMAGED,
    CHARGING_FAULT,
    PARTS_ONLY;

    companion object {
        fun fromRaw(raw: String?): DeadDamageType =
            entries.firstOrNull { it.name == raw } ?: COMPLETELY_DEAD
    }
}

enum class ListingStatus(val label: String) {
    PENDING("Pending Inspection"),
    APPROVED("Live Approved"),
    REJECTED("Needs Changes"),
    SOLD("Sold");

    companion object {
        fun fromRaw(raw: String?): ListingStatus =
            entries.firstOrNull { it.name == raw } ?: PENDING
    }
}

enum class PaymentMethod {
    BKASH,
    PHONEPE,
    COD;

    companion object {
        fun fromRaw(raw: String?): PaymentMethod =
            entries.firstOrNull { it.name == raw } ?: COD
    }
}

enum class PaymentStatus {
    PENDING,
    PAID,
    REFUND_PENDING,
    REFUNDED;

    companion object {
        fun fromRaw(raw: String?): PaymentStatus =
            entries.firstOrNull { it.name == raw } ?: PENDING
    }
}

enum class OrderStatus(val label: String) {
    REQUESTED("Requested"),
    CONFIRMED("Confirmed"),
    SHIPPED("Shipped"),
    DELIVERED("Delivered"),
    COMPLETED("Completed"),
    CANCELLED("Cancelled"),
    RETURN_REQUESTED("Return Requested"),
    RETURN_APPROVED("Return Approved"),
    REFUNDED("Refunded");

    companion object {
        fun fromRaw(raw: String?): OrderStatus =
            entries.firstOrNull { it.name == raw } ?: REQUESTED
    }
}

enum class ImagePreset(val label: String) {
    FLAGSHIP("Flagship Pro"),
    MIDRANGE("Modern Sleek");

    companion object {
        fun fromRaw(raw: String?): ImagePreset =
            entries.firstOrNull { it.name == raw } ?: FLAGSHIP
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String? = null,
    val phoneNumber: String? = null,
    val role: String = UserRole.BUYER.name,
    val country: String = MarketCountry.BD.code,
    val currency: String = MarketCurrency.BDT.code,
    val city: String = "Dhaka",
    val shopName: String? = null,
    val preferredLanguage: String = AppLanguage.BN.code,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val parsedRole: UserRole get() = UserRole.fromRaw(role)
    val parsedCountry: MarketCountry get() = MarketCountry.fromRaw(country)
    val parsedCurrency: MarketCurrency get() = MarketCurrency.fromRaw(currency)
    val parsedLanguage: AppLanguage get() = AppLanguage.fromRaw(preferredLanguage)
}

@Keep
@IgnoreExtraProperties
data class PhoneListing(
    @DocumentId val id: String = "",
    val sellerId: String = "",
    val sellerName: String = "",
    val brand: String = "",
    val model: String = "",
    val condition: String = PhoneCondition.USED.name,
    val listingCategory: String = ListingCategory.STANDARD.name,
    val damageType: String? = null,
    val imei: String? = null,
    val country: String = MarketCountry.BD.code,
    val currency: String = MarketCurrency.BDT.code,
    val price: Long = 0L,
    val purchasePrice: Long = 0L,
    val discountAmount: Long = 0L,
    val gstRatePct: Long = 18L,
    val stockQty: Long = 1L,
    val lowStockThreshold: Long = 2L,
    val storageGb: Long = 128L,
    val ramGb: Long = 8L,
    val color: String = "",
    val city: String = "",
    val batteryHealthPct: Long? = null,
    val warrantyMonths: Long = 0L,
    val boxIncluded: Boolean = false,
    val negotiable: Boolean = false,
    val description: String = "",
    val imagePreset: String = ImagePreset.FLAGSHIP.name,
    val thumbnailBase64: String? = null,
    val photosBase64: List<String> = emptyList(),
    val featured: Boolean = false,
    val status: String = ListingStatus.PENDING.name,
    val physicalReceived: Boolean = false,
    val ownershipVerified: Boolean = false,
    val imeiVerified: Boolean = false,
    val inspectionNotes: String? = null,
    val geminiSuggestedPrice: Long? = null,
    val geminiPriceNote: String? = null,
    val chatgptSuggestedPrice: Long? = null,
    val chatgptPriceNote: String? = null,
    val adminApprovedPrice: Long? = null,
    val rejectionReason: String? = null,
    val reviewedBy: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val parsedCondition: PhoneCondition get() = PhoneCondition.fromRaw(condition)
    val parsedCategory: ListingCategory get() = ListingCategory.fromRaw(listingCategory)
    val isDeadPhone: Boolean get() = parsedCategory == ListingCategory.DEAD_PHONE
    val parsedDamageType: DeadDamageType? get() = damageType?.let { DeadDamageType.fromRaw(it) }
    val parsedCountry: MarketCountry get() = MarketCountry.fromRaw(country)
    val parsedCurrency: MarketCurrency get() = MarketCurrency.fromRaw(currency)
    val parsedStatus: ListingStatus get() = ListingStatus.fromRaw(status)
    val parsedImagePreset: ImagePreset get() = ImagePreset.fromRaw(imagePreset)
    val fullTitle: String get() = "$brand $model".trim()
    val showFeaturedLabel: Boolean get() = featured || (parsedStatus == ListingStatus.APPROVED && parsedImagePreset == ImagePreset.FLAGSHIP)

    val effectivePhotos: List<String>
        get() = buildList {
            if (!thumbnailBase64.isNullOrBlank()) add(thumbnailBase64)
            photosBase64.forEach { photo ->
                if (photo.isNotBlank() && photo !in this) add(photo)
            }
        }.take(4)

    val primaryThumbnail: String?
        get() = thumbnailBase64?.takeIf { it.isNotBlank() } ?: photosBase64.firstOrNull { it.isNotBlank() }

    val displayPrice: Long
        get() = adminApprovedPrice?.takeIf { it > 0L } ?: price

    val netSellingPricePerUnit: Long
        get() = (displayPrice - discountAmount.coerceIn(0L, displayPrice)).coerceAtLeast(1L)

    val unitProfitMargin: Long
        get() = if (purchasePrice > 0L) netSellingPricePerUnit - purchasePrice else 0L

    val isOutOfStock: Boolean
        get() = stockQty <= 0L || parsedStatus == ListingStatus.SOLD

    val isLowStock: Boolean
        get() = stockQty in 1L..lowStockThreshold.coerceAtLeast(1L) && parsedStatus == ListingStatus.APPROVED
}

@Keep
@IgnoreExtraProperties
data class WishlistItem(
    @DocumentId val id: String = "",
    val listingId: String = "",
    val brand: String = "",
    val model: String = "",
    val price: Long = 0L,
    val currency: String = MarketCurrency.BDT.code,
    val country: String = MarketCountry.BD.code,
    val condition: String = PhoneCondition.USED.name,
    val listingCategory: String = ListingCategory.STANDARD.name,
    val imagePreset: String = ImagePreset.FLAGSHIP.name,
    val thumbnailBase64: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    val parsedCountry: MarketCountry get() = MarketCountry.fromRaw(country)
    val parsedCondition: PhoneCondition get() = PhoneCondition.fromRaw(condition)
    val parsedCategory: ListingCategory get() = ListingCategory.fromRaw(listingCategory)
    val parsedImagePreset: ImagePreset get() = ImagePreset.fromRaw(imagePreset)
    val fullTitle: String get() = "$brand $model".trim()
}

@Keep
@IgnoreExtraProperties
data class MarketplaceOrder(
    @DocumentId val id: String = "",
    val listingId: String = "",
    val listingTitle: String = "",
    val listingCategory: String = ListingCategory.STANDARD.name,
    val buyerId: String = "",
    val buyerName: String = "",
    val sellerId: String = "",
    val sellerName: String = "",
    val price: Long = 0L,
    val quantity: Long = 1L,
    val unitPrice: Long = 0L,
    val discountAmount: Long = 0L,
    val gstRatePct: Long = 0L,
    val gstAmount: Long = 0L,
    val finalTotal: Long = 0L,
    val invoiceNumber: String? = null,
    val currency: String = MarketCurrency.BDT.code,
    val country: String = MarketCountry.BD.code,
    val deliveryCity: String = "",
    val deliveryAddress: String? = null,
    val contactPhone: String = "",
    val buyerNote: String? = null,
    val paymentMethod: String = PaymentMethod.COD.name,
    val paymentStatus: String = PaymentStatus.PENDING.name,
    val paymentReference: String? = null,
    val trackingNote: String? = null,
    val returnReason: String? = null,
    val refundAmount: Long? = null,
    val refundNote: String? = null,
    val status: String = OrderStatus.REQUESTED.name,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val parsedCountry: MarketCountry get() = MarketCountry.fromRaw(country)
    val parsedCategory: ListingCategory get() = ListingCategory.fromRaw(listingCategory)
    val parsedPaymentMethod: PaymentMethod get() = PaymentMethod.fromRaw(paymentMethod)
    val parsedPaymentStatus: PaymentStatus get() = PaymentStatus.fromRaw(paymentStatus)
    val parsedStatus: OrderStatus get() = OrderStatus.fromRaw(status)
    val effectiveFinalTotal: Long get() = if (finalTotal > 0L) finalTotal else price
}

@Keep
@IgnoreExtraProperties
data class InvoiceRecord(
    @DocumentId val id: String = "",
    val invoiceNumber: String = "",
    val issuerId: String = "",
    val issuerName: String = "",
    val shopName: String? = null,
    val orderId: String? = null,
    val listingId: String? = null,
    val buyerId: String? = null,
    val brand: String = "",
    val model: String = "",
    val imei: String? = null,
    val customerName: String = "",
    val customerPhone: String = "",
    val customerAddress: String? = null,
    val country: String = MarketCountry.BD.code,
    val currency: String = MarketCurrency.BDT.code,
    val quantity: Long = 1L,
    val purchasePrice: Long = 0L,
    val unitPrice: Long = 0L,
    val subtotal: Long = 0L,
    val discountAmount: Long = 0L,
    val gstRatePct: Long = 18L,
    val gstAmount: Long = 0L,
    val finalTotal: Long = 0L,
    val paymentMethod: String = PaymentMethod.COD.name,
    val paymentStatus: String = PaymentStatus.PAID.name,
    val paymentReference: String? = null,
    val notes: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    val parsedCountry: MarketCountry get() = MarketCountry.fromRaw(country)
    val parsedCurrency: MarketCurrency get() = MarketCurrency.fromRaw(currency)
    val parsedPaymentMethod: PaymentMethod get() = PaymentMethod.fromRaw(paymentMethod)
    val parsedPaymentStatus: PaymentStatus get() = PaymentStatus.fromRaw(paymentStatus)
    val profitMargin: Long get() = if (purchasePrice > 0L) ((subtotal - discountAmount) - (purchasePrice * quantity)) else 0L
}

data class BillCalculation(
    val quantity: Long,
    val unitPrice: Long,
    val subtotal: Long,
    val discountAmount: Long,
    val taxableAmount: Long,
    val gstRatePct: Long,
    val gstAmount: Long,
    val finalTotal: Long
)

fun calculateBillTotals(
    unitPrice: Long,
    quantity: Long = 1L,
    discountAmount: Long = 0L,
    gstRatePct: Long = 18L
): BillCalculation {
    val safeUnit = unitPrice.coerceAtLeast(0L)
    val safeQty = quantity.coerceIn(1L, 100L)
    val subtotal = safeUnit * safeQty
    val safeDiscount = discountAmount.coerceIn(0L, subtotal)
    val taxable = (subtotal - safeDiscount).coerceAtLeast(0L)
    val safeGstRate = gstRatePct.coerceIn(0L, 28L)
    val gstAmount = kotlin.math.round(taxable * (safeGstRate / 100.0)).toLong().coerceAtLeast(0L)
    val finalTotal = (taxable + gstAmount).coerceAtLeast(0L)
    return BillCalculation(
        quantity = safeQty,
        unitPrice = safeUnit,
        subtotal = subtotal,
        discountAmount = safeDiscount,
        taxableAmount = taxable,
        gstRatePct = safeGstRate,
        gstAmount = gstAmount,
        finalTotal = finalTotal
    )
}

val GST_RATE_OPTIONS = listOf(0L, 5L, 12L, 18L)

fun maskImei(imei: String?): String {
    val clean = imei?.trim().orEmpty()
    if (clean.length <= 4) return clean
    return "*".repeat((clean.length - 4).coerceAtLeast(4)) + clean.takeLast(4)
}

fun formatSouthAsianPrice(amount: Long, currencyCode: String): String {
    val symbol = MarketCurrency.fromRaw(currencyCode).symbol
    val str = amount.coerceAtLeast(0L).toString()
    if (str.length <= 3) return "$symbol$str"
    val lastThree = str.takeLast(3)
    val remaining = str.dropLast(3)
    val groupedRemaining = remaining.reversed().chunked(2).joinToString(",").reversed()
    return "$symbol$groupedRemaining,$lastThree"
}

/**
 * Provides an approximate cross-border display reference between BDT and INR
 * (1 INR ≈ 1.42 BDT) when browsing listings from the other country.
 */
fun formatApproxCrossCurrency(amount: Long, fromCurrency: String, targetCurrency: String): String? {
    if (fromCurrency == targetCurrency || amount <= 0L) return null
    val converted = when {
        fromCurrency == MarketCurrency.BDT.code && targetCurrency == MarketCurrency.INR.code ->
            (amount / 1.42).toLong().coerceAtLeast(1L)
        fromCurrency == MarketCurrency.INR.code && targetCurrency == MarketCurrency.BDT.code ->
            (amount * 1.42).toLong().coerceAtLeast(1L)
        else -> return null
    }
    return "≈ ${formatSouthAsianPrice(converted, targetCurrency)}"
}

val POPULAR_PHONE_BRANDS = listOf(
    "Apple", "Samsung", "Xiaomi", "OnePlus", "Google", "Vivo", "Realme", "Nothing", "Oppo", "Motorola"
)

@Keep
@IgnoreExtraProperties
data class AdminInvite(
    @DocumentId val id: String = "",
    val phoneNumber: String = "",
    val phoneKey: String = "",
    val label: String? = null,
    val authorizedBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

