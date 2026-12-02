package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LibraryMusic
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.auth.GoogleAuthManager
import com.example.auth.GoogleUserProfile
import com.example.auth.authStateFlow
import com.example.auth.toGoogleUserProfile
import com.example.ui.NexaTubeViewModel
import com.example.ui.components.EqualizerAndQualitySheet
import com.example.ui.components.FullPlayerOverlay
import com.example.ui.components.MiniPlayerBar
import com.example.ui.screens.AiAssistantScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.ExploreScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.MusicScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.theme.DeepSpace
import com.example.ui.theme.DeepVioletContainer
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.NeonVioletBright
import com.example.ui.theme.NexaTubeTheme
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.TextSecondary
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.serialization.Serializable

@Serializable
data object HomeRoute

@Serializable
data object ExploreRoute

@Serializable
data object MusicRoute

@Serializable
data object AiRoute

@Serializable
data object LibraryRoute

@Serializable
data object ProfileRoute

private data class NavDestinationItem(
    val label: String,
    val route: Any,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Mandatory: configure Firebase App Check with launch intent before UI or ViewModels
        configureAppCheck(this, intent)

        enableEdgeToEdge()

        setContent {
            NexaTubeTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    NexaTubeRoot()
                }
            }
        }
    }
}

@Composable
fun NexaTubeRoot() {
    val auth = remember { Firebase.auth }
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)
    val user = currentUser

    if (user == null) {
        AuthScreen(onAuthSuccess = {})
    } else {
        key(user.uid) {
            val profile = user.toGoogleUserProfile()
            val scopedViewModel: NexaTubeViewModel = viewModel(key = user.uid)
            NexaTubeApp(
                userProfile = profile,
                viewModel = scopedViewModel
            )
        }
    }
}

@Composable
fun NexaTubeApp(
    userProfile: GoogleUserProfile,
    viewModel: NexaTubeViewModel
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    val playbackState by viewModel.playbackState.collectAsStateWithLifecycle()
    val player by viewModel.playerFlow.collectAsStateWithLifecycle()
    val eqState by viewModel.equalizerState.collectAsStateWithLifecycle()
    val favoriteIds by viewModel.favoriteIds.collectAsStateWithLifecycle()
    val favoriteTracks by viewModel.favoriteTracks.collectAsStateWithLifecycle()
    val historyTracks by viewModel.historyTracks.collectAsStateWithLifecycle()
    val playlists by viewModel.playlists.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val submittedQuery by viewModel.submittedQuery.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val homeChip by viewModel.homeChip.collectAsStateWithLifecycle()
    val searchHistory by viewModel.searchHistory.collectAsStateWithLifecycle()
    val filteredCatalog by viewModel.filteredCatalog.collectAsStateWithLifecycle()
    val youtubeTrending by viewModel.youtubeTrending.collectAsStateWithLifecycle()
    val upNextItems by viewModel.upNextItems.collectAsStateWithLifecycle()
    val isYouTubeLoading by viewModel.isYouTubeLoading.collectAsStateWithLifecycle()
    val chatMessages by viewModel.chatMessages.collectAsStateWithLifecycle()
    val isAiBusy by viewModel.isAiBusy.collectAsStateWithLifecycle()
    val playerInsightState by viewModel.playerInsightState.collectAsStateWithLifecycle()
    val isFullPlayerVisible by viewModel.isFullPlayerVisible.collectAsStateWithLifecycle()
    val isEqualizerVisible by viewModel.isEqualizerVisible.collectAsStateWithLifecycle()
    val bannerNotice by viewModel.bannerNotice.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    var askedNotificationPermission by remember { mutableStateOf(false) }

    val notificationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ -> }

    fun ensureNotificationPermissionForBackgroundPlay() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !askedNotificationPermission) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                askedNotificationPermission = true
                notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    LaunchedEffect(bannerNotice) {
        val msg = bannerNotice ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.dismissBannerNotice()
    }

    LaunchedEffect(playbackState.playbackError) {
        val err = playbackState.playbackError ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(err)
        viewModel.playbackController.clearError()
    }

    val destinations = remember {
        listOf(
            NavDestinationItem("Home", HomeRoute, Icons.Rounded.Home, Icons.Outlined.Home, "nav_home"),
            NavDestinationItem("Explore", ExploreRoute, Icons.Rounded.Explore, Icons.Outlined.Explore, "nav_explore"),
            NavDestinationItem("Music", MusicRoute, Icons.Rounded.MusicNote, Icons.Outlined.MusicNote, "nav_music"),
            NavDestinationItem("AI", AiRoute, Icons.Rounded.AutoAwesome, Icons.Outlined.AutoAwesome, "nav_ai"),
            NavDestinationItem("Library", LibraryRoute, Icons.Rounded.LibraryMusic, Icons.Outlined.LibraryMusic, "nav_library")
        )
    }

    fun navigateToTab(route: Any) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun performLogout() {
        viewModel.playbackController.pauseIfPlaying()
        GoogleAuthManager.signOut(
            credentialManager = credentialManager,
            scope = scope
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 600.dp

            Row(modifier = Modifier.fillMaxSize()) {
                if (useRail) {
                    NavigationRail(
                        containerColor = DeepSpace,
                        modifier = Modifier
                            .fillMaxHeight()
                            .windowInsetsPadding(WindowInsets.safeDrawing)
                    ) {
                        destinations.forEach { item ->
                            val selected = currentDestination?.hasRoute(item.route::class) == true
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTab(item.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.label
                                    )
                                },
                                label = { Text(item.label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = NeonVioletBright,
                                    selectedTextColor = ElectricCyan,
                                    indicatorColor = DeepVioletContainer,
                                    unselectedIconColor = TextSecondary,
                                    unselectedTextColor = TextSecondary
                                ),
                                modifier = Modifier.testTag(item.tag)
                            )
                        }
                    }
                }

                Scaffold(
                    modifier = Modifier.weight(1f),
                    containerColor = ObsidianBlack,
                    contentWindowInsets = WindowInsets.safeDrawing,
                    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                    bottomBar = {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            if (!isFullPlayerVisible) {
                                MiniPlayerBar(
                                    state = playbackState,
                                    onOpenFullPlayer = { viewModel.openFullPlayer() },
                                    onTogglePlayPause = {
                                        ensureNotificationPermissionForBackgroundPlay()
                                        viewModel.playbackController.togglePlayPause()
                                    },
                                    onSkipNext = { viewModel.playbackController.skipNext() }
                                )
                            }

                            if (!useRail) {
                                NavigationBar(
                                    containerColor = DeepSpace,
                                    windowInsets = WindowInsets.navigationBars
                                ) {
                                    destinations.forEach { item ->
                                        val selected = currentDestination?.hasRoute(item.route::class) == true
                                        NavigationBarItem(
                                            selected = selected,
                                            onClick = { navigateToTab(item.route) },
                                            icon = {
                                                Icon(
                                                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                                    contentDescription = item.label
                                                )
                                            },
                                            label = { Text(item.label, maxLines = 1) },
                                            colors = NavigationBarItemDefaults.colors(
                                                selectedIconColor = NeonVioletBright,
                                                selectedTextColor = ElectricCyan,
                                                indicatorColor = DeepVioletContainer,
                                                unselectedIconColor = TextSecondary,
                                                unselectedTextColor = TextSecondary
                                            ),
                                            modifier = Modifier.testTag(item.tag)
                                        )
                                    }
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = HomeRoute,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .background(ObsidianBlack)
                    ) {
                        composable<HomeRoute> {
                            HomeScreen(
                                userProfile = userProfile,
                                selectedChip = homeChip,
                                currentTrackId = playbackState.currentTrack?.id,
                                isPlaying = playbackState.isPlaying,
                                favoriteIds = favoriteIds,
                                youtubeTrending = youtubeTrending,
                                isYouTubeApiKeyConfigured = viewModel.isYouTubeApiKeyConfigured,
                                onSelectChip = { viewModel.selectHomeChip(it) },
                                onOpenSearch = {
                                    viewModel.editSearchInput()
                                    navigateToTab(ExploreRoute)
                                },
                                onPlayTrack = { track, queue ->
                                    ensureNotificationPermissionForBackgroundPlay()
                                    viewModel.playMedia(track, queue)
                                },
                                onToggleFavorite = { viewModel.toggleFavorite(it) },
                                onOpenEqualizer = { viewModel.openEqualizer() },
                                onNavigateToAi = { navigateToTab(AiRoute) },
                                onOpenProfile = {
                                    navController.navigate(ProfileRoute) {
                                        launchSingleTop = true
                                    }
                                }
                            )
                        }

                        composable<ExploreRoute> {
                            ExploreScreen(
                                searchQuery = searchQuery,
                                submittedQuery = submittedQuery,
                                selectedCategory = selectedCategory,
                                searchHistory = searchHistory,
                                filteredItems = filteredCatalog,
                                currentTrackId = playbackState.currentTrack?.id,
                                isPlaying = playbackState.isPlaying,
                                favoriteIds = favoriteIds,
                                isYouTubeLoading = isYouTubeLoading,
                                isYouTubeApiKeyConfigured = viewModel.isYouTubeApiKeyConfigured,
                                onSearchQueryChange = { viewModel.updateSearchQuery(it) },
                                onEditSearch = { viewModel.editSearchInput() },
                                onSubmitSearch = { viewModel.submitSearch(it) },
                                onRemoveHistoryItem = { viewModel.removeSearchHistoryItem(it) },
                                onClearSearchHistory = { viewModel.clearSearchHistory() },
                                onSelectCategory = { viewModel.selectCategory(it) },
                                onPlayTrack = { track, queue ->
                                    ensureNotificationPermissionForBackgroundPlay()
                                    viewModel.playMedia(track, queue)
                                },
                                onToggleFavorite = { viewModel.toggleFavorite(it) },
                                onAskAiForQuery = { query ->
                                    navigateToTab(AiRoute)
                                    viewModel.sendAiMessage(query)
                                },
                                onNavigateBackHome = { navigateToTab(HomeRoute) }
                            )
                        }

                        composable<MusicRoute> {
                            MusicScreen(
                                playbackState = playbackState,
                                eqState = eqState,
                                favoriteIds = favoriteIds,
                                onPlayTrack = { track, queue ->
                                    ensureNotificationPermissionForBackgroundPlay()
                                    viewModel.playMedia(track, queue)
                                },
                                onTogglePlayPause = {
                                    ensureNotificationPermissionForBackgroundPlay()
                                    viewModel.playbackController.togglePlayPause()
                                },
                                onSeekTo = { viewModel.playbackController.seekTo(it) },
                                onSkipNext = { viewModel.playbackController.skipNext() },
                                onSkipPrevious = { viewModel.playbackController.skipPrevious() },
                                onCycleRepeat = { viewModel.playbackController.cycleRepeatMode() },
                                onToggleShuffle = { viewModel.playbackController.toggleShuffle() },
                                onToggleAudioOnly = { viewModel.toggleAudioOnlyMode(it) },
                                onOpenEqualizer = { viewModel.openEqualizer() },
                                onToggleFavorite = { viewModel.toggleFavorite(it) }
                            )
                        }

                        composable<AiRoute> {
                            AiAssistantScreen(
                                messages = chatMessages,
                                isBusy = isAiBusy,
                                currentTrack = playbackState.currentTrack,
                                onSendPrompt = { prompt ->
                                    ensureNotificationPermissionForBackgroundPlay()
                                    viewModel.sendAiMessage(prompt)
                                },
                                onPlayTrack = { track, queue ->
                                    ensureNotificationPermissionForBackgroundPlay()
                                    viewModel.playMedia(track, queue)
                                },
                                onPlayPlaylist = { tracks ->
                                    ensureNotificationPermissionForBackgroundPlay()
                                    viewModel.playQueue(tracks, 0, openPlayer = false)
                                },
                                onSaveAiPlaylist = { title, desc, tracks ->
                                    viewModel.createPlaylist(title, desc, tracks, isAiGenerated = true)
                                }
                            )
                        }

                        composable<LibraryRoute> {
                            LibraryScreen(
                                userProfile = userProfile,
                                playlists = playlists,
                                favorites = favoriteTracks,
                                history = historyTracks,
                                favoriteIds = favoriteIds,
                                currentTrackId = playbackState.currentTrack?.id,
                                isPlaying = playbackState.isPlaying,
                                audioQuality = playbackState.audioQuality,
                                onPlayTrack = { track, queue ->
                                    ensureNotificationPermissionForBackgroundPlay()
                                    viewModel.playMedia(track, queue)
                                },
                                onPlayPlaylist = { playlist ->
                                    ensureNotificationPermissionForBackgroundPlay()
                                    viewModel.playQueue(playlist.tracks, 0, openPlayer = false)
                                },
                                onCreatePlaylist = { name, desc, tracks ->
                                    viewModel.createPlaylist(name, desc, tracks, isAiGenerated = false)
                                },
                                onDeletePlaylist = { viewModel.deletePlaylist(it) },
                                onToggleFavorite = { viewModel.toggleFavorite(it) },
                                onClearHistory = { viewModel.clearHistory() },
                                onOpenEqualizer = { viewModel.openEqualizer() },
                                onOpenProfile = {
                                    navController.navigate(ProfileRoute) {
                                        launchSingleTop = true
                                    }
                                },
                                onLogout = { performLogout() }
                            )
                        }

                        composable<ProfileRoute> {
                            ProfileScreen(
                                userProfile = userProfile,
                                playlistCount = playlists.size,
                                favoriteCount = favoriteTracks.size,
                                historyCount = historyTracks.size,
                                onNavigateBack = { navController.popBackStack() },
                                onOpenEqualizer = { viewModel.openEqualizer() },
                                onLogout = { performLogout() }
                            )
                        }
                    }
                }
            }
        }

        // Full-Screen Video & Music Player Overlay
        AnimatedVisibility(
            visible = isFullPlayerVisible && playbackState.currentTrack != null,
            enter = slideInVertically { it } + fadeIn(),
            exit = slideOutVertically { it } + fadeOut()
        ) {
            BackHandler(enabled = isFullPlayerVisible) {
                viewModel.closeFullPlayer()
            }
            val activeId = playbackState.currentTrack?.id
            FullPlayerOverlay(
                state = playbackState,
                player = player,
                isFavorite = activeId != null && activeId in favoriteIds,
                playlists = playlists,
                upNextItems = upNextItems,
                insightState = playerInsightState,
                onClose = { viewModel.closeFullPlayer() },
                onPlayTrack = { nextTrack, nextQueue ->
                    ensureNotificationPermissionForBackgroundPlay()
                    viewModel.playMedia(nextTrack, nextQueue)
                },
                onTogglePlayPause = {
                    ensureNotificationPermissionForBackgroundPlay()
                    viewModel.playbackController.togglePlayPause()
                },
                onSeekTo = { viewModel.playbackController.seekTo(it) },
                onSkipNext = { viewModel.playbackController.skipNext() },
                onSkipPrevious = { viewModel.playbackController.skipPrevious() },
                onCycleRepeat = { viewModel.playbackController.cycleRepeatMode() },
                onToggleShuffle = { viewModel.playbackController.toggleShuffle() },
                onToggleAudioOnly = { viewModel.toggleAudioOnlyMode(it) },
                onToggleFavorite = { activeId?.let { viewModel.toggleFavorite(it) } },
                onOpenEqualizer = { viewModel.openEqualizer() },
                onAddToPlaylist = { playlistId, track -> viewModel.addTrackToPlaylist(playlistId, track) },
                onSummarizeWithAi = { viewModel.summarizeCurrentMedia(it) },
                onGenerateSubtitlesWithAi = { viewModel.generateSubtitlesForCurrentMedia(it) },
                onSpeedChange = { viewModel.playbackController.setPlaybackSpeed(it) }
            )
        }

        if (isEqualizerVisible) {
            EqualizerAndQualitySheet(
                eqState = eqState,
                currentQuality = playbackState.audioQuality,
                onSelectPreset = { viewModel.applyEqPreset(it) },
                onBandLevelChange = { idx, mb -> viewModel.setEqBandLevel(idx, mb) },
                onSelectQuality = { viewModel.setAudioQuality(it) },
                onDismiss = { viewModel.closeEqualizer() }
            )
        }
    }
}
