package com.example.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.components.SaksharDrawerContent
import com.example.ui.navigation.SaksharDestination
import com.example.ui.screens.AboutContactScreen
import com.example.ui.screens.AccountScreen
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.AiChatScreen
import com.example.ui.screens.BookmarksProgressScreen
import com.example.ui.screens.CompetitiveExamsScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.QuizAndGamesScreen
import com.example.ui.screens.StudyMaterialScreen
import com.example.ui.theme.SaksharTheme
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SaksharApp(viewModel: SaksharViewModel) {
    val darkModeOverride by viewModel.darkModeOverride.collectAsStateWithLifecycle()
    val systemDark = isSystemInDarkTheme()
    val useDarkTheme = darkModeOverride ?: systemDark

    val language by viewModel.language.collectAsStateWithLifecycle()
    val selectedClassLevel by viewModel.selectedClassLevel.collectAsStateWithLifecycle()
    val notes by viewModel.allNotes.collectAsStateWithLifecycle()
    val bookmarkedNotes by viewModel.bookmarkedNotes.collectAsStateWithLifecycle()
    val questions by viewModel.allQuizQuestions.collectAsStateWithLifecycle()
    val sessions by viewModel.chatSessions.collectAsStateWithLifecycle()
    val activeSessionId by viewModel.activeSessionId.collectAsStateWithLifecycle()
    val messages by viewModel.activeMessages.collectAsStateWithLifecycle()
    val isAiGenerating by viewModel.isAiGenerating.collectAsStateWithLifecycle()
    val streamingReply by viewModel.streamingReply.collectAsStateWithLifecycle()
    val aiErrorMessage by viewModel.aiErrorMessage.collectAsStateWithLifecycle()
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val allUsers by viewModel.allUsers.collectAsStateWithLifecycle()
    val achievements by viewModel.achievements.collectAsStateWithLifecycle()
    val statusMessage by viewModel.statusMessage.collectAsStateWithLifecycle()

    var studyClassFilter by remember { mutableStateOf("All") }
    var quizCategoryFilter by remember { mutableStateOf("All") }
    var quizInitialTab by remember { mutableIntStateOf(0) }

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: SaksharDestination.Dashboard.route

    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(statusMessage) {
        statusMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusMessage()
        }
    }

    fun navigateTo(dest: SaksharDestination) {
        navController.navigate(dest.route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val currentDest = SaksharDestination.entries.firstOrNull { it.route == currentRoute }
        ?: SaksharDestination.Dashboard

    SaksharTheme(darkTheme = useDarkTheme) {
        ModalNavigationDrawer(
            drawerState = drawerState,
            drawerContent = {
                SaksharDrawerContent(
                    currentRoute = currentRoute,
                    currentUser = currentUser,
                    language = language,
                    darkModeOverride = darkModeOverride,
                    onSelectDestination = { dest ->
                        scope.launch { drawerState.close() }
                        navigateTo(dest)
                    },
                    onToggleLanguage = { viewModel.toggleLanguage() },
                    onSetDarkMode = { viewModel.setDarkMode(it) }
                )
            }
        ) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val isWideScreen = maxWidth >= 600.dp

                Scaffold(
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    topBar = {
                        TopAppBar(
                            title = {
                                Text(
                                    text = if (currentDest == SaksharDestination.Dashboard) "SAKSHAR AI"
                                    else currentDest.label(language),
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            navigationIcon = {
                                IconButton(
                                    onClick = { scope.launch { drawerState.open() } },
                                    modifier = Modifier.testTag("top_menu_button")
                                ) {
                                    Icon(Icons.Filled.Menu, contentDescription = "Open navigation menu")
                                }
                            },
                            actions = {
                                IconButton(
                                    onClick = { viewModel.toggleLanguage() },
                                    modifier = Modifier.testTag("top_language_toggle")
                                ) {
                                    Icon(Icons.Filled.Translate, contentDescription = "Toggle Hindi/English")
                                }
                                IconButton(
                                    onClick = { viewModel.setDarkMode(!useDarkTheme) },
                                    modifier = Modifier.testTag("top_dark_mode_toggle")
                                ) {
                                    Icon(
                                        imageVector = if (useDarkTheme) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                                        contentDescription = "Toggle dark mode"
                                    )
                                }
                            },
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = MaterialTheme.colorScheme.surface
                            )
                        )
                    },
                    bottomBar = {
                        if (!isWideScreen && !WindowInsets.isImeVisible) {
                            NavigationBar {
                                SaksharDestination.entries.filter { it.inBottomBar }.forEach { dest ->
                                    NavigationBarItem(
                                        selected = currentRoute == dest.route,
                                        onClick = { navigateTo(dest) },
                                        icon = { Icon(dest.icon, contentDescription = dest.labelEn) },
                                        label = { Text(dest.label(language), maxLines = 1) },
                                        modifier = Modifier.testTag("bottom_nav_${dest.route}")
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        if (isWideScreen) {
                            NavigationRail {
                                SaksharDestination.entries.filter { it.inBottomBar }.forEach { dest ->
                                    NavigationRailItem(
                                        selected = currentRoute == dest.route,
                                        onClick = { navigateTo(dest) },
                                        icon = { Icon(dest.icon, contentDescription = dest.labelEn) },
                                        label = { Text(dest.label(language), maxLines = 1) },
                                        modifier = Modifier.testTag("rail_nav_${dest.route}")
                                    )
                                }
                            }
                        }

                        NavHost(
                            navController = navController,
                            startDestination = SaksharDestination.Dashboard.route,
                            modifier = Modifier
                                .weight(1f)
                                .consumeWindowInsets(innerPadding)
                                .imePadding()
                        ) {
                            composable(SaksharDestination.Dashboard.route) {
                                DashboardScreen(
                                    currentUser = currentUser,
                                    language = language,
                                    selectedClassLevel = selectedClassLevel,
                                    notes = notes,
                                    achievements = achievements,
                                    onSelectClassLevel = viewModel::setSelectedClassLevel,
                                    onNavigate = { dest -> navigateTo(dest) }
                                )
                            }

                            composable(SaksharDestination.AiChat.route) {
                                AiChatScreen(
                                    messages = messages,
                                    sessions = sessions,
                                    activeSessionId = activeSessionId,
                                    selectedClassLevel = selectedClassLevel,
                                    language = language,
                                    isGenerating = isAiGenerating,
                                    streamingReply = streamingReply,
                                    aiErrorMessage = aiErrorMessage,
                                    isLiveAiConnected = viewModel.isLiveAiConnected,
                                    onSelectClassLevel = viewModel::setSelectedClassLevel,
                                    onToggleLanguage = viewModel::toggleLanguage,
                                    onNewChat = viewModel::createNewChat,
                                    onSelectSession = viewModel::selectChatSession,
                                    onDeleteSession = viewModel::deleteChatSession,
                                    onSendMessage = viewModel::sendAiPrompt,
                                    onRetryAiPrompt = viewModel::retryLastAiPrompt,
                                    onDismissAiError = viewModel::clearAiError,
                                    onCopiedToast = viewModel::postMessage
                                )
                            }

                            composable(SaksharDestination.StudyMaterial.route) {
                                StudyMaterialScreen(
                                    notes = notes,
                                    language = language,
                                    initialClassFilter = studyClassFilter,
                                    onToggleBookmark = viewModel::toggleBookmark,
                                    onToggleCompleted = viewModel::toggleCompleted,
                                    onAttachPdf = viewModel::attachPdf,
                                    onShowMessage = viewModel::postMessage
                                )
                            }

                            composable(SaksharDestination.QuizGames.route) {
                                QuizAndGamesScreen(
                                    questions = questions,
                                    leaderboardUsers = allUsers,
                                    achievements = achievements,
                                    language = language,
                                    initialCategory = quizCategoryFilter,
                                    initialTab = quizInitialTab,
                                    onQuizCompleted = viewModel::recordQuizScore,
                                    onGameXpEarned = viewModel::awardGameXp
                                )
                            }

                            composable(SaksharDestination.CompetitiveExams.route) {
                                CompetitiveExamsScreen(
                                    notes = notes,
                                    questions = questions,
                                    language = language,
                                    onStartExamMock = { examCode ->
                                        quizCategoryFilter = examCode
                                        quizInitialTab = 1
                                        navigateTo(SaksharDestination.QuizGames)
                                    },
                                    onOpenExamStudyNotes = { examCode ->
                                        studyClassFilter = examCode
                                        navigateTo(SaksharDestination.StudyMaterial)
                                    }
                                )
                            }

                            composable(SaksharDestination.Bookmarks.route) {
                                BookmarksProgressScreen(
                                    allNotes = notes,
                                    bookmarkedNotes = bookmarkedNotes,
                                    achievements = achievements,
                                    currentUser = currentUser,
                                    language = language,
                                    onToggleBookmark = viewModel::toggleBookmark,
                                    onToggleCompleted = viewModel::toggleCompleted
                                )
                            }

                            composable(SaksharDestination.Admin.route) {
                                AdminDashboardScreen(
                                    notes = notes,
                                    questions = questions,
                                    users = allUsers,
                                    language = language,
                                    onSaveNote = viewModel::saveNote,
                                    onDeleteNote = viewModel::deleteNote,
                                    onAddQuizQuestion = viewModel::addQuizQuestion,
                                    onDeleteQuizQuestion = viewModel::deleteQuizQuestion,
                                    onToggleUserRole = viewModel::toggleUserRole
                                )
                            }

                            composable(SaksharDestination.Account.route) {
                                AccountScreen(
                                    currentUser = currentUser,
                                    allUsers = allUsers,
                                    language = language,
                                    onLogin = viewModel::login,
                                    onRegister = viewModel::register,
                                    onSwitchUser = viewModel::switchUser,
                                    onUpdateProfile = viewModel::updateProfile,
                                    onSignOut = viewModel::signOut
                                )
                            }

                            composable(SaksharDestination.AboutContact.route) {
                                AboutContactScreen(
                                    language = language,
                                    onShowMessage = viewModel::postMessage
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
