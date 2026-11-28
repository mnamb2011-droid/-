package com.shafii.encyclopedia.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.shafii.encyclopedia.data.ArabicUtils
import com.shafii.encyclopedia.model.*
import com.shafii.encyclopedia.ui.components.EmptyStateCard
import com.shafii.encyclopedia.ui.components.VerificationBadge
import com.shafii.encyclopedia.ui.theme.LocalShafiiColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibraryAndSettingsScreen(
    bookmarks: List<BookmarkEntry>,
    notes: List<UserNoteEntry>,
    history: List<HistoryEntry>,
    stats: DbStats,
    verificationStatuses: List<VerificationStatus>,
    onOpenIssue: (Int) -> Unit,
    onOpenSettings: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val ext = LocalShafiiColors.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        TopAppBar(
            title = {
                Text(
                    text = "مكتبتي وإعدادات الموسوعة",
                    style = MaterialTheme.typography.titleLarge
                )
            },
            actions = {
                IconButton(onClick = onOpenSettings) {
                    Icon(Icons.Rounded.Tune, contentDescription = "إعدادات القراءة")
                }
            }
        )

        TabRow(selectedTabIndex = selectedTab) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("المفضلة (${ArabicUtils.toArabicDigits(bookmarks.size)})") }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("ملاحظاتي (${ArabicUtils.toArabicDigits(notes.size)})") }
            )
            Tab(
                selected = selectedTab == 2,
                onClick = { selectedTab = 2 },
                text = { Text("السجل") }
            )
            Tab(
                selected = selectedTab == 3,
                onClick = { selectedTab = 3 },
                text = { Text("عن الموسوعة") }
            )
        }

        when (selectedTab) {
            0 -> {
                if (bookmarks.isEmpty()) {
                    EmptyStateCard(
                        icon = Icons.Rounded.BookmarkBorder,
                        title = "لا توجد مسائل محفوظة بعد",
                        subtitle = "اضغط على أيقونة الحفظ داخل أي مسألة لتجدها هنا سريعاً."
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(bookmarks, key = { it.issueId }) { bm ->
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onOpenIssue(bm.issueId) },
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, ext.cardBorder)
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = bm.bookTitleAr,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = ext.goldAccent,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = bm.titleAr,
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontFamily = FontFamily.Serif,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                    Text(
                                        text = bm.briefRulingAr,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }

            1 -> {
                if (notes.isEmpty()) {
                    EmptyStateCard(
                        icon = Icons.Rounded.EditNote,
                        title = "لا توجد ملاحظات شخصية بعد",
                        subtitle = "يمكنك تدوين فوائدك العلمية الخاصة داخل أي مسألة."
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(notes, key = { it.issueId }) { note ->
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onOpenIssue(note.issueId) },
                                shape = RoundedCornerShape(14.dp),
                                color = ext.goldContainer,
                                border = BorderStroke(1.dp, ext.goldAccent.copy(alpha = 0.4f))
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = note.issueTitleAr,
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontFamily = FontFamily.Serif,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = note.noteText,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            }

            2 -> {
                if (history.isEmpty()) {
                    EmptyStateCard(
                        icon = Icons.Rounded.History,
                        title = "سجل القراءة فارغ",
                        subtitle = "ستظهر هنا آخر المسائل التي قمت بمطالعتها."
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(history, key = { it.issueId }) { h ->
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onOpenIssue(h.issueId) },
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, ext.cardBorder)
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.History,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = h.bookTitleAr,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ext.goldAccent
                                        )
                                        Text(
                                            text = h.titleAr,
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                fontFamily = FontFamily.Serif,
                                                fontWeight = FontWeight.Bold
                                            )
                                        )
                                    }
                                    Icon(
                                        Icons.Rounded.ChevronLeft,
                                        contentDescription = null,
                                        tint = ext.mutedText
                                    )
                                }
                            }
                        }
                    }
                }
            }

            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = ext.emeraldContainer,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "الموسوعة الشافعية",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "إصدار قاعدة البيانات: ${stats.contentVersion}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = ext.goldAccent,
                                    fontWeight = FontWeight.Bold
                                )
                                if (stats.editorialPolicy.isNotBlank()) {
                                    Text(
                                        text = stats.editorialPolicy,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Button(
                                    onClick = onOpenSettings,
                                    modifier = Modifier.padding(top = 6.dp)
                                ) {
                                    Icon(Icons.Rounded.Tune, contentDescription = null)
                                    Spacer(Modifier.width(8.dp))
                                    Text("تخصيص مظهر القراءة وحجم الخط")
                                }
                            }
                        }
                    }

                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, ext.cardBorder)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "إحصاءات المحتوى العلمي",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                StatLine("الكتب الفقهية", stats.booksCount)
                                StatLine("الأبواب الفقهية", stats.chaptersCount)
                                StatLine("المسائل المحررة (١٨ قسماً)", stats.issuesCount)
                                StatLine("الأقوال المنسوبة", stats.opinionsCount)
                                StatLine("النصوص المنقولة الحرفية", stats.quotationsCount)
                                StatLine("الأدلة الشرعية والعقلية", stats.evidenceCount)
                                StatLine("العلماء والأئمة الشافعية", stats.scholarsCount)
                                StatLine("المراجع والأمهات", stats.referencesCount)
                                StatLine("الطبعات المحققة", stats.editionsCount)
                                StatLine("المخطوطات", stats.manuscriptsCount)
                                StatLine("المصطلحات الشافعية", stats.terminologyCount)
                                StatLine("الضوابط الذهبية للإفتاء", stats.goldenRulesCount)
                            }
                        }
                    }

                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, ext.cardBorder)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = "دليل درجات التوثيق العلمي",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                verificationStatuses.forEach { vs ->
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        VerificationBadge(code = vs.code, labelAr = vs.labelAr)
                                        Text(
                                            text = vs.descriptionAr,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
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

@Composable
private fun StatLine(label: String, value: Int) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = ArabicUtils.toArabicDigits(value),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold
        )
    }
}
