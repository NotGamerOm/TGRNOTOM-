package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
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
import com.example.data.firebase.HubRepository
import com.example.data.firebase.signOutSafely
import com.example.data.model.UiState
import com.example.data.preferences.ThemePreferences
import com.example.ui.screens.AdminScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CommunityScreen
import com.example.ui.screens.FinderScreen
import com.example.ui.screens.GeneratorScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SavedAndCompareScreen
import com.example.ui.theme.FreeFireSensiTheme
import com.example.viewmodel.HubViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

enum class HubTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    HOME("Home", Icons.Rounded.Home, Icons.Outlined.Home, "nav_home"),
    FINDER("Finder", Icons.Rounded.Search, Icons.Outlined.Search, "nav_finder"),
    COMMUNITY("Community", Icons.Rounded.Forum, Icons.Outlined.Forum, "nav_community"),
    SAVED("Saved", Icons.Rounded.Bookmark, Icons.Outlined.BookmarkBorder, "nav_saved"),
    PROFILE("Profile", Icons.Rounded.Person, Icons.Outlined.Person, "nav_profile")
}

sealed interface HubRoute {
    data object Tabs : HubRoute
    data object Generator : HubRoute
    data object Admin : HubRoute
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val themePrefs = ThemePreferences(applicationContext)
        setContent {
            val isDarkMode by themePrefs.isDarkMode.collectAsStateWithLifecycle(initialValue = true)
            val scope = rememberCoroutineScope()
            FreeFireSensiTheme(darkTheme = isDarkMode) {
                AppNavigation(
                    isDarkMode = isDarkMode,
                    onToggleTheme = { enabled ->
                        scope.launch { themePrefs.setDarkMode(enabled) }
                    }
                )
            }
        }
    }
}

@Composable
private fun AppNavigation(
    isDarkMode: Boolean,
    onToggleTheme: (Boolean) -> Unit
) {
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
            AuthenticatedHubShell(
                user = user,
                isDarkMode = isDarkMode,
                onToggleTheme = onToggleTheme
            )
        }
    }
}

@Composable
private fun AuthenticatedHubShell(
    user: FirebaseUser,
    isDarkMode: Boolean,
    onToggleTheme: (Boolean) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: HubViewModel = viewModel(
        key = user.uid,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) { "APPLICATION_KEY missing" }
                val db = FirebaseFirestore.getInstance(app.getString(R.string.firestore_database_id))
                HubViewModel(HubRepository(db), user)
            }
        }
    )

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(viewModel) {
        viewModel.events.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    var currentTab by remember { mutableStateOf(HubTab.HOME) }
    var activeRoute by remember { mutableStateOf<HubRoute>(HubRoute.Tabs) }
    var savedInitialTab by remember { mutableIntStateOf(0) }

    val allDevices by viewModel.allDevices.collectAsStateWithLifecycle()
    val allBrands by viewModel.allBrands.collectAsStateWithLifecycle()
    val filteredDevices by viewModel.filteredDevices.collectAsStateWithLifecycle()
    val selectedBrand by viewModel.selectedBrand.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val generatedProfile by viewModel.generatedProfile.collectAsStateWithLifecycle()
    val appContent by viewModel.appContent.collectAsStateWithLifecycle()
    val savedProfilesState by viewModel.savedProfilesState.collectAsStateWithLifecycle()
    val communityPostsState by viewModel.communityPostsState.collectAsStateWithLifecycle()
    val commentsState by viewModel.activeCommentsState.collectAsStateWithLifecycle()
    val activeCommentPostId by viewModel.activeCommentPostId.collectAsStateWithLifecycle()
    val likedPostIds by viewModel.likedPostIds.collectAsStateWithLifecycle()
    val communityFilter by viewModel.communityPlaystyleFilter.collectAsStateWithLifecycle()
    val mySubmissionsState by viewModel.mySubmissionsState.collectAsStateWithLifecycle()
    val adminSubmissionsState by viewModel.adminSubmissionsState.collectAsStateWithLifecycle()
    val compareSlotA by viewModel.compareSlotA.collectAsStateWithLifecycle()
    val compareSlotB by viewModel.compareSlotB.collectAsStateWithLifecycle()
    val isAdmin by viewModel.isAdmin.collectAsStateWithLifecycle()

    val savedCount = (savedProfilesState as? UiState.Success)?.data?.size ?: 0
    val postsCount = (communityPostsState as? UiState.Success)?.data?.size ?: 0

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            containerColor = MaterialTheme.colorScheme.background,
            bottomBar = {
                if (!useRail && activeRoute == HubRoute.Tabs) {
                    NavigationBar(
                        windowInsets = WindowInsets.navigationBars,
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        HubTab.entries.forEach { tab ->
                            val selected = tab == currentTab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label, maxLines = 1) },
                                modifier = Modifier.testTag(tab.testTag)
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
                if (useRail && activeRoute == HubRoute.Tabs) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                    ) {
                        HubTab.entries.forEach { tab ->
                            val selected = tab == currentTab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    Icon(
                                        if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) },
                                modifier = Modifier.testTag("${tab.testTag}_rail")
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    when (activeRoute) {
                        HubRoute.Generator -> {
                            GeneratorScreen(
                                profile = generatedProfile,
                                onBack = { activeRoute = HubRoute.Tabs },
                                onSelectRam = viewModel::selectRam,
                                onSelectPlaystyle = viewModel::selectPlaystyle,
                                onAdjustValue = viewModel::adjustNumber,
                                onReset = viewModel::resetToSuggested,
                                onCopyFeedback = viewModel::notifyMessage,
                                onSaveProfile = viewModel::saveCurrentProfile,
                                onShareToCommunity = { title, body ->
                                    viewModel.createPost(
                                        title = title,
                                        body = body,
                                        deviceName = generatedProfile.device.fullName,
                                        brand = generatedProfile.device.brand,
                                        ramGb = generatedProfile.ramGb,
                                        playstyle = generatedProfile.playstyle,
                                        numbers = generatedProfile.numbers
                                    )
                                },
                                onPinCompare = { item ->
                                    viewModel.pinForCompare(item)
                                }
                            )
                        }

                        HubRoute.Admin -> {
                            AdminScreen(
                                devices = allDevices,
                                postsState = communityPostsState,
                                submissionsState = adminSubmissionsState,
                                content = appContent,
                                onBack = { activeRoute = HubRoute.Tabs },
                                onSaveDevice = viewModel::saveDeviceAdmin,
                                onDeleteDevice = viewModel::deleteDeviceAdmin,
                                onDeletePost = viewModel::deletePost,
                                onUpdatePost = viewModel::updatePostAdmin,
                                onReviewSubmission = viewModel::reviewSubmission,
                                onUpdateContent = viewModel::updateAppContent
                            )
                        }

                        HubRoute.Tabs -> {
                            when (currentTab) {
                                HubTab.HOME -> HomeScreen(
                                    content = appContent,
                                    totalDevices = allDevices.size,
                                    brands = allBrands,
                                    savedCount = savedCount,
                                    postsCount = postsCount,
                                    activeProfile = generatedProfile,
                                    isDarkMode = isDarkMode,
                                    onToggleTheme = { onToggleTheme(!isDarkMode) },
                                    onStartNow = { activeRoute = HubRoute.Generator },
                                    onSearchPhone = { currentTab = HubTab.FINDER },
                                    onBrandClick = { brand ->
                                        viewModel.selectBrand(brand)
                                        currentTab = HubTab.FINDER
                                    },
                                    onOpenGenerator = { activeRoute = HubRoute.Generator },
                                    onOpenCompare = {
                                        savedInitialTab = 1
                                        currentTab = HubTab.SAVED
                                    }
                                )

                                HubTab.FINDER -> FinderScreen(
                                    devices = filteredDevices,
                                    brands = allBrands,
                                    selectedBrand = selectedBrand,
                                    searchQuery = searchQuery,
                                    onSearchChange = viewModel::setSearchQuery,
                                    onSelectBrand = viewModel::selectBrand,
                                    onGenerateForDevice = { device, ram ->
                                        viewModel.selectDeviceForGenerator(device, ram)
                                        activeRoute = HubRoute.Generator
                                    },
                                    onSubmitMissingDevice = viewModel::submitDevice
                                )

                                HubTab.COMMUNITY -> CommunityScreen(
                                    postsState = communityPostsState,
                                    commentsState = commentsState,
                                    activeCommentPostId = activeCommentPostId,
                                    likedPostIds = likedPostIds,
                                    playstyleFilter = communityFilter,
                                    currentUserId = user.uid,
                                    isAdmin = isAdmin,
                                    defaultGenerated = generatedProfile,
                                    onFilterChange = viewModel::setCommunityFilter,
                                    onToggleLike = viewModel::toggleLike,
                                    onOpenComments = viewModel::openComments,
                                    onAddComment = viewModel::addComment,
                                    onDeleteComment = viewModel::deleteComment,
                                    onDeletePost = viewModel::deletePost,
                                    onCreatePost = viewModel::createPost,
                                    onPinCompare = { item ->
                                        viewModel.pinForCompare(item)
                                    },
                                    onNotify = viewModel::notifyMessage
                                )

                                HubTab.SAVED -> SavedAndCompareScreen(
                                    savedState = savedProfilesState,
                                    slotA = compareSlotA,
                                    slotB = compareSlotB,
                                    initialTab = savedInitialTab,
                                    onToggleFavorite = viewModel::toggleFavorite,
                                    onDeleteSaved = viewModel::deleteSavedProfile,
                                    onLoadIntoGenerator = { saved ->
                                        viewModel.loadSavedProfileIntoGenerator(saved)
                                        activeRoute = HubRoute.Generator
                                    },
                                    onPinCompare = viewModel::pinForCompare,
                                    onClearCompare = viewModel::clearCompare,
                                    onNotify = viewModel::notifyMessage
                                )

                                HubTab.PROFILE -> ProfileScreen(
                                    user = user,
                                    isAdmin = isAdmin,
                                    isDarkMode = isDarkMode,
                                    savedCount = savedCount,
                                    mySubmissionsState = mySubmissionsState,
                                    onToggleTheme = onToggleTheme,
                                    onOpenAdmin = { activeRoute = HubRoute.Admin },
                                    onSignOut = { signOutSafely(credentialManager, scope) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
