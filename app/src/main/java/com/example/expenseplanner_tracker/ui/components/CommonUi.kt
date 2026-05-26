package com.example.expenseplanner_tracker.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.geometry.CornerRadius


// Color definitions for modern premium looks
val IncomeGreen = Color(0xFF10B981)
val LivingBlue = Color(0xFF3B82F6)
val EntertainmentPurple = Color(0xFF8B5CF6)
val HouseholdPink = Color(0xFFEC4899)
val OthersTeal = Color(0xFF14B8A6)
val DarkBackground = Color(0xFF0C0F17)
val CardBackgroundLight = Color(0xFFFFFFFF)
val CardBackgroundDark = Color(0xFF141724)
val LightGrayText = Color(0xFF94A3B8)
val AccentOrange = Color(0xFFFF9F38)


@Composable
fun PremiumCard(
    modifier: Modifier = Modifier,
    backgroundColor: Color = MaterialTheme.colorScheme.surface,
    borderColor: Color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .shadow(elevation = 6.dp, shape = RoundedCornerShape(16.dp), clip = false)
            .background(color = backgroundColor, shape = RoundedCornerShape(16.dp))
            .border(width = 1.dp, color = borderColor, shape = RoundedCornerShape(16.dp))
            .padding(16.dp),
        content = content
    )
}

@Composable
fun GradientProgressBar(
    progress: Float, // 0.0 to 1.0
    gradient: Brush,
    modifier: Modifier = Modifier,
    backgroundColor: Color = Color(0xFFE2E8F0),
    height: Dp = 8.dp
) {
    val clampedProgress = progress.coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = clampedProgress,
        animationSpec = tween(durationMillis = 800),
        label = "progressBar"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(height / 2))
            .background(backgroundColor)
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(animatedProgress)
                .clip(RoundedCornerShape(height / 2))
                .background(gradient)
        )
    }
}

@Composable
fun DonutChart(
    values: List<Float>,
    colors: List<Color>,
    labels: List<String>,
    modifier: Modifier = Modifier,
    centerLabel: String = "Total",
    centerValue: String = "₹0.00",
    strokeWidth: Dp = 16.dp
) {
    val total = values.sum()
    val density = LocalDensity.current
    val strokeWidthPx = with(density) { strokeWidth.toPx() }

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // The Donut Canvas
        Box(
            modifier = Modifier
                .size(150.dp)
                .padding(8.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val sizeMin = size.minDimension
                val outerRadius = sizeMin / 2
                val chartSize = Size(sizeMin - strokeWidthPx, sizeMin - strokeWidthPx)
                val topLeft = Offset(strokeWidthPx / 2, strokeWidthPx / 2)

                if (total == 0f) {
                    drawArc(
                        color = Color(0xFFE2E8F0),
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = Stroke(width = strokeWidthPx),
                        topLeft = topLeft,
                        size = chartSize
                    )
                } else {
                    var startAngle = -90f
                    values.forEachIndexed { index, value ->
                        if (value > 0) {
                            val sweepAngle = (value / total) * 360f
                            drawArc(
                                color = colors.getOrElse(index) { Color.Gray },
                                startAngle = startAngle,
                                sweepAngle = sweepAngle,
                                useCenter = false,
                                style = Stroke(width = strokeWidthPx, cap = StrokeCap.Round),
                                topLeft = topLeft,
                                size = chartSize
                            )
                            startAngle += sweepAngle
                        }
                    }
                }
            }

            // Info in Center
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = centerLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
                Text(
                    text = centerValue,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // Legends List
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            labels.forEachIndexed { index, label ->
                val valPercentage = if (total > 0) (values[index] / total) * 100 else 0f
                val valueFormatted = String.format("%.1f%%", valPercentage)
                val amountFormatted = String.format("₹%.2f", values[index])
                
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(colors.getOrElse(index) { Color.Gray })
                    )
                    Column {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "$amountFormatted ($valueFormatted)",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MonthSwitcher(
    selectedMonth: Int,
    selectedYear: Int,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    modifier: Modifier = Modifier
) {
    val monthNames = listOf(
        "January", "February", "March", "April", "May", "June",
        "July", "August", "September", "October", "November", "December"
    )
    val monthStr = "${monthNames.getOrElse(selectedMonth) { "" }} $selectedYear"

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onPreviousMonth) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                contentDescription = "Previous Month",
                tint = MaterialTheme.colorScheme.primary
            )
        }
        Text(
            text = monthStr,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        IconButton(onClick = onNextMonth) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = "Next Month",
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
fun WavyLogo(
    color: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(24.dp)) {
        val strokeWidth = (size.height / 8f).coerceIn(2.dp.toPx(), 4.dp.toPx())
        val path1 = Path().apply {
            moveTo(0f, size.height * 0.6f)
            cubicTo(
                size.width * 0.3f, size.height * 0.1f,
                size.width * 0.4f, size.height * 0.9f,
                size.width * 0.7f, size.height * 0.4f
            )
            cubicTo(
                size.width * 0.85f, size.height * 0.1f,
                size.width * 0.95f, size.height * 0.5f,
                size.width, size.height * 0.3f
            )
        }
        
        val path2 = Path().apply {
            moveTo(0f, size.height * 0.4f)
            cubicTo(
                size.width * 0.3f, size.height * 0.9f,
                size.width * 0.4f, size.height * 0.1f,
                size.width * 0.7f, size.height * 0.6f
            )
            cubicTo(
                size.width * 0.85f, size.height * 0.9f,
                size.width * 0.95f, size.height * 0.5f,
                size.width, size.height * 0.7f
            )
        }
        
        drawPath(
            path = path1,
            color = color,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
        )
        drawPath(
            path = path2,
            color = color.copy(alpha = 0.5f),
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
        )
    }
}

@Composable
fun CurveLineChart(
    points: List<Float>,
    lineColor: Color,
    modifier: Modifier = Modifier
) {
    if (points.isEmpty()) return

    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height
        val padding = 8.dp.toPx()
        
        val maxVal = points.maxOrNull() ?: 1f
        val minVal = points.minOrNull() ?: 0f
        val range = if (maxVal - minVal == 0f) 1f else maxVal - minVal
        
        val stepX = width / (points.size - 1).coerceAtLeast(1)
        val pointsCoords = points.mapIndexed { index, value ->
            val x = index * stepX
            val y = padding + (1f - (value - minVal) / range) * (height - 2f * padding)
            Offset(x, y)
        }
        
        val path = Path()
        if (pointsCoords.isNotEmpty()) {
            path.moveTo(pointsCoords[0].x, pointsCoords[0].y)
            for (i in 0 until pointsCoords.size - 1) {
                val p0 = pointsCoords[i]
                val p1 = pointsCoords[i + 1]
                val controlX1 = p0.x + stepX / 2f
                val controlY1 = p0.y
                val controlX2 = p0.x + stepX / 2f
                val controlY2 = p1.y
                path.cubicTo(controlX1, controlY1, controlX2, controlY2, p1.x, p1.y)
            }
        }
        
        val fillPath = Path().apply {
            addPath(path)
            lineTo(width, height)
            lineTo(0f, height)
            close()
        }
        
        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(lineColor.copy(alpha = 0.3f), Color.Transparent),
                startY = 0f,
                endY = height
            )
        )
        
        drawPath(
            path = path,
            color = lineColor,
            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
        )
    }
}

@Composable
fun MastercardLogo(
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(32.dp, 20.dp)) {
        val r = size.height / 2
        drawCircle(
            color = Color(0xFFEB001B),
            radius = r,
            center = Offset(r, r)
        )
        drawCircle(
            color = Color(0xFFF79E1B).copy(alpha = 0.8f),
            radius = r,
            center = Offset(size.width - r, r)
        )
    }
}

@Composable
fun ChipIcon(
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(24.dp, 18.dp)) {
        val cornerRadius = 3.dp.toPx()
        drawRoundRect(
            color = Color(0xFFFFD700),
            size = size,
            cornerRadius = CornerRadius(cornerRadius, cornerRadius)
        )
        
        val strokeWidth = 1.dp.toPx()
        val color = Color(0xFF9E7E00)
        
        drawLine(
            color = color,
            start = Offset(0f, size.height * 0.5f),
            end = Offset(size.width, size.height * 0.5f),
            strokeWidth = strokeWidth
        )
        
        drawLine(
            color = color,
            start = Offset(size.width * 0.3f, 0f),
            end = Offset(size.width * 0.3f, size.height),
            strokeWidth = strokeWidth
        )
        drawLine(
            color = color,
            start = Offset(size.width * 0.7f, 0f),
            end = Offset(size.width * 0.7f, size.height),
            strokeWidth = strokeWidth
        )
        
        drawRoundRect(
            color = color,
            topLeft = Offset(size.width * 0.35f, size.height * 0.25f),
            size = Size(size.width * 0.3f, size.height * 0.5f),
            cornerRadius = CornerRadius(1.dp.toPx(), 1.dp.toPx()),
            style = Stroke(width = strokeWidth)
        )
    }
}

@Composable
fun RadialProgressIndicator(
    progress: Float,
    color: Color,
    trackColor: Color,
    label: String,
    percentText: String,
    modifier: Modifier = Modifier
) {
    val clampedProgress = progress.coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = clampedProgress,
        animationSpec = tween(durationMillis = 800),
        label = "radialProgress"
    )

    Box(
        modifier = modifier.size(100.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidthPx = 8.dp.toPx()
            val sizeMin = size.minDimension
            val chartSize = Size(sizeMin - strokeWidthPx, sizeMin - strokeWidthPx)
            val topLeft = Offset(strokeWidthPx / 2, strokeWidthPx / 2)

            drawArc(
                color = trackColor,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = strokeWidthPx),
                topLeft = topLeft,
                size = chartSize
            )

            drawArc(
                color = color,
                startAngle = -90f,
                sweepAngle = animatedProgress * 360f,
                useCenter = false,
                style = Stroke(width = strokeWidthPx, cap = StrokeCap.Round),
                topLeft = topLeft,
                size = chartSize
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = percentText,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
        }
    }
}

@Composable
fun TrendingUpIcon(
    modifier: Modifier = Modifier,
    tint: Color = Color.Unspecified
) {
    Canvas(modifier = modifier.size(24.dp)) {
        val strokeWidth = 2.dp.toPx()
        val path = Path().apply {
            moveTo(size.width * 0.15f, size.height * 0.8f)
            lineTo(size.width * 0.45f, size.height * 0.5f)
            lineTo(size.width * 0.65f, size.height * 0.65f)
            lineTo(size.width * 0.85f, size.height * 0.3f)
        }
        drawPath(
            path = path,
            color = tint,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
        )
        
        val arrowHead = Path().apply {
            moveTo(size.width * 0.65f, size.height * 0.3f)
            lineTo(size.width * 0.85f, size.height * 0.3f)
            lineTo(size.width * 0.85f, size.height * 0.5f)
        }
        drawPath(
            path = arrowHead,
            color = tint,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
        )
    }
}

@Composable
fun ExportIcon(
    modifier: Modifier = Modifier,
    tint: Color = Color.Unspecified
) {
    Canvas(modifier = modifier.size(24.dp)) {
        val strokeWidth = 2.dp.toPx()
        
        // Draw the tray (bracket) at the bottom
        val trayPath = Path().apply {
            moveTo(size.width * 0.2f, size.height * 0.6f)
            lineTo(size.width * 0.2f, size.height * 0.8f)
            lineTo(size.width * 0.8f, size.height * 0.8f)
            lineTo(size.width * 0.8f, size.height * 0.6f)
        }
        drawPath(
            path = trayPath,
            color = tint,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
        )
        
        // Draw the arrow down line
        drawLine(
            color = tint,
            start = Offset(size.width * 0.5f, size.height * 0.2f),
            end = Offset(size.width * 0.5f, size.height * 0.6f),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round
        )
        
        // Draw arrow head
        val arrowHead = Path().apply {
            moveTo(size.width * 0.35f, size.height * 0.45f)
            lineTo(size.width * 0.5f, size.height * 0.6f)
            lineTo(size.width * 0.65f, size.height * 0.45f)
        }
        drawPath(
            path = arrowHead,
            color = tint,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
        )
    }
}


