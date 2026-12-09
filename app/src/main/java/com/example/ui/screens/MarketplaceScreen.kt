package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.DeadDamageType
import com.example.data.model.ListingCategory
import com.example.data.model.MarketCountry
import com.example.data.model.MarketCurrency
import com.example.data.model.POPULAR_PHONE_BRANDS
import com.example.data.model.PhoneCondition
import com.example.data.model.PhoneListing
import com.example.data.model.UiState
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.PhoneListingCard
import com.example.ui.i18n.LocalStrings
import com.example.ui.theme.CardSlateElevated
import com.example.ui.theme.CardSlateSurface
import com.example.ui.theme.DarkCardBorder
import com.example.ui.theme.DeepBlackBackground
import com.example.ui.theme.MintBrandAccent
import com.example.ui.theme.NavPillActiveBrown
import com.example.ui.theme.TextMutedSlate
import com.example.ui.theme.TextPrimaryWhite
import com.example.ui.theme.WarmAmberPrice
import com.example.ui.viewmodel.MarketplaceFilters

@Composable
fun MarketplaceScreen(
    listingsState: UiState<List<PhoneListing>>,
    filters: MarketplaceFilters,
    savedListingIds: Set<String>,
    onSearchChange: (String) -> Unit,
    onCountryFilterChange: (String) -> Unit,
    onCategoryAndConditionChange: (String, String) -> Unit,
    onDamageFilterChange: (String) -> Unit,
    onBrandFilterChange: (String) -> Unit,
    onCurrencyToggle: (MarketCurrency) -> Unit,
    onToggleSave: (PhoneListing, Boolean) -> Unit,
    onOpenListing: (String) -> Unit,
    onResetFilters: () -> Unit
) {
    val s = LocalStrings.current
    val isDeadSelected = filters.categoryFilter == ListingCategory.DEAD_PHONE.name

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = DeepBlackBackground
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val columnCount = if (maxWidth >= 600.dp) 3 else 2

            LazyVerticalGrid(
                columns = GridCells.Fixed(columnCount),
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("marketplace_grid"),
                contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 6.dp, bottom = 96.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item(span = { GridItemSpan(columnCount) }) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        // Compact Search & Currency Bar
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = filters.searchQuery,
                                onValueChange = onSearchChange,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("market_search_input"),
                                placeholder = {
                                    Text(
                                        text = if (isDeadSelected) s.deadSearchPlaceholder else s.searchPlaceholder,
                                        maxLines = 1
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Filled.Search,
                                        contentDescription = null,
                                        tint = MintBrandAccent
                                    )
                                },
                                trailingIcon = {
                                    if (filters.searchQuery.isNotEmpty()) {
                                        IconButton(onClick = { onSearchChange("") }) {
                                            Icon(
                                                imageVector = Icons.Filled.Close,
                                                contentDescription = s.close,
                                                tint = TextMutedSlate
                                            )
                                        }
                                    }
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = CardSlateSurface,
                                    unfocusedContainerColor = CardSlateSurface,
                                    focusedBorderColor = MintBrandAccent,
                                    unfocusedBorderColor = DarkCardBorder,
                                    focusedTextColor = TextPrimaryWhite,
                                    unfocusedTextColor = TextPrimaryWhite,
                                    focusedPlaceholderColor = TextMutedSlate,
                                    unfocusedPlaceholderColor = TextMutedSlate
                                )
                            )

                            Surface(
                                onClick = {
                                    val next = if (filters.displayCurrency == MarketCurrency.BDT) {
                                        MarketCurrency.INR
                                    } else {
                                        MarketCurrency.BDT
                                    }
                                    onCurrencyToggle(next)
                                },
                                shape = RoundedCornerShape(14.dp),
                                color = CardSlateElevated,
                                border = BorderStroke(1.dp, DarkCardBorder),
                                modifier = Modifier.testTag("currency_toggle_btn")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 15.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.SwapHoriz,
                                        contentDescription = null,
                                        tint = WarmAmberPrice,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "${filters.displayCurrency.symbol} ${filters.displayCurrency.code}",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = WarmAmberPrice
                                    )
                                }
                            }
                        }

                        // Primary Category & Condition Chips: All, New, Used, Dead Phone Buy & Sell
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MarketFilterChip(
                                selected = filters.categoryFilter == "ALL" && filters.conditionFilter == "ALL",
                                onClick = { onCategoryAndConditionChange("ALL", "ALL") },
                                label = s.filterCategoryAll,
                                tag = "filter_cat_all"
                            )
                            MarketFilterChip(
                                selected = filters.categoryFilter == ListingCategory.STANDARD.name && filters.conditionFilter == PhoneCondition.NEW.name,
                                onClick = { onCategoryAndConditionChange(ListingCategory.STANDARD.name, PhoneCondition.NEW.name) },
                                label = s.conditionBadgeNew,
                                tag = "filter_cat_new"
                            )
                            MarketFilterChip(
                                selected = filters.categoryFilter == ListingCategory.STANDARD.name && filters.conditionFilter == PhoneCondition.USED.name,
                                onClick = { onCategoryAndConditionChange(ListingCategory.STANDARD.name, PhoneCondition.USED.name) },
                                label = s.conditionBadgeUsed,
                                tag = "filter_cat_used"
                            )
                            MarketFilterChip(
                                selected = isDeadSelected,
                                onClick = { onCategoryAndConditionChange(ListingCategory.DEAD_PHONE.name, "ALL") },
                                label = s.filterCategoryDead,
                                tag = "filter_cat_dead",
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Filled.Build,
                                        contentDescription = null,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                            )
                        }

                        // Region (BD / IN) + Popular Brand chips
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MarketFilterChip(
                                selected = filters.countryFilter == "ALL",
                                onClick = { onCountryFilterChange("ALL") },
                                label = s.filterAllRegions,
                                tag = "filter_country_all"
                            )
                            MarketFilterChip(
                                selected = filters.countryFilter == MarketCountry.BD.code,
                                onClick = { onCountryFilterChange(MarketCountry.BD.code) },
                                label = s.filterBangladesh,
                                tag = "filter_country_bd"
                            )
                            MarketFilterChip(
                                selected = filters.countryFilter == MarketCountry.IN.code,
                                onClick = { onCountryFilterChange(MarketCountry.IN.code) },
                                label = s.filterIndia,
                                tag = "filter_country_in"
                            )
                            MarketFilterChip(
                                selected = filters.brandFilter == "ALL",
                                onClick = { onBrandFilterChange("ALL") },
                                label = s.filterAllBrands,
                                tag = "filter_brand_all"
                            )
                            POPULAR_PHONE_BRANDS.forEach { brand ->
                                MarketFilterChip(
                                    selected = filters.brandFilter.equals(brand, ignoreCase = true),
                                    onClick = { onBrandFilterChange(brand) },
                                    label = brand,
                                    tag = "filter_brand_$brand"
                                )
                            }
                        }

                        // Dead Phone Fault Sub-Filters when Dead Phone Buy & Sell is active
                        if (isDeadSelected) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = CardSlateSurface,
                                border = BorderStroke(1.dp, DarkCardBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "${s.deadHeroTitle} · ${s.deadHeroTag}",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = WarmAmberPrice
                                    )
                                    Text(
                                        text = s.deadHeroSubtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextMutedSlate
                                    )
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        MarketFilterChip(
                                            selected = filters.damageFilter == "ALL",
                                            onClick = { onDamageFilterChange("ALL") },
                                            label = s.filterAllDamages,
                                            tag = "filter_damage_all"
                                        )
                                        DeadDamageType.entries.forEach { dmg ->
                                            MarketFilterChip(
                                                selected = filters.damageFilter == dmg.name,
                                                onClick = { onDamageFilterChange(dmg.name) },
                                                label = s.damageTypeLabel(dmg),
                                                tag = "filter_damage_${dmg.name}"
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                when (listingsState) {
                    is UiState.Loading -> {
                        item(span = { GridItemSpan(columnCount) }) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(220.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(color = MintBrandAccent)
                            }
                        }
                    }

                    is UiState.Error -> {
                        item(span = { GridItemSpan(columnCount) }) {
                            EmptyStateCard(
                                title = s.loadMarketError,
                                subtitle = listingsState.message
                            )
                        }
                    }

                    is UiState.Success -> {
                        val listings = listingsState.data
                        if (listings.isEmpty()) {
                            item(span = { GridItemSpan(columnCount) }) {
                                EmptyStateCard(
                                    title = if (isDeadSelected) s.emptyDeadTitle else s.emptyMarketTitle,
                                    subtitle = if (isDeadSelected) s.emptyDeadSub else s.emptyMarketSub,
                                    action = {
                                        Button(
                                            onClick = onResetFilters,
                                            modifier = Modifier.testTag("reset_filters_btn")
                                        ) {
                                            Text(s.resetFilters)
                                        }
                                    }
                                )
                            }
                        } else {
                            items(items = listings, key = { it.id }) { listing ->
                                val isSaved = savedListingIds.contains(listing.id)
                                PhoneListingCard(
                                    listing = listing,
                                    displayCurrency = filters.displayCurrency,
                                    isSaved = isSaved,
                                    onToggleSave = { onToggleSave(listing, isSaved) },
                                    onClick = { onOpenListing(listing.id) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MarketFilterChip(
    selected: Boolean,
    onClick: () -> Unit,
    label: String,
    tag: String,
    leadingIcon: (@Composable () -> Unit)? = null
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        leadingIcon = leadingIcon,
        label = {
            Text(
                text = label,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1
            )
        },
        colors = FilterChipDefaults.filterChipColors(
            containerColor = CardSlateSurface,
            labelColor = TextMutedSlate,
            iconColor = TextMutedSlate,
            selectedContainerColor = NavPillActiveBrown,
            selectedLabelColor = TextPrimaryWhite,
            selectedLeadingIconColor = WarmAmberPrice
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            borderColor = DarkCardBorder,
            selectedBorderColor = WarmAmberPrice
        ),
        modifier = Modifier.testTag(tag)
    )
}
