package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldenSecondary

@Composable
fun LevelNode(
    levelNumber: Int,
    isCompleted: Boolean,
    isActive: Boolean,
    isLocked: Boolean,
    stars: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    categoryIcon: ImageVector? = null
) {
    // Pulse animation for the active level node
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(12000, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.2f,
        targetValue = 0.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(12000, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )

    Box(
        modifier = modifier
            .testTag("level_node_$levelNumber")
            .size(96.dp),
        contentAlignment = Alignment.Center
    ) {
        // Glowing halo for active node (Current Active ring effect)
        if (isActive) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .scale(pulseScale)
                    .clip(CircleShape)
                    .background(Color(0xFF34D399).copy(alpha = pulseAlpha))
            )
        }

        // Inner circle node body with border
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .then(
                    if (isActive) {
                        Modifier.background(
                            Brush.linearGradient(
                                colors = listOf(Color(0xFF34D399), Color(0xFF0D9488))
                            )
                        )
                    } else if (isCompleted) {
                        Modifier.background(EmeraldPrimary)
                    } else {
                        Modifier.background(Color(0xFFE2E8F0))
                    }
                )
                .border(4.dp, Color.White, CircleShape)
                .clickable(enabled = !isLocked) { onClick() },
            contentAlignment = Alignment.Center
        ) {
            if (isLocked) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = "Level $levelNumber is Locked",
                    tint = Color(0xFF94A3B8),
                    modifier = Modifier.size(22.dp)
                )
            } else {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    if (categoryIcon != null) {
                        Icon(
                            imageVector = categoryIcon,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.85f),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.height(1.dp))
                    } else {
                        Text(
                            text = "Lvl",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White.copy(alpha = 0.8f),
                            letterSpacing = 0.5.sp
                        )
                    }
                    Text(
                        text = levelNumber.toString(),
                        fontSize = if (categoryIcon != null) 18.sp else 22.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White
                    )
                }
            }
        }

        // Stars overlay for completed levels or "Current" tag for active
        if (isActive) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .offset(y = 8.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF047857))
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            ) {
                Text(
                    text = "ACTIVE",
                    fontSize = 8.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    letterSpacing = 0.5.sp
                )
            }
        } else if (isCompleted && stars > 0) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .offset(y = 10.dp)
            ) {
                StarRating(
                    rating = stars,
                    starSize = 13.dp,
                    activeColor = GoldenSecondary,
                    inactiveColor = Color.LightGray.copy(alpha = 0.3f)
                )
            }
        }
    }
}
