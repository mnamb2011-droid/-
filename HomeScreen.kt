package com.shafii.encyclopedia.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shafii.encyclopedia.data.ArabicUtils
import com.shafii.encyclopedia.model.*
import com.shafii.encyclopedia.ui.components.VerificationBadge
import com.shafii.encyclopedia.ui.components.bookIcon
import com.shafii.encyclopedia.ui.theme.LocalShafiiColors

@Composable
fun HomeScreen(
    stats: DbStats,
    books: List<Book>,
    featuredIssue: IssueSummary?,
    recentHistory: List<HistoryEntry>,
    onOpenSearch: () -> Unit,
    onOpenBook: (Int) -> Unit,
    onOpenIssue: (Int) -> Unit,
    onOpenSettings: () -> Unit
) {
    val ext = LocalShafiiColors.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(ext.heroGradientStart, ext.heroGradientEnd)
                        ),
                        shape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp)
                    )
                    .padding(horizontal = 20.dp, vertical = 22.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "الموسوعة الشافعية",
                                style = MaterialTheme.typography.headlineLarge.copy(
                                    fontFamily = FontFamily.Serif,
                                    color = Color(0xFFFAF7F0)
                                )
                            )
                            Text(
                                text = "المرجع الفقهي الشامل المحرر في المذهب الشافعي",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFFD9B166)
                            )
                        }
                        IconButton(
                            onClick = onOpenSettings,
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.12f))
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Tune,
                                contentDescription = "إعدادات القراءة",
                                tint = Color(0xFFFAF7F0)
                            )
                        }
                    }

                    // Search bar trigger
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onOpenSearch),
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xFFFAF7F0),
                        shadowElevation = 2.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = null,
                                tint = Color(0xFF0F4C3A)
                            )
                            Text(
                                text = "ابحث في ${ArabicUtils.toArabicDigits(stats.issuesCount)} مسألة، العلماء، المراجع، والمصطلحات...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFF5D655F),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    // Key Metrics Strip
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        HeroMetricChip(
                            value = ArabicUtils.toArabicDigits(stats.issuesCount),
                            label = "مسألة محررة",
                            modifier = Modifier.weight(1f)
                        )
                        HeroMetricChip(
                            value = ArabicUtils.toArabicDigits(stats.quotationsCount),
                            label = "نص منقول",
                            modifier = Modifier.weight(1f)
                        )
                        HeroMetricChip(
                            value = ArabicUtils.toArabicDigits(stats.referencesCount),
                            label = "مرجع ومصدر",
                            modifier = Modifier.weight(1f)
                        )
                        HeroMetricChip(
                            value = ArabicUtils.toArabicDigits(stats.scholarsCount),
                            label = "عالم شافعي",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Continue Reading (if history exists)
        recentHistory.firstOrNull()?.let { last ->
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SectionHeaderRow(
                        title = "متابعة القراءة",
                        subtitle = null
                    )
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenIssue(last.issueId) },
                        shape = RoundedCornerShape(16.dp),
                        color = ext.emeraldContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.History,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimary
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = last.bookTitleAr,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ext.goldAccent,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = last.titleAr,
                                    style = MaterialTheme.typography.titleSmall.copy(fontFamily = FontFamily.Serif),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Icon(
                                imageVector = Icons.Rounded.ChevronLeft,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }

        // Featured Issue of the Day
        featuredIssue?.let { issue ->
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SectionHeaderRow(
                        title = "مسألة مختارة اليوم",
                        subtitle = issue.bookTitleAr
                    )
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenIssue(issue.id) },
                        shape = RoundedCornerShape(18.dp),
                        color = ext.goldContainer,
                        border = BorderStroke(1.dp, ext.goldAccent.copy(alpha = 0.45f))
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AutoAwesome,
                                        contentDescription = null,
                                        tint = ext.goldAccent,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = issue.chapterTitleAr,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = ext.goldAccent,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                VerificationBadge(
                                    code = issue.verificationCode,
                                    labelAr = issue.verificationLabelAr
                                )
                            }

                            Text(
                                text = issue.titleAr,
                                style = MaterialTheme.typography.titleLarge.copy(fontFamily = FontFamily.Serif),
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            Text(
                                text = issue.briefRulingAr,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 4,
                                overflow = TextOverflow.Ellipsis
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "اقرأ التحرير الكامل (١٨ قسماً)",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                                Icon(
                                    imageVector = Icons.Rounded.ChevronLeft,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // 17 Fiqh Books Header
        item {
            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                SectionHeaderRow(
                    title = "الكتب الفقهية (${ArabicUtils.toArabicDigits(books.size)} كتاباً)",
                    subtitle = "مرتبة على أبواب الفقه الشافعي"
                )
            }
        }

        // 17 Books List
        items(books, key = { it.id }) { book ->
            BookCardRow(
                book = book,
                onClick = { onOpenBook(book.id) },
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
    }
}

@Composable
private fun HeroMetricChip(
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = Color.White.copy(alpha = 0.11f)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                ),
                color = Color(0xFFF3D28E)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFFE5EFEA),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SectionHeaderRow(
    title: String,
    subtitle: String?
) {
    val ext = LocalShafiiColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold
            ),
            color = MaterialTheme.colorScheme.onBackground
        )
        if (!subtitle.isNullOrBlank()) {
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = ext.mutedText
            )
        }
    }
}

@Composable
fun BookCardRow(
    book: Book,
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
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(ext.emeraldContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = bookIcon(book.iconKey),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(26.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${ArabicUtils.toArabicDigits(book.number)}. ${book.titleAr}",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = ext.goldContainer
                    ) {
                        Text(
                            text = "${ArabicUtils.toArabicDigits(book.issuesCount)} مسألة",
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = ext.goldAccent,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Text(
                    text = book.summaryAr,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
