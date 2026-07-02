package com.example.ui.screens

import android.app.Activity
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ads.NativeAdComposable
import com.example.ui.components.*
import com.example.viewmodel.MainMenuViewModel

@Composable
fun MainMenuScreen(
    viewModel: MainMenuViewModel,
    onPlayClick: () -> Unit,
    onLevelMapClick: () -> Unit,
    onCategoriesClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onAiGeneratorClick: () -> Unit,
    onStatsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val currentLevel by viewModel.currentLevel.collectAsState()
    val totalCoins by viewModel.totalCoins.collectAsState()
    val totalStars by viewModel.totalStars.collectAsState()
    val totalSolved by viewModel.totalSolvedLevels.collectAsState()
    val totalHighScore by viewModel.totalHighScore.collectAsState()
    val loginStreak by viewModel.loginStreak.collectAsState()

    PremiumPuzzleBackground {
        GlitterSparkleOverlay()

        Column(
            modifier = modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 1. Premium Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    DecorativeLetterGrid(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(8.dp))
                    )
                    Column {
                        Text(
                            text = "WORDWANDER",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White.copy(alpha = 0.5f),
                            letterSpacing = 1.5.sp
                        )
                        Text(
                            text = "Quest",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier.offset(y = (-2).dp)
                        )
                    }
                }

                // Coin display
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color.White.copy(alpha = 0.08f))
                        .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(50))
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.MonetizationOn,
                        contentDescription = "Coins",
                        tint = PremiumGoldHighlight,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = totalCoins.toString(),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // 2. Hero Card
            PuzzleHeroCard(
                modifier = Modifier.padding(horizontal = 20.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            // 5. Progress reward badges
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                PuzzleProgressBadge(
                    label = "Level",
                    value = currentLevel.toString(),
                    icon = Icons.Default.Terrain,
                    accentColor = PremiumTealGlow,
                    modifier = Modifier.weight(1f)
                )
                PuzzleProgressBadge(
                    label = "Stars",
                    value = totalStars.toString(),
                    icon = Icons.Default.Star,
                    accentColor = PremiumGoldHighlight,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                PuzzleProgressBadge(
                    label = "Streak",
                    value = "$loginStreak Days",
                    icon = Icons.Default.Whatshot,
                    accentColor = Color(0xFFF97316),
                    modifier = Modifier.weight(1f)
                )
                PuzzleProgressBadge(
                    label = "Max Pts",
                    value = totalHighScore.toString(),
                    icon = Icons.Default.EmojiEvents,
                    accentColor = PremiumPinkSparkle,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 3. Main Play Button
            PuzzleGradientButton(
                text = "PLAY LEVEL",
                subtitle = "Begin Journey (Level $currentLevel)",
                onClick = onPlayClick,
                icon = Icons.Default.PlayArrow,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            )

            Spacer(modifier = Modifier.height(18.dp))

            // New AI PUZZLE LAB highlight banner
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .border(
                        width = 1.5.dp,
                        brush = Brush.horizontalGradient(colors = listOf(PremiumTealGlow, PremiumPinkSparkle)),
                        shape = RoundedCornerShape(22.dp)
                    )
                    .clickable { onAiGeneratorClick() },
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF20124D).copy(alpha = 0.85f))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(PremiumTealGlow.copy(alpha = 0.15f), RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = PremiumTealGlow,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Column {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "AI PUZZLE LAB",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(PremiumPinkSparkle)
                                        .padding(horizontal = 5.dp, vertical = 2.dp)
                                ) {
                                    Text("NEW", fontSize = 8.sp, fontWeight = FontWeight.Black, color = Color.White)
                                }
                            }
                            Text(
                                text = "Design custom puzzles with AI models",
                                fontSize = 11.sp,
                                color = Color.White.copy(alpha = 0.6f)
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.6f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 4. Secondary Menu Grid (2x2)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    PuzzleMenuCard(
                        text = "Level Map",
                        icon = Icons.Default.Map,
                        onClick = onLevelMapClick,
                        tagLetter = "M",
                        accentColor = PremiumTealGlow,
                        testTag = "level_map_button",
                        modifier = Modifier.weight(1f)
                    )
                    PuzzleMenuCard(
                        text = "Categories",
                        icon = Icons.Default.Category,
                        onClick = onCategoriesClick,
                        tagLetter = "C",
                        accentColor = PremiumGoldHighlight,
                        testTag = "categories_button",
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    PuzzleMenuCard(
                        text = "Game Stats",
                        icon = Icons.Default.BarChart,
                        onClick = onStatsClick,
                        tagLetter = "G",
                        accentColor = PremiumPinkSparkle,
                        testTag = "stats_button",
                        modifier = Modifier.weight(1f)
                    )
                    PuzzleMenuCard(
                        text = "Settings",
                        icon = Icons.Default.Settings,
                        onClick = onSettingsClick,
                        tagLetter = "S",
                        accentColor = Color(0xFF94A3B8),
                        testTag = "settings_button",
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Privacy Link
            TextButton(
                onClick = {
                    Toast.makeText(
                        context,
                        "Privacy Policy: WordWander Quest operates 100% offline. No private user logs are shared.",
                        Toast.LENGTH_LONG
                    ).show()
                },
                modifier = Modifier.testTag("privacy_policy_button")
            ) {
                Text(
                    text = "Privacy Policy & Credits",
                    fontSize = 11.sp,
                    color = Color.White.copy(alpha = 0.5f),
                    textDecoration = TextDecoration.Underline
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 6. Sponsored container for Native Ads
            SponsoredSafeContainer(
                modifier = Modifier.padding(horizontal = 4.dp)
            ) {
                NativeAdComposable()
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
