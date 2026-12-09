package com.example.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.R
import com.example.data.ai.AiPricingService
import com.example.data.firebase.signOut
import com.example.data.local.LanguagePreferences
import com.example.data.model.AppLanguage
import com.example.data.model.PhoneListing
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.data.model.UserRole
import com.example.data.repository.MarketplaceRepository
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.StatusPill
import com.example.ui.i18n.LocalStrings
import com.example.ui.screens.AccountScreen
import com.example.ui.screens.AdminApprovalsScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.InvoicesScreen
import com.example.ui.screens.ListingDetailScreen
import com.example.ui.screens.MarketplaceScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.OrdersScreen
import com.example.ui.screens.SavedScreen
import com.example.ui.screens.SellerStudioScreen
import com.example.ui.screens.SubmitListingScreen
import com.example.ui.theme.DeepBlackBackground
import com.example.ui.theme.NavBarDarkSurface
import com.example.ui.theme.NavIconActivePeach
import com.example.ui.theme.NavPillActiveBrown
import com.example.ui.theme.OrangeSellFabBg
import com.example.ui.theme.OrangeSellFabText
import com.example.ui.theme.TextMutedSlate
import com.example.ui.theme.TextPrimaryWhite
import com.example.ui.viewmodel.ActionFeedback
import com.example.ui.viewmodel.MarketplaceViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

const val ROUTE_MARKET = "market"
const val ROUTE_APPROVALS = "admin"
const val ROUTE_ACCOUNT = "account"
const val ROUTE_SAVED = "saved"
const val ROUTE_STUDIO = "studio"
const val ROUTE_ORDERS = "orders"
const val ROUTE_INVOICES = "invoices"
const val ROUTE_DETAIL = "listing_detail/{listingId}"
const val ROUTE_SUBMIT = "submit_listing?editId={editId}"

data class TopTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

@Composable
fun AppContent(
    currentLanguage: AppLanguage,
    onSelectLanguage: (AppLanguage) -> Unit
) {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(
            currentLanguage = currentLanguage,
            onSelectLanguage = onSelectLanguage,
            onAuthSuccess = { currentUser = Firebase.auth.currentUser }
        )
    } else {
        key(user.uid) {
            AuthenticatedMobileBazar(
                currentUserId = user.uid,
                userDisplayName = user.displayName ?: "",
                userEmail = user.email,
                userPhone = user.phoneNumber
            )
        }
    }
}

@Composable
private fun AuthenticatedMobileBazar(
    currentUserId: String,
    userDisplayName: String,
    userEmail: String?,
    userPhone: String?
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val strings = LocalStrings.current

    val viewModel: MarketplaceViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                MarketplaceViewModel(
                    repository = MarketplaceRepository(db),
                    aiPricingService = AiPricingService(),
                    languagePreferences = LanguagePreferences(app),
                    currentUserId = currentUserId,
                    currentEmail = userEmail,
                    currentPhoneNumber = userPhone
                )
            }
        }
    )

    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val effectiveIsAdmin by viewModel.effectiveIsAdmin.collectAsStateWithLifecycle()
    val activeRole by viewModel.activeRole.collectAsStateWithLifecycle()
    val currentLanguage by viewModel.currentLanguage.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel) {
        viewModel.feedback.collect { event ->
            val msg = when (event) {
                is ActionFeedback.Success -> event.message
                is ActionFeedback.Error -> event.message
            }
            snackbarHostState.showSnackbar(msg)
        }
    }

    val handleSignOut: () -> Unit = {
        signOut(credentialManager = credentialManager, scope = scope)
    }

    when (val pState = profileState) {
        is UiState.Loading -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }
        is UiState.Error -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                EmptyStateCard(title = strings.loadingAccountError, subtitle = pState.message)
            }
        }
        is UiState.Success -> {
            val profile = pState.data
            if (profile == null) {
                OnboardingScreen(
                    defaultDisplayName = userDisplayName,
                    userEmail = userEmail,
                    verifiedPhoneNumber = userPhone,
                    isVerifiedAdmin = effectiveIsAdmin,
                    currentLanguage = currentLanguage,
                    isBusy = isBusy,
                    onSelectLanguage = { lang -> viewModel.changeLanguage(lang, showConfirmation = false) },
                    onComplete = viewModel::completeOnboarding,
                    onSignOut = handleSignOut
                )
            } else {
                val role = activeRole ?: profile.parsedRole
                MainMarketplaceScaffold(
                    viewModel = viewModel,
                    profile = profile,
                    activeRole = role,
                    effectiveIsAdmin = effectiveIsAdmin,
                    currentLanguage = currentLanguage,
                    isBusy = isBusy,
                    snackbarHostState = snackbarHostState,
                    onSignOut = handleSignOut
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MainMarketplaceScaffold(
    viewModel: MarketplaceViewModel,
    profile: UserProfile,
    activeRole: UserRole,
    effectiveIsAdmin: Boolean,
    currentLanguage: AppLanguage,
    isBusy: Boolean,
    snackbarHostState: SnackbarHostState,
    onSignOut: () -> Unit
) {
    val s = LocalStrings.current
    val scope = rememberCoroutineScope()
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val filters by viewModel.filters.collectAsStateWithLifecycle()
    val filteredMarketState by viewModel.filteredMarketListings.collectAsStateWithLifecycle()
    val sellerListingsState by viewModel.sellerListingsState.collectAsStateWithLifecycle()
    val adminListingsState by viewModel.adminListingsState.collectAsStateWithLifecycle()
    val adminInvitesState by viewModel.adminInvitesState.collectAsStateWithLifecycle()
    val wishlistState by viewModel.wishlistState.collectAsStateWithLifecycle()
    val savedListingIds by viewModel.savedListingIds.collectAsStateWithLifecycle()
    val buyerOrdersState by viewModel.buyerOrdersState.collectAsStateWithLifecycle()
    val sellerOrdersState by viewModel.sellerOrdersState.collectAsStateWithLifecycle()
    val adminOrdersState by viewModel.adminOrdersState.collectAsStateWithLifecycle()
    val invoicesState by viewModel.invoicesState.collectAsStateWithLifecycle()
    val geminiSuggestionState by viewModel.geminiSuggestionState.collectAsStateWithLifecycle()
    val chatgptSuggestionState by viewModel.chatgptSuggestionState.collectAsStateWithLifecycle()

    // Exact 3-item Bottom Navigation matching reference screenshot: Market, Admin, Account
    val tabs = remember(s) {
        listOf(
            TopTab(ROUTE_MARKET, s.tabMarket, Icons.Filled.Storefront, Icons.Outlined.Storefront),
            TopTab(ROUTE_APPROVALS, s.tabAdmin, Icons.Filled.AdminPanelSettings, Icons.Outlined.AdminPanelSettings),
            TopTab(ROUTE_ACCOUNT, s.tabAccount, Icons.Filled.Person, Icons.Outlined.Person)
        )
    }

    val isTopLevelRoute = tabs.any { it.route == currentRoute }
    val canSell = activeRole == UserRole.SELLER || effectiveIsAdmin

    val openDetail: (String) -> Unit = { listingId ->
        navController.navigate("listing_detail/$listingId")
    }
    val openCreateListing: () -> Unit = {
        navController.navigate("submit_listing")
    }
    val openEditListing: (PhoneListing) -> Unit = { listing ->
        navController.navigate("submit_listing?editId=${listing.id}")
    }
    val navigateToTopTab: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.startDestinationId) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = DeepBlackBackground,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                if (isTopLevelRoute) {
                    TopAppBar(
                        title = {
                            Text(
                                text = s.appName,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimaryWhite
                            )
                        },
                        actions = {
                            IconButton(
                                onClick = { navController.navigate(ROUTE_SAVED) },
                                modifier = Modifier.testTag("top_saved_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.FavoriteBorder,
                                    contentDescription = s.tabSaved,
                                    tint = TextPrimaryWhite
                                )
                            }
                            IconButton(
                                onClick = { navController.navigate(ROUTE_ORDERS) },
                                modifier = Modifier.testTag("top_orders_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Outlined.ReceiptLong,
                                    contentDescription = s.tabOrders,
                                    tint = TextPrimaryWhite
                                )
                            }
                            if (canSell) {
                                IconButton(
                                    onClick = { navController.navigate(ROUTE_STUDIO) },
                                    modifier = Modifier.testTag("top_studio_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Inventory2,
                                        contentDescription = s.tabStudio,
                                        tint = TextPrimaryWhite
                                    )
                                }
                            }
                            StatusPill(
                                label = "${s.roleTitle(activeRole)} · ${profile.parsedCountry.shortTag} ${profile.parsedCurrency.symbol}",
                                bg = MaterialTheme.colorScheme.secondaryContainer,
                                fg = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(end = 8.dp)
                            )
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = DeepBlackBackground
                        )
                    )
                }
            },
            floatingActionButton = {
                if (currentRoute == ROUTE_MARKET) {
                    ExtendedFloatingActionButton(
                        onClick = {
                            if (canSell) {
                                openCreateListing()
                            } else {
                                scope.launch {
                                    snackbarHostState.showSnackbar(s.buyerCannotSellBody)
                                }
                            }
                        },
                        containerColor = OrangeSellFabBg,
                        contentColor = OrangeSellFabText,
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.testTag("sell_phone_fab")
                    ) {
                        Icon(imageVector = Icons.Filled.Add, contentDescription = null)
                        Text(
                            text = s.sellPhoneFab,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(start = 6.dp)
                        )
                    }
                }
            },
            bottomBar = {
                if (isTopLevelRoute && !useNavRail) {
                    NavigationBar(
                        containerColor = NavBarDarkSurface,
                        contentColor = TextPrimaryWhite
                    ) {
                        tabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateToTopTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label, maxLines = 1) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = NavIconActivePeach,
                                    selectedTextColor = TextPrimaryWhite,
                                    indicatorColor = NavPillActiveBrown,
                                    unselectedIconColor = TextMutedSlate,
                                    unselectedTextColor = TextMutedSlate
                                ),
                                modifier = Modifier.testTag("nav_tab_${tab.route}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (isTopLevelRoute && useNavRail) {
                    NavigationRail(
                        modifier = Modifier.fillMaxHeight(),
                        containerColor = NavBarDarkSurface
                    ) {
                        tabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTopTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) },
                                modifier = Modifier.testTag("rail_tab_${tab.route}")
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = ROUTE_MARKET,
                    modifier = Modifier.weight(1f)
                ) {
                    composable(ROUTE_MARKET) {
                        MarketplaceScreen(
                            listingsState = filteredMarketState,
                            filters = filters,
                            savedListingIds = savedListingIds,
                            onSearchChange = viewModel::updateSearchQuery,
                            onCountryFilterChange = viewModel::updateCountryFilter,
                            onCategoryAndConditionChange = viewModel::updateCategoryAndConditionFilter,
                            onDamageFilterChange = viewModel::updateDamageFilter,
                            onBrandFilterChange = viewModel::updateBrandFilter,
                            onCurrencyToggle = viewModel::setDisplayCurrency,
                            onToggleSave = viewModel::toggleWishlist,
                            onOpenListing = openDetail,
                            onResetFilters = {
                                viewModel.updateSearchQuery("")
                                viewModel.updateCountryFilter("ALL")
                                viewModel.updateCategoryAndConditionFilter("ALL", "ALL")
                                viewModel.updateDamageFilter("ALL")
                                viewModel.updateBrandFilter("ALL")
                            }
                        )
                    }

                    composable(ROUTE_SAVED) {
                        SavedScreen(
                            wishlistState = wishlistState,
                            onBack = { navController.popBackStack() },
                            onOpenListing = openDetail,
                            onRemoveSaved = { listing -> viewModel.toggleWishlist(listing, currentlySaved = true) }
                        )
                    }

                    composable(ROUTE_STUDIO) {
                        SellerStudioScreen(
                            sellerListingsState = sellerListingsState,
                            isBusy = isBusy,
                            onBack = { navController.popBackStack() },
                            onCreateNew = openCreateListing,
                            onOpenInvoices = { navController.navigate(ROUTE_INVOICES) },
                            onOpenListing = openDetail,
                            onEditListing = openEditListing,
                            onAdjustStock = viewModel::adjustListingStock,
                            onUpdateStockAndPricing = viewModel::updateStockAndPricing,
                            onMarkSold = viewModel::markListingSold,
                            onDeleteListing = { id -> viewModel.deleteListing(id) }
                        )
                    }

                    composable(ROUTE_APPROVALS) {
                        AdminApprovalsScreen(
                            isAuthorizedAdmin = effectiveIsAdmin,
                            activeRole = activeRole,
                            adminListingsState = adminListingsState,
                            adminInvitesState = adminInvitesState,
                            geminiSuggestionState = geminiSuggestionState,
                            chatgptSuggestionState = chatgptSuggestionState,
                            isBusy = isBusy,
                            onOpenListing = openDetail,
                            onOpenSellerStudio = { navController.navigate(ROUTE_STUDIO) },
                            onOpenOrders = { navController.navigate(ROUTE_ORDERS) },
                            onStartInspection = viewModel::resetAiSuggestions,
                            onRequestGeminiPrice = viewModel::requestGeminiPriceSuggestion,
                            onRequestChatGptPrice = viewModel::requestChatGptPriceSuggestion,
                            onSaveInspection = viewModel::saveAdminInspectionAndPricing,
                            onAuthorizeAdminPhone = viewModel::authorizeAdminPhone,
                            onRevokeAdminInvite = viewModel::revokeAdminInvite,
                            onApprove = { id -> viewModel.reviewListing(id, true, null) },
                            onReject = { id, reason -> viewModel.reviewListing(id, false, reason) },
                            onDelete = { id -> viewModel.deleteListing(id) }
                        )
                    }

                    composable(ROUTE_ORDERS) {
                        val ordersState = when (activeRole) {
                            UserRole.BUYER -> buyerOrdersState
                            UserRole.SELLER -> sellerOrdersState
                            UserRole.ADMIN -> if (effectiveIsAdmin) adminOrdersState else sellerOrdersState
                        }
                        OrdersScreen(
                            role = activeRole,
                            ordersState = ordersState,
                            currentUserId = viewModel.currentUserId,
                            isBusy = isBusy,
                            onBack = { navController.popBackStack() },
                            onOpenInvoices = { navController.navigate(ROUTE_INVOICES) },
                            onOpenListing = openDetail,
                            onUpdateOrderStatus = viewModel::updateOrderStatus,
                            onRequestReturn = viewModel::requestOrderReturn,
                            onIssueRefund = viewModel::issueOrderRefund
                        )
                    }

                    composable(ROUTE_INVOICES) {
                        val inventory = ((sellerListingsState as? UiState.Success)?.data
                            ?: (adminListingsState as? UiState.Success)?.data
                            ?: emptyList())
                        InvoicesScreen(
                            invoicesState = invoicesState,
                            inventoryListings = inventory,
                            userProfile = profile,
                            activeRole = activeRole,
                            currentUserId = viewModel.currentUserId,
                            isBusy = isBusy,
                            onBack = { navController.popBackStack() },
                            onCreateInvoice = viewModel::createShopInvoice,
                            onDeleteInvoice = viewModel::deleteInvoice
                        )
                    }

                    composable(ROUTE_ACCOUNT) {
                        AccountScreen(
                            profile = profile,
                            activeRole = activeRole,
                            effectiveIsAdmin = effectiveIsAdmin,
                            currentLanguage = currentLanguage,
                            isBusy = isBusy,
                            onSelectLanguage = { lang -> viewModel.changeLanguage(lang, showConfirmation = true) },
                            onSwitchAdminWorkspace = viewModel::switchAdminWorkspace,
                            onOpenSaved = { navController.navigate(ROUTE_SAVED) },
                            onOpenOrders = { navController.navigate(ROUTE_ORDERS) },
                            onOpenInvoices = { navController.navigate(ROUTE_INVOICES) },
                            onOpenSellerStudio = { navController.navigate(ROUTE_STUDIO) },
                            onSaveProfile = viewModel::updateProfile,
                            onSignOut = onSignOut
                        )
                    }

                    composable(
                        route = ROUTE_DETAIL,
                        arguments = listOf(navArgument("listingId") { type = NavType.StringType })
                    ) { entry ->
                        val listingId = entry.arguments?.getString("listingId") ?: ""
                        val detailState by remember(listingId) {
                            viewModel.observeListing(listingId)
                        }.collectAsStateWithLifecycle(initialValue = UiState.Loading)

                        ListingDetailScreen(
                            listingState = detailState,
                            userProfile = profile,
                            currentUserId = viewModel.currentUserId,
                            isAdmin = effectiveIsAdmin,
                            displayCurrency = filters.displayCurrency,
                            isSaved = savedListingIds.contains(listingId),
                            geminiSuggestionState = geminiSuggestionState,
                            chatgptSuggestionState = chatgptSuggestionState,
                            isBusy = isBusy,
                            onBack = { navController.popBackStack() },
                            onToggleSave = viewModel::toggleWishlist,
                            onPlaceOrder = viewModel::placeOrder,
                            onEditListing = openEditListing,
                            onMarkSold = viewModel::markListingSold,
                            onDeleteListing = viewModel::deleteListing,
                            onReviewListing = viewModel::reviewListing,
                            onStartInspection = viewModel::resetAiSuggestions,
                            onRequestGeminiPrice = viewModel::requestGeminiPriceSuggestion,
                            onRequestChatGptPrice = viewModel::requestChatGptPriceSuggestion,
                            onSaveInspection = viewModel::saveAdminInspectionAndPricing
                        )
                    }

                    composable(
                        route = ROUTE_SUBMIT,
                        arguments = listOf(
                            navArgument("editId") {
                                type = NavType.StringType
                                nullable = true
                                defaultValue = null
                            }
                        )
                    ) { entry ->
                        val editId = entry.arguments?.getString("editId")
                        val sellerList = (sellerListingsState as? UiState.Success)?.data ?: emptyList()
                        val adminList = (adminListingsState as? UiState.Success)?.data ?: emptyList()
                        val existing = if (editId != null) {
                            sellerList.firstOrNull { it.id == editId }
                                ?: adminList.firstOrNull { it.id == editId }
                        } else {
                            null
                        }

                        SubmitListingScreen(
                            existingListing = existing,
                            userProfile = profile,
                            isBusy = isBusy,
                            onBack = { navController.popBackStack() },
                            onSubmit = { editingId, sellerName, brand, model, condition, category, damageType, imei, country, price, purchasePrice, discountAmount, gstRatePct, stockQty, lowStockThreshold, storageGb, ramGb, color, city, battery, warranty, box, negotiable, desc, preset, photos ->
                                viewModel.submitListing(
                                    editingListingId = editingId,
                                    sellerName = sellerName,
                                    brand = brand,
                                    model = model,
                                    condition = condition,
                                    listingCategory = category,
                                    damageType = damageType,
                                    imei = imei,
                                    country = country,
                                    price = price,
                                    purchasePrice = purchasePrice,
                                    discountAmount = discountAmount,
                                    gstRatePct = gstRatePct,
                                    stockQty = stockQty,
                                    lowStockThreshold = lowStockThreshold,
                                    storageGb = storageGb,
                                    ramGb = ramGb,
                                    color = color,
                                    city = city,
                                    batteryHealthPct = battery,
                                    warrantyMonths = warranty,
                                    boxIncluded = box,
                                    negotiable = negotiable,
                                    description = desc,
                                    imagePreset = preset,
                                    photosBase64 = photos,
                                    onDone = { navController.popBackStack() }
                                )
                            }
                        )
                    }
                }
            }
        }
    }
}
