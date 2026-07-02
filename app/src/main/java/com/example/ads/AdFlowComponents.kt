package com.example.ads

import android.app.Activity
import android.util.Log
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayCircleFilled
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.BarkBrown
import com.example.ui.theme.GoldenSecondary

private const val TAG = "AdFlowComponents"

/**
 * A highly polished, modular Material 3 Button shell for triggering Rewarded Ads.
 * Handles activity fetching, loading states, and fallback triggers for clean integration.
 */
@Composable
fun RewardedAdButton(
    onRewardGranted: () -> Unit,
    modifier: Modifier = Modifier,
    onAdDismissed: () -> Unit = {},
    onAdFailedToShow: () -> Unit = {},
    enabled: Boolean = true,
    isLoading: Boolean = false,
    text: String = "WATCH AD FOR REWARD",
    subText: String? = null,
    icon: ImageVector = Icons.Default.PlayCircleFilled,
    containerColor: Color = GoldenSecondary,
    contentColor: Color = BarkBrown,
    testTag: String = "rewarded_ad_button"
) {
    val context = LocalContext.current
    val activity = context.findActivity()

    Button(
        onClick = {
            if (activity != null) {
                Log.d(TAG, "Triggering rewarded ad from button...")
                AdManager.showRewarded(
                    activity = activity,
                    onRewardGranted = onRewardGranted,
                    onAdDismissed = onAdDismissed
                )
            } else {
                Log.d(TAG, "No activity context found. Granting reward fallback.")
                onRewardGranted()
                onAdDismissed()
            }
        },
        enabled = enabled && !isLoading,
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor,
            disabledContainerColor = containerColor.copy(alpha = 0.5f),
            disabledContentColor = contentColor.copy(alpha = 0.6f)
        ),
        shape = RoundedCornerShape(16.dp),
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp)
            .testTag(testTag)
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                color = contentColor,
                modifier = Modifier.size(22.dp),
                strokeWidth = 2.5.dp
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = "PREPARING AD...",
                fontSize = 14.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.sp
            )
        } else {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = text,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(horizontalAlignment = Alignment.Start) {
                    Text(
                        text = text,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.5.sp
                    )
                    if (subText != null) {
                        Text(
                            text = subText,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Normal,
                            color = contentColor.copy(alpha = 0.8f)
                        )
                    }
                }
            }
        }
    }
}

/**
 * A beautiful, containerized modular shell for offering interactive Rewarded Ad prompts.
 * Ideal for displaying in game screens, game-over menus, or shop/bonus panels.
 */
@Composable
fun RewardOfferCard(
    title: String,
    description: String,
    rewardAmountText: String,
    buttonText: String,
    onRewardGranted: () -> Unit,
    modifier: Modifier = Modifier,
    onAdDismissed: () -> Unit = {},
    isLoading: Boolean = false,
    icon: ImageVector = Icons.Default.Star,
    accentColor: Color = GoldenSecondary,
    testTag: String = "reward_offer_card"
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .border(
                width = 1.5.dp,
                brush = Brush.linearGradient(
                    colors = listOf(accentColor, accentColor.copy(alpha = 0.3f))
                ),
                shape = RoundedCornerShape(24.dp)
            )
            .testTag(testTag),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.15f)
        ),
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Icon Badge with glowing effect
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(accentColor.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(32.dp)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = title,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = description,
                fontSize = 13.sp,
                fontWeight = FontWeight.Normal,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 8.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Premium Reward Badge
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(accentColor.copy(alpha = 0.1f))
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = rewardAmountText,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = accentColor,
                    letterSpacing = 0.5.sp
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Reusable RewardedAdButton
            RewardedAdButton(
                onRewardGranted = onRewardGranted,
                onAdDismissed = onAdDismissed,
                isLoading = isLoading,
                text = buttonText,
                containerColor = accentColor,
                contentColor = BarkBrown,
                testTag = "${testTag}_button"
            )
        }
    }
}

/**
 * A highly reusable, lifecycle-safe trigger for standardizing Interstitial Ads on transitions
 * (e.g., when a user finishes a level or leaves a screen).
 */
@Composable
fun AdMobInterstitialTrigger(
    levelCompleted: Int,
    onAdDismissed: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val activity = context.findActivity()

    LaunchedEffect(levelCompleted) {
        if (levelCompleted > 0) {
            if (activity != null) {
                Log.d(TAG, "Triggering interstitial ad for level completed: $levelCompleted")
                AdManager.showInterstitial(
                    activity = activity,
                    levelCompleted = levelCompleted,
                    onAdDismissed = onAdDismissed
                )
            } else {
                Log.d(TAG, "No activity context. Proceeding directly.")
                onAdDismissed()
            }
        }
    }
}
