package com.example.ui.i18n

import androidx.compose.runtime.staticCompositionLocalOf
import com.example.data.model.AppLanguage
import com.example.data.model.DeadDamageType
import com.example.data.model.ListingCategory
import com.example.data.model.ListingStatus
import com.example.data.model.MarketCountry
import com.example.data.model.OrderStatus
import com.example.data.model.PaymentMethod
import com.example.data.model.PaymentStatus
import com.example.data.model.PhoneCondition
import com.example.data.model.UserRole

/**
 * Interface + singleton object implementations keep DEX method parameter counts small
 * (avoiding ART VerifyError on constructors > 255 parameters).
 */
interface AppStrings {
    val appName: String
    val languageLabel: String
    val bengaliLabel: String
    val englishLabel: String
    val languageSwitchHint: String

    // Navigation & Tabs (Exact 3-item bottom nav + secondary routes)
    val tabMarket: String
    val tabAdmin: String
    val tabAccount: String
    val tabDeadPhones: String
    val tabSaved: String
    val tabStudio: String
    val tabApprovals: String
    val tabOrders: String
    val sellPhoneFab: String
    val featuredLabel: String
    val conditionBadgeNew: String
    val conditionBadgeUsed: String
    val conditionBadgeDead: String

    // Common Actions & States
    val back: String
    val cancel: String
    val save: String
    val saveChanges: String
    val delete: String
    val edit: String
    val close: String
    val submit: String
    val resetFilters: String
    val negotiable: String
    val fixedPrice: String
    val boxIncludedShort: String
    val phoneOnly: String
    val loadingAccountError: String
    val signOutAndSwitch: String
    val switchAccount: String

    // Phone OTP Auth & Recovery Screen
    val authBadgeBd: String
    val authBadgeIn: String
    val authSubtitle: String
    val authPhoneSectionTitle: String
    val authPhoneLabel: String
    val authPhonePlaceholderBd: String
    val authPhonePlaceholderIn: String
    val authSendOtpBtn: String
    val authOtpCodeLabel: String
    val authVerifyOtpBtn: String
    val authResendOtpBtn: String
    val authChangePhoneBtn: String
    val authOtpSentTo: (String) -> String
    val authInvalidPhone: String
    val authInvalidOtp: String
    val authRecoverAccountBtn: String
    val authGoogleAdminRecoveryBtn: String
    val authRecoverDialogTitle: String
    val authRecoverDialogBody: String
    val authSecurityFooter: String

    // Onboarding Screen
    val onboardingTitle: String
    val onboardingVerifiedPhone: (String) -> String
    val onboardingStepRole: String
    val onboardingStepCountry: String
    val onboardingStepProfile: String
    val onboardingFullName: String
    val onboardingShopOptional: String
    val onboardingCityIn: (String) -> String
    val onboardingPhoneOptional: String
    val onboardingEnterAs: (String) -> String
    val onboardingNameRequired: String
    val onboardingCityRequired: String
    val onboardingAdminRestrictedHint: String

    // Marketplace & Dead Phone Buy & Sell
    val verifiedPhonesBannerTag: String
    val heroTitle: String
    val heroSubtitle: String
    val deadHeroTag: String
    val deadHeroTitle: String
    val deadHeroSubtitle: String
    val searchPlaceholder: String
    val deadSearchPlaceholder: String
    val filterAllRegions: String
    val filterBangladesh: String
    val filterIndia: String
    val filterAllConditions: String
    val filterCategoryAll: String
    val filterCategoryDead: String
    val filterAllBrands: String
    val filterAllDamages: String
    val emptyMarketTitle: String
    val emptyMarketSub: String
    val emptyDeadTitle: String
    val emptyDeadSub: String
    val loadMarketError: String
    val imeiVerifiedBadge: String
    val ownerVerifiedBadge: String
    val physicalInspectedBadge: String
    val adminPricedBadge: String

    // Saved Screen
    val savedTitle: String
    val savedSubtitle: String
    val savedEmptyTitle: String
    val savedEmptySub: String
    val savedLoadError: String
    val savedRemoveDesc: String

    // Seller Studio & Submit Listing
    val studioTitle: String
    val studioSubtitle: String
    val studioEmptyTitle: String
    val studioEmptySub: String
    val studioSubmitPhoneBtn: String
    val buyerCannotSellTitle: String
    val buyerCannotSellBody: String
    val metricLive: String
    val metricPending: String
    val metricRejected: String
    val metricSold: String
    val feedbackPrefix: String
    val markSold: String
    val submitTitleNew: String
    val submitTitleEdit: String
    val listingCategoryTitle: String
    val standardCategoryTitle: String
    val standardCategorySub: String
    val deadCategoryTitle: String
    val deadCategorySub: String
    val damageTypeTitle: String
    val imeiLabel: String
    val imeiHelper: String
    val devicePhotosTitle: String
    val addPhotosCount: (Int) -> String
    val useStudioPreset: String
    val marketAndCondition: String
    val brandTitle: String
    val brandLabel: String
    val modelLabel: String
    val expectedPriceLabel: (String, String) -> String
    val ramLabel: String
    val storageLabel: String
    val colorLabel: String
    val warrantyLabel: String
    val batteryHealthLabel: String
    val sellerCityLabel: (String) -> String
    val boxSwitchLabel: String
    val negotiableSwitchLabel: String
    val descriptionLabelStandard: String
    val descriptionLabelDead: String
    val submitForApprovalBtn: String
    val submitForInspectionBtn: String
    val updateAndResubmitBtn: String
    val photoProcessingError: String

    // Listing Detail & Order Checkout
    val detailTitle: String
    val detailUnavailableTitle: String
    val detailUnavailableSub: String
    val detailLoadError: String
    val adminFeedbackTitle: String
    val inspectionReportTitle: String
    val physicalReceivedLabel: String
    val ownershipVerifiedLabel: String
    val imeiVerifiedLabel: String
    val yesLabel: String
    val pendingLabel: String
    val imeiDisplayLabel: String
    val adminNotesLabel: String
    val adminApprovedPriceNote: String
    val geminiPriceTag: String
    val chatgptPriceTag: String
    val deviceSpecsTitle: String
    val specStorage: String
    val specRam: String
    val specColor: String
    val specBattery: String
    val specWarranty: String
    val specWarrantyNone: String
    val specBox: String
    val specPriceType: String
    val specConditionDescTitle: String
    val editAndResubmit: String
    val requestPurchaseBtn: (String) -> String
    val orderDialogTitle: String
    val orderNameLabel: String
    val orderCityLabel: String
    val orderAddressLabel: String
    val orderPhoneLabel: String
    val orderNoteLabel: String
    val paymentMethodTitle: String
    val paymentRefLabelBkash: String
    val paymentRefLabelPhonePe: String
    val paymentCodHelper: String
    val sendOrderBtn: String

    // Admin Queue, Inspection & Admin Authorization
    val adminQueueTitle: String
    val adminQueueSubtitle: String
    val adminRestrictedTitle: String
    val adminRestrictedBody: String
    val adminTabAll: String
    val adminTabPending: String
    val adminTabDead: String
    val adminTabApproved: String
    val adminTabRejected: String
    val adminTabStaff: String
    val adminAuthSectionTitle: String
    val adminAuthSectionSub: String
    val adminAuthLabelField: String
    val authorizeAdminBtn: String
    val adminInvitesEmpty: String
    val adminEmptyPendingTitle: String
    val adminEmptyPendingSub: String
    val adminEmptyOtherTitle: String
    val adminEmptyOtherSub: String
    val inspectAndPriceBtn: String
    val inspectionSheetTitle: String
    val inspectionChecklistTitle: String
    val physicalReceivedToggle: String
    val ownershipVerifiedToggle: String
    val imeiVerifiedToggle: String
    val featuredToggleLabel: String
    val inspectionNotesField: String
    val aiValuationTitle: String
    val getGeminiPriceBtn: String
    val getChatGptPriceBtn: String
    val aiLoadingText: String
    val applyPriceBtn: String
    val finalApprovedPriceField: (String) -> String
    val approveAndPublishBtn: String
    val rejectTitle: String
    val rejectPrompt: String
    val rejectReasonField: String
    val rejectBtn: String
    val approveBtn: String
    val sellerPrefix: String
    val buyerPrefix: String

    // Orders, Delivery Tracking, Returns & Refunds
    val ordersBuyerTitle: String
    val ordersSellerTitle: String
    val ordersAdminTitle: String
    val ordersBuyerSub: String
    val ordersSellerSub: String
    val ordersAdminSub: String
    val ordersEmptyTitle: String
    val ordersEmptyBuyerSub: String
    val ordersEmptySellerSub: String
    val ordersEmptyAdminSub: String
    val ordersLoadError: String
    val orderConfirmBtn: String
    val orderShipBtn: String
    val orderMarkDeliveredBtn: String
    val orderMarkCompletedBtn: String
    val orderRequestReturnBtn: String
    val orderApproveReturnBtn: String
    val orderIssueRefundBtn: String
    val orderCancelBtn: String
    val orderAdminCancelBtn: String
    val shipDialogTitle: String
    val trackingNumberLabel: String
    val returnDialogTitle: String
    val returnReasonLabel: String
    val refundDialogTitle: String
    val refundAmountLabel: String
    val refundNoteLabel: String
    val trackingPrefix: String
    val returnReasonPrefix: String
    val refundPrefix: String
    val paymentRefPrefix: String

    // Account & Settings
    val accountTitle: String
    val activeRegionLabel: String
    val appSettingsTitle: String
    val accountShortcutsTitle: String
    val accountRecoveryTitle: String
    val accountRecoveryVerifiedSub: (String) -> String
    val adminWorkspaceTitle: String
    val adminWorkspaceSub: String
    val editDetailsTitle: String
    val displayNameLabel: String
    val shopNameLabel: String
    val cityLabel: String
    val phoneNumberLabel: String

    // Feedback / Validation Strings
    val msgWelcome: String
    val msgAccountUpdated: String
    val msgLanguageUpdated: String
    val msgListingSubmitted: String
    val msgListingResubmitted: String
    val msgMarkedSold: String
    val msgListingDeleted: String
    val msgApprovedPublished: String
    val msgRejectedWithFeedback: String
    val msgSavedWishlist: String
    val msgRemovedWishlist: String
    val msgOrderPlaced: String
    val msgOrderUpdated: (String) -> String
    val msgReturnRequested: String
    val msgRefundIssued: String
    val msgAdminAuthorized: String
    val msgAdminRevoked: String
    val valEnterBrand: String
    val valEnterModel: String
    val valEnterPrice: String
    val valRamRange: String
    val valStorageRange: String
    val valEnterColor: String
    val valEnterCity: String
    val valBatteryRange: String
    val valWarrantyRange: String
    val valDescMinLength: String
    val valImeiRequired: String
    val valDeadPhotoRequired: String
    val valNameRequired: String
    val valAddressRequired: String
    val valPhoneMin: String
    val valPaymentRefRequired: String
    val valReasonRequired: String
    val valTrackingRequired: String
    val valRefundAmountInvalid: String

    // Billing, GST, Stock & PDF Invoices
    val invoiceLabel: String
    val shareInvoicePdf: String
    val openInvoicePdf: String
    val invoiceDateLabel: String
    val taxInvoiceHeader: String
    val billToCustomerTitle: String
    val customerNameLabel: String
    val customerPhoneLabel: String
    val phoneNameShort: String
    val qtyShortLabel: String
    val unitPriceLabel: String
    val amountLabel: String
    val subtotalLabel: String
    val discountLabel: String
    val taxableAmountLabel: String
    val gstLabel: String
    val finalTotalLabel: String
    val authorizedInvoiceFooter: String

    val invoicesTitle: String
    val invoicesSubtitle: String
    val invoicesEmptyTitle: String
    val invoicesEmptySub: String
    val createBillBtn: String
    val viewPdfBillBtn: String
    val purchasePriceLabel: (String, String) -> String
    val sellingPriceLabel: (String, String) -> String
    val discountInputLabel: (String) -> String
    val gstRateTitle: String
    val stockQtyLabel: String
    val lowStockAlertLabel: String
    val inStockLabel: (Long) -> String
    val lowStockBadge: (Long) -> String
    val outOfStockBadge: String
    val profitMarginLabel: String
    val stockValueLabel: String
    val manageStockPricingBtn: String
    val createShopBillBtn: String
    val selectInventoryOptionalLabel: String
    val manualEntryLabel: String
    val customerAddressOptionalLabel: String
    val billNotesOptionalLabel: String
    val paymentStatusTitle: String
    val quantityLabel: String
    val autoGstPreviewTitle: String
    val searchInvoicesPlaceholder: String
    val msgStockUpdated: String
    val msgInvoiceCreated: String
    val msgInvoiceDeleted: String
    val valInvalidStock: String
    val valInvalidDiscount: String

    fun roleTitle(role: UserRole): String = when (this) {
        StringsBn -> when (role) {
            UserRole.BUYER -> "ক্রেতা"
            UserRole.SELLER -> "বিক্রেতা"
            UserRole.ADMIN -> "অ্যাডমিন"
        }
        else -> role.title
    }

    fun roleSubtitle(role: UserRole): String = when (this) {
        StringsBn -> when (role) {
            UserRole.BUYER -> "যাচাইকৃত ও ডেড ফোন খুঁজুন, সেভ করুন ও অর্ডার করুন"
            UserRole.SELLER -> "নতুন, ব্যবহৃত ও ডেড ফোন লিস্ট করুন এবং অর্ডার ট্র্যাক করুন"
            UserRole.ADMIN -> "ফোন পরিদর্শন, IMEI ও মালিকানা যাচাই, AI মূল্য নির্ধারণ ও অনুমোদন"
        }
        else -> role.subtitle
    }

    fun countryName(country: MarketCountry): String = when (this) {
        StringsBn -> when (country) {
            MarketCountry.BD -> "বাংলাদেশ"
            MarketCountry.IN -> "ভারত"
        }
        else -> country.displayName
    }

    fun conditionLabel(condition: PhoneCondition): String = when (this) {
        StringsBn -> when (condition) {
            PhoneCondition.NEW -> "নতুন"
            PhoneCondition.USED -> "ব্যবহৃত"
        }
        else -> condition.label
    }

    fun categoryLabel(category: ListingCategory): String = when (this) {
        StringsBn -> when (category) {
            ListingCategory.STANDARD -> "নতুন ও ব্যবহৃত ফোন"
            ListingCategory.DEAD_PHONE -> "ডেড ফোন কেনাবেচা"
        }
        else -> when (category) {
            ListingCategory.STANDARD -> "New & Used Phones"
            ListingCategory.DEAD_PHONE -> "Dead Phone Buy & Sell"
        }
    }

    fun damageTypeLabel(type: DeadDamageType): String = when (this) {
        StringsBn -> when (type) {
            DeadDamageType.COMPLETELY_DEAD -> "সম্পূর্ণ ডেড ফোন"
            DeadDamageType.MOTHERBOARD_FAULT -> "মাদারবোর্ড নষ্ট"
            DeadDamageType.DISPLAY_BROKEN -> "ডিসপ্লে ভাঙা"
            DeadDamageType.WATER_DAMAGED -> "পানিতে নষ্ট"
            DeadDamageType.CHARGING_FAULT -> "চার্জিং সমস্যা"
            DeadDamageType.PARTS_ONLY -> "শুধুমাত্র পার্টস"
        }
        else -> when (type) {
            DeadDamageType.COMPLETELY_DEAD -> "Completely Dead"
            DeadDamageType.MOTHERBOARD_FAULT -> "Motherboard Fault"
            DeadDamageType.DISPLAY_BROKEN -> "Display Broken"
            DeadDamageType.WATER_DAMAGED -> "Water Damaged"
            DeadDamageType.CHARGING_FAULT -> "Charging Fault"
            DeadDamageType.PARTS_ONLY -> "Parts Only"
        }
    }

    fun listingStatusLabel(status: ListingStatus): String = when (this) {
        StringsBn -> when (status) {
            ListingStatus.PENDING -> "পরিদর্শনাধীন"
            ListingStatus.APPROVED -> "অনুমোদিত"
            ListingStatus.REJECTED -> "সংশোধন প্রয়োজন"
            ListingStatus.SOLD -> "বিক্রিত"
        }
        else -> status.label
    }

    fun orderStatusLabel(status: OrderStatus): String = when (this) {
        StringsBn -> when (status) {
            OrderStatus.REQUESTED -> "অর্ডার অনুরোধ"
            OrderStatus.CONFIRMED -> "নিশ্চিত হয়েছে"
            OrderStatus.SHIPPED -> "ডেলিভারির পথে"
            OrderStatus.DELIVERED -> "ডেলিভারি সম্পন্ন"
            OrderStatus.COMPLETED -> "সম্পূর্ণ হয়েছে"
            OrderStatus.CANCELLED -> "বাতিল"
            OrderStatus.RETURN_REQUESTED -> "রিটার্ন আবেদন"
            OrderStatus.RETURN_APPROVED -> "রিটার্ন অনুমোদিত"
            OrderStatus.REFUNDED -> "রিফান্ড সম্পন্ন"
        }
        else -> status.label
    }

    fun paymentMethodLabel(method: PaymentMethod): String = when (this) {
        StringsBn -> when (method) {
            PaymentMethod.BKASH -> "বিকাশ (bKash)"
            PaymentMethod.PHONEPE -> "ফোনপে (PhonePe)"
            PaymentMethod.COD -> "ক্যাশ অন ডেলিভারি"
        }
        else -> when (method) {
            PaymentMethod.BKASH -> "bKash"
            PaymentMethod.PHONEPE -> "PhonePe"
            PaymentMethod.COD -> "Cash on Delivery"
        }
    }

    fun paymentStatusLabel(status: PaymentStatus): String = when (this) {
        StringsBn -> when (status) {
            PaymentStatus.PENDING -> "পেমেন্ট বাকি"
            PaymentStatus.PAID -> "পরিশোধিত"
            PaymentStatus.REFUND_PENDING -> "রিফান্ড প্রক্রিয়াধীন"
            PaymentStatus.REFUNDED -> "রিফান্ড হয়েছে"
        }
        else -> when (status) {
            PaymentStatus.PENDING -> "Payment Pending"
            PaymentStatus.PAID -> "Paid"
            PaymentStatus.REFUND_PENDING -> "Refund Pending"
            PaymentStatus.REFUNDED -> "Refunded"
        }
    }
}

object StringsBn : AppStrings {
    override val appName = "মোবাইল বাজার"
    override val languageLabel = "ভাষা নির্বাচন করুন"
    override val bengaliLabel = "বাংলা"
    override val englishLabel = "English"
    override val languageSwitchHint = "যেকোনো সময় অ্যাকাউন্ট সেটিংস থেকে ভাষা পরিবর্তন করা যাবে।"

    override val tabMarket = "মার্কেট"
    override val tabAdmin = "অ্যাডমিন"
    override val tabAccount = "অ্যাকাউন্ট"
    override val tabDeadPhones = "ডেড ফোন"
    override val tabSaved = "পছন্দ"
    override val tabStudio = "স্টুডিও"
    override val tabApprovals = "অ্যাডমিন"
    override val tabOrders = "অর্ডার"
    override val sellPhoneFab = "ফোন বিক্রি"
    override val featuredLabel = "ফিচার্ড"
    override val conditionBadgeNew = "NEW"
    override val conditionBadgeUsed = "USED"
    override val conditionBadgeDead = "DEAD"

    override val back = "ফিরুন"
    override val cancel = "বাতিল"
    override val save = "সংরক্ষণ"
    override val saveChanges = "পরিবর্তন সংরক্ষণ করুন"
    override val delete = "মুছুন"
    override val edit = "সম্পাদনা"
    override val close = "বন্ধ"
    override val submit = "জমা দিন"
    override val resetFilters = "ফিল্টার রিসেট করুন"
    override val negotiable = "আলোচনাসাপেক্ষ"
    override val fixedPrice = "নির্ধারিত দাম"
    override val boxIncludedShort = "বক্স সহ"
    override val phoneOnly = "শুধু ফোন"
    override val loadingAccountError = "অ্যাকাউন্ট লোড করা যায়নি"
    override val signOutAndSwitch = "লগআউট ও অ্যাকাউন্ট বদলান"
    override val switchAccount = "অ্যাকাউন্ট বদলান"

    override val authBadgeBd = "বাংলাদেশ · +880 (৳)"
    override val authBadgeIn = "ভারত · +91 (₹)"
    override val authSubtitle = "বাংলাদেশ ও ভারতে যাচাইকৃত নতুন, ব্যবহৃত ও ডেড ফোন কেনাবেচার মার্কেটপ্লেস।"
    override val authPhoneSectionTitle = "মোবাইল নম্বর দিয়ে লগইন বা রেজিস্ট্রেশন"
    override val authPhoneLabel = "মোবাইল নম্বর *"
    override val authPhonePlaceholderBd = "017XXXXXXXX"
    override val authPhonePlaceholderIn = "98XXXXXXXX"
    override val authSendOtpBtn = "SMS OTP পাঠান"
    override val authOtpCodeLabel = "৬ সংখ্যার OTP কোড *"
    override val authVerifyOtpBtn = "OTP যাচাই ও প্রবেশ করুন"
    override val authResendOtpBtn = "পুনরায় OTP পাঠান"
    override val authChangePhoneBtn = "নম্বর পরিবর্তন"
    override val authOtpSentTo: (String) -> String = { p -> "$p নম্বরে ৬ সংখ্যার OTP কোড পাঠানো হয়েছে।" }
    override val authInvalidPhone = "সঠিক বাংলাদেশ (+880) বা ভারত (+91) মোবাইল নম্বর দিন।"
    override val authInvalidOtp = "৬ সংখ্যার সঠিক OTP কোড দিন।"
    override val authRecoverAccountBtn = "অ্যাকাউন্ট পুনরুদ্ধার / সাহায্য"
    override val authGoogleAdminRecoveryBtn = "অ্যাডমিন / Google পুনরুদ্ধার লগইন"
    override val authRecoverDialogTitle = "অ্যাকাউন্ট পুনরুদ্ধার (Account Recovery)"
    override val authRecoverDialogBody = "আপনার নিবন্ধিত মোবাইল নম্বর (+880 বা +91) দিয়ে OTP যাচাই করলেই আপনার আগের অ্যাকাউন্ট, অর্ডার ও পছন্দের তালিকা স্বয়ংক্রিয়ভাবে ফিরে আসবে। একই মোবাইল নম্বর দিয়ে দ্বিতীয় ডুপ্লিকেট অ্যাকাউন্ট তৈরি করা যাবে না।"
    override val authSecurityFooter = "Firebase Phone Auth ও সুরক্ষিত ডুপ্লিকেট-নম্বর প্রতিরোধে সংরক্ষিত।"

    override val onboardingTitle = "প্রোফাইল সম্পন্ন করুন"
    override val onboardingVerifiedPhone: (String) -> String = { p -> "যাচাইকৃত নম্বর: $p" }
    override val onboardingStepRole = "১. অ্যাকাউন্টের ধরন বাছাই করুন"
    override val onboardingStepCountry = "২. দেশ ও মুদ্রা (৳ / ₹)"
    override val onboardingStepProfile = "৩. আপনার নাম ও ঠিকানা"
    override val onboardingFullName = "আপনার পূর্ণ নাম *"
    override val onboardingShopOptional = "দোকান / স্টোরের নাম (ঐচ্ছিক)"
    override val onboardingCityIn: (String) -> String = { c -> "$c-এর শহর *" }
    override val onboardingPhoneOptional = "যোগাযোগের নম্বর"
    override val onboardingEnterAs: (String) -> String = { r -> "$r হিসেবে প্রবেশ করুন" }
    override val onboardingNameRequired = "অনুগ্রহ করে আপনার নাম লিখুন।"
    override val onboardingCityRequired = "অনুগ্রহ করে শহরের নাম লিখুন।"
    override val onboardingAdminRestrictedHint = "অ্যাডমিন অ্যাকাউন্ট শুধুমাত্র বিদ্যমান অ্যাডমিন দ্বারা অনুমোদিত হয়।"

    override val verifiedPhonesBannerTag = "যাচাইকৃত ফোন"
    override val heroTitle = "ঢাকা থেকে মুম্বাই"
    override val heroSubtitle = "অ্যাডমিন যাচাইকৃত নতুন, ব্যবহৃত ও ডেড ফোন।"
    override val deadHeroTag = "পরিদর্শন ও AI মূল্য নির্ধারিত"
    override val deadHeroTitle = "ডেড ফোন কেনাবেচা"
    override val deadHeroSubtitle = "মাদারবোর্ড, ডিসপ্লে, চার্জিং, পানিতে নষ্ট ও পার্টসের ফোন — সম্পূর্ণ যাচাইকৃত।"
    override val searchPlaceholder = "ব্র্যান্ড, মডেল বা শহর খুঁজুন (ঢাকা, মুম্বাই...)"
    override val deadSearchPlaceholder = "ডেড ফোনের ব্র্যান্ড, মডেল বা সমস্যা খুঁজুন..."
    override val filterAllRegions = "BD ও IN"
    override val filterBangladesh = "বাংলাদেশ (৳)"
    override val filterIndia = "ভারত (₹)"
    override val filterAllConditions = "সব"
    override val filterCategoryAll = "সব ফোন"
    override val filterCategoryDead = "ডেড ফোন"
    override val filterAllBrands = "সব ব্র্যান্ড"
    override val filterAllDamages = "সব ত্রুটি"
    override val emptyMarketTitle = "কোনো ফোন পাওয়া যায়নি"
    override val emptyMarketSub = "অ্যাডমিন দ্বারা অনুমোদিত নতুন, ব্যবহৃত ও ডেড ফোন এখানে দেখা যাবে।"
    override val emptyDeadTitle = "কোনো ডেড ফোন তালিকাভুক্ত নেই"
    override val emptyDeadSub = "বিক্রেতারা ফোন পাঠানোর পর অ্যাডমিন যাচাই ও মূল্য নির্ধারণ করে এখানে প্রকাশ করবেন।"
    override val loadMarketError = "ফোন তালিকা লোড করা যায়নি"
    override val imeiVerifiedBadge = "IMEI যাচাইকৃত"
    override val ownerVerifiedBadge = "মালিকানা নিশ্চিত"
    override val physicalInspectedBadge = "সরাসরি পরীক্ষিত"
    override val adminPricedBadge = "অ্যাডমিন নির্ধারিত দাম"

    override val savedTitle = "পছন্দের ফোন"
    override val savedSubtitle = "আপনার সেভ করা ফোনগুলো এখানে দেখুন।"
    override val savedEmptyTitle = "কোনো ফোন সেভ করা হয়নি"
    override val savedEmptySub = "যেকোনো ফোনের হার্ট আইকনে ট্যাপ করে এখানে সেভ করুন।"
    override val savedLoadError = "পছন্দের তালিকা লোড করা যায়নি"
    override val savedRemoveDesc = "পছন্দ তালিকা থেকে সরান"

    override val studioTitle = "বিক্রেতা স্টুডিও"
    override val studioSubtitle = "নতুন, ব্যবহৃত ও ডেড ফোন জমা দিন এবং অনুমোদন ট্র্যাক করুন।"
    override val studioEmptyTitle = "এখনও কোনো ফোন জমা দেওয়া হয়নি"
    override val studioEmptySub = "বাংলাদেশ (৳) ও ভারতের (₹) ক্রেতাদের জন্য আপনার প্রথম ফোনটি তালিকাভুক্ত করুন।"
    override val studioSubmitPhoneBtn = "ফোন বিক্রি করুন"
    override val buyerCannotSellTitle = "বিক্রেতা অ্যাকাউন্ট প্রয়োজন"
    override val buyerCannotSellBody = "নতুন, ব্যবহৃত বা ডেড ফোন বিক্রি করতে অনুগ্রহ করে বিক্রেতা (Seller) অ্যাকাউন্ট ব্যবহার করুন।"
    override val metricLive = "লাইভ"
    override val metricPending = "অপেক্ষমান"
    override val metricRejected = "সংশোধন"
    override val metricSold = "বিক্রিত"
    override val feedbackPrefix = "মতামত"
    override val markSold = "বিক্রিত চিহ্নিত"
    override val submitTitleNew = "ফোন বিক্রির ফর্ম"
    override val submitTitleEdit = "তালিকা সংশোধন করুন"
    override val listingCategoryTitle = "ফোনের বিভাগ *"
    override val standardCategoryTitle = "নতুন / ব্যবহৃত ফোন"
    override val standardCategorySub = "সচল ও ব্যবহারযোগ্য স্মার্টফোন"
    override val deadCategoryTitle = "ডেড ফোন কেনাবেচা"
    override val deadCategorySub = "নষ্ট, ভাঙা বা পার্টসের ফোন (অ্যাডমিন পরিদর্শন বাধ্যতামূলক)"
    override val damageTypeTitle = "ফোনের ত্রুটির ধরন *"
    override val imeiLabel = "IMEI নম্বর (৮–২০ সংখ্যা) *"
    override val imeiHelper = "অ্যাডমিন মালিকানা ও IMEI যাচাই করবেন"
    override val devicePhotosTitle = "ডিভাইসের ছবি (সর্বোচ্চ ৪টি) *"
    override val addPhotosCount: (Int) -> String = { n -> "ছবি যোগ করুন ($n/4)" }
    override val useStudioPreset = "স্টুডিও নমুনা"
    override val marketAndCondition = "বাজার ও অবস্থা"
    override val brandTitle = "ব্র্যান্ড"
    override val brandLabel = "ব্র্যান্ড *"
    override val modelLabel = "ফোনের মডেল * (যেমন: iPhone 16 Pro Max)"
    override val expectedPriceLabel: (String, String) -> String = { code, sym -> "প্রত্যাশিত দাম $code ($sym) *" }
    override val ramLabel = "RAM (GB) *"
    override val storageLabel = "স্টোরেজ (GB) *"
    override val colorLabel = "রঙ *"
    override val warrantyLabel = "ওয়ারেন্টি (মাস)"
    override val batteryHealthLabel = "ব্যাটারি হেলথ (%)"
    override val sellerCityLabel: (String) -> String = { c -> "বিক্রেতার শহর ($c) *" }
    override val boxSwitchLabel = "আসল বক্স ও চার্জার আছে"
    override val negotiableSwitchLabel = "দাম আলোচনাসাপেক্ষ"
    override val descriptionLabelStandard = "অবস্থা, IMEI ও এক্সেসরিজ বিবরণ (ন্যূনতম ১০ অক্ষর) *"
    override val descriptionLabelDead = "ক্ষতি, নষ্ট হওয়ার কারণ ও অক্ষত পার্টস লিখুন (ন্যূনতম ১০ অক্ষর) *"
    override val submitForApprovalBtn = "অ্যাডমিন অনুমোদনের জন্য জমা দিন"
    override val submitForInspectionBtn = "অ্যাডমিন পরিদর্শনের জন্য জমা দিন"
    override val updateAndResubmitBtn = "আপডেট করে পুনরায় জমা দিন"
    override val photoProcessingError = "নির্বাচিত ছবি প্রসেস করা যায়নি।"

    override val detailTitle = "ফোনের বিস্তারিত"
    override val detailUnavailableTitle = "ফোনটি পাওয়া যায়নি"
    override val detailUnavailableSub = "বিক্রেতা সম্ভবত এই তালিকাটি সরিয়ে ফেলেছেন।"
    override val detailLoadError = "বিস্তারিত তথ্য লোড করা যায়নি"
    override val adminFeedbackTitle = "অ্যাডমিনের মন্তব্য"
    override val inspectionReportTitle = "অ্যাডমিন পরিদর্শন ও যাচাই রিপোর্ট"
    override val physicalReceivedLabel = "ফোন হাতে পাওয়া"
    override val ownershipVerifiedLabel = "মালিকানা যাচাই"
    override val imeiVerifiedLabel = "IMEI স্ট্যাটাস"
    override val yesLabel = "যাচাইকৃত"
    override val pendingLabel = "অপেক্ষমান"
    override val imeiDisplayLabel = "IMEI"
    override val adminNotesLabel = "পরিদর্শন নোট"
    override val adminApprovedPriceNote = "অ্যাডমিন নির্ধারিত চূড়ান্ত বিক্রয়মূল্য"
    override val geminiPriceTag = "Gemini AI প্রস্তাবিত দাম"
    override val chatgptPriceTag = "ChatGPT AI প্রস্তাবিত দাম"
    override val deviceSpecsTitle = "ডিভাইস স্পেসিফিকেশন"
    override val specStorage = "স্টোরেজ"
    override val specRam = "RAM"
    override val specColor = "রঙ"
    override val specBattery = "ব্যাটারি"
    override val specWarranty = "ওয়ারেন্টি"
    override val specWarrantyNone = "নেই"
    override val specBox = "বক্স"
    override val specPriceType = "মূল্য ধরন"
    override val specConditionDescTitle = "অবস্থা ও সমস্যার বিবরণ"
    override val editAndResubmit = "সংশোধন করে জমা দিন"
    override val requestPurchaseBtn: (String) -> String = { p -> "অর্ডার করুন ($p)" }
    override val orderDialogTitle = "অর্ডার ও পেমেন্ট তথ্য"
    override val orderNameLabel = "আপনার নাম *"
    override val orderCityLabel = "ডেলিভারি শহর *"
    override val orderAddressLabel = "সম্পূর্ণ ঠিকানা (বাড়ি/রোড/এলাকা) *"
    override val orderPhoneLabel = "মোবাইল নম্বর (ন্যূনতম ৬ সংখ্যা) *"
    override val orderNoteLabel = "বিক্রেতার জন্য বার্তা (ঐচ্ছিক)"
    override val paymentMethodTitle = "পেমেন্ট মাধ্যম বাছাই করুন *"
    override val paymentRefLabelBkash = "বিকাশ TrxID / প্রেরক নম্বর *"
    override val paymentRefLabelPhonePe = "PhonePe UTR / UPI রেফারেন্স *"
    override val paymentCodHelper = "পণ্য হাতে পেয়ে ক্যাশ পরিশোধ করবেন।"
    override val sendOrderBtn = "অর্ডার নিশ্চিত করুন"

    override val adminQueueTitle = "অ্যাডমিন পরিদর্শন ও ড্যাশবোর্ড"
    override val adminQueueSubtitle = "ফোন পরীক্ষা, IMEI যাচাই, Gemini/ChatGPT AI মূল্য ও অ্যাডমিন অনুমোদন।"
    override val adminRestrictedTitle = "শুধুমাত্র অনুমোদিত অ্যাডমিনের জন্য"
    override val adminRestrictedBody = "নিরাপত্তার জন্য শুধুমাত্র অ্যাডমিন কর্তৃক অনুমোদিত অ্যাকাউন্ট এখানে প্রবেশ করতে পারবে।"
    override val adminTabAll = "সব"
    override val adminTabPending = "অপেক্ষমান"
    override val adminTabDead = "ডেড ফোন"
    override val adminTabApproved = "অনুমোদিত"
    override val adminTabRejected = "বাতিলকৃত"
    override val adminTabStaff = "অ্যাডমিন অনুমোদন"
    override val adminAuthSectionTitle = "নতুন অ্যাডমিন অনুমোদন করুন (ফোন OTP)"
    override val adminAuthSectionSub = "নতুন অ্যাডমিনকে অবশ্যই সক্রিয় অ্যাডমিন দ্বারা অনুমোদিত হতে হবে। এই নম্বরে লগইন করলে সে অ্যাডমিন হিসেবে প্রবেশ করতে পারবে।"
    override val adminAuthLabelField = "অ্যাডমিনের নাম / পদবি (ঐচ্ছিক)"
    override val authorizeAdminBtn = "অ্যাডমিন হিসেবে অনুমোদন দিন"
    override val adminInvitesEmpty = "কোনো অতিরিক্ত অ্যাডমিন নম্বর যুক্ত নেই।"
    override val adminEmptyPendingTitle = "কোনো অপেক্ষমান ফোন নেই"
    override val adminEmptyPendingSub = "বিক্রেতাদের পাঠানো নতুন বা ডেড ফোন এখানে দেখা যাবে।"
    override val adminEmptyOtherTitle = "এই বিভাগে কোনো তালিকা নেই"
    override val adminEmptyOtherSub = "অন্যান্য ফোন দেখতে উপরের ট্যাব পরিবর্তন করুন।"
    override val inspectAndPriceBtn = "পরিদর্শন ও দাম নির্ধারণ"
    override val inspectionSheetTitle = "অ্যাডমিন পরিদর্শন ও AI মূল্য"
    override val inspectionChecklistTitle = "১. সরাসরি পরিদর্শন ও যাচাই"
    override val physicalReceivedToggle = "ফোনটি ফিজিক্যালি হাতে পেয়েছি"
    override val ownershipVerifiedToggle = "বিক্রেতার মালিকানা যাচাই হয়েছে"
    override val imeiVerifiedToggle = "IMEI ক্লিন ও বৈধ যাচাই হয়েছে"
    override val featuredToggleLabel = "Featured হিসেবে চিহ্নিত করুন"
    override val inspectionNotesField = "পরিদর্শন ও হার্ডওয়্যার পরীক্ষার নোট"
    override val aiValuationTitle = "২. Gemini ও ChatGPT AI মূল্য পরামর্শ"
    override val getGeminiPriceBtn = "Gemini AI দাম নিন"
    override val getChatGptPriceBtn = "ChatGPT AI দাম নিন"
    override val aiLoadingText = "AI বিশ্লেষণ চলছে..."
    override val applyPriceBtn = "এই দাম ব্যবহার করুন"
    override val finalApprovedPriceField: (String) -> String = { code -> "৩. চূড়ান্ত অনুমোদিত দাম ($code) *" }
    override val approveAndPublishBtn = "দাম চূড়ান্ত ও প্রকাশ করুন"
    override val rejectTitle = "তালিকা বাতিল / ফেরত পাঠান"
    override val rejectPrompt = "বিক্রেতাকে কী সংশোধন করতে হবে তা স্পষ্টভাবে লিখুন।"
    override val rejectReasonField = "বাতিলের কারণ *"
    override val rejectBtn = "বাতিল"
    override val approveBtn = "অনুমোদন"
    override val sellerPrefix = "বিক্রেতা"
    override val buyerPrefix = "ক্রেতা"

    override val ordersBuyerTitle = "আমার অর্ডারসমূহ"
    override val ordersSellerTitle = "আগত অর্ডারসমূহ"
    override val ordersAdminTitle = "মার্কেটপ্লেস অর্ডার ও রিফান্ড"
    override val ordersBuyerSub = "পেমেন্ট, ডেলিভারি ট্র্যাকিং, রিটার্ন ও রিফান্ড অবস্থা দেখুন।"
    override val ordersSellerSub = "অর্ডার নিশ্চিত করুন, ট্র্যাকিং দিয়ে পাঠান ও রিটার্ন পরিচালনা করুন।"
    override val ordersAdminSub = "বাংলাদেশ ও ভারতের সব অর্ডার, ডেলিভারি ও রিফান্ড তদারকি করুন।"
    override val ordersEmptyTitle = "এখনও কোনো অর্ডার নেই"
    override val ordersEmptyBuyerSub = "মার্কেট বা ডেড ফোন বিভাগ থেকে যেকোনো ফোন অর্ডার করুন।"
    override val ordersEmptySellerSub = "ক্রেতাদের পাঠানো অর্ডার এখানে দেখা যাবে।"
    override val ordersEmptyAdminSub = "ক্রেতাদের করা অর্ডারগুলো এখানে প্রদর্শিত হবে।"
    override val ordersLoadError = "অর্ডার লোড করা যায়নি"
    override val orderConfirmBtn = "অর্ডার নিশ্চিত করুন"
    override val orderShipBtn = "পাঠান ও ট্র্যাকিং দিন"
    override val orderMarkDeliveredBtn = "ডেলিভারি পেয়েছি"
    override val orderMarkCompletedBtn = "সম্পন্ন করুন"
    override val orderRequestReturnBtn = "রিটার্ন ও রিফান্ড আবেদন"
    override val orderApproveReturnBtn = "রিটার্ন অনুমোদন"
    override val orderIssueRefundBtn = "রিফান্ড প্রদান করুন"
    override val orderCancelBtn = "বাতিল করুন"
    override val orderAdminCancelBtn = "অ্যাডমিন বাতিল"
    override val shipDialogTitle = "ডেলিভারি ট্র্যাকিং যোগ করুন"
    override val trackingNumberLabel = "কুরিয়ার ও ট্র্যাকিং নম্বর *"
    override val returnDialogTitle = "রিটার্ন ও রিফান্ডের আবেদন"
    override val returnReasonLabel = "রিটার্নের কারণ লিখুন *"
    override val refundDialogTitle = "রিফান্ড সম্পন্ন করুন"
    override val refundAmountLabel = "রিফান্ডের পরিমাণ *"
    override val refundNoteLabel = "রিফান্ড TrxID / নোট *"
    override val trackingPrefix = "ট্র্যাকিং"
    override val returnReasonPrefix = "রিটার্নের কারণ"
    override val refundPrefix = "রিফান্ড"
    override val paymentRefPrefix = "রেফারেন্স"

    override val accountTitle = "অ্যাকাউন্ট ও সেটিংস"
    override val activeRegionLabel = "সক্রিয় বাজার"
    override val appSettingsTitle = "ভাষা সেটিংস"
    override val accountShortcutsTitle = "কুইক ড্যাশবোর্ড"
    override val accountRecoveryTitle = "নিরাপত্তা ও অ্যাকাউন্ট পুনরুদ্ধার"
    override val accountRecoveryVerifiedSub: (String) -> String = { p -> "যাচাইকৃত পুনরুদ্ধার নম্বর: $p" }
    override val adminWorkspaceTitle = "অ্যাডমিন ওয়ার্কস্পেস পরিবর্তন"
    override val adminWorkspaceSub = "অ্যাডমিন পরিদর্শন, বিক্রেতা স্টুডিও এবং ক্রেতা মার্কেটের মধ্যে সুইচ করুন।"
    override val editDetailsTitle = "প্রোফাইল তথ্য সম্পাদনা"
    override val displayNameLabel = "প্রদর্শিত নাম *"
    override val shopNameLabel = "দোকান / স্টোরের নাম"
    override val cityLabel = "শহর *"
    override val phoneNumberLabel = "মোবাইল নম্বর"

    override val msgWelcome = "মোবাইল বাজারে স্বাগতম!"
    override val msgAccountUpdated = "অ্যাকাউন্ট তথ্য আপডেট হয়েছে"
    override val msgLanguageUpdated = "ভাষা বাংলায় পরিবর্তিত হয়েছে"
    override val msgListingSubmitted = "ফোন অ্যাডমিন পরিদর্শনের জন্য জমা হয়েছে"
    override val msgListingResubmitted = "আপডেট করা হয়েছে এবং পুনরায় পরিদর্শনে পাঠানো হয়েছে"
    override val msgMarkedSold = "বিক্রিত হিসেবে চিহ্নিত হয়েছে"
    override val msgListingDeleted = "তালিকা মুছে ফেলা হয়েছে"
    override val msgApprovedPublished = "পরিদর্শন সম্পন্ন: ফোন অনুমোদিত ও লাইভ হয়েছে"
    override val msgRejectedWithFeedback = "তালিকা মন্তব্যসহ ফেরত পাঠানো হয়েছে"
    override val msgSavedWishlist = "পছন্দের তালিকায় যুক্ত হয়েছে"
    override val msgRemovedWishlist = "পছন্দের তালিকা থেকে সরানো হয়েছে"
    override val msgOrderPlaced = "অর্ডার সফলভাবে পাঠানো হয়েছে"
    override val msgOrderUpdated: (String) -> String = { st -> "অর্ডার অবস্থা আপডেট: $st" }
    override val msgReturnRequested = "রিটার্ন ও রিফান্ডের আবেদন জমা হয়েছে"
    override val msgRefundIssued = "রিফান্ড সফলভাবে সম্পন্ন হয়েছে"
    override val msgAdminAuthorized = "নতুন অ্যাডমিন নম্বর সফলভাবে অনুমোদিত হয়েছে"
    override val msgAdminRevoked = "অ্যাডমিন অনুমোদন প্রত্যাহার করা হয়েছে"

    override val valEnterBrand = "ব্র্যান্ডের নাম লিখুন।"
    override val valEnterModel = "ফোনের মডেল লিখুন।"
    override val valEnterPrice = "সঠিক মূল্য লিখুন।"
    override val valRamRange = "RAM ১ থেকে ৬৪ GB-এর মধ্যে হতে হবে।"
    override val valStorageRange = "স্টোরেজ ১৬ থেকে ২০৪৮ GB-এর মধ্যে হতে হবে।"
    override val valEnterColor = "ফোনের রঙ লিখুন।"
    override val valEnterCity = "শহরের নাম লিখুন।"
    override val valBatteryRange = "ব্যাটারি হেলথ ১% থেকে ১০০%-এর মধ্যে হতে হবে।"
    override val valWarrantyRange = "ওয়ারেন্টি ০ থেকে ৬০ মাসের মধ্যে হতে হবে।"
    override val valDescMinLength = "বিবরণ কমপক্ষে ১০ অক্ষরের হতে হবে।"
    override val valImeiRequired = "ডেড ফোনের জন্য ৮–২০ সংখ্যার বৈধ IMEI নম্বর দিন।"
    override val valDeadPhotoRequired = "ডেড ফোনের জন্য কমপক্ষে ১টি আসল ছবি আপলোড করুন।"
    override val valNameRequired = "নাম দেওয়া আবশ্যক।"
    override val valAddressRequired = "সম্পূর্ণ ডেলিভারি ঠিকানা লিখুন।"
    override val valPhoneMin = "সঠিক মোবাইল নম্বর দিন (কমপক্ষে ৬ সংখ্যা)।"
    override val valPaymentRefRequired = "বিকাশ TrxID বা PhonePe রেফারেন্স নম্বর দিন।"
    override val valReasonRequired = "কারণ উল্লেখ করা আবশ্যক।"
    override val valTrackingRequired = "কুরিয়ার ট্র্যাকিং তথ্য দিন।"
    override val valRefundAmountInvalid = "সঠিক রিফান্ড পরিমাণ লিখুন।"

    override val invoiceLabel = "ইনভয়েস / বিল"
    override val shareInvoicePdf = "PDF বিল শেয়ার করুন"
    override val openInvoicePdf = "PDF বিল খুলুন"
    override val invoiceDateLabel = "তারিখ"
    override val taxInvoiceHeader = "ট্যাক্স ইনভয়েস"
    override val billToCustomerTitle = "ক্রেতার তথ্য (Bill To)"
    override val customerNameLabel = "ক্রেতার নাম *"
    override val customerPhoneLabel = "ক্রেতার মোবাইল নম্বর *"
    override val phoneNameShort = "ফোনের নাম"
    override val qtyShortLabel = "সংখ্যা"
    override val unitPriceLabel = "একক মূল্য"
    override val amountLabel = "মোট"
    override val subtotalLabel = "সাবটোটাল"
    override val discountLabel = "ছাড় (Discount)"
    override val taxableAmountLabel = "করযোগ্য মূল্য"
    override val gstLabel = "জিএসটি (GST)"
    override val finalTotalLabel = "সর্বমোট মূল্য"
    override val authorizedInvoiceFooter = "কম্পিউটার জেনারেটেড অফিশিয়াল মোবাইল বাজার বিল"

    override val invoicesTitle = "বিল ও ইনভয়েস"
    override val invoicesSubtitle = "GST ক্যালকুলেশন, ক্রেতার তথ্য ও PDF ইনভয়েস তৈরি ও পরিচালনা করুন।"
    override val invoicesEmptyTitle = "এখনও কোনো বিল তৈরি হয়নি"
    override val invoicesEmptySub = "নতুন দোকানের বিল তৈরি করতে 'নতুন বিল' বাটনে ট্যাপ করুন অথবা অর্ডার থেকে বিল খুলুন।"
    override val createBillBtn = "নতুন বিল তৈরি"
    override val viewPdfBillBtn = "বিল / PDF"
    override val purchasePriceLabel: (String, String) -> String = { code, sym -> "ক্রয়মূল্য / কস্ট $code ($sym)" }
    override val sellingPriceLabel: (String, String) -> String = { code, sym -> "বিক্রয়মূল্য $code ($sym) *" }
    override val discountInputLabel: (String) -> String = { sym -> "ছাড় / ডিসকাউন্ট ($sym)" }
    override val gstRateTitle = "অটো GST হার (%)"
    override val stockQtyLabel = "মজুদ সংখ্যা (Stock Qty) *"
    override val lowStockAlertLabel = "লো-স্টক সতর্কতা সীমা"
    override val inStockLabel: (Long) -> String = { n -> "স্টকে আছে: $n টি" }
    override val lowStockBadge: (Long) -> String = { n -> "কম স্টক: $n" }
    override val outOfStockBadge = "স্টক শেষ"
    override val profitMarginLabel = "সম্ভাব্য লাভ / মার্জিন"
    override val stockValueLabel = "মজুদ পণ্যের মূল্য"
    override val manageStockPricingBtn = "স্টক ও দাম আপডেট"
    override val createShopBillBtn = "বিল করুন"
    override val selectInventoryOptionalLabel = "স্টক থেকে ফোন বাছুন (ঐচ্ছিক)"
    override val manualEntryLabel = "নিজে তথ্য লিখুন"
    override val customerAddressOptionalLabel = "ক্রেতার ঠিকানা (ঐচ্ছিক)"
    override val billNotesOptionalLabel = "বিলের নোট / ওয়ারেন্টি তথ্য (ঐচ্ছিক)"
    override val paymentStatusTitle = "পেমেন্ট অবস্থা"
    override val quantityLabel = "পরিমাণ (Qty)"
    override val autoGstPreviewTitle = "স্বয়ংক্রিয় GST ও চূড়ান্ত হিসাব"
    override val searchInvoicesPlaceholder = "ইনভয়েস নম্বর, ক্রেতার নাম, ফোন বা মডেল খুঁজুন..."
    override val msgStockUpdated = "স্টক ও মূল্য সফলভাবে আপডেট হয়েছে"
    override val msgInvoiceCreated = "প্রফেশনাল বিল ও ইনভয়েস তৈরি হয়েছে"
    override val msgInvoiceDeleted = "ইনভয়েস মুছে ফেলা হয়েছে"
    override val valInvalidStock = "সঠিক স্টক সংখ্যা লিখুন (০–১০,০০০)।"
    override val valInvalidDiscount = "ডিসকাউন্ট বিক্রয়মূল্যের চেয়ে বেশি হতে পারবে না।"
}

object StringsEn : AppStrings {
    override val appName = "Mobile Bazar"
    override val languageLabel = "Select Language"
    override val bengaliLabel = "বাংলা"
    override val englishLabel = "English"
    override val languageSwitchHint = "You can switch languages anytime in Account Settings."

    override val tabMarket = "Market"
    override val tabAdmin = "Admin"
    override val tabAccount = "Account"
    override val tabDeadPhones = "Dead Phones"
    override val tabSaved = "Saved"
    override val tabStudio = "Studio"
    override val tabApprovals = "Admin"
    override val tabOrders = "Orders"
    override val sellPhoneFab = "Sell Phone"
    override val featuredLabel = "Featured"
    override val conditionBadgeNew = "NEW"
    override val conditionBadgeUsed = "USED"
    override val conditionBadgeDead = "DEAD"

    override val back = "Back"
    override val cancel = "Cancel"
    override val save = "Save"
    override val saveChanges = "Save Changes"
    override val delete = "Delete"
    override val edit = "Edit"
    override val close = "Close"
    override val submit = "Submit"
    override val resetFilters = "Reset Filters"
    override val negotiable = "Negotiable"
    override val fixedPrice = "Fixed Price"
    override val boxIncludedShort = "Box"
    override val phoneOnly = "Phone Only"
    override val loadingAccountError = "Unable to load account"
    override val signOutAndSwitch = "Sign Out & Switch Account"
    override val switchAccount = "Switch"

    override val authBadgeBd = "Bangladesh · +880 (৳)"
    override val authBadgeIn = "India · +91 (₹)"
    override val authSubtitle = "Verified new, used & dead smartphones across Bangladesh & India."
    override val authPhoneSectionTitle = "Login or Register with Mobile Number"
    override val authPhoneLabel = "Mobile Number *"
    override val authPhonePlaceholderBd = "017XXXXXXXX"
    override val authPhonePlaceholderIn = "98XXXXXXXX"
    override val authSendOtpBtn = "Send SMS OTP"
    override val authOtpCodeLabel = "6-Digit OTP Code *"
    override val authVerifyOtpBtn = "Verify OTP & Continue"
    override val authResendOtpBtn = "Resend OTP"
    override val authChangePhoneBtn = "Change Number"
    override val authOtpSentTo: (String) -> String = { p -> "6-digit SMS OTP sent to $p." }
    override val authInvalidPhone = "Enter a valid Bangladesh (+880) or India (+91) number."
    override val authInvalidOtp = "Enter a valid 6-digit OTP code."
    override val authRecoverAccountBtn = "Account Recovery / Help"
    override val authGoogleAdminRecoveryBtn = "Admin / Google Recovery Sign-In"
    override val authRecoverDialogTitle = "Account Recovery"
    override val authRecoverDialogBody = "Verify your registered Bangladesh (+880) or India (+91) mobile number via SMS OTP to restore your existing account, saved phones, and orders automatically. Duplicate accounts using the same verified number are blocked."
    override val authSecurityFooter = "Secured by Firebase Phone Auth & duplicate-number protection."

    override val onboardingTitle = "Complete your profile"
    override val onboardingVerifiedPhone: (String) -> String = { p -> "Verified phone: $p" }
    override val onboardingStepRole = "1. Select Account Type"
    override val onboardingStepCountry = "2. Country & Currency (৳ / ₹)"
    override val onboardingStepProfile = "3. Your Name & City"
    override val onboardingFullName = "Full Name *"
    override val onboardingShopOptional = "Shop / Store Name (Optional)"
    override val onboardingCityIn: (String) -> String = { c -> "City in $c *" }
    override val onboardingPhoneOptional = "Contact Phone"
    override val onboardingEnterAs: (String) -> String = { r -> "Enter Mobile Bazar as $r" }
    override val onboardingNameRequired = "Please enter your name."
    override val onboardingCityRequired = "Please enter your city."
    override val onboardingAdminRestrictedHint = "Admin accounts can only be authorized by an existing Admin."

    override val verifiedPhonesBannerTag = "Verified Phones"
    override val heroTitle = "Dhaka to Mumbai"
    override val heroSubtitle = "Admin-inspected new, used & dead smartphones."
    override val deadHeroTag = "Inspected & AI-Priced"
    override val deadHeroTitle = "Dead Phone Buy & Sell"
    override val deadHeroSubtitle = "Motherboard, display, water-damaged & parts-only devices verified by Admin."
    override val searchPlaceholder = "Search brand, model, city (Dhaka, Mumbai...)"
    override val deadSearchPlaceholder = "Search dead phone brand, model or fault..."
    override val filterAllRegions = "BD & IN"
    override val filterBangladesh = "Bangladesh (৳)"
    override val filterIndia = "India (₹)"
    override val filterAllConditions = "All"
    override val filterCategoryAll = "All Phones"
    override val filterCategoryDead = "Dead Phone Buy & Sell"
    override val filterAllBrands = "All Brands"
    override val filterAllDamages = "All Damage Types"
    override val emptyMarketTitle = "No matching phones live yet"
    override val emptyMarketSub = "Approved New, Used & Dead Phone listings from Bangladesh & India sellers appear here."
    override val emptyDeadTitle = "No dead phones live yet"
    override val emptyDeadSub = "Admin-inspected dead and faulty phones with verified IMEI & pricing appear here."
    override val loadMarketError = "Could not load phones"
    override val imeiVerifiedBadge = "IMEI Verified"
    override val ownerVerifiedBadge = "Ownership Verified"
    override val physicalInspectedBadge = "Physically Inspected"
    override val adminPricedBadge = "Admin Final Price"

    override val savedTitle = "Saved Phones"
    override val savedSubtitle = "Compare shortlisted devices across Bangladesh & India."
    override val savedEmptyTitle = "No saved phones yet"
    override val savedEmptySub = "Tap the heart icon on any listing to save it here."
    override val savedLoadError = "Could not load saved phones"
    override val savedRemoveDesc = "Remove from saved"

    override val studioTitle = "Seller Studio"
    override val studioSubtitle = "Submit new, used or dead phones and track admin inspection."
    override val studioEmptyTitle = "No phone listings yet"
    override val studioEmptySub = "Tap Sell Phone to list your phone for Bangladesh (BDT) or India (INR) buyers."
    override val studioSubmitPhoneBtn = "Sell Phone"
    override val buyerCannotSellTitle = "Seller Account Required"
    override val buyerCannotSellBody = "Register or sign in with a Seller account to submit phones for inspection."
    override val metricLive = "Live"
    override val metricPending = "Pending"
    override val metricRejected = "Rejected"
    override val metricSold = "Sold"
    override val feedbackPrefix = "Feedback"
    override val markSold = "Mark Sold"
    override val submitTitleNew = "Submit Phone Listing"
    override val submitTitleEdit = "Edit Listing"
    override val listingCategoryTitle = "Listing Category *"
    override val standardCategoryTitle = "New / Used Phone"
    override val standardCategorySub = "Working everyday smartphones"
    override val deadCategoryTitle = "Dead Phone Buy & Sell"
    override val deadCategorySub = "Faulty, broken or parts-only devices (Admin inspection required)"
    override val damageTypeTitle = "Phone Damage Type *"
    override val imeiLabel = "IMEI Number (8–20 digits) *"
    override val imeiHelper = "Admin verifies ownership & IMEI status"
    override val devicePhotosTitle = "Device Photos (up to 4) *"
    override val addPhotosCount: (Int) -> String = { n -> "Add Photos ($n/4)" }
    override val useStudioPreset = "Use Studio Preset"
    override val marketAndCondition = "Market & Condition"
    override val brandTitle = "Brand"
    override val brandLabel = "Brand *"
    override val modelLabel = "Phone Model * (e.g. iPhone 16 Pro Max)"
    override val expectedPriceLabel: (String, String) -> String = { code, sym -> "Expected Price in $code ($sym) *" }
    override val ramLabel = "RAM (GB) *"
    override val storageLabel = "Storage (GB) *"
    override val colorLabel = "Color *"
    override val warrantyLabel = "Warranty (Months)"
    override val batteryHealthLabel = "Battery Health (%)"
    override val sellerCityLabel: (String) -> String = { c -> "Seller City ($c) *" }
    override val boxSwitchLabel = "Original Box & Charger Included"
    override val negotiableSwitchLabel = "Price Negotiable"
    override val descriptionLabelStandard = "Condition, IMEI status & accessories (min 10 chars) *"
    override val descriptionLabelDead = "Describe faults, dead symptoms & working parts (min 10 chars) *"
    override val submitForApprovalBtn = "Submit for Admin Approval"
    override val submitForInspectionBtn = "Submit for Admin Inspection"
    override val updateAndResubmitBtn = "Update & Resubmit"
    override val photoProcessingError = "Could not process selected photo. Try another image."

    override val detailTitle = "Phone Details"
    override val detailUnavailableTitle = "Listing unavailable"
    override val detailUnavailableSub = "This phone may have been removed by the seller."
    override val detailLoadError = "Unable to load listing"
    override val adminFeedbackTitle = "Admin Feedback"
    override val inspectionReportTitle = "Admin Inspection & Verification"
    override val physicalReceivedLabel = "Physical Receipt"
    override val ownershipVerifiedLabel = "Ownership Check"
    override val imeiVerifiedLabel = "IMEI Status"
    override val yesLabel = "Verified"
    override val pendingLabel = "Pending"
    override val imeiDisplayLabel = "IMEI"
    override val adminNotesLabel = "Inspection Notes"
    override val adminApprovedPriceNote = "Admin-Approved Selling Price"
    override val geminiPriceTag = "Gemini AI Suggestion"
    override val chatgptPriceTag = "ChatGPT AI Suggestion"
    override val deviceSpecsTitle = "Device Specifications"
    override val specStorage = "Storage"
    override val specRam = "RAM"
    override val specColor = "Color"
    override val specBattery = "Battery"
    override val specWarranty = "Warranty"
    override val specWarrantyNone = "None"
    override val specBox = "Box"
    override val specPriceType = "Price Type"
    override val specConditionDescTitle = "Condition & Fault Details"
    override val editAndResubmit = "Edit & Resubmit"
    override val requestPurchaseBtn: (String) -> String = { p -> "Order Now ($p)" }
    override val orderDialogTitle = "Checkout & Payment"
    override val orderNameLabel = "Your Name *"
    override val orderCityLabel = "Delivery City *"
    override val orderAddressLabel = "Full Delivery Address *"
    override val orderPhoneLabel = "Contact Phone (min 6 digits) *"
    override val orderNoteLabel = "Message to Seller (Optional)"
    override val paymentMethodTitle = "Select Payment Option *"
    override val paymentRefLabelBkash = "bKash TrxID / Sender Number *"
    override val paymentRefLabelPhonePe = "PhonePe UTR / UPI Reference *"
    override val paymentCodHelper = "Pay cash upon delivery."
    override val sendOrderBtn = "Confirm Order"

    override val adminQueueTitle = "Admin Inspection & Dashboard"
    override val adminQueueSubtitle = "Inspect devices, verify IMEI/ownership, run Gemini & ChatGPT pricing and authorize Admins."
    override val adminRestrictedTitle = "Authorized Admin Access Only"
    override val adminRestrictedBody = "Admin dashboards require authorization by an existing Admin. Buyers and Sellers cannot self-assign Admin privileges."
    override val adminTabAll = "All"
    override val adminTabPending = "Pending"
    override val adminTabDead = "Dead Phones"
    override val adminTabApproved = "Approved"
    override val adminTabRejected = "Rejected"
    override val adminTabStaff = "Admin Access"
    override val adminAuthSectionTitle = "Authorize New Admin (Phone OTP)"
    override val adminAuthSectionSub = "Pre-authorize a verified BD (+880) or IN (+91) mobile number so they are securely granted Admin access upon OTP login."
    override val adminAuthLabelField = "Admin Label / Role Note (Optional)"
    override val authorizeAdminBtn = "Authorize Admin Phone"
    override val adminInvitesEmpty = "No additional Admin phone invites yet."
    override val adminEmptyPendingTitle = "No pending submissions"
    override val adminEmptyPendingSub = "Seller submissions waiting for inspection appear here."
    override val adminEmptyOtherTitle = "No listings in this view"
    override val adminEmptyOtherSub = "Switch tabs above to inspect other marketplace listings."
    override val inspectAndPriceBtn = "Inspect & Set Price"
    override val inspectionSheetTitle = "Admin Inspection & AI Valuation"
    override val inspectionChecklistTitle = "1. Physical Inspection & Verification"
    override val physicalReceivedToggle = "Phone physically received for inspection"
    override val ownershipVerifiedToggle = "Seller ownership verified"
    override val imeiVerifiedToggle = "IMEI clean & verified"
    override val featuredToggleLabel = "Mark as Featured"
    override val inspectionNotesField = "Physical inspection & fault findings"
    override val aiValuationTitle = "2. Gemini & ChatGPT AI Price Suggestions"
    override val getGeminiPriceBtn = "Get Gemini AI Price"
    override val getChatGptPriceBtn = "Get ChatGPT AI Price"
    override val aiLoadingText = "Analyzing device & parts value..."
    override val applyPriceBtn = "Apply Price"
    override val finalApprovedPriceField: (String) -> String = { code -> "3. Final Approved Price ($code) *" }
    override val approveAndPublishBtn = "Approve & Publish Listing"
    override val rejectTitle = "Reject Listing"
    override val rejectPrompt = "Tell the seller what needs to be updated before approval."
    override val rejectReasonField = "Rejection Reason *"
    override val rejectBtn = "Reject"
    override val approveBtn = "Approve"
    override val sellerPrefix = "Seller"
    override val buyerPrefix = "Buyer"

    override val ordersBuyerTitle = "My Orders"
    override val ordersSellerTitle = "Incoming Orders"
    override val ordersAdminTitle = "Marketplace Orders & Refunds"
    override val ordersBuyerSub = "Track payments, delivery progress, returns and refunds."
    override val ordersSellerSub = "Confirm orders, add shipping tracking and process returns."
    override val ordersAdminSub = "Monitor orders, deliveries, returns & refunds across BD & IN."
    override val ordersEmptyTitle = "No orders yet"
    override val ordersEmptyBuyerSub = "Order any approved new, used or dead phone from the marketplace."
    override val ordersEmptySellerSub = "Purchase requests from buyers will appear here."
    override val ordersEmptyAdminSub = "Orders placed by buyers will appear here."
    override val ordersLoadError = "Could not load orders"
    override val orderConfirmBtn = "Confirm Order"
    override val orderShipBtn = "Ship & Add Tracking"
    override val orderMarkDeliveredBtn = "Confirm Delivery"
    override val orderMarkCompletedBtn = "Complete Order"
    override val orderRequestReturnBtn = "Request Return & Refund"
    override val orderApproveReturnBtn = "Approve Return"
    override val orderIssueRefundBtn = "Issue Refund"
    override val orderCancelBtn = "Cancel"
    override val orderAdminCancelBtn = "Admin Cancel"
    override val shipDialogTitle = "Add Delivery Tracking"
    override val trackingNumberLabel = "Courier & Tracking ID *"
    override val returnDialogTitle = "Request Return & Refund"
    override val returnReasonLabel = "Reason for return *"
    override val refundDialogTitle = "Issue Refund"
    override val refundAmountLabel = "Refund Amount *"
    override val refundNoteLabel = "Refund TrxID / Note *"
    override val trackingPrefix = "Tracking"
    override val returnReasonPrefix = "Return Reason"
    override val refundPrefix = "Refund"
    override val paymentRefPrefix = "Ref"

    override val accountTitle = "Account & Settings"
    override val activeRegionLabel = "Active Region"
    override val appSettingsTitle = "Language Settings"
    override val accountShortcutsTitle = "Quick Dashboards"
    override val accountRecoveryTitle = "Security & Account Recovery"
    override val accountRecoveryVerifiedSub: (String) -> String = { p -> "Verified recovery phone: $p" }
    override val adminWorkspaceTitle = "Admin Workspace View"
    override val adminWorkspaceSub = "Switch between Admin inspection, Seller listing tools, and Buyer marketplace."
    override val editDetailsTitle = "Edit Details"
    override val displayNameLabel = "Display Name *"
    override val shopNameLabel = "Shop / Store Name"
    override val cityLabel = "City *"
    override val phoneNumberLabel = "Phone Number"

    override val msgWelcome = "Welcome to Mobile Bazar!"
    override val msgAccountUpdated = "Account settings updated"
    override val msgLanguageUpdated = "Language switched to English"
    override val msgListingSubmitted = "Listing submitted for Admin inspection"
    override val msgListingResubmitted = "Listing updated and sent for re-inspection"
    override val msgMarkedSold = "Marked as Sold"
    override val msgListingDeleted = "Listing removed"
    override val msgApprovedPublished = "Inspection saved & listing published"
    override val msgRejectedWithFeedback = "Listing rejected with feedback"
    override val msgSavedWishlist = "Saved to wishlist"
    override val msgRemovedWishlist = "Removed from wishlist"
    override val msgOrderPlaced = "Order placed successfully"
    override val msgOrderUpdated: (String) -> String = { st -> "Order updated: $st" }
    override val msgReturnRequested = "Return & refund request submitted"
    override val msgRefundIssued = "Refund issued and order closed"
    override val msgAdminAuthorized = "New Admin mobile number authorized"
    override val msgAdminRevoked = "Admin authorization removed"

    override val valEnterBrand = "Enter a brand name."
    override val valEnterModel = "Enter a phone model."
    override val valEnterPrice = "Enter a valid price."
    override val valRamRange = "RAM must be 1 to 64 GB."
    override val valStorageRange = "Storage must be 16 to 2048 GB."
    override val valEnterColor = "Enter device color."
    override val valEnterCity = "Enter seller city."
    override val valBatteryRange = "Battery health must be 1% to 100%."
    override val valWarrantyRange = "Warranty must be 0 to 60 months."
    override val valDescMinLength = "Description must be at least 10 characters."
    override val valImeiRequired = "Enter a valid 8–20 digit IMEI for Dead Phone listings."
    override val valDeadPhotoRequired = "Upload at least 1 photo of the dead phone."
    override val valNameRequired = "Name is required."
    override val valAddressRequired = "Full delivery address is required."
    override val valPhoneMin = "Phone must be at least 6 characters."
    override val valPaymentRefRequired = "Enter your bKash TrxID or PhonePe reference."
    override val valReasonRequired = "Please provide a reason."
    override val valTrackingRequired = "Please enter courier tracking details."
    override val valRefundAmountInvalid = "Enter a valid refund amount."

    override val invoiceLabel = "Invoice"
    override val shareInvoicePdf = "Share PDF Bill"
    override val openInvoicePdf = "Open PDF Bill"
    override val invoiceDateLabel = "Date"
    override val taxInvoiceHeader = "TAX INVOICE"
    override val billToCustomerTitle = "Bill To Customer"
    override val customerNameLabel = "Customer Name *"
    override val customerPhoneLabel = "Customer Phone *"
    override val phoneNameShort = "Phone Name"
    override val qtyShortLabel = "Qty"
    override val unitPriceLabel = "Unit Price"
    override val amountLabel = "Amount"
    override val subtotalLabel = "Subtotal"
    override val discountLabel = "Discount"
    override val taxableAmountLabel = "Taxable Value"
    override val gstLabel = "GST"
    override val finalTotalLabel = "Grand Total"
    override val authorizedInvoiceFooter = "Computer-generated Mobile Bazar Tax Invoice"

    override val invoicesTitle = "Bills & Invoices"
    override val invoicesSubtitle = "Generate GST bills with customer details and export PDF invoices."
    override val invoicesEmptyTitle = "No bills generated yet"
    override val invoicesEmptySub = "Tap New Bill to create a shop tax invoice or open any order bill."
    override val createBillBtn = "New Bill"
    override val viewPdfBillBtn = "Bill / PDF"
    override val purchasePriceLabel: (String, String) -> String = { code, sym -> "Purchase / Cost Price $code ($sym)" }
    override val sellingPriceLabel: (String, String) -> String = { code, sym -> "Selling Price $code ($sym) *" }
    override val discountInputLabel: (String) -> String = { sym -> "Discount Amount ($sym)" }
    override val gstRateTitle = "Auto GST Rate (%)"
    override val stockQtyLabel = "Stock Quantity *"
    override val lowStockAlertLabel = "Low Stock Alert At"
    override val inStockLabel: (Long) -> String = { n -> "In Stock: $n" }
    override val lowStockBadge: (Long) -> String = { n -> "Low: $n left" }
    override val outOfStockBadge = "Out of Stock"
    override val profitMarginLabel = "Profit Margin"
    override val stockValueLabel = "Stock Value"
    override val manageStockPricingBtn = "Stock & Price"
    override val createShopBillBtn = "Bill"
    override val selectInventoryOptionalLabel = "Pick Phone From Stock (Optional)"
    override val manualEntryLabel = "Manual Entry"
    override val customerAddressOptionalLabel = "Customer Address (Optional)"
    override val billNotesOptionalLabel = "Invoice Notes / Warranty (Optional)"
    override val paymentStatusTitle = "Payment Status"
    override val quantityLabel = "Quantity"
    override val autoGstPreviewTitle = "Auto GST & Final Calculation"
    override val searchInvoicesPlaceholder = "Search invoice #, customer name, phone or phone model..."
    override val msgStockUpdated = "Stock & pricing updated"
    override val msgInvoiceCreated = "Invoice generated successfully"
    override val msgInvoiceDeleted = "Invoice removed"
    override val valInvalidStock = "Enter valid stock quantity (0–10,000)."
    override val valInvalidDiscount = "Discount cannot exceed total amount."
}

fun stringsFor(language: AppLanguage): AppStrings = when (language) {
    AppLanguage.BN -> StringsBn
    AppLanguage.EN -> StringsEn
}

val LocalStrings = staticCompositionLocalOf<AppStrings> { StringsBn }
