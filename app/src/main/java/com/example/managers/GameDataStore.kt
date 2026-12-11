package com.example.managers

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.GameMode
import com.example.model.GameSettings
import com.example.model.LeaderboardEntry
import com.example.model.MissionType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.neonDodgeDataStore: DataStore<Preferences> by preferencesDataStore(name = "neon_dodge_prefs")

data class PersistedPlayerState(
    val coins: Int = 50,
    val bestScore: Int = 0,
    val previousScore: Int = 0,
    val totalRuns: Int = 0,
    val totalDodged: Int = 0,
    val totalNearMisses: Int = 0,
    val unlockedSkins: Set<String> = setOf("cyan_pulse"),
    val equippedSkinId: String = "cyan_pulse",
    val settings: GameSettings = GameSettings(),
    val missionDayKey: String = "",
    val missionProgress: Map<String, Int> = emptyMap(),
    val missionClaimed: Set<String> = emptySet(),
    val dailyBestToday: Int = 0,
    val dailyCompletedToday: Boolean = false,
    val achievementsClaimed: Set<String> = emptySet(),
    val playerRuns: List<LeaderboardEntry> = emptyList()
)

class GameDataStore(private val context: Context) {

    private object Keys {
        val COINS = intPreferencesKey("coins")
        val BEST_SCORE = intPreferencesKey("best_score")
        val PREVIOUS_SCORE = intPreferencesKey("previous_score")
        val TOTAL_RUNS = intPreferencesKey("total_runs")
        val TOTAL_DODGED = intPreferencesKey("total_dodged")
        val TOTAL_NEAR_MISSES = intPreferencesKey("total_near_misses")
        val UNLOCKED_SKINS = stringSetPreferencesKey("unlocked_skins")
        val EQUIPPED_SKIN = stringPreferencesKey("equipped_skin")
        val MUSIC_ENABLED = booleanPreferencesKey("music_enabled")
        val SFX_ENABLED = booleanPreferencesKey("sfx_enabled")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val SENSITIVITY = floatPreferencesKey("sensitivity")
        val CALLSIGN = stringPreferencesKey("player_callsign")
        val MISSION_DAY = stringPreferencesKey("mission_day")
        val MISSION_PROGRESS_JSON = stringPreferencesKey("mission_progress_json")
        val MISSION_CLAIMED = stringSetPreferencesKey("mission_claimed")
        val DAILY_BEST_TODAY = intPreferencesKey("daily_best_today")
        val DAILY_COMPLETED_TODAY = booleanPreferencesKey("daily_completed_today")
        val ACHIEVEMENTS_CLAIMED = stringSetPreferencesKey("achievements_claimed")
        val LEADERBOARD_JSON = stringPreferencesKey("leaderboard_json")
    }

    val stateFlow: Flow<PersistedPlayerState> = context.neonDodgeDataStore.data.map { prefs ->
        val today = MissionManager.todayKey()
        val storedDay = prefs[Keys.MISSION_DAY] ?: today
        val isSameDay = storedDay == today

        PersistedPlayerState(
            coins = prefs[Keys.COINS] ?: 50,
            bestScore = prefs[Keys.BEST_SCORE] ?: 0,
            previousScore = prefs[Keys.PREVIOUS_SCORE] ?: 0,
            totalRuns = prefs[Keys.TOTAL_RUNS] ?: 0,
            totalDodged = prefs[Keys.TOTAL_DODGED] ?: 0,
            totalNearMisses = prefs[Keys.TOTAL_NEAR_MISSES] ?: 0,
            unlockedSkins = prefs[Keys.UNLOCKED_SKINS] ?: setOf("cyan_pulse"),
            equippedSkinId = prefs[Keys.EQUIPPED_SKIN] ?: "cyan_pulse",
            settings = GameSettings(
                musicEnabled = prefs[Keys.MUSIC_ENABLED] ?: true,
                sfxEnabled = prefs[Keys.SFX_ENABLED] ?: true,
                hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
                sensitivity = prefs[Keys.SENSITIVITY] ?: 1.15f,
                playerCallsign = prefs[Keys.CALLSIGN] ?: "CYBER_01"
            ),
            missionDayKey = today,
            missionProgress = if (isSameDay) decodeProgressMap(prefs[Keys.MISSION_PROGRESS_JSON]) else emptyMap(),
            missionClaimed = if (isSameDay) (prefs[Keys.MISSION_CLAIMED] ?: emptySet()) else emptySet(),
            dailyBestToday = if (isSameDay) (prefs[Keys.DAILY_BEST_TODAY] ?: 0) else 0,
            dailyCompletedToday = if (isSameDay) (prefs[Keys.DAILY_COMPLETED_TODAY] ?: false) else false,
            achievementsClaimed = prefs[Keys.ACHIEVEMENTS_CLAIMED] ?: emptySet(),
            playerRuns = decodeLeaderboard(prefs[Keys.LEADERBOARD_JSON])
        )
    }

    suspend fun recordRunResult(
        score: Int,
        coinsEarned: Int,
        obstaclesDodged: Int,
        nearMisses: Int,
        collectedInRun: Int,
        mode: GameMode,
        skinId: String
    ) {
        val today = MissionManager.todayKey()
        context.neonDodgeDataStore.edit { prefs ->
            val currentBest = prefs[Keys.BEST_SCORE] ?: 0
            val currentCoins = prefs[Keys.COINS] ?: 50
            val currentRuns = prefs[Keys.TOTAL_RUNS] ?: 0
            val currentDodged = prefs[Keys.TOTAL_DODGED] ?: 0
            val currentNear = prefs[Keys.TOTAL_NEAR_MISSES] ?: 0
            val callsign = prefs[Keys.CALLSIGN] ?: "CYBER_01"

            prefs[Keys.PREVIOUS_SCORE] = score
            if (score > currentBest) prefs[Keys.BEST_SCORE] = score
            prefs[Keys.COINS] = currentCoins + coinsEarned
            prefs[Keys.TOTAL_RUNS] = currentRuns + 1
            prefs[Keys.TOTAL_DODGED] = currentDodged + obstaclesDodged
            prefs[Keys.TOTAL_NEAR_MISSES] = currentNear + nearMisses

            val storedDay = prefs[Keys.MISSION_DAY] ?: ""
            val progressMap = if (storedDay == today) {
                decodeProgressMap(prefs[Keys.MISSION_PROGRESS_JSON]).toMutableMap()
            } else {
                prefs[Keys.MISSION_CLAIMED] = emptySet()
                prefs[Keys.DAILY_BEST_TODAY] = 0
                prefs[Keys.DAILY_COMPLETED_TODAY] = false
                mutableMapOf()
            }
            prefs[Keys.MISSION_DAY] = today

            val currentDailyBest = prefs[Keys.DAILY_BEST_TODAY] ?: 0
            if (mode == GameMode.DAILY_CHALLENGE) {
                if (score > currentDailyBest) prefs[Keys.DAILY_BEST_TODAY] = score
                val challenge = MissionManager.buildDailyChallenge(today, currentDailyBest, prefs[Keys.DAILY_COMPLETED_TODAY] ?: false)
                if (score >= challenge.targetScore) {
                    prefs[Keys.DAILY_COMPLETED_TODAY] = true
                }
            }

            // Update mission progress
            val missions = MissionManager.createMissionsForDay(today, progressMap, emptySet())
            for (m in missions) {
                val prev = progressMap[m.id] ?: 0
                val updated = when (m.type) {
                    MissionType.DODGE_OBSTACLES -> prev + obstaclesDodged
                    MissionType.COLLECT_COINS -> prev + collectedInRun
                    MissionType.SCORE_IN_RUN -> maxOf(prev, score)
                    MissionType.NEAR_MISSES -> prev + nearMisses
                    MissionType.PLAY_RUNS -> prev + 1
                }
                progressMap[m.id] = updated
            }
            prefs[Keys.MISSION_PROGRESS_JSON] = encodeProgressMap(progressMap)

            // Record run into local leaderboard top 20
            val existingRuns = decodeLeaderboard(prefs[Keys.LEADERBOARD_JSON]).toMutableList()
            existingRuns.add(
                LeaderboardEntry(
                    id = "run_${System.currentTimeMillis()}",
                    callsign = callsign,
                    score = score,
                    skinId = skinId,
                    isPlayer = true,
                    isDailyChallenge = mode == GameMode.DAILY_CHALLENGE,
                    timestampMillis = System.currentTimeMillis()
                )
            )
            val top20 = existingRuns.sortedByDescending { it.score }.take(20)
            prefs[Keys.LEADERBOARD_JSON] = encodeLeaderboard(top20)
        }
    }

    suspend fun unlockAndEquipSkin(skinId: String, newCoinBalance: Int) {
        context.neonDodgeDataStore.edit { prefs ->
            val owned = (prefs[Keys.UNLOCKED_SKINS] ?: setOf("cyan_pulse")).toMutableSet()
            owned.add(skinId)
            prefs[Keys.UNLOCKED_SKINS] = owned
            prefs[Keys.EQUIPPED_SKIN] = skinId
            prefs[Keys.COINS] = newCoinBalance.coerceAtLeast(0)
        }
    }

    suspend fun equipSkin(skinId: String) {
        context.neonDodgeDataStore.edit { prefs ->
            val owned = prefs[Keys.UNLOCKED_SKINS] ?: setOf("cyan_pulse")
            if (skinId in owned) {
                prefs[Keys.EQUIPPED_SKIN] = skinId
            }
        }
    }

    suspend fun claimMission(missionId: String, rewardCoins: Int) {
        val today = MissionManager.todayKey()
        context.neonDodgeDataStore.edit { prefs ->
            if ((prefs[Keys.MISSION_DAY] ?: today) != today) return@edit
            val claimed = (prefs[Keys.MISSION_CLAIMED] ?: emptySet()).toMutableSet()
            if (missionId !in claimed) {
                claimed.add(missionId)
                prefs[Keys.MISSION_CLAIMED] = claimed
                prefs[Keys.COINS] = (prefs[Keys.COINS] ?: 50) + rewardCoins
            }
        }
    }

    suspend fun claimAchievement(achievementId: String, rewardCoins: Int) {
        context.neonDodgeDataStore.edit { prefs ->
            val claimed = (prefs[Keys.ACHIEVEMENTS_CLAIMED] ?: emptySet()).toMutableSet()
            if (achievementId !in claimed) {
                claimed.add(achievementId)
                prefs[Keys.ACHIEVEMENTS_CLAIMED] = claimed
                prefs[Keys.COINS] = (prefs[Keys.COINS] ?: 50) + rewardCoins
            }
        }
    }

    suspend fun updateSettings(settings: GameSettings) {
        context.neonDodgeDataStore.edit { prefs ->
            prefs[Keys.MUSIC_ENABLED] = settings.musicEnabled
            prefs[Keys.SFX_ENABLED] = settings.sfxEnabled
            prefs[Keys.HAPTICS_ENABLED] = settings.hapticsEnabled
            prefs[Keys.SENSITIVITY] = settings.sensitivity.coerceIn(0.6f, 2.0f)
            val cleanCallsign = settings.playerCallsign
                .uppercase()
                .filter { it.isLetterOrDigit() || it == '_' }
                .take(12)
                .ifEmpty { "CYBER_01" }
            prefs[Keys.CALLSIGN] = cleanCallsign
        }
    }

    private fun encodeProgressMap(map: Map<String, Int>): String {
        val obj = JSONObject()
        map.forEach { (k, v) -> obj.put(k, v) }
        return obj.toString()
    }

    private fun decodeProgressMap(raw: String?): Map<String, Int> {
        if (raw.isNullOrBlank()) return emptyMap()
        return runCatching {
            val obj = JSONObject(raw)
            buildMap {
                val keys = obj.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    put(key, obj.optInt(key, 0))
                }
            }
        }.getOrDefault(emptyMap())
    }

    private fun encodeLeaderboard(list: List<LeaderboardEntry>): String {
        val arr = JSONArray()
        for (item in list) {
            arr.put(
                JSONObject().apply {
                    put("id", item.id)
                    put("callsign", item.callsign)
                    put("score", item.score)
                    put("skinId", item.skinId)
                    put("isDailyChallenge", item.isDailyChallenge)
                    put("timestampMillis", item.timestampMillis)
                }
            )
        }
        return arr.toString()
    }

    private fun decodeLeaderboard(raw: String?): List<LeaderboardEntry> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    add(
                        LeaderboardEntry(
                            id = o.optString("id", "r_$i"),
                            callsign = o.optString("callsign", "CYBER_01"),
                            score = o.optInt("score", 0),
                            skinId = o.optString("skinId", "cyan_pulse"),
                            isPlayer = true,
                            isDailyChallenge = o.optBoolean("isDailyChallenge", false),
                            timestampMillis = o.optLong("timestampMillis", 0L)
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }
}
