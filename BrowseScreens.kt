package com.shafii.encyclopedia.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.shafii.encyclopedia.data.ArabicUtils
import com.shafii.encyclopedia.model.*
import com.shafii.encyclopedia.ui.components.EmptyStateCard
import com.shafii.encyclopedia.ui.components.IssueListCard
import com.shafii.encyclopedia.ui.components.bookIcon
import com.shafii.encyclopedia.ui.theme.LocalShafiiColors
import com.shafii.encyclopedia.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BooksIndexScreen(
    books: List<Book>,
    onOpenBook: (Int) -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "فهرس الكتب الفقهية",
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            text = "${ArabicUtils.toArabicDigits(books.size)} كتاباً في الفقه الشافعي",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(books, key = { it.id }) { book ->
                BookCardRow(book = book, onClick = { onOpenBook(book.id) })
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookChaptersScreen(
    bookId: Int,
    books: List<Book>,
    viewModel: MainViewModel,
    onBack: () -> Unit,
    onOpenChapter: (Int, String) -> Unit
) {
    val book = books.firstOrNull { it.id == bookId }
    var chapters by remember(bookId) { mutableStateOf<List<Chapter>>(emptyList()) }
    var isLoading by remember(bookId) { mutableStateOf(true) }
    val ext = LocalShafiiColors.current

    LaunchedEffect(bookId) {
        isLoading = true
        chapters = viewModel.getChaptersForBook(bookId)
        isLoading = false
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = book?.titleAr ?: "أبواب الكتاب",
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "رجوع")
                    }
                }
            )
        }
    ) { padding ->
        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (book != null) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = ext.emeraldContainer,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = bookIcon(book.iconKey),
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(28.dp)
                                    )
                                    Column {
                                        Text(
                                            text = book.titleAr,
                                            style = MaterialTheme.typography.titleLarge,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "${ArabicUtils.toArabicDigits(book.issuesCount)} مسألة في ${ArabicUtils.toArabicDigits(chapters.size)} باب",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = ext.goldAccent,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                Text(
                                    text = book.summaryAr,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                items(chapters, key = { it.id }) { chapter ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenChapter(chapter.id, chapter.titleAr) },
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, ext.cardBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = chapter.titleAr,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontFamily = FontFamily.Serif,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                if (!chapter.summaryAr.isNullOrBlank()) {
                                    Text(
                                        text = chapter.summaryAr,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = "${ArabicUtils.toArabicDigits(chapter.issuesCount)} مسألة فقهية",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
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
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChapterIssuesScreen(
    chapterId: Int,
    chapterTitle: String,
    verificationStatuses: List<VerificationStatus>,
    viewModel: MainViewModel,
    onBack: () -> Unit,
    onOpenIssue: (Int) -> Unit
) {
    var filterText by remember { mutableStateOf("") }
    var selectedStatusId by remember { mutableStateOf<Int?>(null) }
    var issues by remember(chapterId) { mutableStateOf<List<IssueSummary>>(emptyList()) }
    var isLoading by remember(chapterId) { mutableStateOf(true) }

    LaunchedEffect(chapterId, filterText, selectedStatusId) {
        isLoading = true
        issues = viewModel.getIssuesForChapter(
            chapterId = chapterId,
            filterText = filterText,
            verificationStatusId = selectedStatusId
        )
        isLoading = false
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = chapterTitle,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1
                        )
                        Text(
                            text = "${ArabicUtils.toArabicDigits(issues.size)} مسألة",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "رجوع")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            // In-chapter filter bar
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = filterText,
                    onValueChange = { filterText = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("تصفية مسائل هذا الباب...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    trailingIcon = {
                        if (filterText.isNotEmpty()) {
                            IconButton(onClick = { filterText = "" }) {
                                Icon(Icons.Rounded.Close, contentDescription = "مسح")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp)
                )

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = selectedStatusId == null,
                            onClick = { selectedStatusId = null },
                            label = { Text("جميع الدرجات") }
                        )
                    }
                    items(verificationStatuses.take(3), key = { it.id }) { status ->
                        FilterChip(
                            selected = selectedStatusId == status.id,
                            onClick = {
                                selectedStatusId = if (selectedStatusId == status.id) null else status.id
                            },
                            label = { Text(status.labelAr) }
                        )
                    }
                }
            }

            if (isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else if (issues.isEmpty()) {
                EmptyStateCard(
                    icon = Icons.Rounded.FilterAltOff,
                    title = "لا توجد مسائل مطابقة",
                    subtitle = "جرب مسح نص التصفية أو اختيار جميع درجات التوثيق."
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(issues, key = { it.id }) { issue ->
                        IssueListCard(issue = issue, onClick = { onOpenIssue(issue.id) })
                    }
                }
            }
        }
    }
}
