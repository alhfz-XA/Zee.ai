package com.zeeai.app.ui.components

import android.graphics.BlurMaskFilter
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.zeeai.app.ui.theme.LocalZeePalette
import kotlin.math.cos
import kotlin.math.sin

fun Modifier.neumorphicShadow(
    cornerRadius: Dp = 24.dp,
    blurRadius: Dp = 14.dp,
    offsetY: Dp = 6.dp,
    offsetX: Dp = 4.dp,
    darkShadowColor: Color = Color(0x22000000),
    lightShadowColor: Color = Color(0xCCFFFFFF)
): Modifier = this.drawBehind {
    val radiusPx = cornerRadius.toPx()
    val blurPx = blurRadius.toPx()
    val offXPx = offsetX.toPx()
    val offYPx = offsetY.toPx()

    drawIntoCanvas { canvas ->
        val darkPaint = Paint().apply {
            asFrameworkPaint().apply {
                isAntiAlias = true
                color = darkShadowColor.toArgb()
                maskFilter = BlurMaskFilter(blurPx, BlurMaskFilter.Blur.NORMAL)
            }
        }
        val lightPaint = Paint().apply {
            asFrameworkPaint().apply {
                isAntiAlias = true
                color = lightShadowColor.toArgb()
                maskFilter = BlurMaskFilter(blurPx, BlurMaskFilter.Blur.NORMAL)
            }
        }

        // Top-left soft highlight
        canvas.drawRoundRect(
            left = -offXPx / 2f,
            top = -offYPx / 2f,
            right = size.width - offXPx / 2f,
            bottom = size.height - offYPx / 2f,
            radiusX = radiusPx,
            radiusY = radiusPx,
            paint = lightPaint
        )

        // Bottom-right soft drop shadow
        canvas.drawRoundRect(
            left = offXPx,
            top = offYPx,
            right = size.width + offXPx,
            bottom = size.height + offYPx,
            radiusX = radiusPx,
            radiusY = radiusPx,
            paint = darkPaint
        )
    }
}

@Composable
fun FloatingCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 22.dp,
    surfaceColor: Color = LocalZeePalette.current.cardSurface,
    content: @Composable BoxScope.() -> Unit
) {
    val palette = LocalZeePalette.current
    Box(
        modifier = modifier
            .neumorphicShadow(
                cornerRadius = cornerRadius,
                darkShadowColor = palette.shadowDark,
                lightShadowColor = palette.shadowLight
            )
            .clip(RoundedCornerShape(cornerRadius))
            .background(surfaceColor),
        content = content
    )
}

@Composable
fun FloatingCircleButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 46.dp,
    surfaceColor: Color = LocalZeePalette.current.cardSurface,
    content: @Composable BoxScope.() -> Unit
) {
    val palette = LocalZeePalette.current
    Box(
        modifier = modifier
            .size(size)
            .neumorphicShadow(
                cornerRadius = size / 2,
                blurRadius = 12.dp,
                offsetX = 3.dp,
                offsetY = 5.dp,
                darkShadowColor = palette.shadowDark,
                lightShadowColor = palette.shadowLight
            )
            .clip(CircleShape)
            .background(surfaceColor)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center,
        content = content
    )
}

// --- Custom Monochrome Line Icons (Zero Emoji, Zero Color) ---

@Composable
fun SunLineIcon(color: Color, modifier: Modifier = Modifier.size(20.dp)) {
    Canvas(modifier = modifier) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val innerR = size.minDimension * 0.22f
        val rayStart = size.minDimension * 0.34f
        val rayEnd = size.minDimension * 0.46f
        val stroke = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round)

        drawCircle(color = color, radius = innerR, center = center, style = stroke)
        for (i in 0 until 8) {
            val angle = Math.toRadians(i * 45.0)
            val start = Offset(
                center.x + (rayStart * cos(angle)).toFloat(),
                center.y + (rayStart * sin(angle)).toFloat()
            )
            val end = Offset(
                center.x + (rayEnd * cos(angle)).toFloat(),
                center.y + (rayEnd * sin(angle)).toFloat()
            )
            drawLine(color = color, start = start, end = end, strokeWidth = 1.8.dp.toPx(), cap = StrokeCap.Round)
        }
    }
}

@Composable
fun ContrastHalfCircleIcon(color: Color, modifier: Modifier = Modifier.size(20.dp)) {
    Canvas(modifier = modifier) {
        val strokeWidth = 1.8.dp.toPx()
        val radius = (size.minDimension - strokeWidth) / 2f
        val center = Offset(size.width / 2f, size.height / 2f)
        drawCircle(color = color, radius = radius, center = center, style = Stroke(width = strokeWidth))
        drawArc(
            color = color,
            startAngle = 90f,
            sweepAngle = 180f,
            useCenter = true,
            topLeft = Offset(center.x - radius, center.y - radius),
            size = Size(radius * 2, radius * 2)
        )
    }
}

@Composable
fun CrescentMoonLineIcon(color: Color, modifier: Modifier = Modifier.size(20.dp)) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val path = Path().apply {
            moveTo(w * 0.62f, h * 0.16f)
            cubicTo(w * 0.30f, h * 0.18f, w * 0.16f, h * 0.50f, w * 0.34f, h * 0.74f)
            cubicTo(w * 0.48f, h * 0.90f, w * 0.74f, h * 0.86f, w * 0.84f, h * 0.68f)
            cubicTo(w * 0.60f, h * 0.72f, w * 0.42f, h * 0.50f, w * 0.52f, h * 0.28f)
            cubicTo(w * 0.55f, h * 0.22f, w * 0.58f, h * 0.19f, w * 0.62f, h * 0.16f)
            close()
        }
        drawPath(path = path, color = color, style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round))
    }
}

@Composable
fun SendTriangleIcon(color: Color, modifier: Modifier = Modifier.size(18.dp)) {
    Canvas(modifier = modifier) {
        val path = Path().apply {
            moveTo(size.width * 0.18f, size.height * 0.15f)
            lineTo(size.width * 0.88f, size.height * 0.50f)
            lineTo(size.width * 0.18f, size.height * 0.85f)
            lineTo(size.width * 0.32f, size.height * 0.50f)
            close()
        }
        drawPath(path = path, color = color)
    }
}
