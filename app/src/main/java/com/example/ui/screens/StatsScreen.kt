package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.AudioManager
import com.example.ui.components.AnimatedGradientBackground
import com.example.ui.components.PremiumPinkSparkle
import com.example.ui.components.PremiumTealGlow
import com.example.ui.theme.GridColorPalette
import com.example.viewmodel.GameSessionStat
import com.example.viewmodel.StatsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatsScreen(
    viewModel: StatsViewModel,
    audioManager: AudioManager,
    soundEnabled: Boolean,
    colorPaletteId: String,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val state by viewModel.dashboardState.collectAsState()
    val palette = remember(colorPaletteId) { GridColorPalette.fromId(colorPaletteId) }

    var selectedIndexWords by remember { mutableStateOf(-1) }
    var selectedIndexTime by remember { mutableStateOf(-1) }

    // Reset selected indices when data or palette changes
    LaunchedEffect(state.last10Games) {
        selectedIndexWords = -1
        selectedIndexTime = -1
    }

    AnimatedGradientBackground(modifier = modifier.fillMaxSize()) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                CenterAlignedTopAppBar(
                    title = {
                        Text(
                            text = "GAME STATISTICS",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            letterSpacing = 1.5.sp
                        )
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = {
                                audioManager.playSound(AudioManager.SoundType.NAV_CLICK, soundEnabled)
                                onBackClick()
                            },
                            modifier = Modifier.testTag("stats_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.ArrowBack,
                                contentDescription = "Back",
                                tint = Color.White
                            )
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = {
                                audioManager.playSound(AudioManager.SoundType.NAV_CLICK, soundEnabled)
                                Toast.makeText(
                                    context,
                                    "Showing performance stats over the last 10 game sessions",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = "Help",
                                tint = Color.White
                            )
                        }
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = Color.Transparent
                    )
                )
            }
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Mock notification banner if there are 0 real games
                if (!state.hasRealData) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                        ),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(24.dp)
                            )
                            Column {
                                Text(
                                    text = "Previewing Sample Dashboard",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Text(
                                    text = "Play regular or custom levels to generate your live performance tracking diagrams!",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.7f)
                                )
                            }
                        }
                    }
                }

                // 1. Dashboard Overview Metrics Card Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricWidget(
                        label = "GAMES",
                        value = if (state.hasRealData) state.totalGamesPlayed.toString() else "0",
                        subValue = "Sessions",
                        icon = Icons.Default.PlayCircleFilled,
                        color = palette.selectionBg,
                        modifier = Modifier.weight(1f)
                    )
                    MetricWidget(
                        label = "AVG TIME",
                        value = "%.1fs".format(state.averageSolveTimeSeconds),
                        subValue = "Per session",
                        icon = Icons.Default.Timer,
                        color = palette.highlights.firstOrNull() ?: PremiumPinkSparkle,
                        modifier = Modifier.weight(1f)
                    )
                    MetricWidget(
                        label = "WORDS FOUND",
                        value = state.totalWordsFound.toString(),
                        subValue = "Total words",
                        icon = Icons.Default.CheckCircle,
                        color = palette.highlights.getOrNull(1) ?: Color(0xFF10B981),
                        modifier = Modifier.weight(1f)
                    )
                }

                // 2. Words Found per Session Chart Card
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("words_found_chart_card"),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFF131131).copy(alpha = 0.85f)
                    ),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "WORDS PER SESSION",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.selectionBg,
                                    letterSpacing = 1.sp
                                )
                                Text(
                                    text = "Target Word Count",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Black,
                                    color = Color.White
                                )
                            }
                            // Recharts Legend Indicator
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .background(palette.selectionBg, RoundedCornerShape(2.dp))
                                )
                                Text(
                                    text = "Words",
                                    fontSize = 11.sp,
                                    color = Color.White.copy(alpha = 0.7f),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Tap a bar below to display detailed session results.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.5f)
                        )
                        Spacer(modifier = Modifier.height(20.dp))

                        // Render Bar Chart
                        InteractiveBarChart(
                            data = state.last10Games,
                            palette = palette,
                            selectedIndex = selectedIndexWords,
                            onSelectedIndexChange = {
                                selectedIndexWords = it
                                audioManager.playSound(AudioManager.SoundType.SELECTION_TICK, soundEnabled)
                            }
                        )

                        // Highlight Detail Panel if tapped
                        if (selectedIndexWords in state.last10Games.indices) {
                            val selectedStat = state.last10Games[selectedIndexWords]
                            Spacer(modifier = Modifier.height(16.dp))
                            SessionDetailCard(selectedStat = selectedStat, palette = palette)
                        }
                    }
                }

                // 3. Average Solve Time Chart Card
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("solve_time_chart_card"),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFF131131).copy(alpha = 0.85f)
                    ),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "SPEED & DYNAMICS",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.highlights.firstOrNull() ?: PremiumPinkSparkle,
                                    letterSpacing = 1.sp
                                )
                                Text(
                                    text = "Solve Time Progression",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Black,
                                    color = Color.White
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .background(palette.highlights.firstOrNull() ?: PremiumPinkSparkle, CircleShape)
                                )
                                Text(
                                    text = "Time (seconds)",
                                    fontSize = 11.sp,
                                    color = Color.White.copy(alpha = 0.7f),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Tap a point on the grid to analyze time logs.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.5f)
                        )
                        Spacer(modifier = Modifier.height(20.dp))

                        // Render Line/Area Chart
                        InteractiveLineChart(
                            data = state.last10Games,
                            palette = palette,
                            selectedIndex = selectedIndexTime,
                            onSelectedIndexChange = {
                                selectedIndexTime = it
                                audioManager.playSound(AudioManager.SoundType.SELECTION_TICK, soundEnabled)
                            }
                        )

                        // Highlight Detail Panel if tapped
                        if (selectedIndexTime in state.last10Games.indices) {
                            val selectedStat = state.last10Games[selectedIndexTime]
                            Spacer(modifier = Modifier.height(16.dp))
                            SessionDetailCard(selectedStat = selectedStat, palette = palette)
                        }
                    }
                }

                // Informational Footer complying with scope constraints
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Real-time stats fully saved offline via Room local database.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.4f),
                        fontSize = 11.sp
                    )
                }
            }
        }
    }
}

@Composable
fun MetricWidget(
    label: String,
    value: String,
    subValue: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF1A1640).copy(alpha = 0.85f)
        ),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White.copy(alpha = 0.5f),
                    letterSpacing = 0.5.sp
                )
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(16.dp)
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Black,
                color = Color.White,
                fontSize = 18.sp
            )
            Text(
                text = subValue,
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.4f),
                fontSize = 9.sp
            )
        }
    }
}

@Composable
fun InteractiveBarChart(
    data: List<GameSessionStat>,
    palette: GridColorPalette,
    selectedIndex: Int,
    onSelectedIndexChange: (Int) -> Unit
) {
    if (data.isEmpty()) return

    val maxVal = remember(data) { data.maxOfOrNull { it.wordsFound }?.coerceAtLeast(5) ?: 10 }
    // Add safety padding for Y axis
    val yMax = (maxVal + 1)

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp)
            .pointerInput(data) {
                detectTapGestures { offset ->
                    val totalWidth = size.width
                    val paddingLeft = 40.dp.toPx()
                    val paddingRight = 10.dp.toPx()
                    val chartWidth = totalWidth - paddingLeft - paddingRight
                    val barWidthFraction = 0.65f
                    val count = data.size
                    val spacing = chartWidth / count

                    for (i in 0 until count) {
                        val barCenterX = paddingLeft + i * spacing + spacing / 2
                        val hitRadius = spacing / 2
                        if (offset.x >= barCenterX - hitRadius && offset.x <= barCenterX + hitRadius) {
                            onSelectedIndexChange(i)
                            break
                        }
                    }
                }
            }
    ) {
        val width = size.width
        val height = size.height

        val paddingLeft = 40.dp.toPx()
        val paddingRight = 10.dp.toPx()
        val paddingTop = 15.dp.toPx()
        val paddingBottom = 25.dp.toPx()

        val chartWidth = width - paddingLeft - paddingRight
        val chartHeight = height - paddingTop - paddingBottom

        // 1. Draw horizontal grid lines (Recharts reference style)
        val lineCount = 4
        for (i in 0..lineCount) {
            val y = paddingTop + chartHeight - (i * chartHeight / lineCount)
            drawLine(
                color = Color.White.copy(alpha = 0.08f),
                start = Offset(paddingLeft, y),
                end = Offset(width - paddingRight, y),
                strokeWidth = 1.dp.toPx()
            )
            // Y Axis Labels
            val valLabel = (i * yMax / lineCount).toString()
            drawContext.canvas.nativeCanvas.drawText(
                valLabel,
                10.dp.toPx(),
                y + 4.dp.toPx(),
                android.graphics.Paint().apply {
                    color = android.graphics.Color.WHITE
                    alpha = 100
                    textSize = 10.sp.toPx()
                    textAlign = android.graphics.Paint.Align.LEFT
                    typeface = android.graphics.Typeface.DEFAULT_BOLD
                }
            )
        }

        // 2. Draw bars
        val count = data.size
        val spacing = chartWidth / count
        val barWidth = spacing * 0.55f

        data.forEachIndexed { i, stat ->
            val barHeight = (stat.wordsFound.toFloat() / yMax) * chartHeight
            val x = paddingLeft + i * spacing + (spacing - barWidth) / 2
            val y = paddingTop + chartHeight - barHeight

            val isSelected = selectedIndex == i
            val animatedAlpha = if (isSelected) 1.0f else 0.75f
            val baseColor = if (isSelected) palette.selectionBg else palette.selectionBg.copy(alpha = 0.6f)
            val topColor = if (isSelected) palette.highlights.firstOrNull() ?: PremiumPinkSparkle else palette.selectionBg

            // Drawing clean rounded bars with elegant gradients
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(topColor, baseColor)
                ),
                topLeft = Offset(x, y),
                size = Size(barWidth, barHeight.coerceAtLeast(4.dp.toPx())),
                cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
                alpha = animatedAlpha
            )

            // Draw selection halo ring/border
            if (isSelected) {
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.9f),
                    topLeft = Offset(x - 2.dp.toPx(), y - 2.dp.toPx()),
                    size = Size(barWidth + 4.dp.toPx(), barHeight + 4.dp.toPx()),
                    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                    style = Stroke(width = 1.5.dp.toPx())
                )
            }

            // X Axis Labels (Session indicator e.g., "L1", "L4" etc)
            val labelText = "L${stat.levelNumber}"
            val textPaint = android.graphics.Paint().apply {
                color = if (isSelected) android.graphics.Color.WHITE else android.graphics.Color.parseColor("#94A3B8")
                textSize = 9.sp.toPx()
                textAlign = android.graphics.Paint.Align.CENTER
                typeface = android.graphics.Typeface.create(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD)
            }
            drawContext.canvas.nativeCanvas.drawText(
                labelText,
                x + barWidth / 2,
                height - 6.dp.toPx(),
                textPaint
            )
        }
    }
}

@Composable
fun InteractiveLineChart(
    data: List<GameSessionStat>,
    palette: GridColorPalette,
    selectedIndex: Int,
    onSelectedIndexChange: (Int) -> Unit
) {
    if (data.isEmpty()) return

    val maxVal = remember(data) { data.maxOfOrNull { it.solveTimeSeconds }?.coerceAtLeast(45) ?: 120 }
    val yMax = (maxVal * 1.15f).toInt().coerceAtLeast(60)

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp)
            .pointerInput(data) {
                detectTapGestures { offset ->
                    val totalWidth = size.width
                    val paddingLeft = 40.dp.toPx()
                    val paddingRight = 10.dp.toPx()
                    val chartWidth = totalWidth - paddingLeft - paddingRight
                    val count = data.size
                    val spacing = chartWidth / count

                    for (i in 0 until count) {
                        val pointX = paddingLeft + i * spacing + spacing / 2
                        val hitRadius = spacing / 2
                        if (offset.x >= pointX - hitRadius && offset.x <= pointX + hitRadius) {
                            onSelectedIndexChange(i)
                            break
                        }
                    }
                }
            }
    ) {
        val width = size.width
        val height = size.height

        val paddingLeft = 40.dp.toPx()
        val paddingRight = 10.dp.toPx()
        val paddingTop = 15.dp.toPx()
        val paddingBottom = 25.dp.toPx()

        val chartWidth = width - paddingLeft - paddingRight
        val chartHeight = height - paddingTop - paddingBottom

        // 1. Draw horizontal grid lines (Recharts style)
        val lineCount = 4
        for (i in 0..lineCount) {
            val y = paddingTop + chartHeight - (i * chartHeight / lineCount)
            drawLine(
                color = Color.White.copy(alpha = 0.08f),
                start = Offset(paddingLeft, y),
                end = Offset(width - paddingRight, y),
                strokeWidth = 1.dp.toPx()
            )
            // Y Axis Labels (seconds formatting)
            val valLabel = "${(i * yMax / lineCount)}s"
            drawContext.canvas.nativeCanvas.drawText(
                valLabel,
                10.dp.toPx(),
                y + 4.dp.toPx(),
                android.graphics.Paint().apply {
                    color = android.graphics.Color.WHITE
                    alpha = 100
                    textSize = 10.sp.toPx()
                    textAlign = android.graphics.Paint.Align.LEFT
                    typeface = android.graphics.Typeface.DEFAULT_BOLD
                }
            )
        }

        // 2. Plot lines and dots
        val count = data.size
        val spacing = chartWidth / count
        val points = mutableListOf<Offset>()

        data.forEachIndexed { i, stat ->
            val pointHeight = (stat.solveTimeSeconds.toFloat() / yMax) * chartHeight
            val x = paddingLeft + i * spacing + spacing / 2
            val y = paddingTop + chartHeight - pointHeight
            points.add(Offset(x, y))
        }

        // Draw transparent gradient under the line (Area-Recharts aesthetic!)
        val areaColor = palette.highlights.firstOrNull() ?: PremiumPinkSparkle
        val path = Path().apply {
            if (points.isNotEmpty()) {
                moveTo(points.first().x, paddingTop + chartHeight)
                points.forEach { lineTo(it.x, it.y) }
                lineTo(points.last().x, paddingTop + chartHeight)
                close()
            }
        }
        drawPath(
            path = path,
            brush = Brush.verticalGradient(
                colors = listOf(areaColor.copy(alpha = 0.25f), Color.Transparent),
                startY = paddingTop,
                endY = paddingTop + chartHeight
            )
        )

        // Draw connected line
        val strokePath = Path().apply {
            if (points.isNotEmpty()) {
                moveTo(points.first().x, points.first().y)
                for (i in 1 until points.size) {
                    val pPrev = points[i - 1]
                    val pCurr = points[i]
                    // Clean bezier connection curves or smooth line
                    quadraticTo(pPrev.x, pPrev.y, (pPrev.x + pCurr.x)/2, (pPrev.y + pCurr.y)/2)
                    lineTo(pCurr.x, pCurr.y)
                }
            }
        }
        drawPath(
            path = strokePath,
            color = areaColor,
            style = Stroke(width = 3.dp.toPx(), join = StrokeJoin.Round, cap = StrokeCap.Round)
        )

        // Draw dots at data coordinates
        points.forEachIndexed { i, pt ->
            val isSelected = selectedIndex == i
            val dotRadius = if (isSelected) 7.dp.toPx() else 4.dp.toPx()
            val dotColor = if (isSelected) Color.White else areaColor

            // Outer ring
            if (isSelected) {
                drawCircle(
                    color = areaColor.copy(alpha = 0.4f),
                    radius = dotRadius + 4.dp.toPx(),
                    center = pt
                )
            }

            drawCircle(
                color = dotColor,
                radius = dotRadius,
                center = pt
            )

            // Label at bottom
            val stat = data[i]
            val labelText = "L${stat.levelNumber}"
            drawContext.canvas.nativeCanvas.drawText(
                labelText,
                pt.x,
                height - 6.dp.toPx(),
                android.graphics.Paint().apply {
                    color = if (isSelected) android.graphics.Color.WHITE else android.graphics.Color.parseColor("#94A3B8")
                    textSize = 9.sp.toPx()
                    textAlign = android.graphics.Paint.Align.CENTER
                    typeface = android.graphics.Typeface.create(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD)
                }
            )
        }
    }
}

@Composable
fun SessionDetailCard(
    selectedStat: GameSessionStat,
    palette: GridColorPalette
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("session_detail_view"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF1B1B47).copy(alpha = 0.95f)
        ),
        border = BorderStroke(1.5.dp, palette.selectionBg.copy(alpha = 0.5f))
    ) {
        Column(
            modifier = Modifier.padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .background(palette.selectionBg.copy(alpha = 0.15f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "#",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            color = palette.selectionBg
                        )
                    }
                    Text(
                        text = "Level ${selectedStat.levelNumber} - ${selectedStat.categoryName}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                // Star display rating
                Row(
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    repeat(3) { starIdx ->
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = if (starIdx < selectedStat.stars) Color(0xFFFBBF24) else Color.White.copy(alpha = 0.15f),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Divider(
                color = Color.White.copy(alpha = 0.08f),
                modifier = Modifier.padding(vertical = 10.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "WORDS GENERATED",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White.copy(alpha = 0.4f)
                    )
                    Text(
                        text = "${selectedStat.wordsFound} Words",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Black,
                        color = palette.selectionBg
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "SOLVE DURATION",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White.copy(alpha = 0.4f)
                    )
                    Text(
                        text = "${selectedStat.solveTimeSeconds} Seconds",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Black,
                        color = palette.highlights.firstOrNull() ?: PremiumPinkSparkle
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "FINAL SCORE",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White.copy(alpha = 0.4f)
                    )
                    Text(
                        text = "${selectedStat.score} Pts",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF10B981)
                    )
                }
            }
        }
    }
}
