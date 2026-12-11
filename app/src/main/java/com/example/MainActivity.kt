package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.Leaderboard
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.PlayArrow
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.GameMode
import com.example.ui.screens.GameScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LeaderboardScreen
import com.example.ui.screens.MissionsScreen
import com.example.ui.screens.SettingsDialog
import com.example.ui.screens.ShopScreen
import com.example.ui.theme.CyberSurface
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonDodgeTheme
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidBlack
import com.example.ui.viewmodel.LobbyTab
import com.example.ui.viewmodel.NeonDodgeViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(VoidBlack.toArgb()),
            navigationBarStyle = SystemBarStyle.dark(VoidBlack.toArgb())
        )
        setContent {
            NeonDodgeTheme {
                NeonDodgeApp()
            }
        }
    }
}

@Composable
fun NeonDodgeApp(
    viewModel: NeonDodgeViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snapshot by viewModel.snapshot.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LifecycleEventEffect(Lifecycle.Event.ON_PAUSE) {
        viewModel.onAppBackgrounded()
    }

    LaunchedEffect(uiState.statusMessage) {
        val msg = uiState.statusMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusMessage()
        }
    }

    if (uiState.isInGame) {
        GameScreen(
            uiState = uiState,
            snapshot = snapshot,
            onStepFrame = viewModel::stepFrame,
            onArenaSizeChanged = viewModel::onArenaSizeChanged,
            onDragDelta = viewModel::onDragDelta,
            onPause = viewModel::pauseGame,
            onResume = viewModel::resumeGame,
            onReplay = { mode, seed, target ->
                viewModel.startRun(mode = mode, customSeed = seed, friendTargetScore = target)
            },
            onShareScoreCard = viewModel::shareScoreCard,
            onExitToLobby = viewModel::exitToLobby
        )
    } else {
        if (uiState.activeTab != LobbyTab.ARENA) {
            BackHandler {
                viewModel.selectTab(LobbyTab.ARENA)
            }
        }

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 700.dp

            Scaffold(
                containerColor = VoidBlack,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                bottomBar = {
                    if (!useRail) {
                        NeonBottomBar(
                            activeTab = uiState.activeTab,
                            onSelectTab = viewModel::selectTab
                        )
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useRail) {
                        NeonNavRail(
                            activeTab = uiState.activeTab,
                            onSelectTab = viewModel::selectTab
                        )
                    }

                    Box(modifier = Modifier.fillMaxSize()) {
                        when (uiState.activeTab) {
                            LobbyTab.ARENA -> HomeScreen(
                                uiState = uiState,
                                onLaunchArcade = { viewModel.startRun(GameMode.ARCADE) },
                                onLaunchDailyChallenge = { viewModel.startRun(GameMode.DAILY_CHALLENGE) },
                                onOpenShop = { viewModel.selectTab(LobbyTab.SHOP) },
                                onOpenSettings = { viewModel.setSettingsVisible(true) }
                            )
                            LobbyTab.SHOP -> ShopScreen(
                                uiState = uiState,
                                onSkinAction = viewModel::purchaseOrEquipSkin
                            )
                            LobbyTab.MISSIONS -> MissionsScreen(
                                uiState = uiState,
                                onClaimMission = viewModel::claimMission,
                                onClaimAchievement = viewModel::claimAchievement
                            )
                            LobbyTab.RANKS -> LeaderboardScreen(
                                uiState = uiState,
                                onLaunchChallengeCode = { code -> viewModel.startFriendChallenge(code) }
                            )
                        }
                    }
                }
            }
        }

        if (uiState.showSettings) {
            SettingsDialog(
                settings = uiState.playerState.settings,
                onSave = viewModel::updateSettings,
                onDismiss = { viewModel.setSettingsVisible(false) }
            )
        }
    }
}

@Composable
private fun NeonBottomBar(
    activeTab: LobbyTab,
    onSelectTab: (LobbyTab) -> Unit
) {
    NavigationBar(
        containerColor = CyberSurface,
        contentColor = NeonCyan
    ) {
        val items = listOf(
            Triple(LobbyTab.ARENA, R.string.nav_play, Icons.Filled.PlayArrow to Icons.Outlined.PlayArrow),
            Triple(LobbyTab.SHOP, R.string.nav_shop, Icons.Filled.Palette to Icons.Outlined.Palette),
            Triple(LobbyTab.MISSIONS, R.string.nav_missions, Icons.Filled.Flag to Icons.Outlined.Flag),
            Triple(LobbyTab.RANKS, R.string.nav_ranks, Icons.Filled.Leaderboard to Icons.Outlined.Leaderboard)
        )
        items.forEach { (tab, labelRes, icons) ->
            val selected = activeTab == tab
            NavigationBarItem(
                selected = selected,
                onClick = { onSelectTab(tab) },
                icon = {
                    Icon(
                        imageVector = if (selected) icons.first else icons.second,
                        contentDescription = stringResource(labelRes)
                    )
                },
                label = {
                    Text(
                        text = stringResource(labelRes),
                        style = MaterialTheme.typography.labelSmall
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = VoidBlack,
                    selectedTextColor = NeonCyan,
                    indicatorColor = NeonCyan,
                    unselectedIconColor = TextSecondary,
                    unselectedTextColor = TextSecondary
                ),
                modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
            )
        }
    }
}

@Composable
private fun NeonNavRail(
    activeTab: LobbyTab,
    onSelectTab: (LobbyTab) -> Unit
) {
    NavigationRail(
        containerColor = CyberSurface,
        contentColor = NeonCyan,
        modifier = Modifier.fillMaxHeight()
    ) {
        val items = listOf(
            Triple(LobbyTab.ARENA, R.string.nav_play, Icons.Filled.PlayArrow to Icons.Outlined.PlayArrow),
            Triple(LobbyTab.SHOP, R.string.nav_shop, Icons.Filled.Palette to Icons.Outlined.Palette),
            Triple(LobbyTab.MISSIONS, R.string.nav_missions, Icons.Filled.Flag to Icons.Outlined.Flag),
            Triple(LobbyTab.RANKS, R.string.nav_ranks, Icons.Filled.Leaderboard to Icons.Outlined.Leaderboard)
        )
        items.forEach { (tab, labelRes, icons) ->
            val selected = activeTab == tab
            NavigationRailItem(
                selected = selected,
                onClick = { onSelectTab(tab) },
                icon = {
                    Icon(
                        imageVector = if (selected) icons.first else icons.second,
                        contentDescription = stringResource(labelRes)
                    )
                },
                label = {
                    Text(
                        text = stringResource(labelRes),
                        style = MaterialTheme.typography.labelSmall
                    )
                },
                colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = VoidBlack,
                    selectedTextColor = NeonCyan,
                    indicatorColor = NeonCyan,
                    unselectedIconColor = TextSecondary,
                    unselectedTextColor = TextSecondary
                ),
                modifier = Modifier.testTag("rail_tab_${tab.name.lowercase()}")
            )
        }
    }
}
