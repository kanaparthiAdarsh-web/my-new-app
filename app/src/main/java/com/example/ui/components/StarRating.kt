package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.Icon
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.GoldenSecondary
import kotlinx.coroutines.delay

@Composable
fun StarRating(
    rating: Int,
    modifier: Modifier = Modifier,
    starSize: Dp = 32.dp,
    activeColor: Color = GoldenSecondary,
    inactiveColor: Color = Color.Gray.copy(alpha = 0.5f),
    animate: Boolean = false
) {
    Row(
        modifier = modifier.padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (i in 1..3) {
            val isActive = i <= rating
            var startAnimate by remember { mutableStateOf(false) }

            LaunchedEffect(rating, animate) {
                if (animate && isActive) {
                    delay((i * 150).toLong()) // Stagger star revealing
                    startAnimate = true
                } else {
                    startAnimate = false
                }
            }

            val scaleFactor by animateFloatAsState(
                targetValue = if (startAnimate) 1.2f else 1.0f,
                animationSpec = spring(dampingRatio = 0.5f, stiffness = 150f),
                label = "star_scale"
            )

            Icon(
                imageVector = if (isActive) Icons.Default.Star else Icons.Outlined.StarBorder,
                contentDescription = "Star rating $i of 3",
                tint = if (isActive) activeColor else inactiveColor,
                modifier = Modifier
                    .size(starSize)
                    .scale(if (animate && isActive) scaleFactor else 1.0f)
                    .padding(horizontal = 2.dp)
            )
        }
    }
}
