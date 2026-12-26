package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.HevyBlue
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 * Hevy-style full-width 2-option segmented toggle pill (matching recording 00:27, 00:54, 00:56).
 */
@Composable
fun HevySegmentedToggle(
    leftLabel: String,
    rightLabel: String,
    isLeftSelected: Boolean,
    onSelectLeft: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(44.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFF14161B))
            .border(1.dp, Color(0xFF23262E), RoundedCornerShape(10.dp))
            .padding(2.dp),
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .clip(RoundedCornerShape(8.dp))
                .background(if (isLeftSelected) HevyBlue else Color.Transparent)
                .clickable { onSelectLeft(true) },
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = leftLabel,
                color = if (isLeftSelected) Color.White else Color(0xFFE1E4EA),
                fontSize = 14.sp,
                fontWeight = if (isLeftSelected) FontWeight.SemiBold else FontWeight.Medium,
            )
        }
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .clip(RoundedCornerShape(8.dp))
                .background(if (!isLeftSelected) HevyBlue else Color.Transparent)
                .clickable { onSelectLeft(false) },
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = rightLabel,
                color = if (!isLeftSelected) Color.White else Color(0xFFE1E4EA),
                fontSize = 14.sp,
                fontWeight = if (!isLeftSelected) FontWeight.SemiBold else FontWeight.Medium,
            )
        }
    }
}

/**
 * Hevy-style selectable radio card used in Gender, Goal, Experience, and Guided steps
 * (matching recording 00:41, 01:01, 01:04, 01:06).
 */
@Composable
fun HevyRadioOptionCard(
    title: String,
    subtitle: String? = null,
    icon: ImageVector? = null,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val borderColor = if (selected) HevyBlue else Color(0xFF23262E)
    Surface(
        color = Color(0xFF121419),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
            .fillMaxWidth()
            .border(if (selected) 1.5.dp else 1.dp, borderColor, RoundedCornerShape(12.dp))
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() },
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(22.dp),
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = title,
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        color = Color(0xFF8C919C),
                        fontSize = 13.sp,
                    )
                }
            }
            // Radio dot indicator
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .border(
                        width = if (selected) 6.dp else 1.5.dp,
                        color = if (selected) HevyBlue else Color(0xFF5D616B),
                        shape = CircleShape,
                    )
                    .background(if (selected) Color.White else Color.Transparent),
            )
        }
    }
}

/**
 * Hevy-style dark vertical wheel picker column for Birthday (Day | Month | Year)
 * and Height (ft | in / cm), matching recording 00:44–01:00.
 */
@Composable
fun HevyOnboardingWheelPicker(
    items: List<String>,
    selectedIndex: Int,
    onSelectIndex: (Int) -> Unit,
    modifier: Modifier = Modifier,
    rowHeight: Dp = 46.dp,
) {
    val safeIndex = selectedIndex.coerceIn(0, (items.size - 1).coerceAtLeast(0))
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = safeIndex)
    val scope = rememberCoroutineScope()

    val centeredIndex by remember {
        derivedStateOf {
            val offset = listState.firstVisibleItemScrollOffset
            val idx = listState.firstVisibleItemIndex + if (offset > 55) 1 else 0
            idx.coerceIn(0, (items.size - 1).coerceAtLeast(0))
        }
    }

    LaunchedEffect(listState.isScrollInProgress) {
        if (!listState.isScrollInProgress) {
            onSelectIndex(centeredIndex)
            listState.animateScrollToItem(centeredIndex)
        }
    }

    LaunchedEffect(safeIndex) {
        if (!listState.isScrollInProgress && listState.firstVisibleItemIndex != safeIndex) {
            listState.scrollToItem(safeIndex)
        }
    }

    Box(
        modifier = modifier
            .height(rowHeight * 3)
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF14161B)),
        contentAlignment = Alignment.Center,
    ) {
        // Highlighted center band
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(rowHeight)
                .background(Color(0xFF1D2027)),
        )

        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(vertical = rowHeight),
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            items(items.size) { idx ->
                val isCenter = idx == centeredIndex
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(rowHeight)
                        .clickable {
                            onSelectIndex(idx)
                            scope.launch { listState.animateScrollToItem(idx) }
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = items[idx],
                        color = if (isCenter) Color.White else Color(0xFF6B707B),
                        fontSize = if (isCenter) 18.sp else 15.sp,
                        fontWeight = if (isCenter) FontWeight.SemiBold else FontWeight.Normal,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}

/**
 * Interactive horizontal sliding weight scale ruler matching recording 00:54.
 */
@Composable
fun HevyWeightRulerPicker(
    valueDisplay: Float,
    minValue: Float,
    maxValue: Float,
    unitLabel: String,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(26.dp),
    ) {
        // Bold centered weight readout
        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = String.format("%.1f", valueDisplay),
                color = Color.White,
                fontSize = 44.sp,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = unitLabel,
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(bottom = 7.dp),
            )
        }

        // Draggable horizontal tick ruler with blue center indicator
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(104.dp)
                .pointerInput(minValue, maxValue) {
                    detectHorizontalDragGestures { change, dragAmount ->
                        change.consume()
                        val stepPerPx = 0.015f
                        val next = (valueDisplay - dragAmount * stepPerPx)
                            .coerceIn(minValue, maxValue)
                        val snapped = (next * 10f).roundToInt() / 10f
                        onValueChange(snapped)
                    }
                },
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val centerX = size.width / 2f
                val pixelsPerUnit = 68.dp.toPx()
                val pixelsPerTenth = pixelsPerUnit / 10f
                val startTenth = ((valueDisplay - 3.5f) * 10f).roundToInt()
                val endTenth = ((valueDisplay + 3.5f) * 10f).roundToInt()

                for (t in startTenth..endTenth) {
                    val v = t / 10f
                    if (v < minValue || v > maxValue) continue
                    val dx = (v - valueDisplay) * pixelsPerUnit
                    val x = centerX + dx
                    if (x < 0f || x > size.width) continue

                    val distFraction = (kotlin.math.abs(dx) / (size.width * 0.52f)).coerceIn(0f, 1f)
                    val alpha = (1f - distFraction * 0.85f).coerceIn(0.15f, 1f)

                    val isMajor = t % 10 == 0
                    val isHalf = t % 5 == 0
                    val tickHeight = when {
                        isMajor -> 26.dp.toPx()
                        isHalf -> 18.dp.toPx()
                        else -> 12.dp.toPx()
                    }
                    val tickTop = size.height * 0.45f
                    drawLine(
                        color = Color(0xFF9EA3AE).copy(alpha = alpha),
                        start = Offset(x, tickTop),
                        end = Offset(x, tickTop + tickHeight),
                        strokeWidth = if (isMajor) 1.8.dp.toPx() else 1.2.dp.toPx(),
                        cap = StrokeCap.Round,
                    )
                }

                // Bright Hevy Blue center indicator needle
                drawLine(
                    color = HevyBlue,
                    start = Offset(centerX, size.height * 0.28f),
                    end = Offset(centerX, size.height * 0.90f),
                    strokeWidth = 2.6.dp.toPx(),
                    cap = StrokeCap.Round,
                )
            }

            // Integer scale numbers above major ticks
            val nearestInt = valueDisplay.roundToInt()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                for (offset in -2..2) {
                    val n = nearestInt + offset
                    Text(
                        text = if (n in minValue.toInt()..maxValue.toInt()) "$n" else "",
                        color = if (offset == 0) HevyBlue else Color(0xFF6B707B),
                        fontSize = 13.sp,
                        fontWeight = if (offset == 0) FontWeight.Bold else FontWeight.Normal,
                    )
                }
            }

            // Subtle side fade vignette
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            0.0f to Color.Black.copy(alpha = 0.78f),
                            0.18f to Color.Transparent,
                            0.82f to Color.Transparent,
                            1.0f to Color.Black.copy(alpha = 0.78f),
                        )
                    ),
            )
        }

        // Quick +/- 0.5 tap buttons for effortless precision on touchscreens
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            listOf(-1f to "-1", -0.5f to "-0.5", 0.5f to "+0.5", 1f to "+1").forEach { (delta, label) ->
                Surface(
                    color = Color(0xFF16181D),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .height(38.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable {
                            val next = ((valueDisplay + delta).coerceIn(minValue, maxValue) * 10f).roundToInt() / 10f
                            onValueChange(next)
                        },
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 14.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(label, color = Color(0xFFD0D4DC), fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }
        }
    }
}

/** Clipboard + shield checkmark artwork for "Your Progress & Data" (recording 00:22) */
@Composable
fun HevyProgressClipboardIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(86.dp)) {
        val u = size.minDimension / 100f
        // White clipboard sheet
        drawRoundRect(
            color = Color(0xFFF2F4F8),
            topLeft = Offset(20f * u, 16f * u),
            size = Size(54f * u, 68f * u),
            cornerRadius = CornerRadius(8f * u, 8f * u),
        )
        // Blue clip header
        drawRoundRect(
            color = HevyBlue,
            topLeft = Offset(34f * u, 10f * u),
            size = Size(26f * u, 11f * u),
            cornerRadius = CornerRadius(4f * u, 4f * u),
        )
        // Checklist lines
        for (i in 0..3) {
            val y = (34f + i * 11f) * u
            drawLine(
                color = Color(0xFF9EA5B2),
                start = Offset(30f * u, y),
                end = Offset(62f * u, y),
                strokeWidth = 3f * u,
                cap = StrokeCap.Round,
            )
        }
        // Shield badge on bottom-right
        val shield = Path().apply {
            moveTo(74f * u, 54f * u)
            lineTo(88f * u, 60f * u)
            lineTo(86f * u, 76f * u)
            lineTo(74f * u, 86f * u)
            lineTo(62f * u, 76f * u)
            lineTo(60f * u, 60f * u)
            close()
        }
        drawPath(shield, color = Color(0xFF3E434D))
        drawPath(shield, color = Color(0xFF6B707B), style = Stroke(width = 2.2f * u))
        // White checkmark inside shield
        val check = Path().apply {
            moveTo(68f * u, 70f * u)
            lineTo(73f * u, 75f * u)
            lineTo(81f * u, 65f * u)
        }
        drawPath(
            check,
            color = Color.White,
            style = Stroke(width = 3.2f * u, cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
    }
}

/** Health Connect interlocking blue heart-capsule logo (recording 00:31) */
@Composable
fun HealthConnectBadgeCanvas(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(76.dp)) {
        val u = size.minDimension / 100f
        // Left navy-blue tilted capsule
        rotate(degrees = -45f, pivot = Offset(40f * u, 54f * u)) {
            drawRoundRect(
                color = Color(0xFF1A4B9C),
                topLeft = Offset(22f * u, 28f * u),
                size = Size(34f * u, 54f * u),
                cornerRadius = CornerRadius(17f * u, 17f * u),
            )
        }
        // Right sky-blue tilted capsule
        rotate(degrees = 45f, pivot = Offset(60f * u, 54f * u)) {
            drawRoundRect(
                color = Color(0xFF42A5F5),
                topLeft = Offset(44f * u, 28f * u),
                size = Size(34f * u, 54f * u),
                cornerRadius = CornerRadius(17f * u, 17f * u),
            )
        }
        // Center dark heart cutout dot
        drawCircle(color = Color.Black, radius = 9f * u, center = Offset(50f * u, 58f * u))
    }
}
