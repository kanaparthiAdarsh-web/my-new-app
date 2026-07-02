package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CompassCalibration
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.components.DecorativeLetterGrid
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.AnimatedGradientBackground
import com.example.ui.theme.GoldenSecondary
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    onNavigateToMainMenu: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scale = remember { Animatable(0.6f) }
    val alpha = remember { Animatable(0.0f) }

    LaunchedEffect(Unit) {
        // Animate title and logo gently scaling up and fading in
        scale.animateTo(1.0f, animationSpec = tween(1200))
        alpha.animateTo(1.0f, animationSpec = tween(1000))
        
        delay(1500) // Keep visible briefly
        onNavigateToMainMenu()
    }

    AnimatedGradientBackground {
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.padding(24.dp)
            ) {
                // Logo Icon - Beautiful Floating Custom App Logo
                Box(
                    modifier = Modifier
                        .scale(scale.value)
                        .alpha(alpha.value)
                        .size(130.dp),
                    contentAlignment = Alignment.Center
                ) {
                    DecorativeLetterGrid(
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Title - Large display heading with spacious trailing tracking
                Text(
                    text = "WordWander",
                    fontSize = 38.sp,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.alpha(alpha.value)
                )

                Text(
                    text = "QUEST",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = GoldenSecondary,
                    letterSpacing = 6.sp,
                    modifier = Modifier
                        .alpha(alpha.value)
                        .padding(top = 4.dp)
                )

                Spacer(modifier = Modifier.height(48.dp))

                // Loading Spinner
                CircularProgressIndicator(
                    color = MaterialTheme.colorScheme.primary,
                    strokeWidth = 3.dp,
                    modifier = Modifier
                        .size(36.dp)
                        .alpha(alpha.value)
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Loading trails...",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                    modifier = Modifier.alpha(alpha.value)
                )
            }
        }
    }
}
