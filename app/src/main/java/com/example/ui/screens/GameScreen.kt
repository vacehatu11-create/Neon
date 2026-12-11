package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.engine.EnginePhase
import com.example.engine.GameSnapshot
import com.example.model.GameMode
import com.example.model.RunSummary
import com.example.ui.components.GameView
import com.example.ui.theme.CyberSurface
import com.example.ui.theme.CyberSurfaceElevated
import com.example.ui.theme.NeonCrimson
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.NeonGold
import com.example.ui.theme.NeonMagenta
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidBlack
import com.example.ui.viewmodel.NeonDodgeUiState

@Composable
fun GameScreen(
    uiState: NeonDodgeUiState,
    snapshot: GameSnapshot,
    onStepFrame: (Float) -> Unit,
    onArenaSizeChanged: (Float) -> Unit,
    onDragDelta: (Float, Float) -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onReplay: (GameMode, Long?, Int?) -> Unit,
    onShareScoreCard: (Context) -> Unit,
    onExitToLobby: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    BackHandler {
        when (snapshot.phase) {
            EnginePhase.RUNNING -> onPause()
            EnginePhase.PAUSED -> onResume()
            else -> onExitToLobby()
        }
    }

    // 60 FPS Choreographer-synced frame loop
    LaunchedEffect(snapshot.phase) {
        if (snapshot.phase == EnginePhase.RUNNING || snapshot.phase == EnginePhase.CRASH_ANIMATING) {
            var lastNanos = 0L
            while (true) {
                withFrameNanos { frameNanos ->
                    if (lastNanos != 0L) {
                        val dt = (frameNanos - lastNanos) / 1_000_000_000f
                        onStepFrame(dt)
                    }
                    lastNanos = frameNanos
                }
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(VoidBlack),
        contentAlignment = Alignment.Center
    ) {
        // Centered max-width playfield ensures fair aspect-ratio & playability on tablets & foldables
        Box(
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxSize()
        ) {
            GameView(
                snapshot = snapshot,
                skin = uiState.equippedSkin,
                sensitivity = uiState.playerState.settings.sensitivity,
                onArenaSizeChanged = onArenaSizeChanged,
                onDragDelta = onDragDelta,
                modifier = Modifier.fillMaxSize()
            )

            // Live Gameplay HUD
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Surface(
                    color = CyberSurface.copy(alpha = 0.82f),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.5f))
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.label_score),
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                        Text(
                            text = snapshot.score.toString(),
                            style = MaterialTheme.typography.headlineMedium,
                            color = NeonCyan
                        )
                        val targetHint = when {
                            snapshot.friendTargetScore != null -> "BEAT ${snapshot.friendTargetScore}"
                            snapshot.mode == GameMode.DAILY_CHALLENGE -> "GOAL ${uiState.dailyChallenge.targetScore}"
                            else -> "BEST ${uiState.playerState.bestScore}"
                        }
                        Text(
                            text = targetHint,
                            style = MaterialTheme.typography.labelSmall,
                            color = NeonMagenta
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = CyberSurface.copy(alpha = 0.82f),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, NeonGold.copy(alpha = 0.5f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.MonetizationOn,
                                contentDescription = stringResource(R.string.label_coins),
                                tint = NeonGold,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "+${snapshot.runCoins}",
                                style = MaterialTheme.typography.labelLarge,
                                color = NeonGold
                            )
                            Text(
                                text = String.format(java.util.Locale.US, "%.1fx", snapshot.speedMultiplier),
                                style = MaterialTheme.typography.labelSmall,
                                color = NeonPurple
                            )
                        }
                    }

                    if (snapshot.phase == EnginePhase.RUNNING) {
                        Surface(
                            color = CyberSurface.copy(alpha = 0.85f),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.45f))
                        ) {
                            IconButton(
                                onClick = onPause,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("pause_game_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Pause,
                                    contentDescription = stringResource(R.string.action_pause),
                                    tint = NeonCyan
                                )
                            }
                        }
                    }
                }
            }

            // Subtle drag hint for first 3 seconds of run
            if (snapshot.phase == EnginePhase.RUNNING && snapshot.elapsedSeconds < 3.2f) {
                Surface(
                    color = VoidBlack.copy(alpha = 0.72f),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .windowInsetsPadding(WindowInsets.safeDrawing)
                        .padding(bottom = 28.dp)
                ) {
                    Text(
                        text = stringResource(R.string.label_drag_hint),
                        style = MaterialTheme.typography.bodyMedium,
                        color = NeonCyan,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
                    )
                }
            }

            // Pause Overlay
            if (snapshot.phase == EnginePhase.PAUSED) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(VoidBlack.copy(alpha = 0.78f)),
                    contentAlignment = Alignment.Center
                ) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CyberSurfaceElevated),
                        border = BorderStroke(1.5.dp, NeonCyan),
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier
                            .padding(24.dp)
                            .fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.label_paused),
                                style = MaterialTheme.typography.headlineMedium,
                                color = NeonCyan
                            )
                            Button(
                                onClick = onResume,
                                colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = VoidBlack),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("resume_game_button")
                            ) {
                                Icon(Icons.Filled.PlayArrow, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text(stringResource(R.string.action_resume), style = MaterialTheme.typography.labelLarge)
                            }
                            OutlinedButton(
                                onClick = onExitToLobby,
                                border = BorderStroke(1.dp, NeonMagenta),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("pause_exit_lobby_button")
                            ) {
                                Icon(Icons.Filled.Home, contentDescription = null, tint = NeonMagenta)
                                Spacer(Modifier.width(8.dp))
                                Text(stringResource(R.string.action_home), style = MaterialTheme.typography.labelLarge, color = NeonMagenta)
                            }
                        }
                    }
                }
            }

            // Game Over Summary Overlay
            AnimatedVisibility(
                visible = snapshot.phase == EnginePhase.GAME_OVER && uiState.lastRunSummary != null,
                enter = fadeIn() + scaleIn(initialScale = 0.92f)
            ) {
                uiState.lastRunSummary?.let { summary ->
                    GameOverOverlay(
                        summary = summary,
                        onReplay = {
                            onReplay(summary.mode, summary.runSeed.takeIf { summary.mode == GameMode.FRIEND_CHALLENGE }, summary.friendTargetScore)
                        },
                        onShareScoreCard = { onShareScoreCard(context) },
                        onCopyCode = {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            clipboard.setPrimaryClip(ClipData.newPlainText("Neon Dodge Challenge", summary.challengeCode))
                            Toast.makeText(context, "Challenge code copied: ${summary.challengeCode}", Toast.LENGTH_SHORT).show()
                        },
                        onExitToLobby = onExitToLobby
                    )
                }
            }
        }
    }
}

@Composable
private fun GameOverOverlay(
    summary: RunSummary,
    onReplay: () -> Unit,
    onShareScoreCard: () -> Unit,
    onCopyCode: () -> Unit,
    onExitToLobby: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(VoidBlack.copy(alpha = 0.84f))
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.Center
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = CyberSurfaceElevated),
            border = BorderStroke(1.5.dp, if (summary.isNewRecord) NeonGold else NeonCrimson),
            shape = RoundedCornerShape(26.dp),
            modifier = Modifier
                .padding(20.dp)
                .fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = if (summary.isNewRecord) stringResource(R.string.label_new_record) else stringResource(R.string.label_game_over),
                    style = MaterialTheme.typography.titleLarge,
                    color = if (summary.isNewRecord) NeonGold else NeonCrimson
                )

                Text(
                    text = summary.score.toString(),
                    style = MaterialTheme.typography.displayLarge,
                    color = NeonCyan
                )

                if (summary.friendTargetScore != null) {
                    val beatFriend = summary.score > summary.friendTargetScore
                    Text(
                        text = if (beatFriend) {
                            "CHALLENGE WON! Beat target ${summary.friendTargetScore}"
                        } else {
                            "Friend Target: ${summary.friendTargetScore} — Try again!"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (beatFriend) NeonEmerald else NeonMagenta,
                        textAlign = TextAlign.Center
                    )
                } else {
                    Text(
                        text = "${stringResource(R.string.label_best_score)}: ${maxOf(summary.score, summary.previousBest)}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }

                // Telemetry Breakdown
                Surface(
                    color = CyberSurface,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp, horizontal = 8.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        SummaryStat("COINS", "+${summary.coinsEarned}", NeonGold)
                        SummaryStat("DODGED", summary.obstaclesDodged.toString(), NeonCyan)
                        SummaryStat("GRAZES", summary.nearMisses.toString(), NeonMagenta)
                    }
                }

                // Viral Share Scorecard + Challenge Code
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onShareScoreCard,
                        border = BorderStroke(1.dp, NeonPurple),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("share_scorecard_button")
                    ) {
                        Icon(Icons.Filled.Share, contentDescription = null, tint = NeonPurple, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("CARD", style = MaterialTheme.typography.labelLarge, color = NeonPurple)
                    }

                    OutlinedButton(
                        onClick = onCopyCode,
                        border = BorderStroke(1.dp, NeonGold),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("copy_challenge_code_button")
                    ) {
                        Icon(Icons.Filled.ContentCopy, contentDescription = null, tint = NeonGold, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("CODE", style = MaterialTheme.typography.labelLarge, color = NeonGold)
                    }
                }

                Button(
                    onClick = onReplay,
                    colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = VoidBlack),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("replay_game_button")
                ) {
                    Icon(Icons.Filled.Replay, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.action_replay),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold)
                    )
                }

                OutlinedButton(
                    onClick = onExitToLobby,
                    border = BorderStroke(1.dp, TextSecondary.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("gameover_lobby_button")
                ) {
                    Icon(Icons.Filled.Home, contentDescription = null, tint = Color.White)
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.action_home), style = MaterialTheme.typography.labelLarge, color = Color.White)
                }
            }
        }
    }
}

@Composable
private fun SummaryStat(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleLarge, color = color)
        Text(label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
    }
}
