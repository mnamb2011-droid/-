package com.shafii.encyclopedia.model

data class DbStats(
    val booksCount: Int = 0,
    val chaptersCount: Int = 0,
    val issuesCount: Int = 0,
    val opinionsCount: Int = 0,
    val quotationsCount: Int = 0,
    val evidenceCount: Int = 0,
    val referencesCount: Int = 0,
    val editionsCount: Int = 0,
    val manuscriptsCount: Int = 0,
    val scholarsCount: Int = 0,
    val terminologyCount: Int = 0,
    val goldenRulesCount: Int = 0,
    val contentVersion: String = "",
    val buildStage: String = "",
    val editorialPolicy: String = ""
)

data class Book(
    val id: Int,
    val number: Int,
    val titleAr: String,
    val titleEn: String,
    val summaryAr: String,
    val iconKey: String,
    val sortOrder: Int,
    val chaptersCount: Int = 0,
    val issuesCount: Int = 0
)

data class Chapter(
    val id: Int,
    val bookId: Int,
    val parentChapterId: Int?,
    val titleAr: String,
    val summaryAr: String?,
    val sortOrder: Int,
    val issuesCount: Int = 0
)

data class VerificationStatus(
    val id: Int,
    val code: String,
    val labelAr: String,
    val descriptionAr: String,
    val severityRank: Int
)

data class IssueSummary(
    val id: Int,
    val chapterId: Int,
    val bookId: Int,
    val bookTitleAr: String,
    val chapterTitleAr: String,
    val titleAr: String,
    val fiqhClassificationAr: String,
    val briefRulingAr: String,
    val verificationStatusId: Int,
    val verificationLabelAr: String,
    val verificationCode: String,
    val isFeatured: Boolean,
    val updatedAt: String
)

data class IssueDetail(
    val id: Int,
    val chapterId: Int,
    val bookId: Int,
    val bookTitleAr: String,
    val chapterTitleAr: String,
    val titleAr: String,
    val fiqhClassificationAr: String,
    val issueDepictionAr: String,
    val briefRulingAr: String,
    val reliedUponRulingAr: String,
    val shafiiOldOpinionAr: String?,
    val shafiiNewOpinionAr: String?,
    val companionsOpinionsSummaryAr: String?,
    val disagreementAndAwjuhAr: String?,
    val historicalEvolutionAr: String?,
    val evidenceDiscussionAr: String?,
    val reasonForDisagreementAr: String?,
    val comparativeSummaryAr: String?,
    val verificationStatus: VerificationStatus,
    val verificationNotesAr: String?,
    val isFeatured: Boolean,
    val updatedAt: String,
    val opinions: List<OpinionDetail>,
    val evidenceList: List<EvidenceItem>,
    val crossReferences: List<CrossReferenceItem>
)

data class OpinionDetail(
    val id: Int,
    val issueId: Int,
    val scholarId: Int,
    val scholarCommonNameAr: String,
    val scholarFullNameAr: String,
    val periodId: Int,
    val periodNameAr: String,
    val periodEraHijri: String,
    val opinionCategory: String,
    val oldNewTag: String?,
    val opinionTitleAr: String,
    val opinionTextAr: String,
    val isReliedUpon: Boolean,
    val retractionOrRevisionNoteAr: String?,
    val reasonForDisagreementAr: String?,
    val verificationLabelAr: String,
    val verificationCode: String,
    val attributionNotesAr: String?,
    val sortOrder: Int,
    val quotations: List<QuotationItem>,
    val sources: List<OpinionSourceItem>
)

data class QuotationItem(
    val id: Int,
    val opinionId: Int,
    val referenceId: Int,
    val referenceShortTitleAr: String,
    val referenceFullTitleAr: String,
    val authorNameAr: String,
    val editionSummary: String?,
    val quotationType: String,
    val quotationTextAr: String,
    val volumeLabel: String?,
    val pageLabel: String?,
    val checkedAgainstOriginal: Boolean,
    val verificationLabelAr: String
)

data class OpinionSourceItem(
    val id: Int,
    val opinionId: Int,
    val referenceId: Int,
    val referenceShortTitleAr: String,
    val authorNameAr: String,
    val editionSummary: String?,
    val volumeLabel: String?,
    val pageLabel: String?,
    val sectionLocatorAr: String?,
    val citationType: String,
    val checkedAgainstOriginal: Boolean,
    val notesAr: String?
)

data class EvidenceItem(
    val id: Int,
    val issueId: Int,
    val opinionId: Int?,
    val evidenceTypeAr: String,
    val evidenceTextAr: String,
    val explanationAr: String?,
    val sourceCitationAr: String,
    val authenticityNoteAr: String?
)

data class CrossReferenceItem(
    val id: Int,
    val targetIssueId: Int,
    val targetIssueTitleAr: String,
    val targetBriefRulingAr: String,
    val relationTypeAr: String,
    val relationNoteAr: String?,
    val isIncoming: Boolean = false
)

data class ScholarlyPeriod(
    val id: Int,
    val code: String,
    val nameAr: String,
    val nameEn: String,
    val eraRangeHijri: String,
    val sortOrder: Int,
    val descriptionAr: String
)

data class Scholar(
    val id: Int,
    val fullNameAr: String,
    val commonNameAr: String,
    val birthHijri: String?,
    val deathHijri: String?,
    val periodId: Int,
    val periodNameAr: String,
    val periodEraHijri: String,
    val teachersAr: String?,
    val studentsAr: String?,
    val contributionsAr: String,
    val majorWorksAr: String,
    val bibliographicRefsAr: String,
    val opinionsCount: Int = 0,
    val referencesCount: Int = 0
)

data class ReferenceBook(
    val id: Int,
    val fullTitleAr: String,
    val shortTitleAr: String,
    val authorScholarId: Int?,
    val authorNameAr: String,
    val authorshipDateHijri: String?,
    val subjectAr: String,
    val bookTypeAr: String,
    val printStatusAr: String,
    val descriptionAr: String,
    val editionsCount: Int = 0,
    val manuscriptsCount: Int = 0
)

data class EditionItem(
    val id: Int,
    val referenceId: Int,
    val editorAr: String?,
    val publisherAr: String,
    val cityAr: String?,
    val editionNumber: String?,
    val publicationYear: String?,
    val volumesCount: Int?,
    val notesAr: String?
)

data class ManuscriptItem(
    val id: Int,
    val referenceId: Int,
    val libraryNameAr: String,
    val catalogNumber: String?,
    val copyDateHijri: String?,
    val scribeAr: String?,
    val notesAr: String?
)

data class ReferenceDetail(
    val reference: ReferenceBook,
    val editions: List<EditionItem>,
    val manuscripts: List<ManuscriptItem>,
    val relatedIssues: List<IssueSummary>
)

data class ScholarDetail(
    val scholar: Scholar,
    val authoredReferences: List<ReferenceBook>,
    val relatedIssues: List<IssueSummary>
)

data class TerminologyItem(
    val id: Int,
    val termAr: String,
    val normalizedTerm: String,
    val definitionAr: String,
    val synonymsAr: String?,
    val categoryAr: String
)

data class FatwaGoldenRule(
    val id: Int,
    val categoryCode: String,
    val categoryAr: String,
    val priorityOrder: Int,
    val ruleTitleAr: String,
    val ruleTextAr: String,
    val applicationGuidanceAr: String?,
    val sourceTitleAr: String?,
    val sourceUrl: String?,
    val updatedAt: String
)

data class FatwaSystemPrompt(
    val id: Int,
    val promptCode: String,
    val titleAr: String,
    val version: String,
    val rulesCount: Int,
    val issuesCount: Int,
    val promptMarkdown: String,
    val updatedAt: String
)

data class SearchResultItem(
    val entityType: String, // issue, scholar, reference, terminology
    val entityId: Int,
    val bookId: Int,
    val chapterId: Int,
    val titleRaw: String,
    val subtitleRaw: String,
    val snippet: String? = null
)

data class BookmarkEntry(
    val issueId: Int,
    val titleAr: String,
    val bookTitleAr: String,
    val briefRulingAr: String,
    val createdAt: Long
)

data class UserNoteEntry(
    val issueId: Int,
    val issueTitleAr: String,
    val noteText: String,
    val updatedAt: Long
)

data class HistoryEntry(
    val issueId: Int,
    val titleAr: String,
    val bookTitleAr: String,
    val visitedAt: Long
)

enum class ReadingTheme(val labelAr: String) {
    PARCHMENT("مخطوطي فاتح"),
    SEPIA("كريمي مريح"),
    NIGHT("ليلي هادئ")
}

data class ReaderSettings(
    val theme: ReadingTheme = ReadingTheme.PARCHMENT,
    val fontSizeSp: Float = 17f,
    val lineHeightMultiplier: Float = 1.65f
)
