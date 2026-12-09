package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.AiPriceSuggestion
import com.example.data.ai.AiPricingService
import com.example.data.local.LanguagePreferences
import com.example.data.model.AdminInvite
import com.example.data.model.AppLanguage
import com.example.data.model.DeadDamageType
import com.example.data.model.ImagePreset
import com.example.data.model.InvoiceRecord
import com.example.data.model.ListingCategory
import com.example.data.model.MarketCountry
import com.example.data.model.MarketCurrency
import com.example.data.model.MarketplaceOrder
import com.example.data.model.OrderStatus
import com.example.data.model.PaymentMethod
import com.example.data.model.PaymentStatus
import com.example.data.model.PhoneCondition
import com.example.data.model.PhoneListing
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.data.model.UserRole
import com.example.data.model.WishlistItem
import com.example.data.repository.MarketplaceRepository
import com.example.ui.i18n.stringsFor
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class MarketplaceFilters(
    val searchQuery: String = "",
    val countryFilter: String = "ALL", // ALL, BD, IN
    val categoryFilter: String = "ALL", // ALL, STANDARD, DEAD_PHONE
    val conditionFilter: String = "ALL", // ALL, NEW, USED
    val brandFilter: String = "ALL",
    val damageFilter: String = "ALL", // ALL or DeadDamageType.name
    val displayCurrency: MarketCurrency = MarketCurrency.BDT
)

sealed interface ActionFeedback {
    data class Success(val message: String) : ActionFeedback
    data class Error(val message: String) : ActionFeedback
}

@OptIn(ExperimentalCoroutinesApi::class)
class MarketplaceViewModel(
    private val repository: MarketplaceRepository,
    private val aiPricingService: AiPricingService,
    private val languagePreferences: LanguagePreferences,
    val currentUserId: String,
    val currentEmail: String?,
    val currentPhoneNumber: String?
) : ViewModel() {

    val isBootstrappedAdmin: Boolean = repository.isCurrentUserBootstrappedAdmin()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _feedback = MutableSharedFlow<ActionFeedback>()
    val feedback: SharedFlow<ActionFeedback> = _feedback.asSharedFlow()

    private val _filters = MutableStateFlow(MarketplaceFilters())
    val filters: StateFlow<MarketplaceFilters> = _filters.asStateFlow()

    private val _adminWorkspaceOverride = MutableStateFlow<UserRole?>(null)
    val adminWorkspaceOverride: StateFlow<UserRole?> = _adminWorkspaceOverride.asStateFlow()

    private val _geminiSuggestionState = MutableStateFlow<UiState<AiPriceSuggestion?>>(UiState.Success(null))
    val geminiSuggestionState: StateFlow<UiState<AiPriceSuggestion?>> = _geminiSuggestionState.asStateFlow()

    private val _chatgptSuggestionState = MutableStateFlow<UiState<AiPriceSuggestion?>>(UiState.Success(null))
    val chatgptSuggestionState: StateFlow<UiState<AiPriceSuggestion?>> = _chatgptSuggestionState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.claimAdminInviteIfAuthorized()
        }
    }

    val currentLanguage: StateFlow<AppLanguage> = languagePreferences.languageFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), AppLanguage.BN)

    val isAdminDoc: StateFlow<Boolean> = repository.observeAdminDocExists(currentUserId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), false)

    val effectiveIsAdmin: StateFlow<Boolean> = isAdminDoc
        .map { hasDoc -> isBootstrappedAdmin || hasDoc }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), isBootstrappedAdmin)

    val profileState: StateFlow<UiState<UserProfile?>> = repository.observeUserProfile(currentUserId)
        .toUiState("Failed to load user profile")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val activeRole: StateFlow<UserRole?> = combine(
        profileState,
        effectiveIsAdmin,
        _adminWorkspaceOverride
    ) { profileUi, isAdmin, override ->
        val profile = (profileUi as? UiState.Success)?.data ?: return@combine null
        if (isAdmin && override != null) override else profile.parsedRole
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), null)

    val approvedListingsState: StateFlow<UiState<List<PhoneListing>>> =
        repository.observeApprovedListings(currentUserId)
            .toUiState("Failed to load marketplace listings")
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val filteredMarketListings: StateFlow<UiState<List<PhoneListing>>> = combine(
        approvedListingsState,
        _filters
    ) { listingsUi, currentFilters ->
        filterListings(listingsUi, currentFilters, forceDeadOnly = false)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val filteredDeadListings: StateFlow<UiState<List<PhoneListing>>> = combine(
        approvedListingsState,
        _filters
    ) { listingsUi, currentFilters ->
        filterListings(listingsUi, currentFilters, forceDeadOnly = true)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    private fun filterListings(
        listingsUi: UiState<List<PhoneListing>>,
        currentFilters: MarketplaceFilters,
        forceDeadOnly: Boolean
    ): UiState<List<PhoneListing>> = when (listingsUi) {
        is UiState.Loading -> UiState.Loading
        is UiState.Error -> listingsUi
        is UiState.Success -> {
            val q = currentFilters.searchQuery.trim().lowercase()
            val filtered = listingsUi.data.filter { item ->
                val matchesCategory = when {
                    forceDeadOnly -> item.isDeadPhone
                    currentFilters.categoryFilter == ListingCategory.DEAD_PHONE.name -> item.isDeadPhone
                    currentFilters.categoryFilter == ListingCategory.STANDARD.name -> !item.isDeadPhone
                    else -> true
                }
                val matchesCountry = currentFilters.countryFilter == "ALL" ||
                    item.country == currentFilters.countryFilter
                val matchesCondition = forceDeadOnly ||
                    currentFilters.categoryFilter == ListingCategory.DEAD_PHONE.name ||
                    currentFilters.conditionFilter == "ALL" ||
                    item.condition == currentFilters.conditionFilter
                val matchesBrand = currentFilters.brandFilter == "ALL" ||
                    item.brand.equals(currentFilters.brandFilter, ignoreCase = true)
                val matchesDamage = (!forceDeadOnly && currentFilters.categoryFilter != ListingCategory.DEAD_PHONE.name) ||
                    currentFilters.damageFilter == "ALL" ||
                    item.damageType == currentFilters.damageFilter
                val matchesQuery = q.isEmpty() ||
                    item.brand.lowercase().contains(q) ||
                    item.model.lowercase().contains(q) ||
                    item.city.lowercase().contains(q) ||
                    item.sellerName.lowercase().contains(q) ||
                    item.description.lowercase().contains(q) ||
                    item.color.lowercase().contains(q) ||
                    (item.damageType?.lowercase()?.contains(q) == true)
                matchesCategory && matchesCountry && matchesCondition && matchesBrand && matchesDamage && matchesQuery
            }
            UiState.Success(filtered)
        }
    }

    val sellerListingsState: StateFlow<UiState<List<PhoneListing>>> = combine(
        profileState,
        effectiveIsAdmin
    ) { profileUi, isAdmin ->
        val profile = (profileUi as? UiState.Success)?.data
        profile != null && (profile.parsedRole == UserRole.SELLER || isAdmin)
    }.flatMapLatest { shouldObserve ->
        if (!shouldObserve) flowOf(UiState.Success(emptyList()))
        else repository.observeSellerListings(currentUserId).toUiState("Failed to load your listings")
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val adminListingsState: StateFlow<UiState<List<PhoneListing>>> =
        effectiveIsAdmin.flatMapLatest { isAdmin ->
            if (!isAdmin) flowOf(UiState.Success(emptyList()))
            else repository.observeAllListingsForAdmin(currentUserId).toUiState("Failed to load moderation queue")
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val adminInvitesState: StateFlow<UiState<List<AdminInvite>>> =
        effectiveIsAdmin.flatMapLatest { isAdmin ->
            if (!isAdmin) flowOf(UiState.Success(emptyList()))
            else repository.observeAdminInvites(currentUserId).toUiState("Failed to load admin invites")
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val wishlistState: StateFlow<UiState<List<WishlistItem>>> =
        repository.observeWishlist(currentUserId)
            .toUiState("Failed to load saved phones")
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val savedListingIds: StateFlow<Set<String>> = wishlistState
        .map { ui ->
            (ui as? UiState.Success)?.data?.map { it.listingId }?.toSet() ?: emptySet()
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptySet())

    val buyerOrdersState: StateFlow<UiState<List<MarketplaceOrder>>> =
        repository.observeBuyerOrders(currentUserId)
            .toUiState("Failed to load your orders")
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val sellerOrdersState: StateFlow<UiState<List<MarketplaceOrder>>> = combine(
        profileState,
        effectiveIsAdmin
    ) { profileUi, isAdmin ->
        val profile = (profileUi as? UiState.Success)?.data
        profile != null && (profile.parsedRole == UserRole.SELLER || isAdmin)
    }.flatMapLatest { shouldObserve ->
        if (!shouldObserve) flowOf(UiState.Success(emptyList()))
        else repository.observeSellerOrders(currentUserId).toUiState("Failed to load incoming orders")
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val adminOrdersState: StateFlow<UiState<List<MarketplaceOrder>>> =
        effectiveIsAdmin.flatMapLatest { isAdmin ->
            if (!isAdmin) flowOf(UiState.Success(emptyList()))
            else repository.observeAllOrdersForAdmin(currentUserId).toUiState("Failed to load marketplace orders")
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val invoicesState: StateFlow<UiState<List<InvoiceRecord>>> =
        effectiveIsAdmin.flatMapLatest { isAdmin ->
            if (isAdmin) repository.observeAllInvoicesForAdmin(currentUserId).toUiState("Failed to load invoices")
            else repository.observeUserInvoices(currentUserId).toUiState("Failed to load invoices")
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    fun observeListing(listingId: String): Flow<UiState<PhoneListing?>> =
        repository.observeListingById(currentUserId, listingId)
            .toUiState("Failed to load phone details")

    fun updateSearchQuery(query: String) {
        _filters.value = _filters.value.copy(searchQuery = query)
    }

    fun updateCountryFilter(countryCode: String) {
        val nextCurrency = when (countryCode) {
            MarketCountry.BD.code -> MarketCurrency.BDT
            MarketCountry.IN.code -> MarketCurrency.INR
            else -> _filters.value.displayCurrency
        }
        _filters.value = _filters.value.copy(countryFilter = countryCode, displayCurrency = nextCurrency)
    }

    fun updateCategoryAndConditionFilter(categoryFilter: String, conditionFilter: String) {
        _filters.value = _filters.value.copy(
            categoryFilter = categoryFilter,
            conditionFilter = conditionFilter,
            damageFilter = if (categoryFilter == ListingCategory.DEAD_PHONE.name) _filters.value.damageFilter else "ALL"
        )
    }

    fun updateBrandFilter(brand: String) {
        _filters.value = _filters.value.copy(brandFilter = brand)
    }

    fun updateDamageFilter(damageType: String) {
        _filters.value = _filters.value.copy(damageFilter = damageType)
    }

    fun setDisplayCurrency(currency: MarketCurrency) {
        _filters.value = _filters.value.copy(displayCurrency = currency)
    }

    fun switchAdminWorkspace(role: UserRole) {
        if (effectiveIsAdmin.value) {
            _adminWorkspaceOverride.value = role
        }
    }

    fun changeLanguage(language: AppLanguage, showConfirmation: Boolean = true) {
        viewModelScope.launch {
            languagePreferences.setLanguage(language)
            val hasProfile = (profileState.value as? UiState.Success)?.data != null
            if (hasProfile) {
                repository.updatePreferredLanguage(language)
            }
            if (showConfirmation) {
                _feedback.emit(ActionFeedback.Success(stringsFor(language).msgLanguageUpdated))
            }
        }
    }

    fun completeOnboarding(
        displayName: String,
        role: UserRole,
        country: MarketCountry,
        city: String,
        phoneNumber: String?,
        shopName: String?
    ) {
        viewModelScope.launch {
            val lang = currentLanguage.value
            val str = stringsFor(lang)
            _isBusy.value = true
            val result = repository.createUserProfile(displayName, role, country, city, phoneNumber, shopName, lang)
            _isBusy.value = false
            result.fold(
                onSuccess = {
                    _filters.value = _filters.value.copy(displayCurrency = country.currency)
                    _feedback.emit(ActionFeedback.Success(str.msgWelcome))
                },
                onFailure = { e ->
                    _feedback.emit(ActionFeedback.Error(e.localizedMessage ?: str.loadingAccountError))
                }
            )
        }
    }

    fun updateProfile(
        displayName: String,
        country: MarketCountry,
        city: String,
        phoneNumber: String?,
        shopName: String?
    ) {
        viewModelScope.launch {
            val lang = currentLanguage.value
            val str = stringsFor(lang)
            _isBusy.value = true
            val result = repository.updateUserProfile(displayName, country, city, phoneNumber, shopName, lang)
            _isBusy.value = false
            result.fold(
                onSuccess = {
                    _filters.value = _filters.value.copy(displayCurrency = country.currency)
                    _feedback.emit(ActionFeedback.Success(str.msgAccountUpdated))
                },
                onFailure = { e ->
                    _feedback.emit(ActionFeedback.Error(e.localizedMessage ?: str.loadingAccountError))
                }
            )
        }
    }

    fun authorizeAdminPhone(e164Phone: String, label: String?) {
        viewModelScope.launch {
            val str = stringsFor(currentLanguage.value)
            _isBusy.value = true
            val res = repository.authorizeAdminByPhone(e164Phone, label)
            _isBusy.value = false
            res.fold(
                onSuccess = { _feedback.emit(ActionFeedback.Success(str.msgAdminAuthorized)) },
                onFailure = { e -> _feedback.emit(ActionFeedback.Error(e.localizedMessage ?: "Failed to authorize admin")) }
            )
        }
    }

    fun revokeAdminInvite(phoneKey: String) {
        viewModelScope.launch {
            val str = stringsFor(currentLanguage.value)
            _isBusy.value = true
            val res = repository.revokeAdminInvite(phoneKey)
            _isBusy.value = false
            res.fold(
                onSuccess = { _feedback.emit(ActionFeedback.Success(str.msgAdminRevoked)) },
                onFailure = { e -> _feedback.emit(ActionFeedback.Error(e.localizedMessage ?: "Failed to revoke invite")) }
            )
        }
    }

    fun submitListing(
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
        photosBase64: List<String>,
        onDone: () -> Unit
    ) {
        viewModelScope.launch {
            val str = stringsFor(currentLanguage.value)
            _isBusy.value = true
            val result = if (editingListingId.isNullOrBlank()) {
                repository.submitListing(
                    sellerName, brand, model, condition, listingCategory, damageType, imei,
                    country, price, purchasePrice, discountAmount, gstRatePct, stockQty, lowStockThreshold,
                    storageGb, ramGb, color, city, batteryHealthPct,
                    warrantyMonths, boxIncluded, negotiable, description, imagePreset, photosBase64
                ).map { Unit }
            } else {
                repository.updateSellerListing(
                    editingListingId, sellerName, brand, model, condition, listingCategory, damageType, imei,
                    country, price, purchasePrice, discountAmount, gstRatePct, stockQty, lowStockThreshold,
                    storageGb, ramGb, color, city, batteryHealthPct,
                    warrantyMonths, boxIncluded, negotiable, description, imagePreset, photosBase64
                )
            }
            _isBusy.value = false
            result.fold(
                onSuccess = {
                    val msg = if (editingListingId.isNullOrBlank()) str.msgListingSubmitted else str.msgListingResubmitted
                    _feedback.emit(ActionFeedback.Success(msg))
                    onDone()
                },
                onFailure = { e ->
                    _feedback.emit(ActionFeedback.Error(e.localizedMessage ?: "Failed to submit listing"))
                }
            )
        }
    }

    fun adjustListingStock(listing: PhoneListing, delta: Long) {
        val nextStock = (listing.stockQty + delta).coerceIn(0L, 10_000L)
        if (nextStock == listing.stockQty) return
        viewModelScope.launch {
            val str = stringsFor(currentLanguage.value)
            _isBusy.value = true
            val res = repository.updateListingStockAndPricing(
                listingId = listing.id,
                stockQty = nextStock,
                purchasePrice = listing.purchasePrice,
                sellingPrice = listing.displayPrice,
                discountAmount = listing.discountAmount.coerceIn(0L, listing.displayPrice),
                gstRatePct = listing.gstRatePct,
                lowStockThreshold = listing.lowStockThreshold
            )
            _isBusy.value = false
            res.fold(
                onSuccess = { _feedback.emit(ActionFeedback.Success(str.msgStockUpdated)) },
                onFailure = { e -> _feedback.emit(ActionFeedback.Error(e.localizedMessage ?: "Failed to update stock")) }
            )
        }
    }

    fun updateStockAndPricing(
        listingId: String,
        stockQty: Long,
        purchasePrice: Long,
        sellingPrice: Long,
        discountAmount: Long,
        gstRatePct: Long,
        lowStockThreshold: Long,
        onDone: () -> Unit = {}
    ) {
        viewModelScope.launch {
            val str = stringsFor(currentLanguage.value)
            _isBusy.value = true
            val res = repository.updateListingStockAndPricing(
                listingId = listingId,
                stockQty = stockQty,
                purchasePrice = purchasePrice,
                sellingPrice = sellingPrice,
                discountAmount = discountAmount,
                gstRatePct = gstRatePct,
                lowStockThreshold = lowStockThreshold
            )
            _isBusy.value = false
            res.fold(
                onSuccess = {
                    _feedback.emit(ActionFeedback.Success(str.msgStockUpdated))
                    onDone()
                },
                onFailure = { e -> _feedback.emit(ActionFeedback.Error(e.localizedMessage ?: "Failed to update stock")) }
            )
        }
    }

    fun resetAiSuggestions(existingListing: PhoneListing? = null) {
        _geminiSuggestionState.value = UiState.Success(
            existingListing?.geminiSuggestedPrice?.let { price ->
                AiPriceSuggestion(
                    providerName = "Gemini AI",
                    suggestedPrice = price,
                    currencyCode = existingListing.currency,
                    note = existingListing.geminiPriceNote.orEmpty()
                )
            }
        )
        _chatgptSuggestionState.value = UiState.Success(
            existingListing?.chatgptSuggestedPrice?.let { price ->
                AiPriceSuggestion(
                    providerName = "ChatGPT AI",
                    suggestedPrice = price,
                    currencyCode = existingListing.currency,
                    note = existingListing.chatgptPriceNote.orEmpty()
                )
            }
        )
    }

    fun requestGeminiPriceSuggestion(listing: PhoneListing, inspectionNotes: String?) {
        viewModelScope.launch {
            _geminiSuggestionState.value = UiState.Loading
            val res = aiPricingService.suggestPriceWithGemini(listing, currentLanguage.value, inspectionNotes)
            res.fold(
                onSuccess = { _geminiSuggestionState.value = UiState.Success(it) },
                onFailure = { e -> _geminiSuggestionState.value = UiState.Error(e.localizedMessage ?: "Gemini AI failed") }
            )
        }
    }

    fun requestChatGptPriceSuggestion(listing: PhoneListing, inspectionNotes: String?) {
        viewModelScope.launch {
            _chatgptSuggestionState.value = UiState.Loading
            val res = aiPricingService.suggestPriceWithChatGpt(listing, currentLanguage.value, inspectionNotes)
            res.fold(
                onSuccess = { _chatgptSuggestionState.value = UiState.Success(it) },
                onFailure = { e -> _chatgptSuggestionState.value = UiState.Error(e.localizedMessage ?: "ChatGPT AI failed") }
            )
        }
    }

    fun saveAdminInspectionAndPricing(
        listingId: String,
        physicalReceived: Boolean,
        ownershipVerified: Boolean,
        imeiVerified: Boolean,
        featured: Boolean,
        inspectionNotes: String?,
        finalApprovedPrice: Long,
        approve: Boolean,
        rejectionReason: String?,
        onDone: () -> Unit = {}
    ) {
        viewModelScope.launch {
            val str = stringsFor(currentLanguage.value)
            _isBusy.value = true
            val gemini = (_geminiSuggestionState.value as? UiState.Success)?.data
            val chatgpt = (_chatgptSuggestionState.value as? UiState.Success)?.data
            val res = repository.saveAdminInspectionAndPricing(
                listingId = listingId,
                physicalReceived = physicalReceived,
                ownershipVerified = ownershipVerified,
                imeiVerified = imeiVerified,
                featured = featured,
                inspectionNotes = inspectionNotes,
                geminiSuggestedPrice = gemini?.suggestedPrice,
                geminiPriceNote = gemini?.note,
                chatgptSuggestedPrice = chatgpt?.suggestedPrice,
                chatgptPriceNote = chatgpt?.note,
                finalApprovedPrice = finalApprovedPrice,
                approve = approve,
                rejectionReason = rejectionReason
            )
            _isBusy.value = false
            res.fold(
                onSuccess = {
                    val msg = if (approve) str.msgApprovedPublished else str.msgRejectedWithFeedback
                    _feedback.emit(ActionFeedback.Success(msg))
                    onDone()
                },
                onFailure = { e ->
                    _feedback.emit(ActionFeedback.Error(e.localizedMessage ?: "Inspection update failed"))
                }
            )
        }
    }

    fun markListingSold(listingId: String) {
        viewModelScope.launch {
            val str = stringsFor(currentLanguage.value)
            _isBusy.value = true
            val res = repository.markListingSold(listingId)
            _isBusy.value = false
            res.fold(
                onSuccess = { _feedback.emit(ActionFeedback.Success(str.msgMarkedSold)) },
                onFailure = { e -> _feedback.emit(ActionFeedback.Error(e.localizedMessage ?: "Failed to mark sold")) }
            )
        }
    }

    fun deleteListing(listingId: String, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            val str = stringsFor(currentLanguage.value)
            _isBusy.value = true
            val res = repository.deleteListing(listingId)
            _isBusy.value = false
            res.fold(
                onSuccess = {
                    _feedback.emit(ActionFeedback.Success(str.msgListingDeleted))
                    onDone()
                },
                onFailure = { e -> _feedback.emit(ActionFeedback.Error(e.localizedMessage ?: "Failed to delete listing")) }
            )
        }
    }

    fun reviewListing(listingId: String, approve: Boolean, rejectionReason: String?) {
        viewModelScope.launch {
            val str = stringsFor(currentLanguage.value)
            _isBusy.value = true
            val res = repository.reviewListing(listingId, approve, rejectionReason)
            _isBusy.value = false
            res.fold(
                onSuccess = {
                    val msg = if (approve) str.msgApprovedPublished else str.msgRejectedWithFeedback
                    _feedback.emit(ActionFeedback.Success(msg))
                },
                onFailure = { e -> _feedback.emit(ActionFeedback.Error(e.localizedMessage ?: "Review action failed")) }
            )
        }
    }

    fun toggleWishlist(listing: PhoneListing, currentlySaved: Boolean) {
        viewModelScope.launch {
            val str = stringsFor(currentLanguage.value)
            val res = repository.toggleWishlist(listing, currentlySaved)
            res.fold(
                onSuccess = { saved ->
                    val msg = if (saved) str.msgSavedWishlist else str.msgRemovedWishlist
                    _feedback.emit(ActionFeedback.Success(msg))
                },
                onFailure = { e -> _feedback.emit(ActionFeedback.Error(e.localizedMessage ?: "Could not update wishlist")) }
            )
        }
    }

    fun placeOrder(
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
    ) {
        viewModelScope.launch {
            val str = stringsFor(currentLanguage.value)
            _isBusy.value = true
            val res = repository.placeOrder(
                listing, buyerName, deliveryCity, deliveryAddress,
                contactPhone, quantity, discountAmount, gstRatePct,
                paymentMethod, paymentReference, buyerNote
            )
            _isBusy.value = false
            res.fold(
                onSuccess = {
                    _feedback.emit(ActionFeedback.Success(str.msgOrderPlaced))
                    onDone()
                },
                onFailure = { e -> _feedback.emit(ActionFeedback.Error(e.localizedMessage ?: "Failed to place order")) }
            )
        }
    }

    fun createShopInvoice(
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
    ) {
        viewModelScope.launch {
            val str = stringsFor(currentLanguage.value)
            _isBusy.value = true
            val res = repository.createInvoiceAndAdjustStock(
                issuerName = issuerName,
                shopName = shopName,
                listing = listing,
                brand = brand,
                model = model,
                imei = imei,
                customerName = customerName,
                customerPhone = customerPhone,
                customerAddress = customerAddress,
                country = country,
                quantity = quantity,
                purchasePrice = purchasePrice,
                unitPrice = unitPrice,
                discountAmount = discountAmount,
                gstRatePct = gstRatePct,
                paymentMethod = paymentMethod,
                paymentStatus = paymentStatus,
                paymentReference = paymentReference,
                notes = notes
            )
            _isBusy.value = false
            res.fold(
                onSuccess = { invoice ->
                    _feedback.emit(ActionFeedback.Success(str.msgInvoiceCreated))
                    onCreated(invoice)
                },
                onFailure = { e -> _feedback.emit(ActionFeedback.Error(e.localizedMessage ?: "Failed to generate invoice")) }
            )
        }
    }

    fun deleteInvoice(invoiceId: String) {
        viewModelScope.launch {
            val str = stringsFor(currentLanguage.value)
            _isBusy.value = true
            val res = repository.deleteInvoice(invoiceId)
            _isBusy.value = false
            res.fold(
                onSuccess = { _feedback.emit(ActionFeedback.Success(str.msgInvoiceDeleted)) },
                onFailure = { e -> _feedback.emit(ActionFeedback.Error(e.localizedMessage ?: "Failed to delete invoice")) }
            )
        }
    }

    fun updateOrderStatus(orderId: String, newStatus: OrderStatus, trackingNote: String? = null) {
        viewModelScope.launch {
            val str = stringsFor(currentLanguage.value)
            _isBusy.value = true
            val res = repository.updateOrderStatus(orderId, newStatus, trackingNote)
            _isBusy.value = false
            res.fold(
                onSuccess = { _feedback.emit(ActionFeedback.Success(str.msgOrderUpdated(str.orderStatusLabel(newStatus)))) },
                onFailure = { e -> _feedback.emit(ActionFeedback.Error(e.localizedMessage ?: "Failed to update order")) }
            )
        }
    }

    fun requestOrderReturn(orderId: String, reason: String) {
        viewModelScope.launch {
            val str = stringsFor(currentLanguage.value)
            _isBusy.value = true
            val res = repository.requestOrderReturn(orderId, reason)
            _isBusy.value = false
            res.fold(
                onSuccess = { _feedback.emit(ActionFeedback.Success(str.msgReturnRequested)) },
                onFailure = { e -> _feedback.emit(ActionFeedback.Error(e.localizedMessage ?: "Failed to request return")) }
            )
        }
    }

    fun issueOrderRefund(orderId: String, amount: Long, note: String) {
        viewModelScope.launch {
            val str = stringsFor(currentLanguage.value)
            _isBusy.value = true
            val res = repository.issueOrderRefund(orderId, amount, note)
            _isBusy.value = false
            res.fold(
                onSuccess = { _feedback.emit(ActionFeedback.Success(str.msgRefundIssued)) },
                onFailure = { e -> _feedback.emit(ActionFeedback.Error(e.localizedMessage ?: "Failed to issue refund")) }
            )
        }
    }

    private fun <T> Flow<T>.toUiState(fallbackMessage: String): Flow<UiState<T>> =
        map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, fallbackMessage, rootError)
                emit(UiState.Error(rootError.localizedMessage ?: fallbackMessage))
            }

    private companion object {
        const val TAG = "MarketplaceVM"
        const val STOP_TIMEOUT_MS = 5000L
    }
}
