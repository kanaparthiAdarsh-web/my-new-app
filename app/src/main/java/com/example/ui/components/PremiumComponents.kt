@file:Suppress("DEPRECATION")
package com.example.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Indication
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.ripple.rememberRipple
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.GoldenSecondary
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

// --- Premium Cozy Theme Color Palette Constants (Extracted from Logo) ---
val PremiumIndigoBg = Color(0xFF0F0B2C)      // Deep Indigo sky from logo
val PremiumVioletBg = Color(0xFF1E1B4B)      // Violet night / Deep Indigo from logo
val PremiumTealGlow = Color(0xFF06B6D4)      // Teal / Cyan glow from logo
val PremiumCyanGlow = Color(0xFF00F2FE)      // Accent cyan highlight glow from logo
val PremiumGoldHighlight = Color(0xFFFBBF24)  // Golden yellow accent from logo
val PremiumPinkSparkle = Color(0xFF6D28D9)    // Deep purple/violet from logo
val PremiumCreamTile = Color(0xFFFFFDF2)      // Ivory cream letter tile
val PremiumCharcoalBg = Color(0xFF1E203C)     // Dark premium board background
val LightGoldAccent = Color(0xFFFEF3C7)       // Creamy amber accent from logo


/**
 * 2. PUZZLE HERO CARD
 * Beautiful glassmorphism central welcome banner card styled like the logo cover.
 */
@Composable
fun PuzzleHeroCard(
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .border(
                width = 1.5.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.25f),
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                    )
                ),
                shape = RoundedCornerShape(28.dp)
            ),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF161533).copy(alpha = 0.75f) // Glassy deep blue-violet
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(
            modifier = Modifier.padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Interactive glowing Header Title
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = PremiumGoldHighlight,
                    modifier = Modifier.size(24.dp)
                )
                Text(
                    text = "WORDWANDER QUEST",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White,
                    letterSpacing = 2.sp,
                    textAlign = TextAlign.Center
                )
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = PremiumTealGlow,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Find words. Unlock paths. Earn stars.",
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = Color.White.copy(alpha = 0.7f),
                letterSpacing = 1.sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(20.dp))

            // 4x4 Miniature Interactive Grid Preview from Logo
            DecorativeLetterGrid(
                modifier = Modifier
                    .size(170.dp)
                    .padding(4.dp)
            )

            Spacer(modifier = Modifier.height(18.dp))

            // Small badge metrics inside hero
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        tint = PremiumTealGlow,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Zen Sandbox",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = PremiumTealGlow
                    )
                }
                
                Box(
                    modifier = Modifier
                        .size(4.dp)
                        .background(Color.White.copy(alpha = 0.3f), CircleShape)
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Stars,
                        contentDescription = null,
                        tint = PremiumGoldHighlight,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Cozy Adventure",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = PremiumGoldHighlight
                    )
                }
            }
        }
    }
}


/**
 * 3. PUZZLE GRADIENT BUTTON
 * A high-fidelity premium button with a glowing golden gradient and bouncy click scale animation.
 */
@Suppress("DEPRECATION")
@Composable
fun PuzzleGradientButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    icon: ImageVector = Icons.Default.PlayArrow,
    testTag: String = "puzzle_play_button"
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    
    val buttonScale by animateFloatAsState(
        targetValue = if (isPressed) 0.95f else 1.0f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessMedium),
        label = "press_scale"
    )

    Box(
        modifier = modifier
            .scale(buttonScale)
            .testTag(testTag)
            .clip(RoundedCornerShape(28.dp))
            .background(
                Brush.horizontalGradient(
                    colors = listOf(
                        Color(0xFFFBBF24), // Amber/gold
                        Color(0xFFF59E0B),
                        Color(0xFFD97706)  // Burnished orange-gold
                    )
                )
            )
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.foundation.LocalIndication.current,
                onClick = onClick
            )
            .border(
                width = 1.5.dp,
                color = Color.White.copy(alpha = 0.35f),
                shape = RoundedCornerShape(28.dp)
            )
            .padding(horizontal = 28.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(Color.White.copy(alpha = 0.25f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = PremiumIndigoBg,
                    modifier = Modifier.size(22.dp)
                )
            }

            Column {
                Text(
                    text = text,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = PremiumIndigoBg,
                    letterSpacing = 1.sp
                )
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = PremiumIndigoBg.copy(alpha = 0.8f),
                        letterSpacing = 0.5.sp
                    )
                }
            }
        }
    }
}


/**
 * 4. PUZZLE MENU CARD
 * Sleek 2x2 modular dashboard tile with original modern Compose icon drawing,
 * soft gradients, and high contrast letter decoration in the corner.
 */
@Composable
fun PuzzleMenuCard(
    text: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = Color(0xFF231E4D).copy(alpha = 0.8f),
    borderColor: Color = Color.White.copy(alpha = 0.1f),
    accentColor: Color = PremiumTealGlow,
    tagLetter: String = "A",
    testTag: String = ""
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val cardScale by animateFloatAsState(
        targetValue = if (isPressed) 0.94f else 1.0f,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessMedium),
        label = "menu_card_scale"
    )

    Card(
        modifier = modifier
            .scale(cardScale)
            .testTag(testTag)
            .clip(RoundedCornerShape(22.dp))
            .border(1.dp, borderColor, RoundedCornerShape(22.dp))
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(115.dp)
                .padding(14.dp)
        ) {
            // Little decorative letter tile outline in the background corner
            Text(
                text = tagLetter,
                fontSize = 44.sp,
                fontWeight = FontWeight.Black,
                color = Color.White.copy(alpha = 0.04f),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .offset(x = 6.dp, y = 14.dp)
            )

            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.Start
            ) {
                // Circle encapsulated icon
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(accentColor.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                        .border(1.dp, accentColor.copy(alpha = 0.3f), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(20.dp)
                    )
                }

                // Description
                Text(
                    text = text,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    letterSpacing = 0.5.sp
                )
            }
        }
    }
}


/**
 * 5. PUZZLE PROGRESS BADGE
 * Cozy reward collectibles showing stats beautifully with small stars and capsules.
 */
@Composable
fun PuzzleProgressBadge(
    label: String,
    value: String,
    icon: ImageVector,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .border(1.dp, Color.White.copy(alpha = 0.06f), RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1C183F).copy(alpha = 0.85f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .background(accentColor.copy(alpha = 0.12f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(16.dp)
                )
            }

            Column {
                Text(
                    text = label.uppercase(),
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White.copy(alpha = 0.5f),
                    letterSpacing = 0.5.sp
                )
                Text(
                    text = value,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
            }
        }
    }
}


/**
 * 6. DECORATIVE LETTER GRID
 * The miniature 4x4 letter grid drawn directly using canvas and compose shapes.
 * Recreates the logo aesthetic: ivory letter tiles with a glowing yellow connection path.
 */
@Composable
fun DecorativeLetterGrid(
    modifier: Modifier = Modifier
) {
    // 4x4 Mock layout representing the logo grid:
    // C L I F
    // W O R D
    // E A N E
    // T S K X
    val letters = listOf(
        listOf("C", "L", "I", "F"),
        listOf("W", "O", "R", "D"),
        listOf("E", "A", "N", "E"),
        listOf("T", "S", "K", "★")
    )

    // Highlight path for "W-O-R-D" connection (Row, Col mapping)
    val wordPath = listOf(
        Offset(0f, 1f), // W
        Offset(1f, 1f), // O
        Offset(2f, 1f), // R
        Offset(3f, 1f)  // D
    )

    BoxWithConstraints(
        modifier = modifier
            .background(Color(0xFF0F0E27), RoundedCornerShape(18.dp))
            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(18.dp))
            .padding(8.dp),
        contentAlignment = Alignment.Center
    ) {
        val width = maxWidth
        val height = maxHeight
        val cellWidth = width / 4
        val cellHeight = height / 4

        // Draw the connection line overlay behind letters but on top of tile bases
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cellW = size.width / 4
            val cellH = size.height / 4
            
            // Draw path for "WORD" (connecting indexes)
            val pathPoints = listOf(
                Offset(0.5f * cellW, 1.5f * cellH), // index (1,0) 'W'
                Offset(1.5f * cellW, 1.5f * cellH), // index (1,1) 'O'
                Offset(2.5f * cellW, 1.5f * cellH), // index (1,2) 'R'
                Offset(3.5f * cellW, 1.5f * cellH)  // index (1,3) 'D'
            )

            // Outer golden neon glow
            val outlinePath = Path().apply {
                moveTo(pathPoints[0].x, pathPoints[0].y)
                for (i in 1 until pathPoints.size) {
                    lineTo(pathPoints[i].x, pathPoints[i].y)
                }
            }
            drawPath(
                path = outlinePath,
                color = PremiumGoldHighlight.copy(alpha = 0.4f),
                style = Stroke(width = 30f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
            drawPath(
                path = outlinePath,
                color = PremiumGoldHighlight,
                style = Stroke(width = 12f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }

        // Draw cells
        Column(modifier = Modifier.fillMaxSize()) {
            for (r in 0..3) {
                Row(modifier = Modifier.weight(1f)) {
                    for (c in 0..3) {
                        val letter = letters[r][c]
                        val isHighlighted = r == 1 // Word is at row index 1 ("W", "O", "R", "D")

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .padding(2.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(
                                    if (isHighlighted) PremiumGoldHighlight else PremiumCreamTile
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = letter,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Black,
                                color = if (isHighlighted) Color(0xFF4C1D95) else Color(0xFF1E1B4B)
                            )
                        }
                    }
                }
            }
        }
    }
}


/**
 * 7. QUEST WORDS PANEL
 * Word-bank scrollable layout container wrapper in the game screen.
 */
@Composable
fun QuestWordsPanel(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
            .border(
                width = 1.5.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.15f),
                        Color.Transparent
                    )
                ),
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
            ),
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF12102B).copy(alpha = 0.95f) // Cozy translucent dark glass
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 12.dp)
    ) {
        Column(
            modifier = Modifier.padding(top = 16.dp, bottom = 20.dp, start = 18.dp, end = 18.dp)
        ) {
            content()
        }
    }
}


/**
 * 8. WORD CHIP & 12. ANIMATED FOUND WORD CHIP
 * Single word node in the QuestWordsPanel. Supports unfound, found, and hint highlighted states.
 */
@Composable
fun WordChip(
    word: String,
    isFound: Boolean,
    highlightColorId: Int,
    modifier: Modifier = Modifier,
    isHinted: Boolean = false
) {
    val infiniteTransition = rememberInfiniteTransition(label = "hint_pulse")
    
    // Animate glowing border color if hinted or found
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

    // Found state pop animation scale trigger
    var foundTrigger by remember { mutableStateOf(false) }
    LaunchedEffect(isFound) {
        if (isFound) {
            foundTrigger = true
        }
    }

    val bounceScale by animateFloatAsState(
        targetValue = if (foundTrigger) 1.0f else 0.85f,
        animationSpec = spring(
            dampingRatio = 0.5f,
            stiffness = Spring.StiffnessMedium
        ),
        label = "found_bounce"
    )

    // Base containers
    val containerColor = when {
        isFound -> Color(0xFF065F46) // Emerald green success base
        isHinted -> Color(0xFF78350F) // Gold/Amber hint base
        else -> Color.White.copy(alpha = 0.08f)
    }

    val borderBrush = when {
        isFound -> Brush.horizontalGradient(colors = listOf(Color(0xFF34D399), Color(0xFF10B981)))
        isHinted -> Brush.horizontalGradient(colors = listOf(PremiumGoldHighlight, Color(0xFFF59E0B)))
        else -> Brush.horizontalGradient(colors = listOf(PremiumTealGlow.copy(alpha = 0.4f), PremiumPinkSparkle.copy(alpha = 0.4f)))
    }

    val textColor = when {
        isFound -> Color.White
        isHinted -> Color(0xFFFDE68A)
        else -> Color.White.copy(alpha = 0.85f)
    }

    Box(
        modifier = modifier
            .scale(if (isHinted && !isFound) pulseScale else if (isFound) bounceScale else 1.0f)
            .clip(RoundedCornerShape(20.dp))
            .background(containerColor)
            .border(
                width = if (isFound || isHinted) 2.dp else 1.dp,
                brush = borderBrush,
                shape = RoundedCornerShape(20.dp)
            )
            .padding(horizontal = 14.dp, vertical = 7.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (isFound) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = "Discovered",
                    tint = Color(0xFF34D399),
                    modifier = Modifier.size(14.dp)
                )
            } else if (isHinted) {
                Icon(
                    imageVector = Icons.Default.Lightbulb,
                    contentDescription = "Hinted",
                    tint = PremiumGoldHighlight,
                    modifier = Modifier.size(14.dp)
                )
            } else {
                // Little letter motif circle
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .background(PremiumTealGlow.copy(alpha = 0.7f), CircleShape)
                )
            }

            Text(
                text = word,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = textColor,
                letterSpacing = 1.sp,
                textDecoration = if (isFound) TextDecoration.LineThrough else TextDecoration.None
            )
        }
    }
}


/**
 * 9. GLITTER SPARKLE OVERLAY
 * Floating interactive sparkles that appear around the screen.
 */
@Composable
fun GlitterSparkleOverlay(
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "glitter")
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )

    Box(modifier = modifier.fillMaxSize()) {
        Icon(
            imageVector = Icons.Default.AutoAwesome,
            contentDescription = null,
            tint = PremiumGoldHighlight.copy(alpha = 0.6f),
            modifier = Modifier
                .size(12.dp)
                .align(Alignment.TopStart)
                .offset(x = 40.dp, y = 140.dp)
                .scale(0.8f)
        )

        Icon(
            imageVector = Icons.Default.AutoAwesome,
            contentDescription = null,
            tint = PremiumTealGlow.copy(alpha = 0.4f),
            modifier = Modifier
                .size(16.dp)
                .align(Alignment.CenterEnd)
                .offset(x = (-30).dp, y = (-120).dp)
        )

        Icon(
            imageVector = Icons.Default.AutoAwesome,
            contentDescription = null,
            tint = PremiumPinkSparkle.copy(alpha = 0.5f),
            modifier = Modifier
                .size(14.dp)
                .align(Alignment.BottomStart)
                .offset(x = 60.dp, y = (-200).dp)
        )
    }
}


/**
 * 10. PUZZLE TOP GAME BAR
 * Rich game HUD container with level badges and beautiful styled metrics.
 */
@Composable
fun PuzzleTopGameBar(
    title: String,
    subtitle: String,
    timeLeftSeconds: Int,
    score: Int,
    onPauseClick: () -> Unit,
    modifier: Modifier = Modifier,
    coins: Int = 0
) {
    val minutes = timeLeftSeconds / 60
    val seconds = timeLeftSeconds % 60
    val timerString = String.format("%02d:%02d", minutes, seconds)

    val timerColor = when {
        timeLeftSeconds <= 30 -> Color(0xFFEF4444)
        timeLeftSeconds <= 60 -> Color(0xFFFBBF24)
        else -> PremiumTealGlow
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp)),
        color = Color(0xFF131131).copy(alpha = 0.95f),
        tonalElevation = 8.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Pause button styled like a magical coin
            IconButton(
                onClick = onPauseClick,
                modifier = Modifier
                    .size(44.dp)
                    .background(Color.White.copy(alpha = 0.05f), CircleShape)
                    .border(1.dp, Color.White.copy(alpha = 0.15f), CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Default.Pause,
                    contentDescription = "Pause",
                    tint = Color.White
                )
            }

            // Central header theme badge
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Explore,
                        contentDescription = null,
                        tint = PremiumTealGlow,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = title,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White,
                        letterSpacing = 1.sp,
                        maxLines = 1
                    )
                }
                Text(
                    text = subtitle,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White.copy(alpha = 0.6f),
                    maxLines = 1
                )
            }

            // Timer & score capsule group
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Time capsule
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(timerColor.copy(alpha = 0.1f))
                        .border(1.dp, timerColor.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = timerString,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Black,
                        color = timerColor
                    )
                }

                // Score capsule
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White.copy(alpha = 0.05f))
                        .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "SCORE",
                            fontSize = 7.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White.copy(alpha = 0.5f)
                        )
                        Text(
                            text = score.toString(),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = PremiumGoldHighlight
                        )
                    }
                }
            }
        }
    }
}


/**
 * 11. PREMIUM HINT BUTTON
 * Magical golden-accent hint controller button that feels tactile and game-focused.
 */
@Composable
fun PremiumHintButton(
    onClick: () -> Unit,
    cost: Int,
    modifier: Modifier = Modifier,
    testTag: String = "premium_hint_button"
) {
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(24.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color(0xFF2E2660),
            contentColor = Color.White
        ),
        border = androidx.compose.foundation.BorderStroke(1.dp, PremiumGoldHighlight.copy(alpha = 0.4f)),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp),
        modifier = modifier
            .testTag(testTag)
            .height(50.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Lightbulb,
                contentDescription = "Hint helper",
                tint = PremiumGoldHighlight,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = "REVEAL HINT",
                fontSize = 12.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.5.sp
            )
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(PremiumGoldHighlight.copy(alpha = 0.15f))
                    .border(1.dp, PremiumGoldHighlight.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                    .padding(horizontal = 6.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.MonetizationOn,
                    contentDescription = "Coins needed",
                    tint = PremiumGoldHighlight,
                    modifier = Modifier.size(12.dp)
                )
                Text(
                    text = cost.toString(),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black,
                    color = PremiumGoldHighlight
                )
            }
        }
    }
}


/**
 * 13. GLOW LETTER TILE & Highlight Polish
 * Styled Letter Tile for grid board to have high contrast cream/ivory letter,
 * glowing border when selected, and soft yellow-gold permanent background if found.
 */
@Composable
fun GlowLetterTile(
    char: Char,
    isSelected: Boolean,
    isFound: Boolean,
    highlightColor: Int,
    modifier: Modifier = Modifier
) {
    val isDark = isSystemInDarkTheme()

    // Determine cell container color based on state
    val containerColor = when {
        isSelected -> PremiumTealGlow
        isFound -> {
            when (highlightColor) {
                1 -> Color(0xFF10B981) // Emerald
                2 -> Color(0xFFF59E0B) // Gold Amber
                3 -> Color(0xFF38BDF8) // Cyan Sky
                4 -> Color(0xFF8B5CF6) // Violet Lavender
                5 -> Color(0xFFEC4899) // Pink Peach
                else -> PremiumGoldHighlight
            }
        }
        else -> PremiumCreamTile
    }

    // Determine font color
    val textColor = when {
        isSelected -> PremiumIndigoBg
        isFound -> Color.White
        else -> Color(0xFF1E1B4B) // Dark Indigo
    }

    val borderStroke = when {
        isSelected -> androidx.compose.foundation.BorderStroke(2.dp, Color.White)
        isFound -> androidx.compose.foundation.BorderStroke(1.5.dp, Color.White.copy(alpha = 0.4f))
        else -> androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFDDD9C2))
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(8.dp))
            .background(containerColor)
            .border(borderStroke, RoundedCornerShape(8.dp)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = char.toString(),
            fontSize = 18.sp,
            fontWeight = FontWeight.Black,
            color = textColor,
            textAlign = TextAlign.Center
        )
    }
}


/**
 * 14. SPONSORED SAFE CONTAINER
 * Clearly labeled premium, rounded wrapper card for Native Ads, avoiding overlap with controls.
 */
@Composable
fun SponsoredSafeContainer(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clip(RoundedCornerShape(16.dp))
            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF161533).copy(alpha = 0.9f))
    ) {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "Sponsored content",
                        tint = Color.White.copy(alpha = 0.4f),
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = "SPONSORED CHALLENGE",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White.copy(alpha = 0.4f),
                        letterSpacing = 1.sp
                    )
                }
                
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color.White.copy(alpha = 0.1f))
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "AD",
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White.copy(alpha = 0.6f)
                    )
                }
            }

            Box(
                modifier = Modifier.fillMaxWidth(),
                content = content
            )
        }
    }
}
