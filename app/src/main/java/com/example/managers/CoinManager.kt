package com.example.managers

import com.example.model.GameMode

object CoinManager {
    fun calculateTotalRunCoins(
        collectedInRun: Int,
        score: Int,
        mode: GameMode,
        dailyBonusCompletedNow: Boolean
    ): Int {
        val scoreBonus = score / 15
        val base = collectedInRun + scoreBonus
        val modeBonus = if (mode == GameMode.DAILY_CHALLENGE && dailyBonusCompletedNow) 120 else 0
        return (base + modeBonus).coerceAtLeast(if (score >= 5) 1 else 0)
    }
}
