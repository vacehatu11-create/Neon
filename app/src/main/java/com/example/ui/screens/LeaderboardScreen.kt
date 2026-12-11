package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.managers.ScoreManager
import com.example.managers.SkinManager
import com.example.ui.components.drawNeonSkin
import com.example.ui.theme.CyberOutline
import com.example.ui.theme.CyberSurface
import com.example.ui.theme.CyberSurfaceElevated
import com.example.ui.theme.DeepSpace
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonGold
import com.example.ui.theme.NeonMagenta
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidBlack
import com.example.ui.viewmodel.NeonDodgeUiState

@Composable
fun LeaderboardScreen(
    uiState: NeonDodgeUiState,
    onLaunchChallengeCode: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var codeInput by rememberSaveable { mutableStateOf("") }
    val ownChallengeCode = ScoreManager.encodeChallengeCode(
        seed = uiState.dailyChallenge.seed,
        score = uiState.playerState.bestScore,
        callsign = uiState.playerState.settings.playerCallsign
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(VoidBlack, DeepSpace, VoidBlack))),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = stringResource(R.string.label_leaderboard_title).uppercase(),
                    style = MaterialTheme.typography.headlineMedium,
                    color = NeonCyan
                )
            }

            // Friend Challenge Code Card
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = CyberSurface),
                    border = BorderStroke(1.dp, NeonPurple.copy(alpha = 0.65f)),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.label_challenge_box).uppercase(),
                            style = MaterialTheme.typography.titleMedium,
                            color = NeonPurple
                        )
                        Text(
                            text = "Share your challenge code or paste a friend's code to race the exact same laser sequence.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )

                        OutlinedButton(
                            onClick = {
                                val intent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(
                                        android.content.Intent.EXTRA_TEXT,
                                        "Beat my ${uiState.playerState.bestScore} score in Neon Dodge! Use Challenge Code: $ownChallengeCode"
                                    )
                                }
                                context.startActivity(
                                    android.content.Intent.createChooser(intent, "Invite Friend to Neon Dodge")
                                )
                            },
                            border = BorderStroke(1.dp, NeonCyan),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("invite_friend_button")
                        ) {
                            Icon(Icons.Filled.Share, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("INVITE WITH MY CODE ($ownChallengeCode)", style = MaterialTheme.typography.labelSmall, color = NeonCyan)
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = codeInput,
                                onValueChange = { codeInput = it },
                                placeholder = { Text("ND-123456-45-NAME-12", style = MaterialTheme.typography.bodyMedium) },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = NeonPurple,
                                    unfocusedBorderColor = CyberOutline,
                                    focusedTextColor = NeonCyan,
                                    unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("friend_code_input")
                            )
                            Button(
                                onClick = { onLaunchChallengeCode(codeInput) },
                                colors = ButtonDefaults.buttonColors(containerColor = NeonPurple, contentColor = VoidBlack),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .height(54.dp)
                                    .testTag("race_friend_code_button")
                            ) {
                                Icon(Icons.Filled.PlayArrow, contentDescription = "Race Challenge Code")
                            }
                        }
                    }
                }
            }

            itemsIndexed(uiState.leaderboard, key = { idx, entry -> "${entry.id}_$idx" }) { index, entry ->
                val rank = index + 1
                val skin = SkinManager.getSkinById(entry.skinId)
                val rankColor = when (rank) {
                    1 -> NeonGold
                    2 -> NeonCyan
                    3 -> NeonMagenta
                    else -> TextSecondary
                }

                Surface(
                    color = if (entry.isPlayer) CyberSurfaceElevated else CyberSurface,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(
                        width = if (entry.isPlayer) 1.5.dp else 1.dp,
                        color = if (entry.isPlayer) NeonCyan else CyberOutline
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "#$rank",
                                style = MaterialTheme.typography.titleLarge,
                                color = rankColor,
                                modifier = Modifier.widthIn(min = 34.dp)
                            )

                            Canvas(modifier = Modifier.size(34.dp)) {
                                drawNeonSkin(
                                    center = Offset(size.width / 2f, size.height / 2f),
                                    radius = size.minDimension * 0.34f,
                                    skin = skin
                                )
                            }

                            Column {
                                Text(
                                    text = if (entry.isPlayer) "${entry.callsign} (YOU)" else entry.callsign,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (entry.isPlayer) NeonCyan else MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (entry.isDailyChallenge) "Daily Challenge" else skin.name,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary
                                )
                            }
                        }

                        Text(
                            text = entry.score.toString(),
                            style = MaterialTheme.typography.headlineMedium,
                            color = rankColor
                        )
                    }
                }
            }
        }
    }
}
