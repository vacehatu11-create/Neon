package com.example.engine

import com.example.model.CoinPickup
import com.example.model.Obstacle
import com.example.model.Player
import kotlin.math.sqrt

object CollisionManager {

    fun checkPlayerObstacleCollision(
        player: Player,
        obstacle: Obstacle,
        hitScale: Float = 0.84f
    ): Boolean {
        val effectiveRadius = player.radius * hitScale
        val closestX = player.x.coerceIn(obstacle.x, obstacle.x + obstacle.width)
        val closestY = player.y.coerceIn(obstacle.y, obstacle.y + obstacle.height)
        val dx = player.x - closestX
        val dy = player.y - closestY
        return (dx * dx + dy * dy) <= (effectiveRadius * effectiveRadius)
    }

    fun checkNearMiss(
        player: Player,
        obstacle: Obstacle,
        grazePadding: Float = 0.042f
    ): Boolean {
        if (obstacle.grazed) return false
        val outerRadius = player.radius + grazePadding
        val closestX = player.x.coerceIn(obstacle.x, obstacle.x + obstacle.width)
        val closestY = player.y.coerceIn(obstacle.y, obstacle.y + obstacle.height)
        val dx = player.x - closestX
        val dy = player.y - closestY
        val distSq = dx * dx + dy * dy
        val innerRadius = player.radius * 0.84f
        return distSq > (innerRadius * innerRadius) && distSq <= (outerRadius * outerRadius)
    }

    fun checkPlayerCoinCollision(
        player: Player,
        coin: CoinPickup,
        pickupBoost: Float = 1.25f
    ): Boolean {
        if (coin.collected) return false
        val combined = (player.radius + coin.radius) * pickupBoost
        val dx = player.x - coin.x
        val dy = player.y - coin.y
        return sqrt(dx * dx + dy * dy) <= combined
    }
}
