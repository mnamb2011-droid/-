package com.shafii.encyclopedia.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shafii.encyclopedia.data.ArabicUtils
import com.shafii.encyclopedia.model.*
import com.shafii.encyclopedia.ui.components.ManuscriptQuoteBox
import com.shafii.encyclopedia.ui.components.ScholarlyTagChip
import com.shafii.encyclopedia.ui.components.VerificationBadge
import com.shafii.encyclopedia.ui.theme.LocalShafiiColors
import com.shafii.encyclopedia.viewmodel.MainViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IssueDetailScreen(
    issueId: Int,
    readerSettings: ReaderSettings,
    viewModel: MainViewModel,
    onBack: () -> Unit,
    onOpenIssue: (Int) -> Unit,
    onOpenScholar: (Int) -> Unit,
    onOpenReference: (Int) -> Unit,
    onOpenSettings: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    val ext = LocalShafiiColors.current

    var detail by remember(issueId) { mutableStateOf<IssueDetail?>(null) }
    var isLoading by remember(issueId) { mutableStateOf(true) }
    var isBookmarked by remember(issueId) { mutableStateOf(false) }
    var userNote by remember(issueId) { mutableStateOf("") }
    var showNoteDialog by remember { mutableStateOf(false) }
    var showVerificationDialog by remember { mutableStateOf(false) }

    LaunchedEffect(issueId) {
        isLoading = true
        detail = viewModel.getIssueDetail(issueId)
        isBookmarked = viewModel.isIssueBookmarked(issueId)
        userNote = viewModel.getNoteForIssue(issueId) ?: ""
        isLoading = false
    }

    val bodyStyle = MaterialTheme.typography.bodyLarge.copy(
        fontSize = readerSettings.fontSizeSp.sp,
        lineHeight = (readerSettings.fontSizeSp * readerSettings.lineHeightMultiplier).sp,
        fontFamily = FontFamily.Serif
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = detail?.bookTitleAr ?: "تفاصيل المسألة",
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "رجوع")
                    }
                },
                actions = {
                    IconButton(onClick = { showNoteDialog = true }) {
                        Icon(
                            imageVector = if (userNote.isNotBlank()) Icons.Rounded.EditNote else Icons.Rounded.NoteAdd,
                            contentDescription = "ملاحظة شخصية",
                            tint = if (userNote.isNotBlank()) ext.goldAccent else LocalContentColor.current
                        )
                    }
                    IconButton(
                        onClick = {
                            detail?.let { current ->
                                scope.launch {
                                    isBookmarked = viewModel.toggleBookmark(current)
                                }
                            }
                        }
                    ) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                            contentDescription = "حفظ في المفضلة",
                            tint = if (isBookmarked) ext.goldAccent else LocalContentColor.current
                        )
                    }
                    IconButton(
                        onClick = {
                            detail?.let { d ->
                                val shareText = buildShareText(d)
                                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_SUBJECT, d.titleAr)
                                    putExtra(Intent.EXTRA_TEXT, shareText)
                                }
                                context.startActivity(Intent.createChooser(sendIntent, "مشاركة المسألة"))
                            }
                        }
                    ) {
                        Icon(Icons.Rounded.Share, contentDescription = "مشاركة")
                    }
                    IconButton(onClick = onOpenSettings) {
                        Icon(Icons.Rounded.Tune, contentDescription = "إعدادات القراءة")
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
        } else if (detail == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Text("تعذر تحميل تفاصيل المسألة")
            }
        } else {
            val issue = detail!!
            // Build dynamic section keys & indices for quick jump navigation
            val sectionAnchors = remember(issue) {
                buildList {
                    add("depiction" to "تصوير المسألة")
                    add("ruling" to "الحكم والمعتمد")
                    if (!issue.shafiiOldOpinionAr.isNullOrBlank() || !issue.shafiiNewOpinionAr.isNullOrBlank()) {
                        add("old_new" to "القديم والجديد")
                    }
                    if (!issue.companionsOpinionsSummaryAr.isNullOrBlank() || !issue.disagreementAndAwjuhAr.isNullOrBlank()) {
                        add("companions" to "الأصحاب والأوجه")
                    }
                    if (!issue.historicalEvolutionAr.isNullOrBlank()) {
                        add("history" to "تطور الترجيح")
                    }
                    if (issue.evidenceList.isNotEmpty() || !issue.evidenceDiscussionAr.isNullOrBlank()) {
                        add("evidence" to "الأدلة (${ArabicUtils.toArabicDigits(issue.evidenceList.size)})")
                    }
                    if (issue.opinions.isNotEmpty()) {
                        add("opinions" to "الأقوال والنصوص (${ArabicUtils.toArabicDigits(issue.opinions.size)})")
                    }
                    if (issue.crossReferences.isNotEmpty()) {
                        add("cross_refs" to "المرتبطة (${ArabicUtils.toArabicDigits(issue.crossReferences.size)})")
                    }
                    add("verification" to "التوثيق")
                }
            }

            // Map section key -> item index in LazyColumn
            val sectionIndexMap = remember { mutableStateMapOf<String, Int>() }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .background(MaterialTheme.colorScheme.background)
            ) {
                // Quick-Jump Strip
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 1.dp
                ) {
                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(sectionAnchors) { (key, label) ->
                            AssistChip(
                                onClick = {
                                    sectionIndexMap[key]?.let { targetIdx ->
                                        scope.launch {
                                            listState.animateScrollToItem(targetIdx)
                                        }
                                    }
                                },
                                label = {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                }
                            )
                        }
                    }
                }

                // Pre-calculate anchor indices cleanly in deterministic order
                val anchorIndices = remember(issue, userNote) {
                    var i = 0
                    val map = mutableMapOf<String, Int>()
                    i++ // 0: Header
                    if (userNote.isNotBlank()) i++ // Personal note banner
                    map["depiction"] = i++
                    map["ruling"] = i++ // Brief & Relied upon
                    if (!issue.shafiiOldOpinionAr.isNullOrBlank() || !issue.shafiiNewOpinionAr.isNullOrBlank()) {
                        map["old_new"] = i++
                    }
                    if (!issue.companionsOpinionsSummaryAr.isNullOrBlank() || !issue.disagreementAndAwjuhAr.isNullOrBlank()) {
                        map["companions"] = i++
                    }
                    if (!issue.historicalEvolutionAr.isNullOrBlank()) {
                        map["history"] = i++
                    }
                    if (!issue.reasonForDisagreementAr.isNullOrBlank() || !issue.comparativeSummaryAr.isNullOrBlank()) {
                        i++
                    }
                    if (issue.evidenceList.isNotEmpty() || !issue.evidenceDiscussionAr.isNullOrBlank()) {
                        map["evidence"] = i++
                    }
                    if (issue.opinions.isNotEmpty()) {
                        map["opinions"] = i++
                    }
                    if (issue.crossReferences.isNotEmpty()) {
                        map["cross_refs"] = i++
                    }
                    map["verification"] = i
                    map
                }

                LaunchedEffect(anchorIndices) {
                    sectionIndexMap.clear()
                    sectionIndexMap.putAll(anchorIndices)
                }

                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // 0. Issue Header Card
                    item(key = "header") {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, ext.cardBorder),
                            shadowElevation = 1.dp
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = issue.fiqhClassificationAr,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = ext.goldAccent,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = issue.titleAr,
                                    style = MaterialTheme.typography.headlineMedium.copy(
                                        fontFamily = FontFamily.Serif,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    VerificationBadge(
                                        code = issue.verificationStatus.code,
                                        labelAr = issue.verificationStatus.labelAr,
                                        onClick = { showVerificationDialog = true }
                                    )
                                    Text(
                                        text = "مسألة رقم ${ArabicUtils.toArabicDigits(issue.id)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ext.mutedText
                                    )
                                }
                            }
                        }
                    }

                    // Personal Note Preview (if saved)
                    if (userNote.isNotBlank()) {
                        item(key = "user_note") {
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { showNoteDialog = true },
                                shape = RoundedCornerShape(14.dp),
                                color = ext.goldContainer,
                                border = BorderStroke(1.dp, ext.goldAccent.copy(alpha = 0.5f))
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            Icons.Rounded.EditNote,
                                            contentDescription = null,
                                            tint = ext.goldAccent,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = "ملاحظتك الشخصية",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = ext.goldAccent,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Text(
                                        text = userNote,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }

                    // 1. Issue Depiction (تصوير المسألة)
                    item(key = "depiction") {
                        ScholarlySectionCard(
                            title = "تصوير المسألة وتحرير محل النزاع",
                            icon = Icons.Rounded.CenterFocusStrong,
                            accentColor = MaterialTheme.colorScheme.primary
                        ) {
                            Text(
                                text = issue.issueDepictionAr,
                                style = bodyStyle,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    // 2. Brief Ruling & Relied Upon Ruling
                    item(key = "ruling") {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = ext.emeraldContainer,
                                border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            Icons.Rounded.Gavel,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Text(
                                            text = "الحكم المختصر",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Text(
                                        text = issue.briefRulingAr,
                                        style = bodyStyle.copy(fontWeight = FontWeight.SemiBold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = ext.goldContainer,
                                border = BorderStroke(1.2.dp, ext.goldAccent.copy(alpha = 0.5f))
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            Icons.Rounded.WorkspacePremium,
                                            contentDescription = null,
                                            tint = ext.goldAccent,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Text(
                                            text = "المعتمد في المذهب الشافعي",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = ext.goldAccent,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Text(
                                        text = issue.reliedUponRulingAr,
                                        style = bodyStyle,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }

                    // 3. Old vs New Imam Shafi'i Opinions
                    if (!issue.shafiiOldOpinionAr.isNullOrBlank() || !issue.shafiiNewOpinionAr.isNullOrBlank()) {
                        item(key = "old_new") {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                if (!issue.shafiiOldOpinionAr.isNullOrBlank()) {
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = ext.oldOpinionBg,
                                        border = BorderStroke(1.dp, ext.oldOpinionAccent.copy(alpha = 0.35f))
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(16.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = "قول الإمام الشافعي — المذهب القديم (العراق)",
                                                style = MaterialTheme.typography.titleSmall,
                                                color = ext.oldOpinionAccent,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = issue.shafiiOldOpinionAr,
                                                style = bodyStyle,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                                }
                                if (!issue.shafiiNewOpinionAr.isNullOrBlank()) {
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = ext.newOpinionBg,
                                        border = BorderStroke(1.dp, ext.newOpinionAccent.copy(alpha = 0.35f))
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(16.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = "قول الإمام الشافعي — المذهب الجديد (مصر)",
                                                style = MaterialTheme.typography.titleSmall,
                                                color = ext.newOpinionAccent,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = issue.shafiiNewOpinionAr,
                                                style = bodyStyle,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 4. Companions Opinions & Awjuh
                    if (!issue.companionsOpinionsSummaryAr.isNullOrBlank() || !issue.disagreementAndAwjuhAr.isNullOrBlank()) {
                        item(key = "companions") {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                if (!issue.companionsOpinionsSummaryAr.isNullOrBlank()) {
                                    ScholarlySectionCard(
                                        title = "أقوال الأصحاب والعلماء",
                                        icon = Icons.Rounded.Groups,
                                        accentColor = MaterialTheme.colorScheme.primary
                                    ) {
                                        Text(issue.companionsOpinionsSummaryAr, style = bodyStyle)
                                    }
                                }
                                if (!issue.disagreementAndAwjuhAr.isNullOrBlank()) {
                                    ScholarlySectionCard(
                                        title = "الخلاف والأوجه والطرق في المذهب",
                                        icon = Icons.Rounded.AccountTree,
                                        accentColor = ext.goldAccent
                                    ) {
                                        Text(issue.disagreementAndAwjuhAr, style = bodyStyle)
                                    }
                                }
                            }
                        }
                    }

                    // 5. Historical Evolution
                    if (!issue.historicalEvolutionAr.isNullOrBlank()) {
                        item(key = "history") {
                            ScholarlySectionCard(
                                title = "تطور الترجيح عبر العصور",
                                icon = Icons.Rounded.Timeline,
                                accentColor = MaterialTheme.colorScheme.tertiary
                            ) {
                                Text(issue.historicalEvolutionAr, style = bodyStyle)
                            }
                        }
                    }

                    // 6. Reason for Disagreement & Comparative Summary
                    if (!issue.reasonForDisagreementAr.isNullOrBlank() || !issue.comparativeSummaryAr.isNullOrBlank()) {
                        item(key = "reason_compare") {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                if (!issue.reasonForDisagreementAr.isNullOrBlank()) {
                                    ScholarlySectionCard(
                                        title = "سبب الخلاف",
                                        icon = Icons.Rounded.Psychology,
                                        accentColor = ext.oldOpinionAccent
                                    ) {
                                        Text(issue.reasonForDisagreementAr, style = bodyStyle)
                                    }
                                }
                                if (!issue.comparativeSummaryAr.isNullOrBlank()) {
                                    ScholarlySectionCard(
                                        title = "خلاصة مقارنة",
                                        icon = Icons.Rounded.Balance,
                                        accentColor = MaterialTheme.colorScheme.primary
                                    ) {
                                        Text(issue.comparativeSummaryAr, style = bodyStyle)
                                    }
                                }
                            }
                        }
                    }

                    // 7. Evidence List & Evidence Discussion
                    if (issue.evidenceList.isNotEmpty() || !issue.evidenceDiscussionAr.isNullOrBlank()) {
                        item(key = "evidence") {
                            ScholarlySectionCard(
                                title = "الأدلة ومناقشتها (${ArabicUtils.toArabicDigits(issue.evidenceList.size)})",
                                icon = Icons.Rounded.MenuBook,
                                accentColor = MaterialTheme.colorScheme.primary
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    issue.evidenceList.forEach { ev ->
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                            border = BorderStroke(1.dp, ext.cardBorder)
                                        ) {
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(12.dp),
                                                verticalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    ScholarlyTagChip(
                                                        text = ArabicUtils.formatEvidenceType(ev.evidenceTypeAr),
                                                        containerColor = ext.emeraldContainer,
                                                        contentColor = MaterialTheme.colorScheme.primary
                                                    )
                                                    if (!ev.authenticityNoteAr.isNullOrBlank()) {
                                                        Text(
                                                            text = ev.authenticityNoteAr,
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = ext.verifiedPrimary
                                                        )
                                                    }
                                                }
                                                Text(
                                                    text = ev.evidenceTextAr,
                                                    style = bodyStyle,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                if (!ev.explanationAr.isNullOrBlank()) {
                                                    Text(
                                                        text = "وجه الدلالة: ${ev.explanationAr}",
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                                Text(
                                                    text = "التخريج: ${ev.sourceCitationAr}",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = ext.goldAccent,
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                            }
                                        }
                                    }

                                    if (!issue.evidenceDiscussionAr.isNullOrBlank()) {
                                        HorizontalDivider(color = ext.cardBorder)
                                        Text(
                                            text = "مناقشة الأدلة",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(issue.evidenceDiscussionAr, style = bodyStyle)
                                    }
                                }
                            }
                        }
                    }

                    // 8. Detailed Opinions + Verbatim Quotations + Primary Sources
                    if (issue.opinions.isNotEmpty()) {
                        item(key = "opinions") {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text(
                                    text = "الأقوال المحررة والنصوص الموثقة (${ArabicUtils.toArabicDigits(issue.opinions.size)})",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontFamily = FontFamily.Serif,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = MaterialTheme.colorScheme.onBackground
                                )

                                issue.opinions.forEach { op ->
                                    OpinionDetailCard(
                                        opinion = op,
                                        bodyStyle = bodyStyle,
                                        fontSizeSp = readerSettings.fontSizeSp,
                                        lineHeightMultiplier = readerSettings.lineHeightMultiplier,
                                        onOpenScholar = onOpenScholar,
                                        onOpenReference = onOpenReference
                                    )
                                }
                            }
                        }
                    }

                    // 9. Cross References
                    if (issue.crossReferences.isNotEmpty()) {
                        item(key = "cross_refs") {
                            ScholarlySectionCard(
                                title = "مسائل فقهية مرتبطة (${ArabicUtils.toArabicDigits(issue.crossReferences.size)})",
                                icon = Icons.Rounded.Hub,
                                accentColor = ext.goldAccent
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    issue.crossReferences.forEach { ref ->
                                        Surface(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable { onOpenIssue(ref.targetIssueId) },
                                            shape = RoundedCornerShape(12.dp),
                                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                            border = BorderStroke(1.dp, ext.cardBorder)
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(12.dp),
                                                verticalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    ScholarlyTagChip(
                                                        text = ref.relationTypeAr,
                                                        containerColor = ext.goldContainer,
                                                        contentColor = ext.goldAccent
                                                    )
                                                    Icon(
                                                        Icons.Rounded.ChevronLeft,
                                                        contentDescription = null,
                                                        tint = MaterialTheme.colorScheme.primary,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }
                                                Text(
                                                    text = ref.targetIssueTitleAr,
                                                    style = MaterialTheme.typography.titleSmall.copy(
                                                        fontFamily = FontFamily.Serif,
                                                        fontWeight = FontWeight.Bold
                                                    ),
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                                if (!ref.relationNoteAr.isNullOrBlank()) {
                                                    Text(
                                                        text = ref.relationNoteAr,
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

                    // 10. Verification & Editorial Card
                    item(key = "verification") {
                        ScholarlySectionCard(
                            title = "بطاقة التوثيق والتحرير العلمي",
                            icon = Icons.Rounded.VerifiedUser,
                            accentColor = ext.verifiedPrimary
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                VerificationBadge(
                                    code = issue.verificationStatus.code,
                                    labelAr = issue.verificationStatus.labelAr,
                                    onClick = { showVerificationDialog = true }
                                )
                                Text(
                                    text = issue.verificationStatus.descriptionAr,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (!issue.verificationNotesAr.isNullOrBlank()) {
                                    Text(
                                        text = "ملاحظات التحقيق: ${issue.verificationNotesAr}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Text(
                                    text = "آخر تحديث: ${issue.updatedAt}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ext.mutedText
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showNoteDialog && detail != null) {
        var draftNote by remember(userNote) { mutableStateOf(userNote) }
        AlertDialog(
            onDismissRequest = { showNoteDialog = false },
            title = { Text("ملاحظة علمية شخصية") },
            text = {
                OutlinedTextField(
                    value = draftNote,
                    onValueChange = { draftNote = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 120.dp),
                    placeholder = { Text("اكتب فائدة أو تعليقاً أو إحالة خاصة بك على هذه المسألة...") }
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val current = detail!!
                        scope.launch {
                            viewModel.saveNote(current.id, current.titleAr, draftNote)
                            userNote = draftNote.trim()
                            showNoteDialog = false
                        }
                    }
                ) {
                    Text("حفظ")
                }
            },
            dismissButton = {
                TextButton(onClick = { showNoteDialog = false }) {
                    Text("إلغاء")
                }
            }
        )
    }

    if (showVerificationDialog && detail != null) {
        val vs = detail!!.verificationStatus
        AlertDialog(
            onDismissRequest = { showVerificationDialog = false },
            title = { Text(vs.labelAr) },
            text = { Text(vs.descriptionAr) },
            confirmButton = {
                TextButton(onClick = { showVerificationDialog = false }) {
                    Text("حسناً")
                }
            }
        )
    }
}

@Composable
private fun ScholarlySectionCard(
    title: String,
    icon: ImageVector,
    accentColor: Color,
    content: @Composable ColumnScope.() -> Unit
) {
    val ext = LocalShafiiColors.current
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, ext.cardBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = accentColor
                )
            }
            content()
        }
    }
}

@Composable
private fun OpinionDetailCard(
    opinion: OpinionDetail,
    bodyStyle: androidx.compose.ui.text.TextStyle,
    fontSizeSp: Float,
    lineHeightMultiplier: Float,
    onOpenScholar: (Int) -> Unit,
    onOpenReference: (Int) -> Unit
) {
    val ext = LocalShafiiColors.current
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (opinion.isReliedUpon) 1.5.dp else 1.dp,
            color = if (opinion.isReliedUpon) ext.goldAccent else ext.cardBorder
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Tags row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (opinion.isReliedUpon) {
                    ScholarlyTagChip(
                        text = "المعتمد",
                        containerColor = ext.goldContainer,
                        contentColor = ext.goldAccent
                    )
                }
                ScholarlyTagChip(
                    text = ArabicUtils.formatOpinionCategory(opinion.opinionCategory),
                    containerColor = ext.emeraldContainer,
                    contentColor = MaterialTheme.colorScheme.primary
                )
                if (!opinion.oldNewTag.isNullOrBlank()) {
                    ScholarlyTagChip(
                        text = opinion.oldNewTag,
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Opinion Title
            Text(
                text = opinion.opinionTitleAr,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold
                ),
                color = MaterialTheme.colorScheme.onSurface
            )

            // Scholar link row
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onOpenScholar(opinion.scholarId) }
                    .padding(vertical = 2.dp),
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
                    text = "${opinion.scholarCommonNameAr} • ${opinion.periodNameAr}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
            }

            // Opinion Text
            Text(
                text = opinion.opinionTextAr,
                style = bodyStyle,
                color = MaterialTheme.colorScheme.onSurface
            )

            if (!opinion.retractionOrRevisionNoteAr.isNullOrBlank()) {
                Text(
                    text = "ملاحظة التحرير والرجوع: ${opinion.retractionOrRevisionNoteAr}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = ext.oldOpinionAccent
                )
            }

            if (!opinion.attributionNotesAr.isNullOrBlank()) {
                Text(
                    text = "توثيق النسبة: ${opinion.attributionNotesAr}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Verbatim Quotations
            if (opinion.quotations.isNotEmpty()) {
                Text(
                    text = "النصوص المنقولة من أمهات الكتب (${ArabicUtils.toArabicDigits(opinion.quotations.size)})",
                    style = MaterialTheme.typography.labelMedium,
                    color = ext.goldAccent,
                    fontWeight = FontWeight.Bold
                )
                opinion.quotations.forEach { quote ->
                    ManuscriptQuoteBox(
                        quotation = quote,
                        fontSizeSp = fontSizeSp,
                        lineHeightMultiplier = lineHeightMultiplier,
                        onOpenReference = onOpenReference
                    )
                }
            }

            // Opinion Sources
            if (opinion.sources.isNotEmpty()) {
                Text(
                    text = "المصادر والمواضع (${ArabicUtils.toArabicDigits(opinion.sources.size)})",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                opinion.sources.forEach { src ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenReference(src.referenceId) },
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${src.referenceShortTitleAr} (${src.authorNameAr})",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = ArabicUtils.formatCitationType(src.citationType),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ext.mutedText
                                )
                            }
                            val loc = listOfNotNull(
                                src.sectionLocatorAr,
                                src.volumeLabel,
                                src.pageLabel
                            ).filter { it.isNotBlank() }.joinToString(" • ")
                            if (loc.isNotBlank()) {
                                Text(
                                    text = loc,
                                    style = MaterialTheme.typography.labelSmall,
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

private fun buildShareText(d: IssueDetail): String = buildString {
    appendLine("📚 الموسوعة الشافعية")
    appendLine("التصنيف: ${d.fiqhClassificationAr}")
    appendLine("المسألة: ${d.titleAr}")
    appendLine()
    appendLine("• الحكم المختصر:")
    appendLine(d.briefRulingAr)
    appendLine()
    appendLine("• المعتمد في المذهب الشافعي:")
    appendLine(d.reliedUponRulingAr)
    if (!d.shafiiOldOpinionAr.isNullOrBlank()) {
        appendLine()
        appendLine("• القول القديم: ${d.shafiiOldOpinionAr}")
    }
    if (!d.shafiiNewOpinionAr.isNullOrBlank()) {
        appendLine()
        appendLine("• القول الجديد: ${d.shafiiNewOpinionAr}")
    }
    val firstQuote = d.opinions.firstOrNull()?.quotations?.firstOrNull()
    if (firstQuote != null) {
        appendLine()
        appendLine("• نص موثق (${firstQuote.referenceShortTitleAr}):")
        appendLine("«${firstQuote.quotationTextAr}»")
    }
}
