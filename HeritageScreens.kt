package com.shafii.encyclopedia.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.shafii.encyclopedia.data.ArabicUtils
import com.shafii.encyclopedia.model.*
import com.shafii.encyclopedia.ui.components.EmptyStateCard
import com.shafii.encyclopedia.ui.components.IssueListCard
import com.shafii.encyclopedia.ui.components.ScholarlyTagChip
import com.shafii.encyclopedia.ui.theme.LocalShafiiColors
import com.shafii.encyclopedia.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HeritageHubScreen(
    periods: List<ScholarlyPeriod>,
    scholars: List<Scholar>,
    references: List<ReferenceBook>,
    referenceBookTypes: List<String>,
    terminology: List<TerminologyItem>,
    goldenRules: List<FatwaGoldenRule> = emptyList(),
    fatwaPrompts: List<FatwaSystemPrompt> = emptyList(),
    initialTab: Int = 0,
    onOpenScholar: (Int) -> Unit,
    onOpenReference: (Int) -> Unit
) {
    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab) }
    var refFilterType by remember { mutableStateOf<String?>(null) }
    var ruleCategoryFilter by remember { mutableStateOf<String?>(null) }
    var searchText by remember { mutableStateOf("") }
    val ext = LocalShafiiColors.current
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        TopAppBar(
            title = {
                Text(
                    text = "التراث الشافعي وضوابط الفتوى",
                    style = MaterialTheme.typography.titleLarge
                )
            }
        )

        ScrollableTabRow(
            selectedTabIndex = selectedTab,
            edgePadding = 12.dp
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0; searchText = "" },
                text = { Text("العلماء (${ArabicUtils.toArabicDigits(scholars.size)})") }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1; searchText = "" },
                text = { Text("المراجع (${ArabicUtils.toArabicDigits(references.size)})") }
            )
            Tab(
                selected = selectedTab == 2,
                onClick = { selectedTab = 2; searchText = "" },
                text = { Text("المصطلحات (${ArabicUtils.toArabicDigits(terminology.size)})") }
            )
            Tab(
                selected = selectedTab == 3,
                onClick = { selectedTab = 3; searchText = "" },
                text = { Text("ضوابط الفتوى (${ArabicUtils.toArabicDigits(goldenRules.size)})") }
            )
        }

        // Filter bar
        OutlinedTextField(
            value = searchText,
            onValueChange = { searchText = it },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            placeholder = {
                Text(
                    when (selectedTab) {
                        0 -> "ابحث عن عالم أو إمام شافعي..."
                        1 -> "ابحث عن كتاب أو مؤلف..."
                        2 -> "ابحث في المصطلحات الشافعية..."
                        else -> "ابحث في القواعد والضوابط الذهبية للفتوى..."
                    }
                )
            },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
            trailingIcon = {
                if (searchText.isNotEmpty()) {
                    IconButton(onClick = { searchText = "" }) {
                        Icon(Icons.Rounded.Close, contentDescription = "مسح")
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp)
        )

        when (selectedTab) {
            0 -> {
                val filteredScholars = remember(scholars, searchText) {
                    if (searchText.isBlank()) scholars
                    else scholars.filter {
                        it.commonNameAr.contains(searchText, ignoreCase = true) ||
                            it.fullNameAr.contains(searchText, ignoreCase = true) ||
                            it.majorWorksAr.contains(searchText, ignoreCase = true)
                    }
                }
                val grouped = remember(filteredScholars, periods) {
                    periods.mapNotNull { period ->
                        val items = filteredScholars.filter { it.periodId == period.id }
                        if (items.isEmpty()) null else period to items
                    }
                }
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    grouped.forEach { (period, periodScholars) ->
                        item(key = "period_${period.id}") {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = ext.emeraldContainer
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp)
                                ) {
                                    Text(
                                        text = period.nameAr,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = period.eraRangeHijri,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ext.goldAccent
                                    )
                                }
                            }
                        }
                        items(periodScholars, key = { it.id }) { scholar ->
                            ScholarCard(scholar = scholar, onClick = { onOpenScholar(scholar.id) })
                        }
                    }
                }
            }

            1 -> {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        FilterChip(
                            selected = refFilterType == null,
                            onClick = { refFilterType = null },
                            label = { Text("الكل") }
                        )
                    }
                    items(referenceBookTypes) { type ->
                        FilterChip(
                            selected = refFilterType == type,
                            onClick = { refFilterType = if (refFilterType == type) null else type },
                            label = { Text(type) }
                        )
                    }
                }

                val filteredRefs = remember(references, refFilterType, searchText) {
                    references.filter { r ->
                        val matchesType = refFilterType == null || r.bookTypeAr == refFilterType
                        val matchesQuery = searchText.isBlank() ||
                            r.fullTitleAr.contains(searchText, ignoreCase = true) ||
                            r.shortTitleAr.contains(searchText, ignoreCase = true) ||
                            r.authorNameAr.contains(searchText, ignoreCase = true)
                        matchesType && matchesQuery
                    }
                }

                if (filteredRefs.isEmpty()) {
                    EmptyStateCard(
                        icon = Icons.Rounded.MenuBook,
                        title = "لا توجد مراجع مطابقة",
                        subtitle = "جرب كلمة بحث أخرى أو إلغاء التصفية."
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(filteredRefs, key = { it.id }) { ref ->
                            ReferenceCard(ref = ref, onClick = { onOpenReference(ref.id) })
                        }
                    }
                }
            }

            2 -> {
                val filteredTerms = remember(terminology, searchText) {
                    if (searchText.isBlank()) terminology
                    else terminology.filter {
                        it.termAr.contains(searchText, ignoreCase = true) ||
                            it.definitionAr.contains(searchText, ignoreCase = true) ||
                            (it.synonymsAr?.contains(searchText, ignoreCase = true) == true)
                    }
                }
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filteredTerms, key = { it.id }) { term ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, ext.cardBorder)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = term.termAr,
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontFamily = FontFamily.Serif,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    ScholarlyTagChip(
                                        text = term.categoryAr,
                                        containerColor = ext.goldContainer,
                                        contentColor = ext.goldAccent
                                    )
                                }
                                Text(
                                    text = term.definitionAr,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                if (!term.synonymsAr.isNullOrBlank()) {
                                    Text(
                                        text = "مرادفات وصلات: ${term.synonymsAr}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = ext.mutedText
                                    )
                                }
                            }
                        }
                    }
                }
            }

            else -> {
                val categories = remember(goldenRules) {
                    goldenRules.map { it.categoryAr }.distinct()
                }
                val filteredRules = remember(goldenRules, ruleCategoryFilter, searchText) {
                    goldenRules.filter { r ->
                        val matchesCat = ruleCategoryFilter == null || r.categoryAr == ruleCategoryFilter
                        val matchesQ = searchText.isBlank() ||
                            r.ruleTitleAr.contains(searchText, ignoreCase = true) ||
                            r.ruleTextAr.contains(searchText, ignoreCase = true) ||
                            (r.applicationGuidanceAr?.contains(searchText, ignoreCase = true) == true) ||
                            r.categoryAr.contains(searchText, ignoreCase = true)
                        matchesCat && matchesQ
                    }
                }
                var expandedPrompt by remember { mutableStateOf(false) }

                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        FilterChip(
                            selected = ruleCategoryFilter == null,
                            onClick = { ruleCategoryFilter = null },
                            label = { Text("الكل (${ArabicUtils.toArabicDigits(goldenRules.size)})") }
                        )
                    }
                    items(categories) { cat ->
                        FilterChip(
                            selected = ruleCategoryFilter == cat,
                            onClick = { ruleCategoryFilter = if (ruleCategoryFilter == cat) null else cat },
                            label = { Text(cat) }
                        )
                    }
                }

                if (filteredRules.isEmpty() && fatwaPrompts.isEmpty()) {
                    EmptyStateCard(
                        icon = Icons.Rounded.Gavel,
                        title = "لا توجد ضوابط مطابقة",
                        subtitle = "جرب كلمة بحث أخرى أو اختر جميع التصنيفات."
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // System prompt / Fatwa Methodology card
                        fatwaPrompts.firstOrNull()?.let { prompt ->
                            item(key = "fatwa_prompt_${prompt.id}") {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = ext.emeraldContainer,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = prompt.titleAr,
                                                    style = MaterialTheme.typography.titleSmall.copy(
                                                        fontFamily = FontFamily.Serif,
                                                        fontWeight = FontWeight.Bold
                                                    ),
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                                Text(
                                                    text = "الإصدار ${prompt.version} • ${ArabicUtils.toArabicDigits(prompt.rulesCount)} قاعدة • ${ArabicUtils.toArabicDigits(prompt.issuesCount)} مسألة",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = ext.goldAccent
                                                )
                                            }
                                            IconButton(
                                                onClick = {
                                                    clipboardManager.setText(AnnotatedString(prompt.promptMarkdown))
                                                    Toast.makeText(context, "تم نسخ منهجية الإفتاء", Toast.LENGTH_SHORT).show()
                                                }
                                            ) {
                                                Icon(
                                                    Icons.Rounded.ContentCopy,
                                                    contentDescription = "نسخ المنهجية",
                                                    tint = MaterialTheme.colorScheme.primary
                                                )
                                            }
                                        }

                                        if (expandedPrompt) {
                                            Text(
                                                text = prompt.promptMarkdown,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }

                                        TextButton(
                                            onClick = { expandedPrompt = !expandedPrompt },
                                            contentPadding = PaddingValues(0.dp)
                                        ) {
                                            Text(if (expandedPrompt) "إخفاء نص المنهجية" else "عرض نص منهجية الإفتاء الكاملة")
                                        }
                                    }
                                }
                            }
                        }

                        items(filteredRules, key = { it.id }) { rule ->
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, ext.cardBorder)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        ScholarlyTagChip(
                                            text = rule.categoryAr,
                                            containerColor = ext.goldContainer,
                                            contentColor = ext.goldAccent
                                        )
                                        Text(
                                            text = "قاعدة #${ArabicUtils.toArabicDigits(rule.id)}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ext.mutedText
                                        )
                                    }

                                    Text(
                                        text = rule.ruleTitleAr,
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontFamily = FontFamily.Serif,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = MaterialTheme.colorScheme.primary
                                    )

                                    Text(
                                        text = rule.ruleTextAr,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )

                                    if (!rule.applicationGuidanceAr.isNullOrBlank()) {
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = ext.emeraldContainer.copy(alpha = 0.65f)
                                        ) {
                                            Text(
                                                text = "التطبيق العملي: ${rule.applicationGuidanceAr}",
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(10.dp),
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }

                                    if (!rule.sourceTitleAr.isNullOrBlank()) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .then(
                                                    if (!rule.sourceUrl.isNullOrBlank()) {
                                                        Modifier.clickable {
                                                            runCatching {
                                                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(rule.sourceUrl))
                                                                context.startActivity(intent)
                                                            }
                                                        }
                                                    } else Modifier
                                                ),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = "المصدر: ${rule.sourceTitleAr}",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = if (!rule.sourceUrl.isNullOrBlank()) MaterialTheme.colorScheme.primary else ext.mutedText,
                                                modifier = Modifier.weight(1f)
                                            )
                                            if (!rule.sourceUrl.isNullOrBlank()) {
                                                Icon(
                                                    Icons.Rounded.OpenInNew,
                                                    contentDescription = "فتح المصدر",
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(16.dp)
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
    }
}

@Composable
private fun ScholarCard(scholar: Scholar, onClick: () -> Unit) {
    val ext = LocalShafiiColors.current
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
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = scholar.commonNameAr,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                if (!scholar.deathHijri.isNullOrBlank()) {
                    Text(
                        text = "ت ${scholar.deathHijri}",
                        style = MaterialTheme.typography.labelSmall,
                        color = ext.goldAccent,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Text(
                text = scholar.fullNameAr,
                style = MaterialTheme.typography.labelMedium,
                color = ext.mutedText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = scholar.contributionsAr,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ReferenceCard(ref: ReferenceBook, onClick: () -> Unit) {
    val ext = LocalShafiiColors.current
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
                    text = ref.bookTypeAr,
                    containerColor = ext.emeraldContainer,
                    contentColor = MaterialTheme.colorScheme.primary
                )
                if (ref.editionsCount > 0 || ref.manuscriptsCount > 0) {
                    Text(
                        text = buildString {
                            if (ref.editionsCount > 0) append("${ArabicUtils.toArabicDigits(ref.editionsCount)} طبعة")
                            if (ref.editionsCount > 0 && ref.manuscriptsCount > 0) append(" • ")
                            if (ref.manuscriptsCount > 0) append("${ArabicUtils.toArabicDigits(ref.manuscriptsCount)} مخطوط")
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = ext.goldAccent
                    )
                }
            }
            Text(
                text = ref.fullTitleAr,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold
                ),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = ref.authorNameAr,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = ref.descriptionAr,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScholarDetailScreen(
    scholarId: Int,
    viewModel: MainViewModel,
    onBack: () -> Unit,
    onOpenIssue: (Int) -> Unit,
    onOpenReference: (Int) -> Unit
) {
    var detail by remember(scholarId) { mutableStateOf<ScholarDetail?>(null) }
    var isLoading by remember(scholarId) { mutableStateOf(true) }
    val ext = LocalShafiiColors.current

    LaunchedEffect(scholarId) {
        isLoading = true
        detail = viewModel.getScholarDetail(scholarId)
        isLoading = false
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(detail?.scholar?.commonNameAr ?: "ترجمة العالم") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "رجوع")
                    }
                }
            )
        }
    ) { padding ->
        if (isLoading) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else if (detail == null) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text("تعذر تحميل ترجمة العالم")
            }
        } else {
            val s = detail!!.scholar
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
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
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = s.commonNameAr,
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = s.fullNameAr,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "${s.periodNameAr} (${s.periodEraHijri})",
                                style = MaterialTheme.typography.labelMedium,
                                color = ext.goldAccent,
                                fontWeight = FontWeight.Bold
                            )
                            val dates = listOfNotNull(
                                s.birthHijri?.let { "وُلد: $it" },
                                s.deathHijri?.let { "توفي: $it" }
                            ).joinToString(" • ")
                            if (dates.isNotBlank()) {
                                Text(
                                    text = dates,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }

                item {
                    InfoBlockCard("إسهاماته في المذهب الشافعي", s.contributionsAr)
                }
                item {
                    InfoBlockCard("أشهر مصنفاته", s.majorWorksAr)
                }
                if (!s.teachersAr.isNullOrBlank()) {
                    item { InfoBlockCard("شيوخه", s.teachersAr) }
                }
                if (!s.studentsAr.isNullOrBlank()) {
                    item { InfoBlockCard("تلاميذه", s.studentsAr) }
                }
                item {
                    InfoBlockCard("مصادر الترجمة", s.bibliographicRefsAr)
                }

                if (detail!!.authoredReferences.isNotEmpty()) {
                    item {
                        Text(
                            text = "مصنفاته في الموسوعة (${ArabicUtils.toArabicDigits(detail!!.authoredReferences.size)})",
                            style = MaterialTheme.typography.titleMedium.copy(fontFamily = FontFamily.Serif)
                        )
                    }
                    items(detail!!.authoredReferences, key = { it.id }) { ref ->
                        ReferenceCard(ref = ref, onClick = { onOpenReference(ref.id) })
                    }
                }

                if (detail!!.relatedIssues.isNotEmpty()) {
                    item {
                        Text(
                            text = "مسائل نُقل فيها قوله (${ArabicUtils.toArabicDigits(detail!!.relatedIssues.size)})",
                            style = MaterialTheme.typography.titleMedium.copy(fontFamily = FontFamily.Serif)
                        )
                    }
                    items(detail!!.relatedIssues, key = { it.id }) { issue ->
                        IssueListCard(issue = issue, onClick = { onOpenIssue(issue.id) })
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReferenceDetailScreen(
    referenceId: Int,
    viewModel: MainViewModel,
    onBack: () -> Unit,
    onOpenIssue: (Int) -> Unit,
    onOpenScholar: (Int) -> Unit
) {
    var detail by remember(referenceId) { mutableStateOf<ReferenceDetail?>(null) }
    var isLoading by remember(referenceId) { mutableStateOf(true) }
    val ext = LocalShafiiColors.current

    LaunchedEffect(referenceId) {
        isLoading = true
        detail = viewModel.getReferenceDetail(referenceId)
        isLoading = false
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(detail?.reference?.shortTitleAr ?: "بطاقة المرجع") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "رجوع")
                    }
                }
            )
        }
    ) { padding ->
        if (isLoading) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else if (detail == null) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text("تعذر تحميل بيانات المرجع")
            }
        } else {
            val r = detail!!.reference
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = ext.goldContainer,
                        border = BorderStroke(1.dp, ext.goldAccent.copy(alpha = 0.45f))
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ScholarlyTagChip(
                                text = r.bookTypeAr,
                                containerColor = ext.emeraldContainer,
                                contentColor = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = r.fullTitleAr,
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Row(
                                modifier = Modifier.then(
                                    if (r.authorScholarId != null) {
                                        Modifier.clickable { onOpenScholar(r.authorScholarId) }
                                    } else Modifier
                                ),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.Person,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = r.authorNameAr,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            if (!r.authorshipDateHijri.isNullOrBlank()) {
                                Text(
                                    text = "تاريخ التأليف: ${r.authorshipDateHijri}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = ext.mutedText
                                )
                            }
                        }
                    }
                }

                item { InfoBlockCard("التعريف بالكتاب", r.descriptionAr) }
                item { InfoBlockCard("الموضوع وحالة الطبع", "${r.subjectAr}\n${r.printStatusAr}") }

                if (detail!!.editions.isNotEmpty()) {
                    item {
                        Text(
                            text = "الطبعات المعتمدة (${ArabicUtils.toArabicDigits(detail!!.editions.size)})",
                            style = MaterialTheme.typography.titleMedium.copy(fontFamily = FontFamily.Serif)
                        )
                    }
                    items(detail!!.editions, key = { it.id }) { ed ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, ext.cardBorder)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = ed.publisherAr + (ed.cityAr?.let { " — $it" } ?: ""),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                if (!ed.editorAr.isNullOrBlank()) {
                                    Text("تحقيق: ${ed.editorAr}", style = MaterialTheme.typography.bodyMedium)
                                }
                                val meta = listOfNotNull(
                                    ed.editionNumber?.let { "الطبعة: $it" },
                                    ed.publicationYear,
                                    ed.volumesCount?.let { "${ArabicUtils.toArabicDigits(it)} مجلد" }
                                ).joinToString(" • ")
                                if (meta.isNotBlank()) {
                                    Text(meta, style = MaterialTheme.typography.labelMedium, color = ext.goldAccent)
                                }
                                if (!ed.notesAr.isNullOrBlank()) {
                                    Text(ed.notesAr, style = MaterialTheme.typography.bodyMedium, color = ext.mutedText)
                                }
                            }
                        }
                    }
                }

                if (detail!!.manuscripts.isNotEmpty()) {
                    item {
                        Text(
                            text = "المخطوطات (${ArabicUtils.toArabicDigits(detail!!.manuscripts.size)})",
                            style = MaterialTheme.typography.titleMedium.copy(fontFamily = FontFamily.Serif)
                        )
                    }
                    items(detail!!.manuscripts, key = { it.id }) { ms ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, ext.cardBorder)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(ms.libraryNameAr, style = MaterialTheme.typography.titleSmall)
                                if (!ms.catalogNumber.isNullOrBlank()) {
                                    Text("رقم الحفظ: ${ms.catalogNumber}", style = MaterialTheme.typography.bodyMedium)
                                }
                                if (!ms.copyDateHijri.isNullOrBlank()) {
                                    Text("تاريخ النسخ: ${ms.copyDateHijri}", style = MaterialTheme.typography.labelMedium, color = ext.goldAccent)
                                }
                                if (!ms.notesAr.isNullOrBlank()) {
                                    Text(ms.notesAr, style = MaterialTheme.typography.bodyMedium, color = ext.mutedText)
                                }
                            }
                        }
                    }
                }

                if (detail!!.relatedIssues.isNotEmpty()) {
                    item {
                        Text(
                            text = "مسائل مستشهدة بهذا المرجع (${ArabicUtils.toArabicDigits(detail!!.relatedIssues.size)})",
                            style = MaterialTheme.typography.titleMedium.copy(fontFamily = FontFamily.Serif)
                        )
                    }
                    items(detail!!.relatedIssues, key = { it.id }) { issue ->
                        IssueListCard(issue = issue, onClick = { onOpenIssue(issue.id) })
                    }
                }
            }
        }
    }
}

@Composable
private fun InfoBlockCard(title: String, body: String) {
    val ext = LocalShafiiColors.current
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, ext.cardBorder)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = body,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
