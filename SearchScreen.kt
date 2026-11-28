package com.shafii.encyclopedia.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.shafii.encyclopedia.data.ArabicUtils
import com.shafii.encyclopedia.model.Book
import com.shafii.encyclopedia.model.SearchResultItem
import com.shafii.encyclopedia.ui.components.EmptyStateCard
import com.shafii.encyclopedia.ui.components.ScholarlyTagChip
import com.shafii.encyclopedia.ui.theme.LocalShafiiColors
import com.shafii.encyclopedia.viewmodel.SearchUiState

private val SUGGESTED_QUERIES = listOf(
    "الماء المستعمل",
    "القلتين",
    "القول القديم",
    "صلاة الجماعة",
    "زكاة الفطر",
    "خيار المجلس",
    "الطلاق",
    "الإمام النووي",
    "المنهاج",
    "النوازل"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    state: SearchUiState,
    books: List<Book>,
    onQueryChange: (String) -> Unit,
    onSubmitQuery: (String) -> Unit,
    onEntityFilterChange: (String?) -> Unit,
    onBookFilterChange: (Int?) -> Unit,
    onClearRecent: () -> Unit,
    onOpenIssue: (Int) -> Unit,
    onOpenScholar: (Int) -> Unit,
    onOpenReference: (Int) -> Unit,
    onOpenTerminologyTab: () -> Unit
) {
    val ext = LocalShafiiColors.current
    var showBookFilterDialog by remember { mutableStateOf(false) }
    val selectedBookName = books.firstOrNull { it.id == state.selectedBookId }?.titleAr

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Top Search Header
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 2.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = state.query,
                    onValueChange = onQueryChange,
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = {
                        Text(
                            text = "ابحث بكلمة أو جملة بدون تشكيل...",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    },
                    leadingIcon = {
                        Icon(Icons.Rounded.Search, contentDescription = null)
                    },
                    trailingIcon = {
                        if (state.query.isNotEmpty()) {
                            IconButton(onClick = { onQueryChange("") }) {
                                Icon(Icons.Rounded.Close, contentDescription = "مسح")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { onSubmitQuery(state.query) })
                )

                // Entity type filter chips
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val filters = listOf(
                        null to "الكل",
                        "issue" to "المسائل",
                        "scholar" to "العلماء",
                        "reference" to "المراجع",
                        "terminology" to "المصطلحات"
                    )
                    items(filters) { (key, label) ->
                        FilterChip(
                            selected = state.selectedEntityType == key,
                            onClick = { onEntityFilterChange(key) },
                            label = { Text(label) }
                        )
                    }

                    // Book filter button
                    item {
                        AssistChip(
                            onClick = { showBookFilterDialog = true },
                            label = {
                                Text(
                                    text = selectedBookName ?: "تصفية حسب الكتاب",
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    Icons.Rounded.FilterList,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            trailingIcon = if (state.selectedBookId != null) {
                                {
                                    Icon(
                                        Icons.Rounded.Close,
                                        contentDescription = "إلغاء التصفية",
                                        modifier = Modifier
                                            .size(16.dp)
                                            .clickable { onBookFilterChange(null) }
                                    )
                                }
                            } else null
                        )
                    }
                }
            }
        }

        // Body
        if (state.query.trim().length < 2) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (state.recentSearches.isNotEmpty()) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "عمليات البحث السابقة",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            TextButton(onClick = onClearRecent) {
                                Text("مسح السجل")
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(state.recentSearches) { recent ->
                                SuggestionChip(
                                    onClick = { onSubmitQuery(recent) },
                                    label = { Text(recent) },
                                    icon = {
                                        Icon(
                                            Icons.Rounded.History,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                )
                            }
                        }
                    }
                }

                item {
                    Text(
                        text = "مقترحات بحث شائعة",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    FlowChipRow(
                        items = SUGGESTED_QUERIES,
                        onChipClick = { onSubmitQuery(it) }
                    )
                }

                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = ext.emeraldContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                Icons.Rounded.TipsAndUpdates,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "البحث الذكي يتجاهل التشكيل ويوحّد الهمزات والتاء المربوطة والألف المقصورة تلقائياً، ويبحث في العناوين والمتون والأقوال والعلماء والمراجع.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        } else if (state.isSearching) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else if (state.results.isEmpty()) {
            EmptyStateCard(
                icon = Icons.Rounded.SearchOff,
                title = "لا توجد نتائج مطابقة",
                subtitle = "جرب كلمات مفتاحية أقصر أو قم بإلغاء تصفية الكتاب."
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Text(
                        text = "تم العثور على ${ArabicUtils.toArabicDigits(state.results.size)} نتيجة",
                        style = MaterialTheme.typography.labelMedium,
                        color = ext.mutedText
                    )
                }
                items(
                    items = state.results,
                    key = { "${it.entityType}_${it.entityId}" }
                ) { hit ->
                    SearchResultCard(
                        item = hit,
                        onClick = {
                            onSubmitQuery(state.query)
                            when (hit.entityType) {
                                "issue" -> onOpenIssue(hit.entityId)
                                "scholar" -> onOpenScholar(hit.entityId)
                                "reference" -> onOpenReference(hit.entityId)
                                "terminology" -> onOpenTerminologyTab()
                            }
                        }
                    )
                }
            }
        }
    }

    if (showBookFilterDialog) {
        AlertDialog(
            onDismissRequest = { showBookFilterDialog = false },
            title = { Text("تصفية البحث حسب الكتاب") },
            text = {
                LazyColumn(
                    modifier = Modifier.heightIn(max = 380.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    item {
                        TextButton(
                            onClick = {
                                onBookFilterChange(null)
                                showBookFilterDialog = false
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("جميع الكتب (١٧ كتاباً)", modifier = Modifier.fillMaxWidth())
                        }
                    }
                    items(books) { book ->
                        TextButton(
                            onClick = {
                                onBookFilterChange(book.id)
                                showBookFilterDialog = false
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "${ArabicUtils.toArabicDigits(book.number)}. ${book.titleAr}",
                                modifier = Modifier.fillMaxWidth(),
                                fontWeight = if (state.selectedBookId == book.id) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showBookFilterDialog = false }) {
                    Text("إغلاق")
                }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FlowChipRow(
    items: List<String>,
    onChipClick: (String) -> Unit
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items.forEach { term ->
            SuggestionChip(
                onClick = { onChipClick(term) },
                label = { Text(term) }
            )
        }
    }
}

@Composable
private fun SearchResultCard(
    item: SearchResultItem,
    onClick: () -> Unit
) {
    val ext = LocalShafiiColors.current
    val (badgeBg, badgeFg) = when (item.entityType) {
        "issue" -> ext.emeraldContainer to MaterialTheme.colorScheme.primary
        "scholar" -> ext.goldContainer to ext.goldAccent
        "reference" -> MaterialTheme.colorScheme.tertiary.copy(alpha = 0.14f) to MaterialTheme.colorScheme.tertiary
        else -> MaterialTheme.colorScheme.surfaceVariant to MaterialTheme.colorScheme.onSurfaceVariant
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, ext.cardBorder)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                ScholarlyTagChip(
                    text = ArabicUtils.formatEntityType(item.entityType),
                    containerColor = badgeBg,
                    contentColor = badgeFg
                )
                Icon(
                    imageVector = Icons.Rounded.ChevronLeft,
                    contentDescription = null,
                    tint = ext.mutedText,
                    modifier = Modifier.size(18.dp)
                )
            }

            Text(
                text = item.titleRaw,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold
                ),
                color = MaterialTheme.colorScheme.onSurface
            )

            if (item.subtitleRaw.isNotBlank()) {
                Text(
                    text = item.subtitleRaw,
                    style = MaterialTheme.typography.labelMedium,
                    color = ext.goldAccent,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (!item.snippet.isNullOrBlank()) {
                Text(
                    text = item.snippet,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
