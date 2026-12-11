package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.Achievement
import com.example.model.DailyMission
import com.example.ui.theme.CyberOutline
import com.example.ui.theme.CyberSurface
import com.example.ui.theme.CyberSurfaceElevated
import com.example.ui.theme.DeepSpace
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.NeonGold
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidBlack
import com.example.ui.viewmodel.NeonDodgeUiState

@Composable
fun MissionsScreen(
    uiState: NeonDodgeUiState,
    onClaimMission: (DailyMission) -> Unit,
    onClaimAchievement: (Achievement) -> Unit,
    modifier: Modifier = Modifier
) {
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
                    text = stringResource(R.string.label_missions_title).uppercase(),
                    style = MaterialTheme.typography.headlineMedium,
                    color = NeonCyan
                )
            }

            items(uiState.dailyMissions, key = { it.id }) { mission ->
                MissionCard(
                    title = mission.title,
                    description = mission.description,
                    progress = mission.progress,
                    target = mission.target,
                    rewardCoins = mission.rewardCoins,
                    readyToClaim = mission.isCompleted && !mission.claimed,
                    claimed = mission.claimed,
                    accent = NeonCyan,
                    icon = Icons.Filled.Flag,
                    testTag = "claim_mission_${mission.id}",
                    onClaim = { onClaimMission(mission) }
                )
            }

            item {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.label_achievements_title).uppercase(),
                    style = MaterialTheme.typography.headlineMedium,
                    color = NeonPurple
                )
            }

            items(uiState.achievements, key = { it.id }) { achievement ->
                MissionCard(
                    title = achievement.title,
                    description = achievement.description,
                    progress = achievement.progress,
                    target = achievement.target,
                    rewardCoins = achievement.rewardCoins,
                    readyToClaim = achievement.unlocked && !achievement.claimed,
                    claimed = achievement.claimed,
                    accent = NeonPurple,
                    icon = Icons.Filled.EmojiEvents,
                    testTag = "claim_achievement_${achievement.id}",
                    onClaim = { onClaimAchievement(achievement) }
                )
            }
        }
    }
}

@Composable
private fun MissionCard(
    title: String,
    description: String,
    progress: Int,
    target: Int,
    rewardCoins: Int,
    readyToClaim: Boolean,
    claimed: Boolean,
    accent: androidx.compose.ui.graphics.Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    testTag: String,
    onClaim: () -> Unit
) {
    val border = when {
        readyToClaim -> NeonGold
        claimed -> NeonEmerald.copy(alpha = 0.5f)
        else -> CyberOutline
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = CyberSurface),
        border = BorderStroke(1.dp, border),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(icon, contentDescription = title, tint = accent, modifier = Modifier.size(20.dp))
                    Column {
                        Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                        Text(description, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Filled.MonetizationOn, contentDescription = null, tint = NeonGold, modifier = Modifier.size(16.dp))
                    Text("+$rewardCoins", style = MaterialTheme.typography.labelLarge, color = NeonGold)
                }
            }

            val ratio = (progress.toFloat() / target.coerceAtLeast(1)).coerceIn(0f, 1f)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                LinearProgressIndicator(
                    progress = { ratio },
                    color = if (claimed) NeonEmerald else accent,
                    trackColor = CyberSurfaceElevated,
                    modifier = Modifier
                        .weight(1f)
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                )
                Text(
                    text = "$progress/$target",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
            }

            if (readyToClaim) {
                Button(
                    onClick = onClaim,
                    colors = ButtonDefaults.buttonColors(containerColor = NeonGold, contentColor = VoidBlack),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag(testTag)
                ) {
                    Text(stringResource(R.string.action_claim), style = MaterialTheme.typography.labelLarge)
                }
            } else if (claimed) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = NeonEmerald, modifier = Modifier.size(16.dp))
                    Text(stringResource(R.string.action_claimed), style = MaterialTheme.typography.labelSmall, color = NeonEmerald)
                }
            }
        }
    }
}
