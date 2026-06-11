package com.example.expenseplanner_tracker.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.expenseplanner_tracker.R
import com.example.expenseplanner_tracker.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun AppLogo(
    calendarScale: Float,
    calendarAlpha: Float,
    arrowProgress: Float,
    checkProgress: Float,
    coinOffsets: List<Float>,
    coinAlphas: List<Float>,
    extraScale: Float,
    extraAlpha: Float,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(220.dp)) {
        val W = size.width
        val H = size.height

        // 1. Draw Calendar (scaled and faded dynamically)
        if (calendarAlpha > 0f) {
            withTransform({
                scale(calendarScale, calendarScale, pivot = Offset(W * 0.5f, H * 0.4f))
            }) {
                // Outer binding loops (rings) on top
                val ringW = W * 0.045f
                val ringH = H * 0.11f
                val ringColor = Color(0xFFB0BEC5)
                val ringOutlineColor = Color(0xFF0C1F2E)

                // Left loop
                drawRoundRect(
                    color = ringOutlineColor,
                    topLeft = Offset(W * 0.33f - 2.dp.toPx(), H * 0.07f),
                    size = Size(ringW + 4.dp.toPx(), ringH),
                    cornerRadius = CornerRadius(4.dp.toPx())
                )
                drawRoundRect(
                    color = ringColor,
                    topLeft = Offset(W * 0.33f, H * 0.07f + 2.dp.toPx()),
                    size = Size(ringW, ringH - 4.dp.toPx()),
                    cornerRadius = CornerRadius(4.dp.toPx())
                )

                // Right loop
                drawRoundRect(
                    color = ringOutlineColor,
                    topLeft = Offset(W * 0.63f - 2.dp.toPx(), H * 0.07f),
                    size = Size(ringW + 4.dp.toPx(), ringH),
                    cornerRadius = CornerRadius(4.dp.toPx())
                )
                drawRoundRect(
                    color = ringColor,
                    topLeft = Offset(W * 0.63f, H * 0.07f + 2.dp.toPx()),
                    size = Size(ringW, ringH - 4.dp.toPx()),
                    cornerRadius = CornerRadius(4.dp.toPx())
                )

                // Calendar Clip Path
                val calClip = Path().apply {
                    addRoundRect(
                        RoundRect(
                            left = W * 0.22f,
                            top = H * 0.14f,
                            right = W * 0.78f,
                            bottom = H * 0.62f,
                            cornerRadius = CornerRadius(14.dp.toPx())
                        )
                    )
                }

                // Draw calendar base with outline
                drawPath(
                    path = calClip,
                    color = Color(0xFF0C1F2E),
                    style = Stroke(width = 6.dp.toPx(), join = StrokeJoin.Round)
                )

                // Fill white body (clipped)
                clipPath(calClip) {
                    drawRect(color = Color.White)

                    // Draw blue header
                    drawRect(
                        color = Color(0xFF2979FF),
                        size = Size(W, H * 0.14f),
                        topLeft = Offset(0f, H * 0.14f)
                    )

                    // Draw grid lines inside white body
                    val rowStart = H * 0.28f
                    val rowHeight = (H * 0.62f - rowStart) / 3f
                    val colWidth = (W * 0.78f - W * 0.22f) / 3f

                    // Horizontal grid lines
                    drawRect(color = Color(0xFFECEFF1), topLeft = Offset(W * 0.22f, rowStart + rowHeight), size = Size(W * 0.56f, 1.5.dp.toPx()))
                    drawRect(color = Color(0xFFECEFF1), topLeft = Offset(W * 0.22f, rowStart + rowHeight * 2), size = Size(W * 0.56f, 1.5.dp.toPx()))

                    // Vertical grid lines
                    drawRect(color = Color(0xFFECEFF1), topLeft = Offset(W * 0.22f + colWidth, rowStart), size = Size(1.5.dp.toPx(), H * 0.34f))
                    drawRect(color = Color(0xFFECEFF1), topLeft = Offset(W * 0.22f + colWidth * 2, rowStart), size = Size(1.5.dp.toPx(), H * 0.34f))

                    // Draw calendar checkmarks
                    // Row 1 Col 1 (Blue)
                    drawCheckmark(W * 0.31f, rowStart + rowHeight * 0.5f, isGreen = false, checkProgress)
                    // Row 1 Col 2 (Blue)
                    drawCheckmark(W * 0.50f, rowStart + rowHeight * 0.5f, isGreen = false, checkProgress)
                    // Row 1 Col 3 (Green)
                    drawCheckmark(W * 0.69f, rowStart + rowHeight * 0.5f, isGreen = true, checkProgress)
                    // Row 2 Col 1 (Blue)
                    drawCheckmark(W * 0.31f, rowStart + rowHeight * 1.5f, isGreen = false, checkProgress)
                }
            }
        }

        // 2. Draw Coin Stacks (Staggered bouncy offsets)
        // Silver-blue coins (3 stack)
        val silverX = W * 0.34f
        val silverYBase = H * 0.74f
        val coinGap = 8.dp.toPx()

        drawCoin(silverX, silverYBase - coinOffsets[0], isGold = false, coinAlphas[0])
        drawCoin(silverX, silverYBase - coinGap - coinOffsets[1], isGold = false, coinAlphas[1])
        drawCoin(silverX, silverYBase - coinGap * 2 - coinOffsets[2], isGold = false, coinAlphas[2])

        // Gold coins (4 stack)
        val goldX = W * 0.47f
        val goldYBase = H * 0.76f
        drawCoin(goldX, goldYBase - coinOffsets[3], isGold = true, coinAlphas[3])
        drawCoin(goldX, goldYBase - coinGap - coinOffsets[4], isGold = true, coinAlphas[4])
        drawCoin(goldX, goldYBase - coinGap * 2 - coinOffsets[5], isGold = true, coinAlphas[5])
        drawCoin(goldX, goldYBase - coinGap * 3 - coinOffsets[6], isGold = true, coinAlphas[6])

        // 3. Draw Looping Green Arrow (curves are static, zigzag growth line is animated)
        val loopPath = Path().apply {
            moveTo(W * 0.44f, H * 0.81f)
            cubicTo(
                W * 0.28f, H * 0.88f,
                W * 0.12f, H * 0.76f,
                W * 0.15f, H * 0.56f
            )
        }

        // Draw loop outline
        drawPath(
            path = loopPath,
            color = Color(0xFF0C1F2E),
            style = Stroke(width = 16.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        // Draw loop fill
        drawPath(
            path = loopPath,
            color = Color(0xFF76D254),
            style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        // Draw animated growth line
        if (arrowProgress > 0f) {
            val growthPath = Path().apply {
                moveTo(W * 0.31f, H * 0.62f)
                lineTo(W * 0.48f, H * 0.45f)
                lineTo(W * 0.59f, H * 0.55f)
                lineTo(W * 0.82f, H * 0.25f)
            }

            val pathMeasure = android.graphics.PathMeasure(growthPath.asAndroidPath(), false)
            val pathLength = pathMeasure.length
            val segmentPath = Path()

            val stopDistance = pathLength * arrowProgress
            pathMeasure.getSegment(0f, stopDistance, segmentPath.asAndroidPath(), true)

            // Draw growth line outline
            drawPath(
                path = segmentPath,
                color = Color(0xFF0C1F2E),
                style = Stroke(width = 16.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
            // Draw growth line fill
            drawPath(
                path = segmentPath,
                color = Color(0xFF76D254),
                style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            )

            // Draw Arrowhead at the current end of the line
            // Draw Arrowhead at the end of the line
            if (arrowProgress > 0.95f) {
                val peakX = W * 1.1f
                val peakY = H * 0.001f * 0.001f
                val headW = 20.dp.toPx()
                val headL = 24.dp.toPx()

                withTransform({
                    translate(peakX, peakY)
                    // The incoming segment angle is roughly -52 degrees
                    rotate(degrees = -52f)
                }) {
                    val headOutlinePath = Path().apply {
                        moveTo(0f, 0f)
                        lineTo(-headL, -headW / 1.6f)
                        lineTo(-headL, headW / 1.6f)
                        close()
                    }
                    drawPath(
                        path = headOutlinePath,
                        color = Color(0xFF0C1F2E),
                        style = Stroke(width = 8.dp.toPx(), join = StrokeJoin.Round)
                    )
                    drawPath(
                        path = headOutlinePath,
                        color = Color(0xFF76D254)
                    )
                }
            }
        }

        // 4. Draw Dollar sign "$" and Letter "P"
        if (extraAlpha > 0f) {
            drawIntoCanvas { canvas ->
                canvas.save()
                canvas.scale(extraScale, extraScale, pivotX = W * 0.66f, pivotY = H * 0.73f)

                // Outline Dollar Sign
                val dollarOutlinePaint = android.graphics.Paint().apply {
                    textSize = 36.dp.toPx()
                    color = android.graphics.Color.parseColor("#0C1F2E")
                    style = android.graphics.Paint.Style.STROKE
                    strokeWidth = 6.dp.toPx()
                    strokeJoin = android.graphics.Paint.Join.ROUND
                    strokeCap = android.graphics.Paint.Cap.ROUND
                    isFakeBoldText = true
                    alpha = (extraAlpha * 255).toInt()
                }

                // Fill Dollar Sign
                val dollarFillPaint = android.graphics.Paint().apply {
                    textSize = 36.dp.toPx()
                    color = android.graphics.Color.parseColor("#E5A93B")
                    style = android.graphics.Paint.Style.FILL
                    isFakeBoldText = true
                    alpha = (extraAlpha * 255).toInt()
                }

                canvas.nativeCanvas.drawText("$", W * 0.58f, H * 0.77f, dollarOutlinePaint)
                canvas.nativeCanvas.drawText("$", W * 0.58f, H * 0.77f, dollarFillPaint)

                // Outline P
                val pOutlinePaint = android.graphics.Paint().apply {
                    textSize = 52.dp.toPx()
                    color = android.graphics.Color.parseColor("#0C1F2E")
                    style = android.graphics.Paint.Style.STROKE
                    strokeWidth = 7.dp.toPx()
                    strokeJoin = android.graphics.Paint.Join.ROUND
                    strokeCap = android.graphics.Paint.Cap.ROUND
                    isFakeBoldText = true
                    alpha = (extraAlpha * 255).toInt()
                }

                // Fill P
                val pFillPaint = android.graphics.Paint().apply {
                    textSize = 52.dp.toPx()
                    color = android.graphics.Color.parseColor("#76D254")
                    style = android.graphics.Paint.Style.FILL
                    isFakeBoldText = true
                    alpha = (extraAlpha * 255).toInt()
                }

                canvas.nativeCanvas.drawText("P", W * 0.68f, H * 0.77f, pOutlinePaint)
                canvas.nativeCanvas.drawText("P", W * 0.68f, H * 0.77f, pFillPaint)

                canvas.restore()
            }
        }
    }
}

private fun DrawScope.drawCheckmark(centerX: Float, centerY: Float, isGreen: Boolean, progress: Float) {
    if (progress <= 0f) return
    val size = 9.dp.toPx()
    val checkPath = Path().apply {
        moveTo(centerX - size * 0.45f, centerY)
        lineTo(centerX - size * 0.1f, centerY + size * 0.35f)
        lineTo(centerX + size * 0.55f, centerY - size * 0.35f)
    }

    val pathMeasure = android.graphics.PathMeasure(checkPath.asAndroidPath(), false)
    val segment = Path()
    pathMeasure.getSegment(0f, pathMeasure.length * progress, segment.asAndroidPath(), true)

    drawPath(
        path = segment,
        color = if (isGreen) Color(0xFF76D254) else Color(0xFF2979FF),
        style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
}

private fun DrawScope.drawCoin(x: Float, y: Float, isGold: Boolean, alpha: Float) {
    if (alpha <= 0f) return
    val cw = 30.dp.toPx()
    val ch = 9.dp.toPx()
    val eh = 5.dp.toPx()

    val outlineColor = Color(0xFF0C1F2E).copy(alpha = alpha)
    val bodyColor = (if (isGold) Color(0xFFE5A93B) else Color(0xFF6FAAD4)).copy(alpha = alpha)
    val faceColor = (if (isGold) Color(0xFFFFD54F) else Color(0xFFA5D6A7).copy(alpha = 0f) /* In image: gold is yellow, blue-coin top is blue-ish silver */).let {
        if (isGold) it else Color(0xFFB0D4F5)
    }.copy(alpha = alpha)

    // Extruded side body path
    val bodyPath = Path().apply {
        moveTo(x - cw / 2f, y)
        lineTo(x - cw / 2f, y + eh)
        quadraticTo(x, y + eh + ch, x + cw / 2f, y + eh)
        lineTo(x + cw / 2f, y)
        quadraticTo(x, y + ch, x - cw / 2f, y)
    }

    // Outer shade body outline
    drawPath(
        path = bodyPath,
        color = outlineColor,
        style = Stroke(width = 5.dp.toPx(), join = StrokeJoin.Round)
    )

    // Fill body shade
    drawPath(
        path = bodyPath,
        color = bodyColor
    )

    // Top face ellipse
    val facePath = Path().apply {
        addOval(Rect(x - cw / 2f, y - ch / 2f, x + cw / 2f, y + ch / 2f))
    }

    drawPath(
        path = facePath,
        color = outlineColor,
        style = Stroke(width = 4.dp.toPx())
    )

    drawPath(
        path = facePath,
        color = faceColor
    )
}

@Composable
fun SplashScreenView(
    onSplashFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val calendarScale = remember { Animatable(0.6f) }
    val calendarAlpha = remember { Animatable(0f) }
    val arrowProgress = remember { Animatable(0f) }
    val checkProgress = remember { Animatable(0f) }
    val coinOffsets = remember { mutableStateListOf(120f, 120f, 120f, 120f, 120f, 120f, 120f) }
    val coinAlphas = remember { mutableStateListOf(0f, 0f, 0f, 0f, 0f, 0f, 0f) }
    val extraAlpha = remember { Animatable(0f) }
    val extraScale = remember { Animatable(0.5f) }
    val textAlpha = remember { Animatable(0f) }
    val textTranslationY = remember { Animatable(20f) }
    val screenAlpha = remember { Animatable(1f) }

    LaunchedEffect(Unit) {
        // 1. Calendar entry
        launch {
            calendarAlpha.animateTo(1f, tween(500))
        }
        launch {
            calendarScale.animateTo(1f, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMediumLow))
        }

        // 2. Arrow path-drawing (delay 300ms)
        launch {
            delay(300)
            arrowProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 1300, easing = FastOutSlowInEasing)
            )
        }

        // 3. Calendar Checkmarks (delay 600ms)
        launch {
            delay(600)
            checkProgress.animateTo(1f, tween(900))
        }

        // 4. Staggered Coin Stacking (delay 800ms)
        // Silver coins: index 0 to 2
        launch {
            delay(800)
            for (i in 0..2) {
                launch {
                    animate(
                        initialValue = 120f,
                        targetValue = 0f,
                        animationSpec = spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessMediumLow)
                    ) { value, _ ->
                        coinOffsets[i] = value
                        coinAlphas[i] = 1f
                    }
                }
                delay(150)
            }
        }
        // Gold coins: index 3 to 6
        launch {
            delay(1100)
            for (i in 3..6) {
                launch {
                    animate(
                        initialValue = 120f,
                        targetValue = 0f,
                        animationSpec = spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessMediumLow)
                    ) { value, _ ->
                        coinOffsets[i] = value
                        coinAlphas[i] = 1f
                    }
                }
                delay(120)
            }
        }

        // 5. Dollar & P text (delay 1400ms)
        launch {
            delay(1400)
            launch {
                extraAlpha.animateTo(1f, tween(400))
            }
            launch {
                extraScale.animateTo(1f, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMediumLow))
            }
        }

        // 6. Text/tagline (delay 1600ms)
        launch {
            delay(1600)
            launch {
                textAlpha.animateTo(1f, tween(700))
            }
            launch {
                textTranslationY.animateTo(0f, tween(700))
            }
        }

        // Hold complete screen briefly
        delay(2600)

        // 7. Fade out screen transition
        screenAlpha.animateTo(0f, tween(400))
        onSplashFinished()
    }

    // Gradient background matching app icon background
    val isDark = isSystemInDarkTheme()
    val bgModifier = modifier
        .fillMaxSize()
        .alpha(screenAlpha.value)
        .background(
            brush = if (isDark) {
                Brush.linearGradient(
                    colors = listOf(Color(0xFF1E8391), Color(0xFF0C182A)),
                    start = Offset(0f, 0f),
                    end = Offset.Infinite
                )
            } else {
                Brush.linearGradient(
                    colors = listOf(Color(0xFFE5F1F4), Color(0xFFD3E2F2)),
                    start = Offset(0f, 0f),
                    end = Offset.Infinite
                )
            }
        )

    Box(
        modifier = bgModifier,
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // High fidelity animated Logo matching the image icon
            AppLogo(
                calendarScale = calendarScale.value,
                calendarAlpha = calendarAlpha.value,
                arrowProgress = arrowProgress.value,
                checkProgress = checkProgress.value,
                coinOffsets = coinOffsets,
                coinAlphas = coinAlphas,
                extraScale = extraScale.value,
                extraAlpha = extraAlpha.value
            )

            Spacer(modifier = Modifier.height(28.dp))

            // Animated App Name
            Text(
                text = stringResource(R.string.app_name),
                fontFamily = PoppinsFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 28.sp,
                color = if (isDark) Color.White else LightOnBackground,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .alpha(textAlpha.value)
                    .offset(y = textTranslationY.value.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Animated Subtitle/Tagline
            Text(
                text = stringResource(R.string.tagline),
                fontFamily = PoppinsFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp,
                color = (if (isDark) Color.White else LightOnBackground).copy(alpha = 0.6f),
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .alpha(textAlpha.value)
                    .offset(y = (textTranslationY.value * 1.3f).dp)
            )
        }
    }
}

@Preview
@Composable
fun SplashPreview() {
    ExpensePlannerTrackerTheme(darkTheme = true) {
        SplashScreenView(onSplashFinished = {})
    }
}

@Preview(showBackground = true)
@Composable
fun AppLogoPreview() {
    ExpensePlannerTrackerTheme(darkTheme = true) {
        Box(
            modifier = Modifier
                .size(240.dp)
                .background(Color(0xFF0C182A)),
            contentAlignment = Alignment.Center
        ) {
            AppLogo(
                calendarScale = 1f,
                calendarAlpha = 1f,
                arrowProgress = 1f,
                checkProgress = 1f,
                coinOffsets = listOf(0f, 0f, 0f, 0f, 0f, 0f, 0f),
                coinAlphas = listOf(1f, 1f, 1f, 1f, 1f, 1f, 1f),
                extraScale = 1f,
                extraAlpha = 1f
            )
        }
    }
}