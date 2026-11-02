package com.example.merchant_hub.ui.auth.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun IconGoogle(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val s = size.width / 24f

        val bluePath = Path().apply {
            moveTo(23.75f * s, 12.27f * s)
            cubicTo(23.75f * s, 11.57f * s, 23.69f * s, 10.87f * s, 23.56f * s, 10.2f * s)
            lineTo(12f * s, 10.2f * s)
            lineTo(12f * s, 14.71f * s)
            lineTo(18.6f * s, 14.71f * s)
            cubicTo(18.31f * s, 16.23f * s, 17.46f * s, 17.51f * s, 16.2f * s, 18.35f * s)
            lineTo(20.08f * s, 21.36f * s)
            cubicTo(22.35f * s, 19.27f * s, 23.75f * s, 16.19f * s, 23.75f * s, 12.27f * s)
            close()
        }
        drawPath(bluePath, Color(0xFF4285F4))

        val greenPath = Path().apply {
            moveTo(12f * s, 24f * s)
            cubicTo(15.24f * s, 24f * s, 17.95f * s, 22.92f * s, 19.93f * s, 21.09f * s)
            lineTo(16.05f * s, 18.08f * s)
            cubicTo(14.97f * s, 18.8f * s, 13.6f * s, 19.24f * s, 12f * s, 19.24f * s)
            cubicTo(8.88f * s, 19.24f * s, 6.23f * s, 17.14f * s, 5.28f * s, 14.31f * s)
            lineTo(1.25f * s, 17.37f * s)
            cubicTo(3.26f * s, 21.36f * s, 7.37f * s, 24f * s, 12f * s, 24f * s)
            close()
        }
        drawPath(greenPath, Color(0xFF34A853))

        val yellowPath = Path().apply {
            moveTo(5.28f * s, 14.31f * s)
            cubicTo(5.03f * s, 13.59f * s, 4.9f * s, 12.82f * s, 4.9f * s, 12f * s)
            cubicTo(4.9f * s, 11.18f * s, 5.04f * s, 10.41f * s, 5.28f * s, 9.69f * s)
            lineTo(1.25f * s, 6.63f * s)
            cubicTo(0.45f * s, 8.24f * s, 0f, 10.06f * s, 0f, 12f * s)
            cubicTo(0f, 13.94f * s, 0.45f * s, 15.76f * s, 1.25f * s, 17.37f * s)
            lineTo(5.28f * s, 14.31f * s)
            close()
        }
        drawPath(yellowPath, Color(0xFFFBBC05))

        val redPath = Path().apply {
            moveTo(12f * s, 4.76f * s)
            cubicTo(13.77f * s, 4.76f * s, 15.35f * s, 5.37f * s, 16.6f * s, 6.56f * s)
            lineTo(20.02f * s, 3.14f * s)
            cubicTo(17.95f * s, 1.2f * s, 15.24f * s, 0f, 12f * s, 0f)
            cubicTo(7.37f * s, 0f, 3.26f * s, 2.64f * s, 1.25f * s, 6.63f * s)
            lineTo(5.28f * s, 9.69f * s)
            cubicTo(6.23f * s, 6.86f * s, 8.88f * s, 4.76f * s, 12f * s, 4.76f * s)
            close()
        }
        drawPath(redPath, Color(0xFFEA4335))
    }
}

@Composable
fun IconAtSign(
    modifier: Modifier = Modifier,
    tint: Color = Color(0xFF64748B),
    strokeWidth: Dp = 1.6.dp
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val sw = strokeWidth.toPx()

        drawCircle(tint, radius = w * 0.2f, center = Offset(w * 0.5f, h * 0.5f), style = Stroke(sw))

        val outer = Path().apply {
            moveTo(w * 0.7f, h * 0.5f)
            lineTo(w * 0.7f, h * 0.65f)
            quadraticTo(w * 0.7f, h * 0.85f, w * 0.5f, h * 0.85f)
            arcTo(
                rect = Rect(w * 0.15f, h * 0.15f, w * 0.85f, h * 0.85f),
                startAngleDegrees = 90f,
                sweepAngleDegrees = 320f,
                forceMoveTo = false
            )
        }
        drawPath(outer, tint, style = Stroke(sw, cap = StrokeCap.Round))
    }
}

@Composable
fun IconHubLogo(
    modifier: Modifier = Modifier,
    tint: Color = Color(0xFF4F46E5)
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        val center = Offset(w * 0.5f, h * 0.5f)
        val n1 = Offset(w * 0.22f, h * 0.32f)
        val n2 = Offset(w * 0.78f, h * 0.32f)
        val n3 = Offset(w * 0.28f, h * 0.78f)
        val n4 = Offset(w * 0.72f, h * 0.78f)

        val sw = 2.dp.toPx()
        drawLine(tint.copy(alpha = 0.6f), center, n1, sw)
        drawLine(tint.copy(alpha = 0.6f), center, n2, sw)
        drawLine(tint.copy(alpha = 0.6f), center, n3, sw)
        drawLine(tint.copy(alpha = 0.6f), center, n4, sw)

        drawCircle(tint, radius = w * 0.16f, center = center)
        drawCircle(Color.White, radius = w * 0.07f, center = center)

        drawCircle(tint, radius = w * 0.11f, center = n1)
        drawCircle(tint, radius = w * 0.11f, center = n2)
        drawCircle(tint, radius = w * 0.11f, center = n3)
        drawCircle(tint, radius = w * 0.11f, center = n4)
    }
}

@Composable
fun IconLock(
    modifier: Modifier = Modifier,
    tint: Color = Color(0xFF64748B),
    strokeWidth: Dp = 1.6.dp
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val sw = strokeWidth.toPx()

        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.18f, h * 0.42f),
            size = Size(w * 0.64f, h * 0.48f),
            cornerRadius = CornerRadius(w * 0.12f, w * 0.12f),
            style = Stroke(sw)
        )

        val shackle = Path().apply {
            moveTo(w * 0.32f, h * 0.42f)
            lineTo(w * 0.32f, h * 0.26f)
            arcTo(
                rect = Rect(w * 0.32f, h * 0.1f, w * 0.68f, h * 0.42f),
                startAngleDegrees = 180f,
                sweepAngleDegrees = 180f,
                forceMoveTo = false
            )
            lineTo(w * 0.68f, h * 0.42f)
        }
        drawPath(shackle, tint, style = Stroke(sw, cap = StrokeCap.Round))

        drawCircle(tint, radius = w * 0.06f, center = Offset(w * 0.5f, h * 0.62f))
        drawLine(tint, Offset(w * 0.5f, h * 0.62f), Offset(w * 0.5f, h * 0.74f), sw)
    }
}

@Composable
fun IconEye(
    modifier: Modifier = Modifier,
    tint: Color = Color(0xFF64748B),
    strokeWidth: Dp = 1.6.dp
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val sw = strokeWidth.toPx()

        val eyePath = Path().apply {
            moveTo(w * 0.1f, h * 0.5f)
            quadraticTo(w * 0.5f, h * 0.12f, w * 0.9f, h * 0.5f)
            quadraticTo(w * 0.5f, h * 0.88f, w * 0.1f, h * 0.5f)
            close()
        }
        drawPath(eyePath, tint, style = Stroke(sw, join = StrokeJoin.Round))
        drawCircle(tint, radius = w * 0.16f, center = Offset(w * 0.5f, h * 0.5f))
    }
}

@Composable
fun IconEyeOff(
    modifier: Modifier = Modifier,
    tint: Color = Color(0xFF64748B),
    strokeWidth: Dp = 1.6.dp
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val sw = strokeWidth.toPx()

        val eyePath = Path().apply {
            moveTo(w * 0.1f, h * 0.5f)
            quadraticTo(w * 0.5f, h * 0.12f, w * 0.9f, h * 0.5f)
            quadraticTo(w * 0.5f, h * 0.88f, w * 0.1f, h * 0.5f)
            close()
        }
        drawPath(eyePath, tint, style = Stroke(sw, join = StrokeJoin.Round))
        drawCircle(tint, radius = w * 0.15f, center = Offset(w * 0.5f, h * 0.5f))
        drawLine(tint, Offset(w * 0.15f, h * 0.15f), Offset(w * 0.85f, h * 0.85f), sw, cap = StrokeCap.Round)
    }
}

@Composable
fun IconLightning(
    modifier: Modifier = Modifier,
    tint: Color = Color(0xFF6366F1)
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        val path = Path().apply {
            moveTo(w * 0.56f, h * 0.08f)
            lineTo(w * 0.22f, h * 0.54f)
            lineTo(w * 0.48f, h * 0.54f)
            lineTo(w * 0.42f, h * 0.92f)
            lineTo(w * 0.78f, h * 0.44f)
            lineTo(w * 0.52f, h * 0.44f)
            close()
        }
        drawPath(path, tint)
    }
}

@Composable
fun IconTruck(
    modifier: Modifier = Modifier,
    tint: Color = Color(0xFF0D9488),
    strokeWidth: Dp = 1.6.dp
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val sw = strokeWidth.toPx()

        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.1f, h * 0.24f),
            size = Size(w * 0.5f, h * 0.46f),
            cornerRadius = CornerRadius(w * 0.06f, w * 0.06f),
            style = Stroke(sw)
        )

        val cab = Path().apply {
            moveTo(w * 0.6f, h * 0.36f)
            lineTo(w * 0.78f, h * 0.36f)
            lineTo(w * 0.9f, h * 0.52f)
            lineTo(w * 0.9f, h * 0.7f)
            lineTo(w * 0.6f, h * 0.7f)
        }
        drawPath(cab, tint, style = Stroke(sw, join = StrokeJoin.Round))

        drawCircle(tint, radius = w * 0.09f, center = Offset(w * 0.28f, h * 0.76f))
        drawCircle(tint, radius = w * 0.09f, center = Offset(w * 0.76f, h * 0.76f))
    }
}

@Composable
fun IconAnalyticsChart(
    modifier: Modifier = Modifier,
    tint: Color = Color(0xFFF59E0B),
    strokeWidth: Dp = 1.6.dp
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val sw = strokeWidth.toPx()

        val barW = w * 0.18f
        drawRoundRect(
            color = tint.copy(alpha = 0.5f),
            topLeft = Offset(w * 0.12f, h * 0.5f),
            size = Size(barW, h * 0.4f),
            cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
        )
        drawRoundRect(
            color = tint.copy(alpha = 0.75f),
            topLeft = Offset(w * 0.41f, h * 0.32f),
            size = Size(barW, h * 0.58f),
            cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
        )
        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.7f, h * 0.16f),
            size = Size(barW, h * 0.74f),
            cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
        )

        val line = Path().apply {
            moveTo(w * 0.21f, h * 0.42f)
            lineTo(w * 0.5f, h * 0.24f)
            lineTo(w * 0.79f, h * 0.12f)
        }
        drawPath(line, tint, style = Stroke(sw, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
fun IconShieldCheck(
    modifier: Modifier = Modifier,
    tint: Color = Color(0xFF10B981),
    strokeWidth: Dp = 1.6.dp
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val sw = strokeWidth.toPx()

        val shield = Path().apply {
            moveTo(w * 0.5f, h * 0.1f)
            lineTo(w * 0.85f, h * 0.24f)
            quadraticTo(w * 0.85f, h * 0.64f, w * 0.5f, h * 0.9f)
            quadraticTo(w * 0.15f, h * 0.64f, w * 0.15f, h * 0.24f)
            close()
        }
        drawPath(shield, tint, style = Stroke(sw, join = StrokeJoin.Round))

        val check = Path().apply {
            moveTo(w * 0.34f, h * 0.48f)
            lineTo(w * 0.46f, h * 0.6f)
            lineTo(w * 0.68f, h * 0.36f)
        }
        drawPath(check, tint, style = Stroke(sw, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
fun IconArrowForward(
    modifier: Modifier = Modifier,
    tint: Color = Color.White,
    strokeWidth: Dp = 2.dp
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val sw = strokeWidth.toPx()

        drawLine(tint, Offset(w * 0.15f, h * 0.5f), Offset(w * 0.82f, h * 0.5f), sw, cap = StrokeCap.Round)

        val arrow = Path().apply {
            moveTo(w * 0.55f, h * 0.22f)
            lineTo(w * 0.85f, h * 0.5f)
            lineTo(w * 0.55f, h * 0.78f)
        }
        drawPath(arrow, tint, style = Stroke(sw, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
fun IconArrowBack(
    modifier: Modifier = Modifier,
    tint: Color = Color.White,
    strokeWidth: Dp = 2.dp
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val sw = strokeWidth.toPx()

        drawLine(tint, Offset(w * 0.85f, h * 0.5f), Offset(w * 0.18f, h * 0.5f), sw, cap = StrokeCap.Round)

        val arrow = Path().apply {
            moveTo(w * 0.45f, h * 0.22f)
            lineTo(w * 0.15f, h * 0.5f)
            lineTo(w * 0.45f, h * 0.78f)
        }
        drawPath(arrow, tint, style = Stroke(sw, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
fun IconSun(
    modifier: Modifier = Modifier,
    tint: Color = Color(0xFFF59E0B),
    strokeWidth: Dp = 1.8.dp
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val sw = strokeWidth.toPx()
        val c = Offset(w * 0.5f, h * 0.5f)

        drawCircle(tint, radius = w * 0.22f, center = c, style = Stroke(sw))

        val r1 = w * 0.32f
        val r2 = w * 0.44f
        for (i in 0 until 8) {
            val angle = i * (PI / 4)
            val cosVal = cos(angle).toFloat()
            val sinVal = sin(angle).toFloat()
            drawLine(
                color = tint,
                start = Offset(c.x + r1 * cosVal, c.y + r1 * sinVal),
                end = Offset(c.x + r2 * cosVal, c.y + r2 * sinVal),
                strokeWidth = sw,
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
fun IconMoon(
    modifier: Modifier = Modifier,
    tint: Color = Color(0xFF818CF8),
    strokeWidth: Dp = 1.8.dp
) {
    Canvas(modifier = modifier) {
        val s = size.width / 24f
        val sw = strokeWidth.toPx()

        val moon = Path().apply {
            moveTo(21f * s, 12.79f * s)
            cubicTo(
                20.25f * s, 17.96f * s,
                15.96f * s, 22f * s,
                10.79f * s, 22f * s
            )
            cubicTo(
                5.38f * s, 22f * s,
                1f * s, 17.62f * s,
                1f * s, 12.21f * s
            )
            cubicTo(
                1f * s, 7.04f * s,
                5.04f * s, 2.75f * s,
                10.21f * s, 2f * s
            )
            cubicTo(
                9.46f * s, 3.8f * s,
                9.03f * s, 5.79f * s,
                9.03f * s, 7.88f * s
            )
            cubicTo(
                9.03f * s, 13.91f * s,
                13.91f * s, 18.79f * s,
                19.94f * s, 18.79f * s
            )
            cubicTo(
                20.31f * s, 18.79f * s,
                20.67f * s, 18.77f * s,
                21f * s, 18.73f * s
            )
            close()
        }
        drawPath(moon, tint, style = Stroke(sw, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}
