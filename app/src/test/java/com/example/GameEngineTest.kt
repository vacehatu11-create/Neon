package com.example

import com.example.engine.CollisionManager
import com.example.engine.EnginePhase
import com.example.engine.GameEngine
import com.example.managers.PurchaseResult
import com.example.managers.ScoreManager
import com.example.managers.ShopManager
import com.example.managers.SkinManager
import com.example.model.CoinPickup
import com.example.model.GameMode
import com.example.model.Obstacle
import com.example.model.Player
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GameEngineTest {

    @Test
    fun `collision manager detects direct hit and misses cleanly`() {
        val player = Player(x = 0.5f, y = 0.8f, radius = 0.036f)
        val hittingObstacle = Obstacle(
            id = 1L,
            x = 0.45f,
            y = 0.78f,
            width = 0.10f,
            height = 0.032f,
            speed = 0.5f
        )
        val farObstacle = Obstacle(
            id = 2L,
            x = 0.05f,
            y = 0.2f,
            width = 0.10f,
            height = 0.032f,
            speed = 0.5f
        )
        assertTrue(CollisionManager.checkPlayerObstacleCollision(player, hittingObstacle))
        assertFalse(CollisionManager.checkPlayerObstacleCollision(player, farObstacle))
    }

    @Test
    fun `collision manager detects near miss graze and coin pickup`() {
        val player = Player(x = 0.5f, y = 0.8f, radius = 0.036f)
        // Obstacle edge is 0.038f away from player center (outside inner 0.03024f, within 0.078f graze)
        val nearObstacle = Obstacle(
            id = 1L,
            x = 0.538f,
            y = 0.79f,
            width = 0.1f,
            height = 0.03f,
            speed = 0.5f
        )
        assertFalse(CollisionManager.checkPlayerObstacleCollision(player, nearObstacle))
        assertTrue(CollisionManager.checkNearMiss(player, nearObstacle))

        val coin = CoinPickup(id = 3L, x = 0.52f, y = 0.80f, speed = 0.4f)
        assertTrue(CollisionManager.checkPlayerCoinCollision(player, coin))
    }

    @Test
    fun `game engine spawns obstacles and ramps speed over time`() {
        val engine = GameEngine()
        val skin = SkinManager.allSkins.first()
        engine.startRun(
            mode = GameMode.ARCADE,
            seed = 123456L,
            skin = skin,
            arenaHeight = 1.85f
        )
        assertEquals(EnginePhase.RUNNING, engine.snapshot.phase)

        // Simulate 4 seconds at ~60 FPS
        repeat(240) {
            engine.step(1f / 60f, skin)
        }
        assertTrue(engine.snapshot.speedMultiplier > 1.0f)
        assertTrue(engine.snapshot.obstacles.isNotEmpty() || engine.snapshot.obstaclesDodged > 0)
        assertTrue(engine.snapshot.score > 0)
    }

    @Test
    fun `skin catalog has at least 10 skins and shop validates coins`() {
        assertTrue(SkinManager.allSkins.size >= 10)
        val paidSkin = SkinManager.allSkins[1]
        val owned = setOf("cyan_pulse")

        val denied = ShopManager.purchaseSkin(paidSkin, currentCoins = 5, ownedSkins = owned)
        assertTrue(denied is PurchaseResult.InsufficientFunds)

        val success = ShopManager.purchaseSkin(paidSkin, currentCoins = paidSkin.price + 20, ownedSkins = owned)
        assertTrue(success is PurchaseResult.Success)
        assertEquals(20, (success as PurchaseResult.Success).remainingCoins)
    }

    @Test
    fun `challenge code round trip validates checksum`() {
        val code = ScoreManager.encodeChallengeCode(seed = 551234L, score = 88, callsign = "CYBER_01")
        val decoded = ScoreManager.decodeChallengeCode(code)
        assertNotNull(decoded)
        assertEquals(551234L, decoded?.seed)
        assertEquals(88, decoded?.targetScore)
        assertEquals("CYBER_01", decoded?.challengerName)

        assertNull(ScoreManager.decodeChallengeCode("ND-551234-999-CYBER_01-0"))
    }
}
