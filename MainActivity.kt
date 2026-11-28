package com.shafii.encyclopedia

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.shafii.encyclopedia.ui.components.ReaderSettingsSheet
import com.shafii.encyclopedia.ui.screens.*
import com.shafii.encyclopedia.ui.theme.LocalShafiiColors
import com.shafii.encyclopedia.ui.theme.ShafiiEncyclopediaTheme
import com.shafii.encyclopedia.viewmodel.BootstrapState
import com.shafii.encyclopedia.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: MainViewModel = viewModel()
            val readerSettings by viewModel.readerSettings.collectAsState()
            val bootstrap by viewModel.bootstrapState.collectAsState()

            ShafiiEncyclopediaTheme(readingTheme = readerSettings.theme) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    if (!bootstrap.isReady) {
                        BootstrapSplashScreen(
                            state = bootstrap,
                            onRetry = { viewModel.initializeDatabase() }
                        )
                    } else {
                        ShafiiNavigationApp(viewModel = viewModel)
                    }
                }
            }
        }
    }
}

private data class BottomNavTab(
    val route: String,
    val label: String,
    val icon: ImageVector
)

private val BOTTOM_TABS = listOf(
    BottomNavTab("home", "الرئيسية", Icons.Rounded.Home),
    BottomNavTab("search", "البحث", Icons.Rounded.Search),
    BottomNavTab("books", "الفهرس", Icons.AutoMirrored.Rounded.MenuBook),
    BottomNavTab("heritage", "التراث", Icons.Rounded.AccountBalance),
    BottomNavTab("library", "مكتبتي", Icons.Rounded.Bookmark)
)

@Composable
private fun ShafiiNavigationApp(viewModel: MainViewModel) {
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route

    val stats by viewModel.stats.collectAsState()
    val books by viewModel.books.collectAsState()
    val featuredIssue by viewModel.featuredIssue.collectAsState()
    val verificationStatuses by viewModel.verificationStatuses.collectAsState()
    val periods by viewModel.periods.collectAsState()
    val scholars by viewModel.scholars.collectAsState()
    val references by viewModel.references.collectAsState()
    val referenceBookTypes by viewModel.referenceBookTypes.collectAsState()
    val terminology by viewModel.terminology.collectAsState()
    val goldenRules by viewModel.goldenRules.collectAsState()
    val fatwaPrompts by viewModel.fatwaPrompts.collectAsState()
    val searchState by viewModel.searchState.collectAsState()
    val bookmarks by viewModel.bookmarks.collectAsState()
    val notes by viewModel.notes.collectAsState()
    val history by viewModel.history.collectAsState()
    val readerSettings by viewModel.readerSettings.collectAsState()

    var showSettingsSheet by remember { mutableStateOf(false) }
    var heritageInitialTab by remember { mutableIntStateOf(0) }

    val showBottomBar = currentRoute in BOTTOM_TABS.map { it.route }

    fun navigateTopLevel(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 2.dp
                ) {
                    BOTTOM_TABS.forEach { tab ->
                        val selected = currentRoute == tab.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = { navigateTopLevel(tab.route) },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = {
                                Text(
                                    text = tab.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "home",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("home") {
                HomeScreen(
                    stats = stats,
                    books = books,
                    featuredIssue = featuredIssue,
                    recentHistory = history,
                    onOpenSearch = { navigateTopLevel("search") },
                    onOpenBook = { bookId -> navController.navigate("book/$bookId") },
                    onOpenIssue = { issueId -> navController.navigate("issue/$issueId") },
                    onOpenSettings = { showSettingsSheet = true }
                )
            }

            composable("search") {
                SearchScreen(
                    state = searchState,
                    books = books,
                    onQueryChange = viewModel::updateSearchQuery,
                    onSubmitQuery = viewModel::submitSearch,
                    onEntityFilterChange = viewModel::updateSearchEntityFilter,
                    onBookFilterChange = viewModel::updateSearchBookFilter,
                    onClearRecent = viewModel::clearRecentSearches,
                    onOpenIssue = { issueId -> navController.navigate("issue/$issueId") },
                    onOpenScholar = { scholarId -> navController.navigate("scholar/$scholarId") },
                    onOpenReference = { refId -> navController.navigate("reference/$refId") },
                    onOpenTerminologyTab = {
                        heritageInitialTab = 2
                        navigateTopLevel("heritage")
                    }
                )
            }

            composable("books") {
                BooksIndexScreen(
                    books = books,
                    onOpenBook = { bookId -> navController.navigate("book/$bookId") }
                )
            }

            composable("heritage") {
                HeritageHubScreen(
                    periods = periods,
                    scholars = scholars,
                    references = references,
                    referenceBookTypes = referenceBookTypes,
                    terminology = terminology,
                    goldenRules = goldenRules,
                    fatwaPrompts = fatwaPrompts,
                    initialTab = heritageInitialTab,
                    onOpenScholar = { scholarId -> navController.navigate("scholar/$scholarId") },
                    onOpenReference = { refId -> navController.navigate("reference/$refId") }
                )
            }

            composable("library") {
                LibraryAndSettingsScreen(
                    bookmarks = bookmarks,
                    notes = notes,
                    history = history,
                    stats = stats,
                    verificationStatuses = verificationStatuses,
                    onOpenIssue = { issueId -> navController.navigate("issue/$issueId") },
                    onOpenSettings = { showSettingsSheet = true }
                )
            }

            composable(
                route = "book/{bookId}",
                arguments = listOf(navArgument("bookId") { type = NavType.IntType })
            ) { entry ->
                val bookId = entry.arguments?.getInt("bookId") ?: return@composable
                BookChaptersScreen(
                    bookId = bookId,
                    books = books,
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() },
                    onOpenChapter = { chapterId, chapterTitle ->
                        val encoded = Uri.encode(chapterTitle)
                        navController.navigate("chapter/$chapterId/$encoded")
                    }
                )
            }

            composable(
                route = "chapter/{chapterId}/{chapterTitle}",
                arguments = listOf(
                    navArgument("chapterId") { type = NavType.IntType },
                    navArgument("chapterTitle") { type = NavType.StringType }
                )
            ) { entry ->
                val chapterId = entry.arguments?.getInt("chapterId") ?: return@composable
                val chapterTitle = Uri.decode(entry.arguments?.getString("chapterTitle") ?: "")
                ChapterIssuesScreen(
                    chapterId = chapterId,
                    chapterTitle = chapterTitle,
                    verificationStatuses = verificationStatuses,
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() },
                    onOpenIssue = { issueId -> navController.navigate("issue/$issueId") }
                )
            }

            composable(
                route = "issue/{issueId}",
                arguments = listOf(navArgument("issueId") { type = NavType.IntType })
            ) { entry ->
                val issueId = entry.arguments?.getInt("issueId") ?: return@composable
                IssueDetailScreen(
                    issueId = issueId,
                    readerSettings = readerSettings,
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() },
                    onOpenIssue = { nextId -> navController.navigate("issue/$nextId") },
                    onOpenScholar = { scholarId -> navController.navigate("scholar/$scholarId") },
                    onOpenReference = { refId -> navController.navigate("reference/$refId") },
                    onOpenSettings = { showSettingsSheet = true }
                )
            }

            composable(
                route = "scholar/{scholarId}",
                arguments = listOf(navArgument("scholarId") { type = NavType.IntType })
            ) { entry ->
                val scholarId = entry.arguments?.getInt("scholarId") ?: return@composable
                ScholarDetailScreen(
                    scholarId = scholarId,
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() },
                    onOpenIssue = { issueId -> navController.navigate("issue/$issueId") },
                    onOpenReference = { refId -> navController.navigate("reference/$refId") }
                )
            }

            composable(
                route = "reference/{referenceId}",
                arguments = listOf(navArgument("referenceId") { type = NavType.IntType })
            ) { entry ->
                val refId = entry.arguments?.getInt("referenceId") ?: return@composable
                ReferenceDetailScreen(
                    referenceId = refId,
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() },
                    onOpenIssue = { issueId -> navController.navigate("issue/$issueId") },
                    onOpenScholar = { scholarId -> navController.navigate("scholar/$scholarId") }
                )
            }
        }
    }

    if (showSettingsSheet) {
        ReaderSettingsSheet(
            settings = readerSettings,
            onUpdate = viewModel::updateReaderSettings,
            onDismiss = { showSettingsSheet = false }
        )
    }
}

@Composable
private fun BootstrapSplashScreen(
    state: BootstrapState,
    onRetry: () -> Unit
) {
    val ext = LocalShafiiColors.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(ext.heroGradientStart, ext.heroGradientEnd)
                )
            )
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Color.White.copy(alpha = 0.12f)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                    contentDescription = null,
                    tint = Color(0xFFF3D28E),
                    modifier = Modifier
                        .padding(22.dp)
                        .size(56.dp)
                )
            }

            Text(
                text = "الموسوعة الشافعية",
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontFamily = FontFamily.Serif,
                    color = Color(0xFFFAF7F0)
                )
            )

            Text(
                text = "المرجع الجامع المحرر في الفقه الشافعي — ٦٬٨٠٠ مسألة و٣٦ قاعدة ذهبية",
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFFD9B166),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(12.dp))

            if (state.errorMessage != null) {
                Text(
                    text = state.errorMessage,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFFFFB4AB),
                    textAlign = TextAlign.Center
                )
                Button(onClick = onRetry) {
                    Text("إعادة المحاولة")
                }
            } else {
                LinearProgressIndicator(
                    progress = { state.progress },
                    modifier = Modifier
                        .fillMaxWidth(0.75f)
                        .height(6.dp),
                    color = Color(0xFFF3D28E),
                    trackColor = Color.White.copy(alpha = 0.2f)
                )
                Text(
                    text = "جارٍ تجهيز قاعدة البيانات الفقهية لأول مرة...",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFFE5EFEA)
                )
            }
        }
    }
}
