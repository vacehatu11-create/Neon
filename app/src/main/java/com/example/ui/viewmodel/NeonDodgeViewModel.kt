package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.engine.EnginePhase
import com.example.engine.GameEngine
import com.example.engine.GameSnapshot
import com.example.managers.AchievementManager
import com.example.managers.AchievementStats
import com.example.managers.CoinManager
import com.example.managers.GameDataStore
import com.example.managers.MissionManager
import com.example.managers.PersistedPlayerState
import com.example.managers.PurchaseResult
import com.example.managers.ScoreCardSharer
import com.example.managers.ScoreManager
import com.example.managers.SettingsManager
import com.example.managers.ShopManager
import com.example.managers.SkinManager
import com.example.managers.SoundManager
import com.example.model.Achievement
import com.example.model.DailyChallengeInfo
import com.example.model.DailyMission
import com.example.model.GameMode
import com.example.model.GameSettings
import com.example.model.LeaderboardEntry
import com.example.model.NeonSkin
import com.example.model.RunSummary
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class LobbyTab {
    ARENA,
    SHOP,
    MISSIONS,
    RANKS
}

data class NeonDodgeUiState(
    val isInGame: Boolean = false,
    val activeTab: LobbyTab = LobbyTab.ARENA,
    val showSettings: Boolean = false,
    val playerState: PersistedPlayerState = PersistedPlayerState(),
    val equippedSkin: NeonSkin = SkinManager.allSkins.first(),
    val dailyChallenge: DailyChallengeInfo = MissionManager.buildDailyChallenge(MissionManager.todayKey(), 0, false),
    val dailyMissions: List<DailyMission> = emptyList(),
    val achievements: List<Achievement> = emptyList(),
    val leaderboard: List<LeaderboardEntry> = emptyList(),
    val lastRunSummary: RunSummary? = null,
    val statusMessage: String? = null
)

class NeonDodgeViewModel(application: Application) : AndroidViewModel(application) {

    private val dataStore = GameDataStore(application)
    private val soundManager = SoundManager(application)
    val engine = GameEngine()

    private val _snapshot = MutableStateFlow(GameSnapshot())
    val snapshot: StateFlow<GameSnapshot> = _snapshot.asStateFlow()

    private val _isInGame = MutableStateFlow(false)
    private val _activeTab = MutableStateFlow(LobbyTab.ARENA)
    private val _showSettings = MutableStateFlow(false)
    private val _lastRunSummary = MutableStateFlow<RunSummary?>(null)
    private val _statusMessage = MutableStateFlow<String?>(null)

    private var currentArenaHeight = 1.85f
    private var runFinalized = false

    val uiState: StateFlow<NeonDodgeUiState> = combine(
        dataStore.stateFlow,
        _isInGame,
        _activeTab,
        _showSettings,
        _lastRunSummary,
        _statusMessage
    ) { values ->
        val persisted = values[0] as PersistedPlayerState
        val inGame = values[1] as Boolean
        val tab = values[2] as LobbyTab
        val settingsOpen = values[3] as Boolean
        val summary = values[4] as RunSummary?
        val status = values[5] as String?

        soundManager.updatePreferences(
            music = persisted.settings.musicEnabled,
            sfx = persisted.settings.sfxEnabled,
            haptics = persisted.settings.hapticsEnabled
        )

        val equipped = SkinManager.getSkinById(persisted.equippedSkinId)
        val dayKey = persisted.missionDayKey.ifEmpty { MissionManager.todayKey() }
        val dailyChallenge = MissionManager.buildDailyChallenge(
            dayKey = dayKey,
            bestScoreToday = persisted.dailyBestToday,
            completed = persisted.dailyCompletedToday
        )
        val missions = MissionManager.createMissionsForDay(
            dayKey = dayKey,
            progressMap = persisted.missionProgress,
            claimedSet = persisted.missionClaimed
        )
        val achievements = AchievementManager.buildAchievements(
            stats = AchievementStats(
                bestScore = persisted.bestScore,
                totalDodged = persisted.totalDodged,
                totalNearMisses = persisted.totalNearMisses,
                totalRuns = persisted.totalRuns,
                unlockedSkinsCount = persisted.unlockedSkins.size
            ),
            claimedIds = persisted.achievementsClaimed
        )
        val leaderboard = SettingsManager.buildCombinedLeaderboard(
            playerRuns = persisted.playerRuns,
            playerBest = persisted.bestScore,
            callsign = persisted.settings.playerCallsign,
            equippedSkinId = persisted.equippedSkinId
        )

        NeonDodgeUiState(
            isInGame = inGame,
            activeTab = tab,
            showSettings = settingsOpen,
            playerState = persisted,
            equippedSkin = equipped,
            dailyChallenge = dailyChallenge,
            dailyMissions = missions,
            achievements = achievements,
            leaderboard = leaderboard,
            lastRunSummary = summary,
            statusMessage = status
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = NeonDodgeUiState()
    )

    fun selectTab(tab: LobbyTab) {
        _activeTab.value = tab
    }

    fun setSettingsVisible(visible: Boolean) {
        _showSettings.value = visible
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun startRun(
        mode: GameMode = GameMode.ARCADE,
        customSeed: Long? = null,
        friendTargetScore: Int? = null
    ) {
        val state = uiState.value
        val seed = when (mode) {
            GameMode.DAILY_CHALLENGE -> state.dailyChallenge.seed
            GameMode.FRIEND_CHALLENGE -> customSeed ?: System.currentTimeMillis()
            GameMode.ARCADE -> System.currentTimeMillis()
        }
        runFinalized = false
        _lastRunSummary.value = null
        engine.startRun(
            mode = mode,
            seed = seed,
            skin = state.equippedSkin,
            arenaHeight = currentArenaHeight,
            friendTargetScore = friendTargetScore
        )
        _snapshot.value = engine.snapshot
        _isInGame.value = true
        soundManager.startMusicIfEnabled()
    }

    fun startFriendChallenge(code: String): Boolean {
        val parsed = ScoreManager.decodeChallengeCode(code)
        if (parsed == null) {
            _statusMessage.value = "Invalid challenge code. Format: ND-SEED-SCORE-NAME-CHK"
            return false
        }
        startRun(
            mode = GameMode.FRIEND_CHALLENGE,
            customSeed = parsed.seed,
            friendTargetScore = parsed.targetScore
        )
        return true
    }

    fun onArenaSizeChanged(aspectHeight: Float) {
        currentArenaHeight = aspectHeight
        engine.updateArenaHeight(aspectHeight)
        _snapshot.value = engine.snapshot
    }

    fun onDragDelta(dx: Float, dy: Float) {
        engine.movePlayerBy(dx, dy)
    }

    fun stepFrame(dtSeconds: Float) {
        val skin = uiState.value.equippedSkin
        val events = engine.step(dtSeconds, skin)
        val snap = engine.snapshot
        _snapshot.value = snap

        if (events.coinPickedUp) {
            soundManager.playCoinPickup()
        } else if (events.nearMissCount > 0) {
            soundManager.playNearMiss()
        } else if (events.scoredCount > 0) {
            soundManager.playScoreTick()
        }

        if (events.crashed) {
            soundManager.playCrash()
            soundManager.stopMusic()
        }

        if (snap.phase == EnginePhase.GAME_OVER && !runFinalized) {
            runFinalized = true
            finalizeRun(snap)
        }
    }

    private fun finalizeRun(snap: GameSnapshot) {
        val persisted = uiState.value.playerState
        val dailyInfo = uiState.value.dailyChallenge
        val completedDailyNow = snap.mode == GameMode.DAILY_CHALLENGE &&
            !dailyInfo.completed &&
            snap.score >= dailyInfo.targetScore

        val totalCoins = CoinManager.calculateTotalRunCoins(
            collectedInRun = snap.runCoins,
            score = snap.score,
            mode = snap.mode,
            dailyBonusCompletedNow = completedDailyNow
        )

        val previousBest = persisted.bestScore
        val isNewRecord = snap.score > previousBest && snap.score > 0
        val challengeCode = ScoreManager.encodeChallengeCode(
            seed = snap.runSeed,
            score = snap.score,
            callsign = persisted.settings.playerCallsign
        )

        _lastRunSummary.value = RunSummary(
            score = snap.score,
            previousBest = previousBest,
            isNewRecord = isNewRecord,
            coinsEarned = totalCoins,
            obstaclesDodged = snap.obstaclesDodged,
            nearMisses = snap.nearMisses,
            maxSpeedMultiplier = snap.speedMultiplier,
            mode = snap.mode,
            runSeed = snap.runSeed,
            challengeCode = challengeCode,
            friendTargetScore = snap.friendTargetScore
        )

        viewModelScope.launch {
            dataStore.recordRunResult(
                score = snap.score,
                coinsEarned = totalCoins,
                obstaclesDodged = snap.obstaclesDodged,
                nearMisses = snap.nearMisses,
                collectedInRun = snap.runCoins,
                mode = snap.mode,
                skinId = persisted.equippedSkinId
            )
        }
    }

    fun pauseGame() {
        engine.pause()
        _snapshot.value = engine.snapshot
        soundManager.stopMusic()
    }

    fun resumeGame() {
        engine.resume()
        _snapshot.value = engine.snapshot
        soundManager.startMusicIfEnabled()
    }

    fun exitToLobby() {
        soundManager.stopMusic()
        engine.resetToIdle()
        _snapshot.value = engine.snapshot
        _isInGame.value = false
    }

    fun onAppBackgrounded() {
        if (_isInGame.value && engine.snapshot.phase == EnginePhase.RUNNING) {
            pauseGame()
        } else {
            soundManager.stopMusic()
        }
    }

    fun purchaseOrEquipSkin(skin: NeonSkin) {
        val state = uiState.value.playerState
        if (skin.id in state.unlockedSkins) {
            viewModelScope.launch {
                dataStore.equipSkin(skin.id)
                soundManager.playScoreTick()
            }
            return
        }
        when (val result = ShopManager.purchaseSkin(skin, state.coins, state.unlockedSkins)) {
            is PurchaseResult.Success -> {
                viewModelScope.launch {
                    dataStore.unlockAndEquipSkin(skin.id, result.remainingCoins)
                    soundManager.playPurchase()
                    _statusMessage.value = "${skin.name} unlocked and equipped!"
                }
            }
            is PurchaseResult.InsufficientFunds -> {
                _statusMessage.value = "Need ${result.missingCoins} more coins to unlock ${skin.name}"
            }
            PurchaseResult.AlreadyOwned -> {
                viewModelScope.launch { dataStore.equipSkin(skin.id) }
            }
        }
    }

    fun claimMission(mission: DailyMission) {
        if (!mission.isCompleted || mission.claimed) return
        viewModelScope.launch {
            dataStore.claimMission(mission.id, mission.rewardCoins)
            soundManager.playPurchase()
            _statusMessage.value = "+${mission.rewardCoins} coins claimed!"
        }
    }

    fun claimAchievement(achievement: Achievement) {
        if (!achievement.unlocked || achievement.claimed) return
        viewModelScope.launch {
            dataStore.claimAchievement(achievement.id, achievement.rewardCoins)
            soundManager.playPurchase()
            _statusMessage.value = "+${achievement.rewardCoins} achievement bonus!"
        }
    }

    fun updateSettings(settings: GameSettings) {
        viewModelScope.launch {
            dataStore.updateSettings(settings)
        }
    }

    fun shareScoreCard(context: Context) {
        val summary = _lastRunSummary.value ?: return
        val state = uiState.value
        runCatching {
            ScoreCardSharer.shareRunScoreCard(
                context = context,
                summary = summary,
                callsign = state.playerState.settings.playerCallsign,
                skin = state.equippedSkin
            )
        }.onFailure {
            _statusMessage.value = "Unable to launch share sheet on this device"
        }
    }

    override fun onCleared() {
        soundManager.release()
        super.onCleared()
    }
}
