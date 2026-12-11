package com.example.engine

import androidx.compose.ui.graphics.Color
import com.example.model.CoinPickup
import com.example.model.FloatingText
import com.example.model.GameMode
import com.example.model.NeonSkin
import com.example.model.Obstacle
import com.example.model.ObstaclePattern
import com.example.model.Particle
import com.example.model.Player
import com.example.model.TrailPoint
import com.example.ui.theme.NeonCrimson
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonGold
import com.example.ui.theme.NeonMagenta
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

enum class EnginePhase {
    IDLE,
    RUNNING,
    PAUSED,
    CRASH_ANIMATING,
    GAME_OVER
}

data class GameEventFlags(
    val scoredCount: Int = 0,
    val coinPickedUp: Boolean = false,
    val nearMissCount: Int = 0,
    val crashed: Boolean = false
)

data class GameSnapshot(
    val phase: EnginePhase = EnginePhase.IDLE,
    val player: Player = Player(),
    val obstacles: List<Obstacle> = emptyList(),
    val coins: List<CoinPickup> = emptyList(),
    val particles: List<Particle> = emptyList(),
    val floatingTexts: List<FloatingText> = emptyList(),
    val score: Int = 0,
    val runCoins: Int = 0,
    val obstaclesDodged: Int = 0,
    val nearMisses: Int = 0,
    val speedMultiplier: Float = 1.0f,
    val arenaHeight: Float = 1.85f,
    val screenShake: Float = 0f,
    val gridScroll: Float = 0f,
    val elapsedSeconds: Float = 0f,
    val mode: GameMode = GameMode.ARCADE,
    val runSeed: Long = 0L,
    val friendTargetScore: Int? = null
)

class GameEngine {
    var snapshot = GameSnapshot()
        private set

    private var random = Random(System.currentTimeMillis())
    private var nextEntityId = 1L
    private var spawnTimer = 0f
    private var coinSpawnTimer = 1.1f
    private var trailTimer = 0f
    private var survivalAccumulator = 0f
    private var crashTimer = 0f
    private var zigZagLeft = true
    private var equippedSkinColor: Color = NeonCyan
    private var equippedSecondaryColor: Color = NeonMagenta

    fun startRun(
        mode: GameMode,
        seed: Long,
        skin: NeonSkin,
        arenaHeight: Float,
        friendTargetScore: Int? = null
    ) {
        random = Random(seed)
        nextEntityId = 1L
        spawnTimer = 0.25f
        coinSpawnTimer = 0.9f
        trailTimer = 0f
        survivalAccumulator = 0f
        crashTimer = 0f
        zigZagLeft = random.nextBoolean()
        equippedSkinColor = skin.primaryColor
        equippedSecondaryColor = skin.secondaryColor

        val safeHeight = arenaHeight.coerceIn(1.1f, 2.5f)
        snapshot = GameSnapshot(
            phase = EnginePhase.RUNNING,
            player = Player(
                x = 0.5f,
                y = safeHeight * 0.78f,
                radius = 0.036f
            ),
            arenaHeight = safeHeight,
            mode = mode,
            runSeed = seed,
            friendTargetScore = friendTargetScore
        )
    }

    fun updateArenaHeight(arenaHeight: Float) {
        val safeHeight = arenaHeight.coerceIn(1.1f, 2.5f)
        val current = snapshot
        val clampedY = current.player.y.coerceIn(safeHeight * 0.22f, safeHeight - current.player.radius * 2f)
        snapshot = current.copy(
            arenaHeight = safeHeight,
            player = current.player.copy(y = clampedY)
        )
    }

    fun movePlayerBy(dx: Float, dy: Float) {
        if (snapshot.phase != EnginePhase.RUNNING) return
        val p = snapshot.player
        val minX = p.radius * 1.15f
        val maxX = 1f - p.radius * 1.15f
        val minY = snapshot.arenaHeight * 0.22f
        val maxY = snapshot.arenaHeight - p.radius * 1.8f
        val newX = (p.x + dx).coerceIn(minX, maxX)
        val newY = (p.y + dy).coerceIn(minY, maxY)
        snapshot = snapshot.copy(
            player = p.copy(x = newX, y = newY)
        )
    }

    fun pause() {
        if (snapshot.phase == EnginePhase.RUNNING) {
            snapshot = snapshot.copy(phase = EnginePhase.PAUSED)
        }
    }

    fun resume() {
        if (snapshot.phase == EnginePhase.PAUSED) {
            snapshot = snapshot.copy(phase = EnginePhase.RUNNING)
        }
    }

    fun resetToIdle() {
        snapshot = GameSnapshot()
    }

    fun step(rawDt: Float, skin: NeonSkin): GameEventFlags {
        val dt = rawDt.coerceIn(0f, 0.045f)
        equippedSkinColor = skin.primaryColor
        equippedSecondaryColor = skin.secondaryColor

        val current = snapshot
        if (current.phase == EnginePhase.PAUSED ||
            current.phase == EnginePhase.IDLE ||
            current.phase == EnginePhase.GAME_OVER
        ) {
            return GameEventFlags()
        }

        if (current.phase == EnginePhase.CRASH_ANIMATING) {
            crashTimer -= dt
            val updatedParticles = updateParticles(current.particles, dt)
            val updatedTexts = updateFloatingTexts(current.floatingTexts, dt)
            val nextShake = (current.screenShake - dt * 2.5f).coerceAtLeast(0f)
            snapshot = current.copy(
                particles = updatedParticles,
                floatingTexts = updatedTexts,
                screenShake = nextShake,
                phase = if (crashTimer <= 0f) EnginePhase.GAME_OVER else EnginePhase.CRASH_ANIMATING
            )
            return GameEventFlags()
        }

        val elapsed = current.elapsedSeconds + dt
        val speedMult = (1.0f + elapsed * 0.024f + (current.score * 0.0022f)).coerceAtMost(2.95f)
        val baseScrollSpeed = 0.48f * speedMult
        val gridScroll = (current.gridScroll + baseScrollSpeed * dt * 0.65f) % 1f

        var score = current.score
        var runCoins = current.runCoins
        var dodged = current.obstaclesDodged
        var nearMisses = current.nearMisses
        var scoredNow = 0
        var nearMissNow = 0
        var coinPicked = false

        val newParticles = updateParticles(current.particles, dt).toMutableList()
        val newTexts = updateFloatingTexts(current.floatingTexts, dt).toMutableList()

        survivalAccumulator += dt * speedMult
        if (survivalAccumulator >= 1.15f) {
            survivalAccumulator -= 1.15f
            score += 1
            scoredNow += 1
        }

        trailTimer += dt
        val updatedTrail = current.player.trail
            .mapNotNull { tp ->
                val nextAlpha = tp.alpha - dt * 3.8f
                if (nextAlpha <= 0.02f) null else tp.copy(alpha = nextAlpha, sizeScale = tp.sizeScale * 0.96f)
            }
            .toMutableList()
        if (trailTimer >= 0.016f) {
            trailTimer = 0f
            updatedTrail.add(
                TrailPoint(
                    x = current.player.x,
                    y = current.player.y,
                    alpha = 0.85f,
                    sizeScale = 1f
                )
            )
            if (updatedTrail.size > 16) updatedTrail.removeAt(0)
        }
        val player = current.player.copy(
            trail = updatedTrail,
            shieldPulse = (current.player.shieldPulse + dt * 4f) % (Math.PI.toFloat() * 2f)
        )

        val mutableObstacles = mutableListOf<Obstacle>()
        for (obs in current.obstacles) {
            var nextX = obs.x + obs.horizontalVelocity * dt
            var nextVx = obs.horizontalVelocity
            if (nextX < 0.02f) {
                nextX = 0.02f
                nextVx = kotlin.math.abs(nextVx)
            } else if (nextX + obs.width > 0.98f) {
                nextX = 0.98f - obs.width
                nextVx = -kotlin.math.abs(nextVx)
            }
            val nextY = obs.y + obs.speed * speedMult * dt
            val updatedObs = obs.copy(
                x = nextX,
                y = nextY,
                horizontalVelocity = nextVx,
                accentPhase = obs.accentPhase + dt * 5f
            )

            if (CollisionManager.checkPlayerObstacleCollision(player, updatedObs)) {
                emitExplosion(newParticles, player.x, player.y, equippedSkinColor, NeonCrimson)
                crashTimer = 0.62f
                snapshot = current.copy(
                    phase = EnginePhase.CRASH_ANIMATING,
                    player = player,
                    obstacles = current.obstacles,
                    particles = newParticles,
                    floatingTexts = newTexts,
                    screenShake = 1.0f,
                    score = score,
                    runCoins = runCoins,
                    obstaclesDodged = dodged,
                    nearMisses = nearMisses,
                    speedMultiplier = speedMult,
                    elapsedSeconds = elapsed
                )
                return GameEventFlags(
                    scoredCount = scoredNow,
                    coinPickedUp = coinPicked,
                    nearMissCount = nearMissNow,
                    crashed = true
                )
            }

            val finalObs = if (!updatedObs.grazed && CollisionManager.checkNearMiss(player, updatedObs)) {
                nearMisses += 1
                nearMissNow += 1
                score += 2
                scoredNow += 2
                emitSparks(newParticles, player.x, player.y, NeonCyan, 7)
                newTexts.add(FloatingText(player.x, player.y - 0.06f, "+2 GRAZE", NeonCyan))
                updatedObs.copy(grazed = true)
            } else {
                updatedObs
            }

            val passedObs = if (!finalObs.passed && finalObs.y > player.y + player.radius) {
                dodged += 1
                score += 1
                scoredNow += 1
                finalObs.copy(passed = true)
            } else {
                finalObs
            }

            if (passedObs.y <= current.arenaHeight + 0.15f) {
                mutableObstacles.add(passedObs)
            }
        }

        spawnTimer -= dt
        if (spawnTimer <= 0f) {
            spawnWave(mutableObstacles, speedMult, score)
            val baseInterval = (1.02f / (0.65f + speedMult * 0.42f)).coerceIn(0.36f, 0.98f)
            spawnTimer = baseInterval + random.nextFloat() * 0.18f
        }

        val mutableCoins = mutableListOf<CoinPickup>()
        for (coin in current.coins) {
            val nextCoin = coin.copy(
                y = coin.y + coin.speed * speedMult * dt,
                pulsePhase = coin.pulsePhase + dt * 6f
            )
            if (!nextCoin.collected && CollisionManager.checkPlayerCoinCollision(player, nextCoin)) {
                val value = if (current.mode == GameMode.DAILY_CHALLENGE) 2 else 1
                runCoins += value
                score += 3
                scoredNow += 3
                coinPicked = true
                emitSparks(newParticles, nextCoin.x, nextCoin.y, NeonGold, 10)
                newTexts.add(FloatingText(nextCoin.x, nextCoin.y - 0.04f, "+$value COIN", NeonGold))
            } else if (nextCoin.y <= current.arenaHeight + 0.12f) {
                mutableCoins.add(nextCoin)
            }
        }

        coinSpawnTimer -= dt
        if (coinSpawnTimer <= 0f) {
            val coinX = 0.12f + random.nextFloat() * 0.76f
            mutableCoins.add(
                CoinPickup(
                    id = nextEntityId++,
                    x = coinX,
                    y = -0.06f,
                    speed = 0.46f
                )
            )
            coinSpawnTimer = 1.45f + random.nextFloat() * 1.1f
        }

        snapshot = current.copy(
            phase = EnginePhase.RUNNING,
            player = player,
            obstacles = mutableObstacles,
            coins = mutableCoins,
            particles = newParticles,
            floatingTexts = newTexts,
            score = score,
            runCoins = runCoins,
            obstaclesDodged = dodged,
            nearMisses = nearMisses,
            speedMultiplier = speedMult,
            gridScroll = gridScroll,
            elapsedSeconds = elapsed,
            screenShake = (current.screenShake - dt * 3f).coerceAtLeast(0f)
        )

        return GameEventFlags(
            scoredCount = scoredNow,
            coinPickedUp = coinPicked,
            nearMissCount = nearMissNow,
            crashed = false
        )
    }

    private fun spawnWave(
        obstacles: MutableList<Obstacle>,
        speedMult: Float,
        score: Int
    ) {
        val availablePatterns = buildList {
            add(ObstaclePattern.BAR_GAP)
            add(ObstaclePattern.DUAL_GATE)
            add(ObstaclePattern.ZIG_ZAG)
            if (score >= 8) add(ObstaclePattern.MOVING_SENTINEL)
            if (score >= 16) add(ObstaclePattern.LASER_SHARD)
            if (score >= 28) add(ObstaclePattern.SPLIT_VOLLEY)
        }
        val pattern = availablePatterns[random.nextInt(availablePatterns.size)]
        val baseY = -0.08f
        val barHeight = 0.032f

        when (pattern) {
            ObstaclePattern.BAR_GAP -> {
                val width = (0.34f + random.nextFloat() * 0.24f).coerceAtMost(0.62f)
                val x = 0.03f + random.nextFloat() * (0.94f - width)
                obstacles.add(
                    Obstacle(
                        id = nextEntityId++,
                        x = x,
                        y = baseY,
                        width = width,
                        height = barHeight,
                        speed = 0.50f,
                        pattern = pattern
                    )
                )
            }

            ObstaclePattern.DUAL_GATE -> {
                val gapSize = (0.28f - (speedMult - 1f) * 0.035f).coerceIn(0.20f, 0.30f)
                val gapStart = 0.14f + random.nextFloat() * (0.72f - gapSize)
                if (gapStart > 0.04f) {
                    obstacles.add(
                        Obstacle(
                            id = nextEntityId++,
                            x = 0.02f,
                            y = baseY,
                            width = gapStart - 0.02f,
                            height = barHeight,
                            speed = 0.49f,
                            pattern = pattern
                        )
                    )
                }
                val rightStart = gapStart + gapSize
                if (rightStart < 0.96f) {
                    obstacles.add(
                        Obstacle(
                            id = nextEntityId++,
                            x = rightStart,
                            y = baseY,
                            width = 0.98f - rightStart,
                            height = barHeight,
                            speed = 0.49f,
                            pattern = pattern
                        )
                    )
                }
            }

            ObstaclePattern.ZIG_ZAG -> {
                val w = 0.46f
                val x = if (zigZagLeft) 0.03f else (0.97f - w)
                zigZagLeft = !zigZagLeft
                obstacles.add(
                    Obstacle(
                        id = nextEntityId++,
                        x = x,
                        y = baseY,
                        width = w,
                        height = barHeight,
                        speed = 0.52f,
                        pattern = pattern
                    )
                )
            }

            ObstaclePattern.MOVING_SENTINEL -> {
                val w = 0.24f
                val x = 0.12f + random.nextFloat() * 0.55f
                val vx = (if (random.nextBoolean()) 1f else -1f) * (0.22f + random.nextFloat() * 0.16f)
                obstacles.add(
                    Obstacle(
                        id = nextEntityId++,
                        x = x,
                        y = baseY,
                        width = w,
                        height = 0.038f,
                        speed = 0.46f,
                        horizontalVelocity = vx,
                        pattern = pattern
                    )
                )
            }

            ObstaclePattern.LASER_SHARD -> {
                val w = 0.11f
                val x = 0.08f + random.nextFloat() * 0.76f
                obstacles.add(
                    Obstacle(
                        id = nextEntityId++,
                        x = x,
                        y = baseY,
                        width = w,
                        height = 0.11f,
                        speed = 0.64f,
                        pattern = pattern
                    )
                )
            }

            ObstaclePattern.SPLIT_VOLLEY -> {
                val w = 0.22f
                val x1 = 0.04f + random.nextFloat() * 0.22f
                val x2 = 0.54f + random.nextFloat() * 0.20f
                obstacles.add(
                    Obstacle(
                        id = nextEntityId++,
                        x = x1,
                        y = baseY,
                        width = w,
                        height = barHeight,
                        speed = 0.53f,
                        pattern = pattern
                    )
                )
                obstacles.add(
                    Obstacle(
                        id = nextEntityId++,
                        x = x2,
                        y = baseY - 0.14f,
                        width = w,
                        height = barHeight,
                        speed = 0.53f,
                        pattern = pattern
                    )
                )
            }
        }
    }

    private fun updateParticles(particles: List<Particle>, dt: Float): List<Particle> {
        return particles.mapNotNull { pt ->
            val nextLife = pt.life - dt
            if (nextLife <= 0f) null
            else pt.copy(
                x = pt.x + pt.vx * dt,
                y = pt.y + pt.vy * dt,
                life = nextLife,
                alpha = (nextLife / pt.maxLife).coerceIn(0f, 1f)
            )
        }
    }

    private fun updateFloatingTexts(texts: List<FloatingText>, dt: Float): List<FloatingText> {
        return texts.mapNotNull { ft ->
            val nextLife = ft.life - dt
            if (nextLife <= 0f) null
            else ft.copy(
                y = ft.y - dt * 0.14f,
                life = nextLife
            )
        }
    }

    private fun emitSparks(
        target: MutableList<Particle>,
        x: Float,
        y: Float,
        color: Color,
        count: Int
    ) {
        repeat(count) {
            val angle = random.nextFloat() * (Math.PI.toFloat() * 2f)
            val speed = 0.14f + random.nextFloat() * 0.28f
            val life = 0.28f + random.nextFloat() * 0.22f
            target.add(
                Particle(
                    x = x,
                    y = y,
                    vx = cos(angle) * speed,
                    vy = sin(angle) * speed,
                    radius = 0.006f + random.nextFloat() * 0.008f,
                    color = color,
                    life = life,
                    maxLife = life
                )
            )
        }
    }

    private fun emitExplosion(
        target: MutableList<Particle>,
        x: Float,
        y: Float,
        skinColor: Color,
        crimson: Color
    ) {
        repeat(32) { i ->
            val angle = (i / 32f) * (Math.PI.toFloat() * 2f) + random.nextFloat() * 0.25f
            val speed = 0.18f + random.nextFloat() * 0.52f
            val life = 0.42f + random.nextFloat() * 0.25f
            val c = when (i % 3) {
                0 -> skinColor
                1 -> crimson
                else -> NeonMagenta
            }
            target.add(
                Particle(
                    x = x,
                    y = y,
                    vx = cos(angle) * speed,
                    vy = sin(angle) * speed,
                    radius = 0.008f + random.nextFloat() * 0.014f,
                    color = c,
                    life = life,
                    maxLife = life
                )
            )
        }
    }
}
