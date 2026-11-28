package com.shafii.encyclopedia.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shafii.encyclopedia.data.ArabicUtils
import com.shafii.encyclopedia.model.*
import com.shafii.encyclopedia.ui.theme.LocalShafiiColors

fun bookIcon(iconKey: String): ImageVector = when (iconKey.trim().lowercase()) {
    "water" -> Icons.Rounded.WaterDrop
    "mosque" -> Icons.Rounded.Mosque
    "coins" -> Icons.Rounded.Payments
    "crescent" -> Icons.Rounded.DarkMode
    "kaaba" -> Icons.Rounded.Public
    "balance" -> Icons.Rounded.Balance
    "scroll" -> Icons.Rounded.Description
    "family" -> Icons.Rounded.Diversity3
    "gavel" -> Icons.Rounded.Gavel
    "court" -> Icons.Rounded.AccountBalance
    "bookmark" -> Icons.Rounded.Bookmark
    "leaf" -> Icons.Rounded.Eco
    "star" -> Icons.Rounded.AutoAwesome
    "shield" -> Icons.Rounded.Shield
    "building" -> Icons.Rounded.Apartment
    "heart" -> Icons.Rounded.Favorite
    "compass" -> Icons.Rounded.Explore
    else -> Icons.AutoMirrored.Rounded.MenuBook
}

@Composable
fun VerificationBadge(
    code: String,
    labelAr: String,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val ext = LocalShafiiColors.current
    val (color, icon) = when (code) {
        "verified_primary" -> ext.verifiedPrimary to Icons.Rounded.Verified
        "verified_secondary" -> ext.verifiedSecondary to Icons.Rounded.CheckCircle
        "famous_needs_collation" -> ext.goldAccent to Icons.Rounded.AutoStories
        else -> ext.warningAmber to Icons.Rounded.Info
    }
    Surface(
        modifier = modifier.then(
            if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
        ),
        shape = RoundedCornerShape(999.dp),
        color = color.copy(alpha = 0.12f),
        border = BorderStroke(0.75.dp, color.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = labelAr,
                style = MaterialTheme.typography.labelSmall,
                color = color,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun ScholarlyTagChip(
    text: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = containerColor
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            style = MaterialTheme.typography.labelSmall,
            color = contentColor,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun IssueListCard(
    issue: IssueSummary,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalShafiiColors.current
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, ext.cardBorder),
        shadowElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${issue.bookTitleAr} • ${issue.chapterTitleAr}",
                    style = MaterialTheme.typography.labelMedium,
                    color = ext.goldAccent,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "#${ArabicUtils.toArabicDigits(issue.id)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = ext.mutedText
                )
            }

            Text(
                text = issue.titleAr,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold
                ),
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = issue.briefRulingAr,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                VerificationBadge(
                    code = issue.verificationCode,
                    labelAr = issue.verificationLabelAr
                )
                Icon(
                    imageVector = Icons.Rounded.ChevronLeft,
                    contentDescription = null,
                    tint = ext.mutedText,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun ManuscriptQuoteBox(
    quotation: QuotationItem,
    fontSizeSp: Float,
    lineHeightMultiplier: Float,
    onOpenReference: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalShafiiColors.current
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = ext.quoteBackground,
        border = BorderStroke(1.dp, ext.quoteBorder.copy(alpha = 0.55f))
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
                ScholarlyTagChip(
                    text = ArabicUtils.formatQuotationType(quotation.quotationType),
                    containerColor = ext.goldContainer,
                    contentColor = ext.goldAccent
                )
                if (quotation.checkedAgainstOriginal) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Verified,
                            contentDescription = null,
                            tint = ext.verifiedPrimary,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "مقابل على الأصل",
                            style = MaterialTheme.typography.labelSmall,
                            color = ext.verifiedPrimary
                        )
                    }
                }
            }

            Text(
                text = "«${quotation.quotationTextAr}»",
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontSize = fontSizeSp.sp,
                    lineHeight = (fontSizeSp * lineHeightMultiplier).sp,
                    fontFamily = FontFamily.Serif
                ),
                color = MaterialTheme.colorScheme.onSurface
            )

            HorizontalDivider(color = ext.quoteBorder.copy(alpha = 0.25f))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onOpenReference(quotation.referenceId) }
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${quotation.referenceShortTitleAr} — ${quotation.authorNameAr}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    val locator = listOfNotNull(
                        quotation.volumeLabel?.takeIf { it.isNotBlank() },
                        quotation.pageLabel?.takeIf { it.isNotBlank() },
                        quotation.editionSummary?.takeIf { it.isNotBlank() }
                    ).joinToString(" • ")
                    if (locator.isNotBlank()) {
                        Text(
                            text = locator,
                            style = MaterialTheme.typography.labelSmall,
                            color = ext.mutedText
                        )
                    }
                }
                Icon(
                    imageVector = Icons.Rounded.OpenInNew,
                    contentDescription = "عرض المرجع",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
fun EmptyStateCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    val ext = LocalShafiiColors.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(ext.emeraldContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(32.dp)
            )
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = ext.mutedText
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReaderSettingsSheet(
    settings: ReaderSettings,
    onUpdate: (ReaderSettings) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Text(
                text = "إعدادات القراءة والمظهر",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = "نمط الصفحة",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ReadingTheme.entries.forEach { theme ->
                    val selected = settings.theme == theme
                    val bg = when (theme) {
                        ReadingTheme.PARCHMENT -> Color(0xFFFAF7F0)
                        ReadingTheme.SEPIA -> Color(0xFFF4ECD8)
                        ReadingTheme.NIGHT -> Color(0xFF0E1715)
                    }
                    val fg = when (theme) {
                        ReadingTheme.NIGHT -> Color(0xFFE7EFEA)
                        else -> Color(0xFF1A221E)
                    }
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onUpdate(settings.copy(theme = theme)) },
                        shape = RoundedCornerShape(12.dp),
                        color = bg,
                        border = BorderStroke(
                            width = if (selected) 2.dp else 1.dp,
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = when (theme) {
                                    ReadingTheme.PARCHMENT -> Icons.Rounded.LightMode
                                    ReadingTheme.SEPIA -> Icons.Rounded.AutoStories
                                    ReadingTheme.NIGHT -> Icons.Rounded.DarkMode
                                },
                                contentDescription = null,
                                tint = fg,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = theme.labelAr,
                                style = MaterialTheme.typography.labelSmall,
                                color = fg,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "حجم الخط",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${ArabicUtils.toArabicDigits(settings.fontSizeSp.toInt())} نقطة",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }
                Slider(
                    value = settings.fontSizeSp,
                    onValueChange = { onUpdate(settings.copy(fontSizeSp = it)) },
                    valueRange = 14f..26f,
                    steps = 11
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "تباعد الأسطر",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = String.format("%.2f", settings.lineHeightMultiplier),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }
                Slider(
                    value = settings.lineHeightMultiplier,
                    onValueChange = { onUpdate(settings.copy(lineHeightMultiplier = it)) },
                    valueRange = 1.4f..2.0f,
                    steps = 5
                )
            }
        }
    }
}
