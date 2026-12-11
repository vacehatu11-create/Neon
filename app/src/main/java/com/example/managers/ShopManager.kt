package com.example.managers

import com.example.model.NeonSkin

sealed class PurchaseResult {
    data class Success(val skin: NeonSkin, val remainingCoins: Int) : PurchaseResult()
    data class InsufficientFunds(val missingCoins: Int) : PurchaseResult()
    data object AlreadyOwned : PurchaseResult()
}

object ShopManager {
    fun purchaseSkin(
        skin: NeonSkin,
        currentCoins: Int,
        ownedSkins: Set<String>
    ): PurchaseResult {
        if (skin.id in ownedSkins) return PurchaseResult.AlreadyOwned
        if (currentCoins < skin.price) {
            return PurchaseResult.InsufficientFunds(skin.price - currentCoins)
        }
        return PurchaseResult.Success(skin, currentCoins - skin.price)
    }
}
