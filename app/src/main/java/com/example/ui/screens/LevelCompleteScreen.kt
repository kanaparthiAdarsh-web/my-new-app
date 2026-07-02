package com.example.ui.screens

import android.app.Activity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ads.AdManager
import com.example.ads.findActivity
import com.example.ads.RewardedAdButton
import com.example.ui.components.AnimatedGradientBackground
import com.example.ui.components.StarRating
import com.example.ui.theme.BarkBrown
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldenSecondary

@Composable
fun LevelCompleteScreen(
    levelNumber: Int,
    score: Int,
    stars: Int,
    timeLeftSeconds: Int,
    hintsUsed: Int,
    coinsEarned: Int,
    onNextLevelClick: () -> Unit,
    onReplayClick: () -> Unit,
    onHomeClick: () -> Unit,
    onDoubleCoinsSuccess: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activity = LocalContext.current.findActivity()
    var didDoubleCoins by remember { mutableStateOf(false) }

    AnimatedGradientBackground {
        Column(
            modifier = modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            // Heading Title
            Text(
                text = "Trail Completed!",
                fontSize = 32.sp,
                fontWeight = FontWeight.Black,
                color = EmeraldPrimary
            )
            Text(
                text = "You discovered all hidden paths",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                modifier = Modifier.padding(top = 4.dp)
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Animated Star Cluster
            StarRating(
                rating = stars,
                starSize = 64.dp,
                animate = true
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Metrics Board Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "VICTORY SUMMARY",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        letterSpacing = 1.sp
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        MetricItem(
                            title = "SCORE",
                            value = score.toString(),
                            color = MaterialTheme.colorScheme.primary
                        )
                        MetricItem(
                            title = "TIME LEFT",
                            value = "${timeLeftSeconds}s",
                            color = if (timeLeftSeconds > 30) MaterialTheme.colorScheme.onSurface else Color.Red
                        )
                        MetricItem(
                            title = "HINTS USED",
                            value = hintsUsed.toString(),
                            color = if (hintsUsed == 0) EmeraldPrimary else MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                    Spacer(modifier = Modifier.height(16.dp))

                    // Coins section
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(GoldenSecondary.copy(alpha = 0.12f))
                            .padding(horizontal = 20.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.MonetizationOn,
                            contentDescription = "Gold Coins",
                            tint = GoldenSecondary,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "COINS EARNED",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                            )
                            Text(
                                text = "+$coinsEarned Coins",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    // Double Coins Rewarded Option
                    if (!didDoubleCoins) {
                        Spacer(modifier = Modifier.height(16.dp))
                        RewardedAdButton(
                            onRewardGranted = {
                                didDoubleCoins = true
                                onDoubleCoinsSuccess()
                            },
                            text = "DOUBLE COINS (WATCH AD)",
                            testTag = "double_coins_button",
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Action Menu List
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 32.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = onNextLevelClick,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("next_level_button")
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "CONTINUE ADVENTURE",
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.5.sp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(imageVector = Icons.Default.ArrowForward, contentDescription = "Next")
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onReplayClick,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("complete_replay_button")
                    ) {
                        Icon(imageVector = Icons.Default.Refresh, contentDescription = "Replay")
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = "REPLAY", fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = onHomeClick,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("complete_home_button")
                    ) {
                        Icon(imageVector = Icons.Default.Home, contentDescription = "Home")
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = "HOME", fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            // Optional Native ad/Ad banners at the bottom with proper safety spacing
            com.example.ads.BannerAdComposable()

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
fun MetricItem(
    title: String,
    value: String,
    color: Color
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = title,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            fontSize = 18.sp,
            fontWeight = FontWeight.Black,
            color = color
        )
    }
}
