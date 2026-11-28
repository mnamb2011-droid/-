package com.shafii.encyclopedia.data

import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import com.shafii.encyclopedia.model.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Calendar

class EncyclopediaRepository(private val db: SQLiteDatabase) {

    suspend fun getDbStats(): DbStats = withContext(Dispatchers.IO) {
        val meta = mutableMapOf<String, String>()
        db.rawQuery("SELECT key, value FROM db_metadata", null).use { c ->
            while (c.moveToNext()) {
                meta[c.getString(0)] = c.getString(1)
            }
        }
        DbStats(
            booksCount = scalarInt("SELECT COUNT(*) FROM books"),
            chaptersCount = scalarInt("SELECT COUNT(*) FROM chapters"),
            issuesCount = scalarInt("SELECT COUNT(*) FROM issues"),
            opinionsCount = scalarInt("SELECT COUNT(*) FROM opinions"),
            quotationsCount = scalarInt("SELECT COUNT(*) FROM quotations"),
            evidenceCount = scalarInt("SELECT COUNT(*) FROM evidence"),
            referencesCount = scalarInt("SELECT COUNT(*) FROM \"references\""),
            editionsCount = scalarInt("SELECT COUNT(*) FROM editions"),
            manuscriptsCount = scalarInt("SELECT COUNT(*) FROM manuscripts"),
            scholarsCount = scalarInt("SELECT COUNT(*) FROM scholars"),
            terminologyCount = scalarInt("SELECT COUNT(*) FROM terminology"),
            goldenRulesCount = if (tableExists("fatwa_golden_rules")) scalarInt("SELECT COUNT(*) FROM fatwa_golden_rules") else 0,
            contentVersion = meta["content_version"] ?: "7.0.0",
            buildStage = meta["build_stage"] ?: "",
            editorialPolicy = meta["editorial_policy"] ?: ""
        )
    }

    suspend fun getAllBooks(): List<Book> = withContext(Dispatchers.IO) {
        val list = mutableListOf<Book>()
        val sql = """
            SELECT b.id, b.number, b.title_ar, b.title_en, b.summary_ar, b.icon_key, b.sort_order,
                   (SELECT COUNT(*) FROM chapters c WHERE c.book_id = b.id) AS chapters_cnt,
                   (SELECT COUNT(*) FROM issues i JOIN chapters c2 ON c2.id = i.chapter_id WHERE c2.book_id = b.id) AS issues_cnt
            FROM books b
            ORDER BY b.sort_order ASC
        """.trimIndent()
        db.rawQuery(sql, null).use { c ->
            while (c.moveToNext()) {
                list.add(
                    Book(
                        id = c.getInt(0),
                        number = c.getInt(1),
                        titleAr = c.getString(2),
                        titleEn = c.getString(3),
                        summaryAr = c.getString(4),
                        iconKey = c.getString(5),
                        sortOrder = c.getInt(6),
                        chaptersCount = c.getInt(7),
                        issuesCount = c.getInt(8)
                    )
                )
            }
        }
        list
    }

    suspend fun getBookById(bookId: Int): Book? = withContext(Dispatchers.IO) {
        getAllBooks().firstOrNull { it.id == bookId }
    }

    suspend fun getChaptersByBook(bookId: Int): List<Chapter> = withContext(Dispatchers.IO) {
        val list = mutableListOf<Chapter>()
        val sql = """
            SELECT c.id, c.book_id, c.parent_chapter_id, c.title_ar, c.summary_ar, c.sort_order,
                   (SELECT COUNT(*) FROM issues i WHERE i.chapter_id = c.id) AS issues_cnt
            FROM chapters c
            WHERE c.book_id = ?
            ORDER BY c.sort_order ASC, c.id ASC
        """.trimIndent()
        db.rawQuery(sql, arrayOf(bookId.toString())).use { c ->
            while (c.moveToNext()) {
                list.add(
                    Chapter(
                        id = c.getInt(0),
                        bookId = c.getInt(1),
                        parentChapterId = if (c.isNull(2)) null else c.getInt(2),
                        titleAr = c.getString(3),
                        summaryAr = c.getNullableString(4),
                        sortOrder = c.getInt(5),
                        issuesCount = c.getInt(6)
                    )
                )
            }
        }
        list
    }

    suspend fun getIssuesByChapter(
        chapterId: Int,
        filterText: String = "",
        verificationStatusId: Int? = null,
        limit: Int = 200,
        offset: Int = 0
    ): List<IssueSummary> = withContext(Dispatchers.IO) {
        val args = mutableListOf<String>()
        val where = StringBuilder("WHERE i.chapter_id = ?")
        args.add(chapterId.toString())

        val norm = ArabicUtils.normalizeArabic(filterText)
        if (norm.isNotBlank()) {
            where.append(" AND (i.normalized_title LIKE ? OR i.brief_ruling_ar LIKE ?)")
            args.add("%$norm%")
            args.add("%${filterText.trim()}%")
        }
        if (verificationStatusId != null) {
            where.append(" AND i.verification_status_id = ?")
            args.add(verificationStatusId.toString())
        }
        args.add(limit.toString())
        args.add(offset.toString())

        val sql = """
            SELECT i.id, i.chapter_id, c.book_id, b.title_ar, c.title_ar,
                   i.title_ar, i.fiqh_classification_ar, i.brief_ruling_ar,
                   i.verification_status_id, vs.label_ar, vs.code, i.is_featured, i.updated_at
            FROM issues i
            JOIN chapters c ON c.id = i.chapter_id
            JOIN books b ON b.id = c.book_id
            JOIN verification_status vs ON vs.id = i.verification_status_id
            $where
            ORDER BY i.id ASC
            LIMIT ? OFFSET ?
        """.trimIndent()

        queryIssueSummaries(sql, args.toTypedArray())
    }

    suspend fun getFeaturedIssueOfDay(): IssueSummary? = withContext(Dispatchers.IO) {
        val total = scalarInt("SELECT COUNT(*) FROM issues WHERE is_featured = 1")
        if (total <= 0) return@withContext null
        val daySeed = Calendar.getInstance().get(Calendar.DAY_OF_YEAR) +
            Calendar.getInstance().get(Calendar.YEAR) * 366
        val offset = daySeed % total
        val sql = """
            SELECT i.id, i.chapter_id, c.book_id, b.title_ar, c.title_ar,
                   i.title_ar, i.fiqh_classification_ar, i.brief_ruling_ar,
                   i.verification_status_id, vs.label_ar, vs.code, i.is_featured, i.updated_at
            FROM issues i
            JOIN chapters c ON c.id = i.chapter_id
            JOIN books b ON b.id = c.book_id
            JOIN verification_status vs ON vs.id = i.verification_status_id
            WHERE i.is_featured = 1
            ORDER BY i.id ASC
            LIMIT 1 OFFSET ?
        """.trimIndent()
        queryIssueSummaries(sql, arrayOf(offset.toString())).firstOrNull()
    }

    suspend fun getIssueDetail(issueId: Int): IssueDetail? = withContext(Dispatchers.IO) {
        val issueSql = """
            SELECT i.id, i.chapter_id, c.book_id, b.title_ar, c.title_ar,
                   i.title_ar, i.fiqh_classification_ar, i.issue_depiction_ar,
                   i.brief_ruling_ar, i.relied_upon_ruling_ar,
                   i.shafii_old_opinion_ar, i.shafii_new_opinion_ar,
                   i.companions_opinions_summary_ar, i.disagreement_and_awjuh_ar,
                   i.historical_evolution_ar, i.evidence_discussion_ar,
                   i.reason_for_disagreement_ar, i.comparative_summary_ar,
                   i.verification_notes_ar, i.is_featured, i.updated_at,
                   vs.id, vs.code, vs.label_ar, vs.description_ar, vs.severity_rank
            FROM issues i
            JOIN chapters c ON c.id = i.chapter_id
            JOIN books b ON b.id = c.book_id
            JOIN verification_status vs ON vs.id = i.verification_status_id
            WHERE i.id = ?
            LIMIT 1
        """.trimIndent()

        var base: IssueDetail? = null
        db.rawQuery(issueSql, arrayOf(issueId.toString())).use { c ->
            if (c.moveToFirst()) {
                val vs = VerificationStatus(
                    id = c.getInt(21),
                    code = c.getString(22),
                    labelAr = c.getString(23),
                    descriptionAr = c.getString(24),
                    severityRank = c.getInt(25)
                )
                base = IssueDetail(
                    id = c.getInt(0),
                    chapterId = c.getInt(1),
                    bookId = c.getInt(2),
                    bookTitleAr = c.getString(3),
                    chapterTitleAr = c.getString(4),
                    titleAr = c.getString(5),
                    fiqhClassificationAr = c.getString(6),
                    issueDepictionAr = c.getString(7),
                    briefRulingAr = c.getString(8),
                    reliedUponRulingAr = c.getString(9),
                    shafiiOldOpinionAr = c.getNullableString(10),
                    shafiiNewOpinionAr = c.getNullableString(11),
                    companionsOpinionsSummaryAr = c.getNullableString(12),
                    disagreementAndAwjuhAr = c.getNullableString(13),
                    historicalEvolutionAr = c.getNullableString(14),
                    evidenceDiscussionAr = c.getNullableString(15),
                    reasonForDisagreementAr = c.getNullableString(16),
                    comparativeSummaryAr = c.getNullableString(17),
                    verificationStatus = vs,
                    verificationNotesAr = c.getNullableString(18),
                    isFeatured = c.getInt(19) == 1,
                    updatedAt = c.getString(20),
                    opinions = emptyList(),
                    evidenceList = emptyList(),
                    crossReferences = emptyList()
                )
            }
        }

        val detail = base ?: return@withContext null
        val opinions = loadOpinionsForIssue(issueId)
        val evidence = loadEvidenceForIssue(issueId)
        val crossRefs = loadCrossReferencesForIssue(issueId)
        detail.copy(
            opinions = opinions,
            evidenceList = evidence,
            crossReferences = crossRefs
        )
    }

    private fun loadOpinionsForIssue(issueId: Int): List<OpinionDetail> {
        val opinions = mutableListOf<OpinionDetail>()
        val sql = """
            SELECT o.id, o.issue_id, o.scholar_id, s.common_name_ar, s.full_name_ar,
                   o.period_id, sp.name_ar, sp.era_range_hijri,
                   o.opinion_category, o.old_new_tag, o.opinion_title_ar, o.opinion_text_ar,
                   o.is_relied_upon, o.retraction_or_revision_note_ar, o.reason_for_disagreement_ar,
                   vs.label_ar, vs.code, o.attribution_notes_ar, o.sort_order
            FROM opinions o
            JOIN scholars s ON s.id = o.scholar_id
            JOIN scholarly_periods sp ON sp.id = o.period_id
            JOIN verification_status vs ON vs.id = o.verification_status_id
            WHERE o.issue_id = ?
            ORDER BY o.is_relied_upon DESC, o.sort_order ASC, o.id ASC
        """.trimIndent()

        db.rawQuery(sql, arrayOf(issueId.toString())).use { c ->
            while (c.moveToNext()) {
                val opId = c.getInt(0)
                opinions.add(
                    OpinionDetail(
                        id = opId,
                        issueId = c.getInt(1),
                        scholarId = c.getInt(2),
                        scholarCommonNameAr = c.getString(3),
                        scholarFullNameAr = c.getString(4),
                        periodId = c.getInt(5),
                        periodNameAr = c.getString(6),
                        periodEraHijri = c.getString(7),
                        opinionCategory = c.getString(8),
                        oldNewTag = c.getNullableString(9),
                        opinionTitleAr = c.getString(10),
                        opinionTextAr = c.getString(11),
                        isReliedUpon = c.getInt(12) == 1,
                        retractionOrRevisionNoteAr = c.getNullableString(13),
                        reasonForDisagreementAr = c.getNullableString(14),
                        verificationLabelAr = c.getString(15),
                        verificationCode = c.getString(16),
                        attributionNotesAr = c.getNullableString(17),
                        sortOrder = c.getInt(18),
                        quotations = loadQuotationsForOpinion(opId),
                        sources = loadSourcesForOpinion(opId)
                    )
                )
            }
        }
        return opinions
    }

    private fun loadQuotationsForOpinion(opinionId: Int): List<QuotationItem> {
        val list = mutableListOf<QuotationItem>()
        val sql = """
            SELECT q.id, q.opinion_id, q.reference_id, r.short_title_ar, r.full_title_ar,
                   r.author_name_ar,
                   CASE WHEN e.id IS NOT NULL THEN COALESCE(e.publisher_ar, '') || CASE WHEN e.publication_year IS NOT NULL THEN ' (' || e.publication_year || ')' ELSE '' END ELSE NULL END,
                   q.quotation_type, q.quotation_text_ar, q.volume_label, q.page_label,
                   q.checked_against_original, vs.label_ar
            FROM quotations q
            JOIN "references" r ON r.id = q.reference_id
            LEFT JOIN editions e ON e.id = q.edition_id
            JOIN verification_status vs ON vs.id = q.verification_status_id
            WHERE q.opinion_id = ?
            ORDER BY q.checked_against_original DESC, q.id ASC
        """.trimIndent()
        db.rawQuery(sql, arrayOf(opinionId.toString())).use { c ->
            while (c.moveToNext()) {
                list.add(
                    QuotationItem(
                        id = c.getInt(0),
                        opinionId = c.getInt(1),
                        referenceId = c.getInt(2),
                        referenceShortTitleAr = c.getString(3),
                        referenceFullTitleAr = c.getString(4),
                        authorNameAr = c.getString(5),
                        editionSummary = c.getNullableString(6),
                        quotationType = c.getString(7),
                        quotationTextAr = c.getString(8),
                        volumeLabel = c.getNullableString(9),
                        pageLabel = c.getNullableString(10),
                        checkedAgainstOriginal = c.getInt(11) == 1,
                        verificationLabelAr = c.getString(12)
                    )
                )
            }
        }
        return list
    }

    private fun loadSourcesForOpinion(opinionId: Int): List<OpinionSourceItem> {
        val list = mutableListOf<OpinionSourceItem>()
        val sql = """
            SELECT os.id, os.opinion_id, os.reference_id, r.short_title_ar, r.author_name_ar,
                   CASE WHEN e.id IS NOT NULL THEN COALESCE(e.publisher_ar, '') || CASE WHEN e.publication_year IS NOT NULL THEN ' (' || e.publication_year || ')' ELSE '' END ELSE NULL END,
                   os.volume_label, os.page_label, os.section_locator_ar,
                   os.citation_type, os.checked_against_original, os.notes_ar
            FROM opinion_sources os
            JOIN "references" r ON r.id = os.reference_id
            LEFT JOIN editions e ON e.id = os.edition_id
            WHERE os.opinion_id = ?
            ORDER BY CASE os.citation_type WHEN 'primary' THEN 1 WHEN 'secondary' THEN 2 ELSE 3 END, os.id ASC
        """.trimIndent()
        db.rawQuery(sql, arrayOf(opinionId.toString())).use { c ->
            while (c.moveToNext()) {
                list.add(
                    OpinionSourceItem(
                        id = c.getInt(0),
                        opinionId = c.getInt(1),
                        referenceId = c.getInt(2),
                        referenceShortTitleAr = c.getString(3),
                        authorNameAr = c.getString(4),
                        editionSummary = c.getNullableString(5),
                        volumeLabel = c.getNullableString(6),
                        pageLabel = c.getNullableString(7),
                        sectionLocatorAr = c.getNullableString(8),
                        citationType = c.getString(9),
                        checkedAgainstOriginal = c.getInt(10) == 1,
                        notesAr = c.getNullableString(11)
                    )
                )
            }
        }
        return list
    }

    private fun loadEvidenceForIssue(issueId: Int): List<EvidenceItem> {
        val list = mutableListOf<EvidenceItem>()
        val sql = """
            SELECT id, issue_id, opinion_id, evidence_type_ar, evidence_text_ar,
                   explanation_ar, source_citation_ar, authenticity_note_ar
            FROM evidence
            WHERE issue_id = ?
            ORDER BY id ASC
        """.trimIndent()
        db.rawQuery(sql, arrayOf(issueId.toString())).use { c ->
            while (c.moveToNext()) {
                list.add(
                    EvidenceItem(
                        id = c.getInt(0),
                        issueId = c.getInt(1),
                        opinionId = if (c.isNull(2)) null else c.getInt(2),
                        evidenceTypeAr = c.getString(3),
                        evidenceTextAr = c.getString(4),
                        explanationAr = c.getNullableString(5),
                        sourceCitationAr = c.getString(6),
                        authenticityNoteAr = c.getNullableString(7)
                    )
                )
            }
        }
        return list
    }

    private fun loadCrossReferencesForIssue(issueId: Int): List<CrossReferenceItem> {
        val list = mutableListOf<CrossReferenceItem>()
        val seenIds = mutableSetOf<Int>()

        val outgoingSql = """
            SELECT cr.id, cr.target_issue_id, i.title_ar, i.brief_ruling_ar, cr.relation_type_ar, cr.relation_note_ar
            FROM cross_references cr
            JOIN issues i ON i.id = cr.target_issue_id
            WHERE cr.source_issue_id = ?
        """.trimIndent()
        db.rawQuery(outgoingSql, arrayOf(issueId.toString())).use { c ->
            while (c.moveToNext()) {
                val targetId = c.getInt(1)
                if (seenIds.add(targetId)) {
                    list.add(
                        CrossReferenceItem(
                            id = c.getInt(0),
                            targetIssueId = targetId,
                            targetIssueTitleAr = c.getString(2),
                            targetBriefRulingAr = c.getString(3),
                            relationTypeAr = c.getString(4),
                            relationNoteAr = c.getNullableString(5),
                            isIncoming = false
                        )
                    )
                }
            }
        }

        val incomingSql = """
            SELECT cr.id, cr.source_issue_id, i.title_ar, i.brief_ruling_ar, cr.relation_type_ar, cr.relation_note_ar
            FROM cross_references cr
            JOIN issues i ON i.id = cr.source_issue_id
            WHERE cr.target_issue_id = ?
        """.trimIndent()
        db.rawQuery(incomingSql, arrayOf(issueId.toString())).use { c ->
            while (c.moveToNext()) {
                val targetId = c.getInt(1)
                if (seenIds.add(targetId)) {
                    list.add(
                        CrossReferenceItem(
                            id = c.getInt(0),
                            targetIssueId = targetId,
                            targetIssueTitleAr = c.getString(2),
                            targetBriefRulingAr = c.getString(3),
                            relationTypeAr = c.getString(4),
                            relationNoteAr = c.getNullableString(5),
                            isIncoming = true
                        )
                    )
                }
            }
        }
        return list
    }

    /**
     * Ultra-fast FTS4 full-text search across issues, scholars, references, and terminology,
     * with optional entity type and book filters plus automatic LIKE fallback.
     */
    suspend fun search(
        rawQuery: String,
        entityTypeFilter: String? = null,
        bookIdFilter: Int? = null,
        limit: Int = 80
    ): List<SearchResultItem> = withContext(Dispatchers.IO) {
        val ftsQuery = ArabicUtils.toFts4Query(rawQuery)
        if (ftsQuery.isBlank()) return@withContext emptyList()

        val results = mutableListOf<SearchResultItem>()
        val args = mutableListOf<String>()
        val where = StringBuilder("WHERE search_index MATCH ?")
        args.add(ftsQuery)

        if (!entityTypeFilter.isNullOrBlank()) {
            where.append(" AND entity_type = ?")
            args.add(entityTypeFilter)
        }
        if (bookIdFilter != null && (entityTypeFilter == null || entityTypeFilter == "issue")) {
            where.append(" AND book_id = ?")
            args.add(bookIdFilter.toString())
        }
        args.add(limit.toString())

        val sql = """
            SELECT entity_type, entity_id, book_id, chapter_id, title_raw, subtitle_raw,
                   snippet(search_index, '«', '»', '…', -1, 18)
            FROM search_index
            $where
            LIMIT ?
        """.trimIndent()

        try {
            db.rawQuery(sql, args.toTypedArray()).use { c ->
                while (c.moveToNext()) {
                    results.add(
                        SearchResultItem(
                            entityType = c.getString(0),
                            entityId = c.getInt(1),
                            bookId = c.getInt(2),
                            chapterId = c.getInt(3),
                            titleRaw = c.getString(4),
                            subtitleRaw = c.getString(5),
                            snippet = c.getNullableString(6)
                        )
                    )
                }
            }
        } catch (_: Exception) {
            // Fallback to LIKE search below if FTS syntax encounters edge characters
        }

        // Fallback LIKE search on issues if FTS returned empty
        if (results.isEmpty() && (entityTypeFilter == null || entityTypeFilter == "issue")) {
            val norm = ArabicUtils.normalizeArabic(rawQuery)
            val fallbackArgs = mutableListOf("%$norm%", "%${rawQuery.trim()}%")
            val bookClause = if (bookIdFilter != null) {
                fallbackArgs.add(bookIdFilter.toString())
                " AND c.book_id = ?"
            } else ""
            fallbackArgs.add(limit.toString())

            val fallbackSql = """
                SELECT i.id, c.book_id, i.chapter_id, i.title_ar, i.fiqh_classification_ar, i.brief_ruling_ar
                FROM issues i
                JOIN chapters c ON c.id = i.chapter_id
                WHERE (i.normalized_title LIKE ? OR i.brief_ruling_ar LIKE ?)$bookClause
                LIMIT ?
            """.trimIndent()
            db.rawQuery(fallbackSql, fallbackArgs.toTypedArray()).use { c ->
                while (c.moveToNext()) {
                    results.add(
                        SearchResultItem(
                            entityType = "issue",
                            entityId = c.getInt(0),
                            bookId = c.getInt(1),
                            chapterId = c.getInt(2),
                            titleRaw = c.getString(3),
                            subtitleRaw = c.getString(4),
                            snippet = c.getString(5)
                        )
                    )
                }
            }
        }
        results
    }

    suspend fun getAllPeriods(): List<ScholarlyPeriod> = withContext(Dispatchers.IO) {
        val list = mutableListOf<ScholarlyPeriod>()
        db.rawQuery(
            "SELECT id, code, name_ar, name_en, era_range_hijri, sort_order, description_ar FROM scholarly_periods ORDER BY sort_order ASC",
            null
        ).use { c ->
            while (c.moveToNext()) {
                list.add(
                    ScholarlyPeriod(
                        id = c.getInt(0),
                        code = c.getString(1),
                        nameAr = c.getString(2),
                        nameEn = c.getString(3),
                        eraRangeHijri = c.getString(4),
                        sortOrder = c.getInt(5),
                        descriptionAr = c.getString(6)
                    )
                )
            }
        }
        list
    }

    suspend fun getAllScholars(): List<Scholar> = withContext(Dispatchers.IO) {
        val list = mutableListOf<Scholar>()
        val sql = """
            SELECT s.id, s.full_name_ar, s.common_name_ar, s.birth_hijri, s.death_hijri,
                   s.period_id, sp.name_ar, sp.era_range_hijri,
                   s.teachers_ar, s.students_ar, s.contributions_ar, s.major_works_ar, s.bibliographic_refs_ar,
                   (SELECT COUNT(*) FROM opinions o WHERE o.scholar_id = s.id) AS op_cnt,
                   (SELECT COUNT(*) FROM "references" r WHERE r.author_scholar_id = s.id) AS ref_cnt
            FROM scholars s
            JOIN scholarly_periods sp ON sp.id = s.period_id
            ORDER BY sp.sort_order ASC, s.id ASC
        """.trimIndent()
        db.rawQuery(sql, null).use { c ->
            while (c.moveToNext()) {
                list.add(readScholar(c))
            }
        }
        list
    }

    suspend fun getScholarDetail(scholarId: Int): ScholarDetail? = withContext(Dispatchers.IO) {
        val scholarSql = """
            SELECT s.id, s.full_name_ar, s.common_name_ar, s.birth_hijri, s.death_hijri,
                   s.period_id, sp.name_ar, sp.era_range_hijri,
                   s.teachers_ar, s.students_ar, s.contributions_ar, s.major_works_ar, s.bibliographic_refs_ar,
                   (SELECT COUNT(*) FROM opinions o WHERE o.scholar_id = s.id) AS op_cnt,
                   (SELECT COUNT(*) FROM "references" r WHERE r.author_scholar_id = s.id) AS ref_cnt
            FROM scholars s
            JOIN scholarly_periods sp ON sp.id = s.period_id
            WHERE s.id = ?
            LIMIT 1
        """.trimIndent()
        var scholar: Scholar? = null
        db.rawQuery(scholarSql, arrayOf(scholarId.toString())).use { c ->
            if (c.moveToFirst()) scholar = readScholar(c)
        }
        val s = scholar ?: return@withContext null

        val refs = mutableListOf<ReferenceBook>()
        val refsSql = """
            SELECT r.id, r.full_title_ar, r.short_title_ar, r.author_scholar_id, r.author_name_ar,
                   r.authorship_date_hijri, r.subject_ar, r.book_type_ar, r.print_status_ar, r.description_ar,
                   (SELECT COUNT(*) FROM editions e WHERE e.reference_id = r.id),
                   (SELECT COUNT(*) FROM manuscripts m WHERE m.reference_id = r.id)
            FROM "references" r
            WHERE r.author_scholar_id = ?
            ORDER BY r.id ASC
        """.trimIndent()
        db.rawQuery(refsSql, arrayOf(scholarId.toString())).use { c ->
            while (c.moveToNext()) refs.add(readReference(c))
        }

        val issuesSql = """
            SELECT DISTINCT i.id, i.chapter_id, c.book_id, b.title_ar, c.title_ar,
                   i.title_ar, i.fiqh_classification_ar, i.brief_ruling_ar,
                   i.verification_status_id, vs.label_ar, vs.code, i.is_featured, i.updated_at
            FROM opinions o
            JOIN issues i ON i.id = o.issue_id
            JOIN chapters c ON c.id = i.chapter_id
            JOIN books b ON b.id = c.book_id
            JOIN verification_status vs ON vs.id = i.verification_status_id
            WHERE o.scholar_id = ?
            ORDER BY i.id ASC
            LIMIT 60
        """.trimIndent()
        val relatedIssues = queryIssueSummaries(issuesSql, arrayOf(scholarId.toString()))

        ScholarDetail(s, refs, relatedIssues)
    }

    suspend fun getAllReferences(
        bookTypeFilter: String? = null,
        query: String = ""
    ): List<ReferenceBook> = withContext(Dispatchers.IO) {
        val list = mutableListOf<ReferenceBook>()
        val args = mutableListOf<String>()
        val where = StringBuilder("WHERE 1=1")
        if (!bookTypeFilter.isNullOrBlank()) {
            where.append(" AND r.book_type_ar = ?")
            args.add(bookTypeFilter)
        }
        if (query.isNotBlank()) {
            where.append(" AND (r.full_title_ar LIKE ? OR r.short_title_ar LIKE ? OR r.author_name_ar LIKE ?)")
            val q = "%${query.trim()}%"
            args.add(q); args.add(q); args.add(q)
        }
        val sql = """
            SELECT r.id, r.full_title_ar, r.short_title_ar, r.author_scholar_id, r.author_name_ar,
                   r.authorship_date_hijri, r.subject_ar, r.book_type_ar, r.print_status_ar, r.description_ar,
                   (SELECT COUNT(*) FROM editions e WHERE e.reference_id = r.id),
                   (SELECT COUNT(*) FROM manuscripts m WHERE m.reference_id = r.id)
            FROM "references" r
            $where
            ORDER BY r.id ASC
        """.trimIndent()
        db.rawQuery(sql, args.toTypedArray()).use { c ->
            while (c.moveToNext()) list.add(readReference(c))
        }
        list
    }

    suspend fun getReferenceBookTypes(): List<String> = withContext(Dispatchers.IO) {
        val list = mutableListOf<String>()
        db.rawQuery(
            "SELECT DISTINCT book_type_ar FROM \"references\" ORDER BY book_type_ar ASC",
            null
        ).use { c ->
            while (c.moveToNext()) list.add(c.getString(0))
        }
        list
    }

    suspend fun getReferenceDetail(referenceId: Int): ReferenceDetail? = withContext(Dispatchers.IO) {
        val refSql = """
            SELECT r.id, r.full_title_ar, r.short_title_ar, r.author_scholar_id, r.author_name_ar,
                   r.authorship_date_hijri, r.subject_ar, r.book_type_ar, r.print_status_ar, r.description_ar,
                   (SELECT COUNT(*) FROM editions e WHERE e.reference_id = r.id),
                   (SELECT COUNT(*) FROM manuscripts m WHERE m.reference_id = r.id)
            FROM "references" r
            WHERE r.id = ?
            LIMIT 1
        """.trimIndent()
        var ref: ReferenceBook? = null
        db.rawQuery(refSql, arrayOf(referenceId.toString())).use { c ->
            if (c.moveToFirst()) ref = readReference(c)
        }
        val reference = ref ?: return@withContext null

        val editions = mutableListOf<EditionItem>()
        db.rawQuery(
            "SELECT id, reference_id, editor_ar, publisher_ar, city_ar, edition_number, publication_year, volumes_count, notes_ar FROM editions WHERE reference_id = ? ORDER BY id ASC",
            arrayOf(referenceId.toString())
        ).use { c ->
            while (c.moveToNext()) {
                editions.add(
                    EditionItem(
                        id = c.getInt(0),
                        referenceId = c.getInt(1),
                        editorAr = c.getNullableString(2),
                        publisherAr = c.getString(3),
                        cityAr = c.getNullableString(4),
                        editionNumber = c.getNullableString(5),
                        publicationYear = c.getNullableString(6),
                        volumesCount = if (c.isNull(7)) null else c.getInt(7),
                        notesAr = c.getNullableString(8)
                    )
                )
            }
        }

        val manuscripts = mutableListOf<ManuscriptItem>()
        db.rawQuery(
            "SELECT id, reference_id, library_name_ar, catalog_number, copy_date_hijri, scribe_ar, notes_ar FROM manuscripts WHERE reference_id = ? ORDER BY id ASC",
            arrayOf(referenceId.toString())
        ).use { c ->
            while (c.moveToNext()) {
                manuscripts.add(
                    ManuscriptItem(
                        id = c.getInt(0),
                        referenceId = c.getInt(1),
                        libraryNameAr = c.getString(2),
                        catalogNumber = c.getNullableString(3),
                        copyDateHijri = c.getNullableString(4),
                        scribeAr = c.getNullableString(5),
                        notesAr = c.getNullableString(6)
                    )
                )
            }
        }

        val issuesSql = """
            SELECT DISTINCT i.id, i.chapter_id, c.book_id, b.title_ar, c.title_ar,
                   i.title_ar, i.fiqh_classification_ar, i.brief_ruling_ar,
                   i.verification_status_id, vs.label_ar, vs.code, i.is_featured, i.updated_at
            FROM issues i
            JOIN chapters c ON c.id = i.chapter_id
            JOIN books b ON b.id = c.book_id
            JOIN verification_status vs ON vs.id = i.verification_status_id
            JOIN opinions o ON o.issue_id = i.id
            WHERE o.id IN (
                SELECT opinion_id FROM opinion_sources WHERE reference_id = ?
                UNION
                SELECT opinion_id FROM quotations WHERE reference_id = ?
            )
            ORDER BY i.id ASC
            LIMIT 50
        """.trimIndent()
        val relatedIssues = queryIssueSummaries(
            issuesSql,
            arrayOf(referenceId.toString(), referenceId.toString())
        )

        ReferenceDetail(reference, editions, manuscripts, relatedIssues)
    }

    suspend fun getAllTerminology(query: String = ""): List<TerminologyItem> = withContext(Dispatchers.IO) {
        val list = mutableListOf<TerminologyItem>()
        val norm = ArabicUtils.normalizeArabic(query)
        val sql = if (norm.isBlank()) {
            "SELECT id, term_ar, normalized_term, definition_ar, synonyms_ar, category_ar FROM terminology ORDER BY id ASC"
        } else {
            "SELECT id, term_ar, normalized_term, definition_ar, synonyms_ar, category_ar FROM terminology WHERE normalized_term LIKE ? OR definition_ar LIKE ? OR synonyms_ar LIKE ? ORDER BY id ASC"
        }
        val args = if (norm.isBlank()) null else arrayOf("%$norm%", "%${query.trim()}%", "%${query.trim()}%")
        db.rawQuery(sql, args).use { c ->
            while (c.moveToNext()) {
                list.add(
                    TerminologyItem(
                        id = c.getInt(0),
                        termAr = c.getString(1),
                        normalizedTerm = c.getString(2),
                        definitionAr = c.getString(3),
                        synonymsAr = c.getNullableString(4),
                        categoryAr = c.getString(5)
                    )
                )
            }
        }
        list
    }

    suspend fun getAllVerificationStatuses(): List<VerificationStatus> = withContext(Dispatchers.IO) {
        val list = mutableListOf<VerificationStatus>()
        db.rawQuery(
            "SELECT id, code, label_ar, description_ar, severity_rank FROM verification_status ORDER BY severity_rank ASC",
            null
        ).use { c ->
            while (c.moveToNext()) {
                list.add(
                    VerificationStatus(
                        id = c.getInt(0),
                        code = c.getString(1),
                        labelAr = c.getString(2),
                        descriptionAr = c.getString(3),
                        severityRank = c.getInt(4)
                    )
                )
            }
        }
        list
    }

    private fun queryIssueSummaries(sql: String, args: Array<String>?): List<IssueSummary> {
        val list = mutableListOf<IssueSummary>()
        db.rawQuery(sql, args).use { c ->
            while (c.moveToNext()) {
                list.add(
                    IssueSummary(
                        id = c.getInt(0),
                        chapterId = c.getInt(1),
                        bookId = c.getInt(2),
                        bookTitleAr = c.getString(3),
                        chapterTitleAr = c.getString(4),
                        titleAr = c.getString(5),
                        fiqhClassificationAr = c.getString(6),
                        briefRulingAr = c.getString(7),
                        verificationStatusId = c.getInt(8),
                        verificationLabelAr = c.getString(9),
                        verificationCode = c.getString(10),
                        isFeatured = c.getInt(11) == 1,
                        updatedAt = c.getString(12)
                    )
                )
            }
        }
        return list
    }

    private fun readScholar(c: Cursor) = Scholar(
        id = c.getInt(0),
        fullNameAr = c.getString(1),
        commonNameAr = c.getString(2),
        birthHijri = c.getNullableString(3),
        deathHijri = c.getNullableString(4),
        periodId = c.getInt(5),
        periodNameAr = c.getString(6),
        periodEraHijri = c.getString(7),
        teachersAr = c.getNullableString(8),
        studentsAr = c.getNullableString(9),
        contributionsAr = c.getString(10),
        majorWorksAr = c.getString(11),
        bibliographicRefsAr = c.getString(12),
        opinionsCount = c.getInt(13),
        referencesCount = c.getInt(14)
    )

    private fun readReference(c: Cursor) = ReferenceBook(
        id = c.getInt(0),
        fullTitleAr = c.getString(1),
        shortTitleAr = c.getString(2),
        authorScholarId = if (c.isNull(3)) null else c.getInt(3),
        authorNameAr = c.getString(4),
        authorshipDateHijri = c.getNullableString(5),
        subjectAr = c.getString(6),
        bookTypeAr = c.getString(7),
        printStatusAr = c.getString(8),
        descriptionAr = c.getString(9),
        editionsCount = c.getInt(10),
        manuscriptsCount = c.getInt(11)
    )


    suspend fun getAllGoldenRules(): List<FatwaGoldenRule> = withContext(Dispatchers.IO) {
        if (!tableExists("fatwa_golden_rules")) return@withContext emptyList()
        val list = mutableListOf<FatwaGoldenRule>()
        val sql = """
            SELECT id, category_code, category_ar, priority_order, rule_title_ar,
                   rule_text_ar, application_guidance_ar, source_title_ar, source_url, updated_at
            FROM fatwa_golden_rules
            ORDER BY id ASC
        """.trimIndent()
        db.rawQuery(sql, null).use { c ->
            while (c.moveToNext()) {
                list.add(
                    FatwaGoldenRule(
                        id = c.getInt(0),
                        categoryCode = c.getString(1),
                        categoryAr = c.getString(2),
                        priorityOrder = c.getInt(3),
                        ruleTitleAr = c.getString(4),
                        ruleTextAr = c.getString(5),
                        applicationGuidanceAr = c.getNullableString(6),
                        sourceTitleAr = c.getNullableString(7),
                        sourceUrl = c.getNullableString(8),
                        updatedAt = c.getString(9)
                    )
                )
            }
        }
        list
    }

    suspend fun getFatwaSystemPrompts(): List<FatwaSystemPrompt> = withContext(Dispatchers.IO) {
        if (!tableExists("fatwa_system_prompts")) return@withContext emptyList()
        val list = mutableListOf<FatwaSystemPrompt>()
        val sql = """
            SELECT id, prompt_code, title_ar, version, rules_count, issues_count, prompt_markdown, updated_at
            FROM fatwa_system_prompts
            ORDER BY id ASC
        """.trimIndent()
        db.rawQuery(sql, null).use { c ->
            while (c.moveToNext()) {
                list.add(
                    FatwaSystemPrompt(
                        id = c.getInt(0),
                        promptCode = c.getString(1),
                        titleAr = c.getString(2),
                        version = c.getString(3),
                        rulesCount = c.getInt(4),
                        issuesCount = c.getInt(5),
                        promptMarkdown = c.getString(6),
                        updatedAt = c.getString(7)
                    )
                )
            }
        }
        list
    }

    private fun tableExists(tableName: String): Boolean {
        db.rawQuery(
            "SELECT 1 FROM sqlite_master WHERE type='table' AND name=? LIMIT 1",
            arrayOf(tableName)
        ).use { return it.moveToFirst() }
    }

    private fun scalarInt(sql: String): Int {
        db.rawQuery(sql, null).use { c ->
            return if (c.moveToFirst()) c.getInt(0) else 0
        }
    }

    private fun Cursor.getNullableString(index: Int): String? =
        if (isNull(index)) null else getString(index)?.takeIf { it.isNotBlank() }
}
