package com.shafii.encyclopedia.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.shafii.encyclopedia.data.DatabaseBootstrapper
import com.shafii.encyclopedia.data.EncyclopediaRepository
import com.shafii.encyclopedia.data.UserDataStore
import com.shafii.encyclopedia.model.*
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class BootstrapState(
    val isReady: Boolean = false,
    val progress: Float = 0f,
    val errorMessage: String? = null
)

data class SearchUiState(
    val query: String = "",
    val selectedEntityType: String? = null, // null = all, issue, scholar, reference, terminology
    val selectedBookId: Int? = null,
    val isSearching: Boolean = false,
    val results: List<SearchResultItem> = emptyList(),
    val recentSearches: List<String> = emptyList()
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val userStore = UserDataStore(application)
    private var repository: EncyclopediaRepository? = null

    private val _bootstrapState = MutableStateFlow(BootstrapState())
    val bootstrapState: StateFlow<BootstrapState> = _bootstrapState.asStateFlow()

    private val _readerSettings = MutableStateFlow(userStore.getReaderSettings())
    val readerSettings: StateFlow<ReaderSettings> = _readerSettings.asStateFlow()

    private val _stats = MutableStateFlow(DbStats())
    val stats: StateFlow<DbStats> = _stats.asStateFlow()

    private val _books = MutableStateFlow<List<Book>>(emptyList())
    val books: StateFlow<List<Book>> = _books.asStateFlow()

    private val _featuredIssue = MutableStateFlow<IssueSummary?>(null)
    val featuredIssue: StateFlow<IssueSummary?> = _featuredIssue.asStateFlow()

    private val _verificationStatuses = MutableStateFlow<List<VerificationStatus>>(emptyList())
    val verificationStatuses: StateFlow<List<VerificationStatus>> = _verificationStatuses.asStateFlow()

    private val _periods = MutableStateFlow<List<ScholarlyPeriod>>(emptyList())
    val periods: StateFlow<List<ScholarlyPeriod>> = _periods.asStateFlow()

    private val _scholars = MutableStateFlow<List<Scholar>>(emptyList())
    val scholars: StateFlow<List<Scholar>> = _scholars.asStateFlow()

    private val _references = MutableStateFlow<List<ReferenceBook>>(emptyList())
    val references: StateFlow<List<ReferenceBook>> = _references.asStateFlow()

    private val _referenceBookTypes = MutableStateFlow<List<String>>(emptyList())
    val referenceBookTypes: StateFlow<List<String>> = _referenceBookTypes.asStateFlow()

    private val _terminology = MutableStateFlow<List<TerminologyItem>>(emptyList())
    val terminology: StateFlow<List<TerminologyItem>> = _terminology.asStateFlow()

    private val _goldenRules = MutableStateFlow<List<FatwaGoldenRule>>(emptyList())
    val goldenRules: StateFlow<List<FatwaGoldenRule>> = _goldenRules.asStateFlow()

    private val _fatwaPrompts = MutableStateFlow<List<FatwaSystemPrompt>>(emptyList())
    val fatwaPrompts: StateFlow<List<FatwaSystemPrompt>> = _fatwaPrompts.asStateFlow()

    private val _searchState = MutableStateFlow(SearchUiState())
    val searchState: StateFlow<SearchUiState> = _searchState.asStateFlow()

    private val _bookmarks = MutableStateFlow<List<BookmarkEntry>>(emptyList())
    val bookmarks: StateFlow<List<BookmarkEntry>> = _bookmarks.asStateFlow()

    private val _notes = MutableStateFlow<List<UserNoteEntry>>(emptyList())
    val notes: StateFlow<List<UserNoteEntry>> = _notes.asStateFlow()

    private val _history = MutableStateFlow<List<HistoryEntry>>(emptyList())
    val history: StateFlow<List<HistoryEntry>> = _history.asStateFlow()

    private var searchJob: Job? = null

    init {
        initializeDatabase()
    }

    fun initializeDatabase() {
        viewModelScope.launch {
            _bootstrapState.value = BootstrapState(isReady = false, progress = 0.05f, errorMessage = null)
            try {
                val db = DatabaseBootstrapper.ensureDatabaseReady(getApplication()) { p ->
                    _bootstrapState.value = BootstrapState(isReady = false, progress = p, errorMessage = null)
                }
                val repo = EncyclopediaRepository(db)
                repository = repo

                _stats.value = repo.getDbStats()
                _books.value = repo.getAllBooks()
                _featuredIssue.value = repo.getFeaturedIssueOfDay()
                _verificationStatuses.value = repo.getAllVerificationStatuses()
                _periods.value = repo.getAllPeriods()
                _scholars.value = repo.getAllScholars()
                _references.value = repo.getAllReferences()
                _referenceBookTypes.value = repo.getReferenceBookTypes()
                _terminology.value = repo.getAllTerminology()
                _goldenRules.value = repo.getAllGoldenRules()
                _fatwaPrompts.value = repo.getFatwaSystemPrompts()
                refreshUserData()

                _bootstrapState.value = BootstrapState(isReady = true, progress = 1f)
            } catch (e: Exception) {
                _bootstrapState.value = BootstrapState(
                    isReady = false,
                    progress = 0f,
                    errorMessage = e.localizedMessage ?: "تعذر تهيئة قاعدة البيانات"
                )
            }
        }
    }

    fun updateReaderSettings(newSettings: ReaderSettings) {
        _readerSettings.value = newSettings
        userStore.saveReaderSettings(newSettings)
    }

    fun refreshUserData() {
        viewModelScope.launch {
            _bookmarks.value = userStore.getBookmarks()
            _notes.value = userStore.getAllNotes()
            _history.value = userStore.getHistory()
            _searchState.value = _searchState.value.copy(
                recentSearches = userStore.getRecentSearches()
            )
        }
    }

    // ---- Search ----

    fun updateSearchQuery(query: String) {
        _searchState.value = _searchState.value.copy(query = query)
        triggerDebouncedSearch()
    }

    fun updateSearchEntityFilter(entityType: String?) {
        _searchState.value = _searchState.value.copy(selectedEntityType = entityType)
        triggerDebouncedSearch(immediate = true)
    }

    fun updateSearchBookFilter(bookId: Int?) {
        _searchState.value = _searchState.value.copy(selectedBookId = bookId)
        triggerDebouncedSearch(immediate = true)
    }

    fun submitSearch(query: String) {
        _searchState.value = _searchState.value.copy(query = query)
        viewModelScope.launch {
            userStore.addRecentSearch(query)
            _searchState.value = _searchState.value.copy(
                recentSearches = userStore.getRecentSearches()
            )
        }
        triggerDebouncedSearch(immediate = true)
    }

    fun clearRecentSearches() {
        viewModelScope.launch {
            userStore.clearRecentSearches()
            _searchState.value = _searchState.value.copy(recentSearches = emptyList())
        }
    }

    private fun triggerDebouncedSearch(immediate: Boolean = false) {
        searchJob?.cancel()
        val state = _searchState.value
        if (state.query.trim().length < 2) {
            _searchState.value = state.copy(isSearching = false, results = emptyList())
            return
        }
        searchJob = viewModelScope.launch {
            if (!immediate) delay(220)
            _searchState.value = _searchState.value.copy(isSearching = true)
            val repo = repository ?: return@launch
            val hits = repo.search(
                rawQuery = _searchState.value.query,
                entityTypeFilter = _searchState.value.selectedEntityType,
                bookIdFilter = _searchState.value.selectedBookId,
                limit = 100
            )
            _searchState.value = _searchState.value.copy(isSearching = false, results = hits)
        }
    }

    // ---- Direct Repository Queries for Detail Screens ----

    suspend fun getChaptersForBook(bookId: Int): List<Chapter> =
        repository?.getChaptersByBook(bookId) ?: emptyList()

    suspend fun getIssuesForChapter(
        chapterId: Int,
        filterText: String = "",
        verificationStatusId: Int? = null,
        limit: Int = 600,
        offset: Int = 0
    ): List<IssueSummary> =
        repository?.getIssuesByChapter(chapterId, filterText, verificationStatusId, limit, offset) ?: emptyList()

    suspend fun getIssueDetail(issueId: Int): IssueDetail? {
        val detail = repository?.getIssueDetail(issueId)
        if (detail != null) {
            userStore.recordHistory(detail.id, detail.titleAr, detail.bookTitleAr)
            refreshUserData()
        }
        return detail
    }

    suspend fun getScholarDetail(scholarId: Int): ScholarDetail? =
        repository?.getScholarDetail(scholarId)

    suspend fun getReferenceDetail(referenceId: Int): ReferenceDetail? =
        repository?.getReferenceDetail(referenceId)

    suspend fun isIssueBookmarked(issueId: Int): Boolean =
        userStore.isBookmarked(issueId)

    suspend fun toggleBookmark(issue: IssueDetail): Boolean {
        val result = userStore.toggleBookmark(issue)
        refreshUserData()
        return result
    }

    suspend fun getNoteForIssue(issueId: Int): String? =
        userStore.getNoteForIssue(issueId)

    suspend fun saveNote(issueId: Int, issueTitleAr: String, noteText: String) {
        userStore.saveNote(issueId, issueTitleAr, noteText)
        refreshUserData()
    }
}
