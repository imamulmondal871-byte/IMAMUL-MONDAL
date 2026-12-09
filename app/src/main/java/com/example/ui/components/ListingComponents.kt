package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.firebase.ImageUtils
import com.example.data.model.AppLanguage
import com.example.data.model.DeadDamageType
import com.example.data.model.ImagePreset
import com.example.data.model.ListingStatus
import com.example.data.model.MarketCountry
import com.example.data.model.MarketCurrency
import com.example.data.model.OrderStatus
import com.example.data.model.PhoneCondition
import com.example.data.model.PhoneListing
import com.example.data.model.formatApproxCrossCurrency
import com.example.data.model.formatSouthAsianPrice
import com.example.ui.i18n.LocalStrings
import com.example.ui.theme.BadgeDeadRedBg
import com.example.ui.theme.BadgeDeadRedText
import com.example.ui.theme.BadgeFeaturedCyanBg
import com.example.ui.theme.BadgeFeaturedCyanText
import com.example.ui.theme.BadgeNewGreenBg
import com.example.ui.theme.BadgeNewGreenText
import com.example.ui.theme.BadgeUsedBrownBg
import com.example.ui.theme.BadgeUsedBrownText
import com.example.ui.theme.CardSlateSurface
import com.example.ui.theme.DarkCardBorder
import com.example.ui.theme.MintBrandAccent
import com.example.ui.theme.StatusApprovedBg
import com.example.ui.theme.StatusApprovedText
import com.example.ui.theme.StatusPendingBg
import com.example.ui.theme.StatusPendingText
import com.example.ui.theme.StatusRejectedBg
import com.example.ui.theme.StatusRejectedText
import com.example.ui.theme.StatusSoldBg
import com.example.ui.theme.StatusSoldText
import com.example.ui.theme.TextMutedSlate
import com.example.ui.theme.TextPrimaryWhite
import com.example.ui.theme.WarmAmberPrice

@Composable
fun LanguageToggleChips(
    currentLanguage: AppLanguage,
    onSelectLanguage: (AppLanguage) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        AppLanguage.entries.forEach { lang ->
            FilterChip(
                selected = currentLanguage == lang,
                onClick = { onSelectLanguage(lang) },
                label = { Text(lang.nativeName, fontWeight = FontWeight.SemiBold) },
                modifier = Modifier.testTag("lang_chip_${lang.code}")
            )
        }
    }
}

@Composable
fun ListingImage(
    thumbnailBase64: String?,
    imagePreset: ImagePreset,
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    val decodedBitmap = remember(thumbnailBase64) {
        ImageUtils.decodeBase64ToImageBitmap(thumbnailBase64)
    }
    if (decodedBitmap != null) {
        Image(
            bitmap = decodedBitmap,
            contentDescription = contentDescription,
            modifier = modifier,
            contentScale = ContentScale.Crop
        )
    } else {
        val drawableRes = when (imagePreset) {
            ImagePreset.FLAGSHIP -> R.drawable.img_phone_flagship
            ImagePreset.MIDRANGE -> R.drawable.img_phone_midrange
        }
        Image(
            painter = painterResource(id = drawableRes),
            contentDescription = contentDescription,
            modifier = modifier,
            contentScale = ContentScale.Crop
        )
    }
}

@Composable
fun RegionCurrencyPill(
    country: MarketCountry,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = Color(0xFF10181D).copy(alpha = 0.88f)
    ) {
        Text(
            text = "${country.shortTag} · ${country.currency.symbol}",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = TextPrimaryWhite,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
        )
    }
}

@Composable
fun ConditionPill(
    condition: PhoneCondition,
    isDeadPhone: Boolean = false,
    damageType: DeadDamageType? = null,
    modifier: Modifier = Modifier
) {
    val s = LocalStrings.current
    val (bg, fg, label) = when {
        isDeadPhone -> Triple(
            BadgeDeadRedBg,
            BadgeDeadRedText,
            s.conditionBadgeDead
        )
        condition == PhoneCondition.NEW -> Triple(
            BadgeNewGreenBg,
            BadgeNewGreenText,
            s.conditionBadgeNew
        )
        else -> Triple(
            BadgeUsedBrownBg,
            BadgeUsedBrownText,
            s.conditionBadgeUsed
        )
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(6.dp),
        color = bg
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 0.5.sp,
            color = fg,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

@Composable
fun FeaturedBadgePill(modifier: Modifier = Modifier) {
    val s = LocalStrings.current
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = BadgeFeaturedCyanBg
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.CheckCircle,
                contentDescription = null,
                tint = BadgeFeaturedCyanText,
                modifier = Modifier.size(12.dp)
            )
            Text(
                text = s.featuredLabel,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = BadgeFeaturedCyanText
            )
        }
    }
}

@Composable
fun ListingStatusBadge(status: ListingStatus, modifier: Modifier = Modifier) {
    val s = LocalStrings.current
    val (bg, fg) = when (status) {
        ListingStatus.APPROVED -> StatusApprovedBg to StatusApprovedText
        ListingStatus.PENDING -> StatusPendingBg to StatusPendingText
        ListingStatus.REJECTED -> StatusRejectedBg to StatusRejectedText
        ListingStatus.SOLD -> StatusSoldBg to StatusSoldText
    }
    StatusPill(label = s.listingStatusLabel(status), bg = bg, fg = fg, modifier = modifier)
}

@Composable
fun OrderStatusBadge(status: OrderStatus, modifier: Modifier = Modifier) {
    val s = LocalStrings.current
    val (bg, fg) = when (status) {
        OrderStatus.REQUESTED -> StatusPendingBg to StatusPendingText
        OrderStatus.CONFIRMED -> Color(0xFF172554) to Color(0xFF93C5FD)
        OrderStatus.SHIPPED -> Color(0xFF1E1B4B) to Color(0xFFA5B4FC)
        OrderStatus.DELIVERED, OrderStatus.COMPLETED -> StatusApprovedBg to StatusApprovedText
        OrderStatus.CANCELLED -> StatusRejectedBg to StatusRejectedText
        OrderStatus.RETURN_REQUESTED -> Color(0xFF451A03) to Color(0xFFFCD34D)
        OrderStatus.RETURN_APPROVED -> Color(0xFF422006) to Color(0xFFFDE68A)
        OrderStatus.REFUNDED -> Color(0xFF064E3B) to Color(0xFF6EE7B7)
    }
    StatusPill(label = s.orderStatusLabel(status), bg = bg, fg = fg, modifier = modifier)
}

@Composable
fun StatusPill(label: String, bg: Color, fg: Color, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = bg
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = fg,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

/**
 * 2-column Smartphone Marketplace Card matching the attached screenshot:
 * Dark card surface, rounded top photo, Green NEW / Brown USED / Red DEAD badge,
 * circular Heart wishlist button, cyan Featured pill, Mint Brand, White Model,
 * Orange Price, RAM/Storage chip, and Location pin.
 */
@Composable
fun PhoneListingCard(
    listing: PhoneListing,
    displayCurrency: MarketCurrency,
    isSaved: Boolean,
    onToggleSave: (() -> Unit)?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalStrings.current
    val effectivePrice = listing.netSellingPricePerUnit
    val approxPrice = formatApproxCrossCurrency(effectivePrice, listing.currency, displayCurrency.code)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("listing_card_${listing.id}")
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardSlateSurface),
        border = BorderStroke(1.dp, DarkCardBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .background(Color(0xFF141C21))
            ) {
                ListingImage(
                    thumbnailBase64 = listing.primaryThumbnail,
                    imagePreset = listing.parsedImagePreset,
                    contentDescription = listing.fullTitle,
                    modifier = Modifier.fillMaxSize()
                )

                // Top-left condition badge (Green NEW / Brown USED / Red DEAD)
                ConditionPill(
                    condition = listing.parsedCondition,
                    isDeadPhone = listing.isDeadPhone,
                    damageType = listing.parsedDamageType,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                )

                // Top-right circular dark heart wishlist button
                if (onToggleSave != null) {
                    Surface(
                        shape = CircleShape,
                        color = Color(0xFF171C20).copy(alpha = 0.88f),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                    ) {
                        IconButton(
                            onClick = onToggleSave,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(34.dp)
                                .testTag("wishlist_btn_${listing.id}")
                        ) {
                            Icon(
                                imageVector = if (isSaved) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                contentDescription = if (isSaved) s.savedRemoveDesc else s.tabSaved,
                                tint = if (isSaved) WarmAmberPrice else TextPrimaryWhite,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                // Bottom-left cyan Featured pill
                if (listing.showFeaturedLabel) {
                    FeaturedBadgePill(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(8.dp)
                    )
                }

                // Bottom-right country currency tag
                RegionCurrencyPill(
                    country = listing.parsedCountry,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(8.dp)
                )
            }

            Column(
                modifier = Modifier.padding(horizontal = 11.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = listing.brand.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MintBrandAccent,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = listing.model,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimaryWhite,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = formatSouthAsianPrice(effectivePrice, listing.currency),
                        style = MaterialTheme.typography.titleLarge,
                        color = WarmAmberPrice,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                    if (approxPrice != null) {
                        Text(
                            text = approxPrice,
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMutedSlate,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(bottom = 2.dp)
                        )
                    }
                }

                if (listing.discountAmount > 0L || listing.isOutOfStock || listing.isLowStock) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (listing.discountAmount > 0L) {
                            Text(
                                text = "-${formatSouthAsianPrice(listing.discountAmount, listing.currency)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = StatusApprovedText,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1
                            )
                        }
                        if (listing.isOutOfStock) {
                            Text(
                                text = s.outOfStockBadge,
                                style = MaterialTheme.typography.labelSmall,
                                color = StatusRejectedText,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        } else if (listing.isLowStock) {
                            Text(
                                text = s.lowStockBadge(listing.stockQty),
                                style = MaterialTheme.typography.labelSmall,
                                color = StatusPendingText,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(2.dp))

                val primarySpecText = if (listing.isDeadPhone && listing.parsedDamageType != null) {
                    "${s.damageTypeLabel(listing.parsedDamageType!!)} · ${listing.storageGb}GB"
                } else {
                    "${listing.storageGb}GB / ${listing.ramGb}GB RAM · ${s.conditionLabel(listing.parsedCondition)}"
                }

                CompactMetaRow(
                    icon = if (listing.isDeadPhone) Icons.Outlined.Build else Icons.Outlined.Memory,
                    text = primarySpecText
                )

                CompactMetaRow(
                    icon = Icons.Outlined.LocationOn,
                    text = "${listing.city} · ${s.countryName(listing.parsedCountry)}"
                )
            }
        }
    }
}

@Composable
private fun CompactMetaRow(
    icon: ImageVector,
    text: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(12.dp),
            tint = TextMutedSlate
        )
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = TextMutedSlate,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun SpecChip(
    icon: ImageVector,
    text: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(14.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun EmptyStateCard(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    action: (@Composable () -> Unit)? = null
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large),
        color = CardSlateSurface,
        border = BorderStroke(1.dp, DarkCardBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.secondaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.PhoneAndroid,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.size(26.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = TextPrimaryWhite
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = TextMutedSlate
            )
            if (action != null) {
                Spacer(modifier = Modifier.height(4.dp))
                action()
            }
        }
    }
}
