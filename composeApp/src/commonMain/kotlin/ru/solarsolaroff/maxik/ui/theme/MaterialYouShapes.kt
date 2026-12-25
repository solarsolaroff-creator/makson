package ru.solarsolaroff.maxik.ui.theme

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Decorative Material You "wallpaper" shapes drifting slowly behind the UI.
 *
 * Every shape turns around its own centre with a long, linear animation
 * (70–160 seconds per turn), so the motion is calm instead of fast or abrupt.
 */
@Composable
internal fun MaterialYouShapesOverlay(modifier: Modifier = Modifier) {
    val cs = MaterialTheme.colorScheme
    val light = isLightTheme()
    val alpha = if (light) 0.13f else 0.17f
    val primary = cs.primary.copy(alpha = alpha)
    val secondary = cs.secondary.copy(alpha = alpha)
    val tertiary = cs.tertiary.copy(alpha = alpha)
    val primarySoft = cs.primaryContainer.copy(alpha = alpha * 0.9f)
    val tertiarySoft = cs.tertiaryContainer.copy(alpha = alpha * 0.9f)

    val transition = rememberInfiniteTransition(label = "materialYouShapes")
    val flowerAngle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(durationMillis = 120_000, easing = LinearEasing)),
        label = "flower",
    )
    val blobAngle by transition.animateFloat(
        initialValue = 360f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(tween(durationMillis = 160_000, easing = LinearEasing)),
        label = "blob",
    )
    val ringAngle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(durationMillis = 90_000, easing = LinearEasing)),
        label = "ring",
    )
    val leafAngle by transition.animateFloat(
        initialValue = 360f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(tween(durationMillis = 140_000, easing = LinearEasing)),
        label = "leaf",
    )
    val starAngle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(durationMillis = 70_000, easing = LinearEasing)),
        label = "star",
    )
    val waveAngle by transition.animateFloat(
        initialValue = 360f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(tween(durationMillis = 110_000, easing = LinearEasing)),
        label = "wave",
    )

    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val u = min(w, h)

        // 1. Six-petal flower, upper left.
        val flowerCenter = Offset(w * 0.17f, h * 0.19f)
        val flowerR = u * 0.17f
        rotate(flowerAngle, pivot = flowerCenter) {
            repeat(6) { i ->
                rotate(i * 60f, pivot = flowerCenter) {
                    drawOval(
                        color = if (i % 2 == 0) primary else primarySoft,
                        topLeft = Offset(flowerCenter.x - flowerR * 0.30f, flowerCenter.y - flowerR * 1.05f),
                        size = Size(flowerR * 0.60f, flowerR * 0.92f),
                    )
                }
            }
            drawCircle(tertiary.copy(alpha = alpha * 1.4f), radius = flowerR * 0.24f, center = flowerCenter)
        }

        // 2. Organic blob, upper right.
        val blobCenter = Offset(w * 0.83f, h * 0.17f)
        val blobR = u * 0.21f
        rotate(blobAngle, pivot = blobCenter) {
            drawPath(blobPath(blobCenter, blobR), color = secondary)
        }

        // 3. Broken ring with a dot, lower left.
        val ringCenter = Offset(w * 0.13f, h * 0.76f)
        val ringR = u * 0.16f
        rotate(ringAngle, pivot = ringCenter) {
            drawArc(
                color = tertiary,
                startAngle = 20f,
                sweepAngle = 235f,
                useCenter = false,
                topLeft = Offset(ringCenter.x - ringR, ringCenter.y - ringR),
                size = Size(ringR * 2f, ringR * 2f),
                style = Stroke(width = ringR * 0.22f, cap = StrokeCap.Round),
            )
            drawCircle(
                color = primary.copy(alpha = alpha * 1.3f),
                radius = ringR * 0.16f,
                center = Offset(ringCenter.x + ringR * 0.72f, ringCenter.y - ringR * 0.68f),
            )
        }

        // 4. Leaf / petal pair, lower right.
        val leafCenter = Offset(w * 0.80f, h * 0.68f)
        val leafR = u * 0.17f
        rotate(leafAngle, pivot = leafCenter) {
            drawPath(leafPath(leafCenter, leafR), color = primary)
            rotate(90f, pivot = leafCenter) {
                drawPath(leafPath(leafCenter, leafR * 0.72f), color = tertiarySoft)
            }
        }

        // 5. Four-point sparkle, centre.
        val starCenter = Offset(w * 0.56f, h * 0.42f)
        val starR = u * 0.075f
        rotate(starAngle, pivot = starCenter) {
            drawPath(sparklePath(starCenter, starR), color = primarySoft)
        }

        // 6. Flowing ribbon, bottom centre.
        val waveCenter = Offset(w * 0.48f, h * 0.89f)
        val waveR = u * 0.25f
        rotate(waveAngle, pivot = waveCenter) {
            drawPath(
                path = ribbonPath(waveCenter, waveR),
                color = secondary,
                style = Stroke(width = u * 0.032f, cap = StrokeCap.Round, join = StrokeJoin.Round),
            )
        }

        // 7. Small floating dots for the Material You confetti feel.
        val dots = listOf(
            Triple(0.38f, 0.12f, primary),
            Triple(0.90f, 0.43f, tertiary),
            Triple(0.30f, 0.55f, secondary),
            Triple(0.66f, 0.77f, primarySoft),
            Triple(0.08f, 0.44f, tertiarySoft),
        )
        dots.forEachIndexed { index, (fx, fy, color) ->
            val angle = (((index * 53) + flowerAngle * 0.25) * PI / 180.0)
            val drift = u * 0.012f
            drawCircle(
                color = color.copy(alpha = alpha * 0.9f),
                radius = u * (0.012f + 0.004f * (index % 3)),
                center = Offset(
                    w * fx + cos(angle).toFloat() * drift,
                    h * fy + sin(angle).toFloat() * drift,
                ),
            )
        }
    }
}

private fun blobPath(center: Offset, r: Float): Path =
    Path().apply {
        moveTo(center.x, center.y - r)
        cubicTo(center.x + r * 0.72f, center.y - r * 0.96f, center.x + r * 1.04f, center.y - r * 0.28f, center.x + r * 0.92f, center.y + r * 0.16f)
        cubicTo(center.x + r * 0.82f, center.y + r * 0.62f, center.x + r * 0.30f, center.y + r * 0.98f, center.x - r * 0.12f, center.y + r * 0.86f)
        cubicTo(center.x - r * 0.58f, center.y + r * 0.74f, center.x - r * 1.02f, center.y + r * 0.36f, center.x - r * 0.94f, center.y - r * 0.14f)
        cubicTo(center.x - r * 0.88f, center.y - r * 0.58f, center.x - r * 0.46f, center.y - r * 1.02f, center.x, center.y - r)
        close()
    }

private fun leafPath(center: Offset, r: Float): Path =
    Path().apply {
        moveTo(center.x - r * 0.75f, center.y + r * 0.65f)
        cubicTo(center.x - r * 0.65f, center.y - r * 0.35f, center.x + r * 0.15f, center.y - r * 0.9f, center.x + r * 0.78f, center.y - r * 0.68f)
        cubicTo(center.x + r * 0.74f, center.y + r * 0.08f, center.x + r * 0.16f, center.y + r * 0.78f, center.x - r * 0.75f, center.y + r * 0.65f)
        close()
    }

private fun sparklePath(center: Offset, r: Float): Path =
    Path().apply {
        val inner = r * 0.28f
        for (i in 0 until 8) {
            val angle = ((i * 45 - 90) * PI / 180.0)
            val radius = if (i % 2 == 0) r else inner
            val x = center.x + cos(angle).toFloat() * radius
            val y = center.y + sin(angle).toFloat() * radius
            if (i == 0) moveTo(x, y) else lineTo(x, y)
        }
        close()
    }

private fun ribbonPath(center: Offset, r: Float): Path =
    Path().apply {
        moveTo(center.x - r, center.y)
        cubicTo(center.x - r * 0.55f, center.y - r * 0.55f, center.x - r * 0.15f, center.y + r * 0.55f, center.x + r * 0.15f, center.y)
        cubicTo(center.x + r * 0.45f, center.y - r * 0.55f, center.x + r * 0.70f, center.y + r * 0.30f, center.x + r, center.y - r * 0.10f)
    }
