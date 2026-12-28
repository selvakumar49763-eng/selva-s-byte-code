package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.ScheduleSend
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.ScheduleSend
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.SelvaRepository
import com.example.model.UiState
import com.example.model.UserSettings
import com.example.notifications.NotificationHelper
import com.example.ui.auth.AuthScreen
import com.example.ui.auth.signOutUser
import com.example.ui.components.ChannelAvatar
import com.example.ui.screens.AutoPostScreen
import com.example.ui.screens.ConnectScreen
import com.example.ui.screens.EbooksScreen
import com.example.ui.screens.EventsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.theme.ByteCyan
import com.example.ui.theme.DeepNavySurface
import com.example.ui.theme.ElevatedCard
import com.example.ui.theme.IceWhite
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SelvasByteCodeTheme
import com.example.ui.theme.SlateMuted
import com.example.ui.viewmodel.MainViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

private enum class AppTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String,
) {
    HOME("Home", Icons.Rounded.Home, Icons.Outlined.Home, "nav_home"),
    STUDIO("Studio", Icons.Rounded.ScheduleSend, Icons.Outlined.ScheduleSend, "nav_studio"),
    EBOOKS("E-Books", Icons.Rounded.MenuBook, Icons.Outlined.MenuBook, "nav_ebooks"),
    EVENTS("Events", Icons.Rounded.CalendarMonth, Icons.Outlined.CalendarMonth, "nav_events"),
    CONNECT("Connect", Icons.Rounded.Share, Icons.Outlined.Share, "nav_connect"),
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
        )
        NotificationHelper.ensureChannel(this)
        setContent {
            SelvasByteCodeTheme {
                AppContent()
            }
        }
    }
}

@Composable
private fun AppContent() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(onAuthSuccess = { currentUser = Firebase.auth.currentUser })
    } else {
        key(user.uid) {
            AuthenticatedShell(
                currentUserId = user.uid,
                userEmail = user.email.orEmpty(),
                userDisplayName = user.displayName.orEmpty(),
                onSignedOut = { currentUser = null },
            )
        }
    }
}

@Composable
private fun AuthenticatedShell(
    currentUserId: String,
    userEmail: String,
    userDisplayName: String,
    onSignedOut: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val snackbarHostState = remember { SnackbarHostState() }

    val viewModel: MainViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                MainViewModel(SelvaRepository(db), currentUserId)
            }
        }
    )

    val settingsState by viewModel.settingsState.collectAsStateWithLifecycle()
    val postsState by viewModel.postsState.collectAsStateWithLifecycle()
    val eventsState by viewModel.eventsState.collectAsStateWithLifecycle()
    val downloadsState by viewModel.downloadsState.collectAsStateWithLifecycle()
    val savedUris by viewModel.downloadedUris.collectAsStateWithLifecycle()
    val feedback by viewModel.feedbackMessage.collectAsStateWithLifecycle()

    var currentTab by rememberSaveable { mutableStateOf(AppTab.HOME) }
    val settings = (settingsState as? UiState.Success)?.data ?: UserSettings(userId = currentUserId)

    LaunchedEffect(feedback) {
        val msg = feedback ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearFeedback()
    }

    if (currentTab != AppTab.HOME) {
        BackHandler { currentTab = AppTab.HOME }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
    ) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = ObsidianBg,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = {
                SnackbarHost(snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = ElevatedCard,
                        contentColor = IceWhite,
                        actionColor = ByteCyan,
                    )
                }
            },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = DeepNavySurface,
                        contentColor = IceWhite,
                        windowInsets = WindowInsets.navigationBars,
                    ) {
                        AppTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label,
                                        modifier = Modifier.size(22.dp),
                                    )
                                },
                                label = {
                                    Text(
                                        text = tab.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1,
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = ObsidianBg,
                                    selectedTextColor = ByteCyan,
                                    indicatorColor = ByteCyan,
                                    unselectedIconColor = SlateMuted,
                                    unselectedTextColor = SlateMuted,
                                ),
                                modifier = Modifier.testTag(tab.tag),
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = DeepNavySurface,
                        contentColor = IceWhite,
                        header = {
                            Box(modifier = Modifier.padding(top = 12.dp, bottom = 12.dp)) {
                                ChannelAvatar(size = 40.dp)
                            }
                        },
                        modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars),
                    ) {
                        AppTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label,
                                    )
                                },
                                label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = ObsidianBg,
                                    selectedTextColor = ByteCyan,
                                    indicatorColor = ByteCyan,
                                    unselectedIconColor = SlateMuted,
                                    unselectedTextColor = SlateMuted,
                                ),
                                modifier = Modifier.testTag(tab.tag),
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    when (currentTab) {
                        AppTab.HOME -> HomeScreen(
                            userDisplayName = userDisplayName,
                            settingsState = settingsState,
                            postsState = postsState,
                            eventsState = eventsState,
                            downloadsState = downloadsState,
                            onNavigateStudio = { currentTab = AppTab.STUDIO },
                            onNavigateEbooks = { currentTab = AppTab.EBOOKS },
                            onNavigateEvents = { currentTab = AppTab.EVENTS },
                            onNavigateConnect = { currentTab = AppTab.CONNECT },
                            onToggleSubscribed = { sub ->
                                viewModel.saveSettingsMutation(
                                    transform = { it.copy(subscribedYouTube = sub) },
                                    successMessage = null,
                                )
                            },
                            onShowMessage = viewModel::showFeedback,
                        )
                        AppTab.STUDIO -> AutoPostScreen(
                            postsState = postsState,
                            settings = settings,
                            onSavePost = viewModel::saveVideoPost,
                            onUpdateStatus = viewModel::updateVideoPostStatus,
                            onDeletePost = viewModel::deleteVideoPost,
                            onShowMessage = viewModel::showFeedback,
                        )
                        AppTab.EBOOKS -> EbooksScreen(
                            downloadsState = downloadsState,
                            savedUris = savedUris,
                            notifyOnDownload = settings.notifyEbooks,
                            onPdfSaved = { book, uri ->
                                viewModel.registerSavedPdfUri(book.key, uri)
                                viewModel.recordEbookDownload(book.key, book.title)
                            },
                            onShowMessage = viewModel::showFeedback,
                        )
                        AppTab.EVENTS -> EventsScreen(
                            eventsState = eventsState,
                            onSaveEvent = viewModel::saveEvent,
                            onToggleReminder = viewModel::toggleEventReminder,
                            onDeleteEvent = viewModel::deleteEvent,
                            onShowMessage = viewModel::showFeedback,
                        )
                        AppTab.CONNECT -> ConnectScreen(
                            userEmail = userEmail,
                            userDisplayName = userDisplayName,
                            settingsState = settingsState,
                            onUpdateSettings = viewModel::saveSettingsMutation,
                            onSignOut = {
                                signOutUser(
                                    credentialManager = credentialManager,
                                    scope = scope,
                                    onComplete = onSignedOut,
                                )
                            },
                            onShowMessage = viewModel::showFeedback,
                        )
                    }
                }
            }
        }
    }
}
