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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.ListingCategory
import com.example.data.model.PhoneListing
import com.example.data.model.UiState
import com.example.data.model.WishlistItem
import com.example.data.model.formatSouthAsianPrice
import com.example.ui.components.ConditionPill
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ListingImage
import com.example.ui.components.RegionCurrencyPill
import com.example.ui.i18n.LocalStrings
import com.example.ui.theme.CardSlateSurface
import com.example.ui.theme.DarkCardBorder
import com.example.ui.theme.DeepBlackBackground
import com.example.ui.theme.MintBrandAccent
import com.example.ui.theme.TextMutedSlate
import com.example.ui.theme.TextPrimaryWhite
import com.example.ui.theme.WarmAmberPrice

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SavedScreen(
    wishlistState: UiState<List<WishlistItem>>,
    onBack: () -> Unit,
    onOpenListing: (String) -> Unit,
    onRemoveSaved: (PhoneListing) -> Unit
) {
    BackHandler { onBack() }
    val s = LocalStrings.current

    Scaffold(
        containerColor = DeepBlackBackground,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(s.savedTitle, color = TextPrimaryWhite, fontWeight = FontWeight.Bold)
                        Text(s.savedSubtitle, style = MaterialTheme.typography.bodySmall, color = TextMutedSlate)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("saved_back_btn")) {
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
        when (wishlistState) {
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
                    EmptyStateCard(title = s.savedLoadError, subtitle = wishlistState.message)
                }
            }

            is UiState.Success -> {
                val items = wishlistState.data
                if (items.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(padding)
                            .padding(16.dp)
                    ) {
                        EmptyStateCard(title = s.savedEmptyTitle, subtitle = s.savedEmptySub)
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(padding)
                            .testTag("saved_list"),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(items = items, key = { it.id }) { item ->
                            val isDead = item.parsedCategory == ListingCategory.DEAD_PHONE
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("saved_card_${item.listingId}")
                                    .clickable { onOpenListing(item.listingId) },
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = CardSlateSurface),
                                border = BorderStroke(1.dp, DarkCardBorder)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    ListingImage(
                                        thumbnailBase64 = item.thumbnailBase64,
                                        imagePreset = item.parsedImagePreset,
                                        contentDescription = item.fullTitle,
                                        modifier = Modifier
                                            .size(84.dp)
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
                                                condition = item.parsedCondition,
                                                isDeadPhone = isDead
                                            )
                                            RegionCurrencyPill(country = item.parsedCountry)
                                        }
                                        Text(
                                            text = item.brand.uppercase(),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MintBrandAccent,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = item.model,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = TextPrimaryWhite
                                        )
                                        Text(
                                            text = formatSouthAsianPrice(item.price, item.currency),
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = WarmAmberPrice
                                        )
                                    }

                                    IconButton(
                                        onClick = {
                                            onRemoveSaved(
                                                PhoneListing(
                                                    id = item.listingId,
                                                    brand = item.brand,
                                                    model = item.model,
                                                    price = item.price,
                                                    currency = item.currency,
                                                    country = item.country,
                                                    condition = item.condition,
                                                    listingCategory = item.listingCategory,
                                                    imagePreset = item.imagePreset,
                                                    thumbnailBase64 = item.thumbnailBase64
                                                )
                                            )
                                        },
                                        modifier = Modifier.testTag("remove_saved_btn_${item.listingId}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Favorite,
                                            contentDescription = s.savedRemoveDesc,
                                            tint = WarmAmberPrice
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
