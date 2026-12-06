package com.example.merchant_hub.ui.common

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke

@Composable
fun IconDashboardGrid(modifier: Modifier = Modifier, tint: Color) {
    Canvas(modifier = modifier) {
        val sw = size.minDimension * 0.1f
        val gap = size.minDimension * 0.14f
        val box = (size.minDimension - gap - sw * 2f) / 2f
        val r = CornerRadius(size.minDimension * 0.1f)
        val stroke = Stroke(width = sw, cap = StrokeCap.Round, join = StrokeJoin.Round)
        drawRoundRect(tint, Offset(sw, sw), Size(box, box), r, stroke)
        drawRoundRect(tint, Offset(sw + box + gap, sw), Size(box, box), r, stroke)
        drawRoundRect(tint, Offset(sw, sw + box + gap), Size(box, box), r, stroke)
        drawRoundRect(tint, Offset(sw + box + gap, sw + box + gap), Size(box, box), r, stroke)
    }
}

@Composable
fun IconOrdersDoc(modifier: Modifier = Modifier, tint: Color) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val sw = size.minDimension * 0.09f
        val stroke = Stroke(width = sw, cap = StrokeCap.Round, join = StrokeJoin.Round)
        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.18f, h * 0.10f),
            size = Size(w * 0.64f, h * 0.80f),
            cornerRadius = CornerRadius(w * 0.12f),
            style = stroke
        )
        drawLine(tint, Offset(w * 0.34f, h * 0.36f), Offset(w * 0.66f, h * 0.36f), sw, StrokeCap.Round)
        drawLine(tint, Offset(w * 0.34f, h * 0.54f), Offset(w * 0.66f, h * 0.54f), sw, StrokeCap.Round)
        drawLine(tint, Offset(w * 0.34f, h * 0.72f), Offset(w * 0.54f, h * 0.72f), sw, StrokeCap.Round)
    }
}

@Composable
fun IconCustomersGroup(modifier: Modifier = Modifier, tint: Color) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val sw = size.minDimension * 0.09f
        val stroke = Stroke(width = sw, cap = StrokeCap.Round, join = StrokeJoin.Round)
        drawCircle(tint, radius = w * 0.16f, center = Offset(w * 0.38f, h * 0.32f), style = stroke)
        val p1 = Path().apply {
            moveTo(w * 0.12f, h * 0.82f)
            cubicTo(w * 0.12f, h * 0.58f, w * 0.64f, h * 0.58f, w * 0.64f, h * 0.82f)
        }
        drawPath(p1, tint, style = stroke)
        drawCircle(tint, radius = w * 0.13f, center = Offset(w * 0.70f, h * 0.36f), style = stroke)
        val p2 = Path().apply {
            moveTo(w * 0.68f, h * 0.62f)
            cubicTo(w * 0.84f, h * 0.63f, w * 0.90f, h * 0.72f, w * 0.90f, h * 0.82f)
        }
        drawPath(p2, tint, style = stroke)
    }
}

@Composable
fun IconSettingsGear(modifier: Modifier = Modifier, tint: Color) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val sw = size.minDimension * 0.09f
        val stroke = Stroke(width = sw, cap = StrokeCap.Round, join = StrokeJoin.Round)
        drawCircle(tint, radius = w * 0.16f, center = Offset(w * 0.5f, h * 0.5f), style = stroke)
        drawCircle(tint, radius = w * 0.34f, center = Offset(w * 0.5f, h * 0.5f), style = stroke)
        drawLine(tint, Offset(w * 0.5f, h * 0.06f), Offset(w * 0.5f, h * 0.16f), sw, StrokeCap.Round)
        drawLine(tint, Offset(w * 0.5f, h * 0.84f), Offset(w * 0.5f, h * 0.94f), sw, StrokeCap.Round)
        drawLine(tint, Offset(w * 0.06f, h * 0.5f), Offset(w * 0.16f, h * 0.5f), sw, StrokeCap.Round)
        drawLine(tint, Offset(w * 0.84f, h * 0.5f), Offset(w * 0.94f, h * 0.5f), sw, StrokeCap.Round)
    }
}

@Composable
fun IconSearch(modifier: Modifier = Modifier, tint: Color) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val sw = size.minDimension * 0.1f
        drawCircle(tint, radius = w * 0.30f, center = Offset(w * 0.44f, h * 0.44f), style = Stroke(sw))
        drawLine(tint, Offset(w * 0.66f, h * 0.66f), Offset(w * 0.88f, h * 0.88f), sw, StrokeCap.Round)
    }
}

@Composable
fun IconPlus(modifier: Modifier = Modifier, tint: Color) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val sw = size.minDimension * 0.12f
        drawLine(tint, Offset(w * 0.5f, h * 0.18f), Offset(w * 0.5f, h * 0.82f), sw, StrokeCap.Round)
        drawLine(tint, Offset(w * 0.18f, h * 0.5f), Offset(w * 0.82f, h * 0.5f), sw, StrokeCap.Round)
    }
}

@Composable
fun IconChevronRight(modifier: Modifier = Modifier, tint: Color) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val sw = size.minDimension * 0.11f
        val path = Path().apply {
            moveTo(w * 0.36f, h * 0.20f)
            lineTo(w * 0.68f, h * 0.50f)
            lineTo(w * 0.36f, h * 0.80f)
        }
        drawPath(path, tint, style = Stroke(sw, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
fun IconTruck(modifier: Modifier = Modifier, tint: Color) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val sw = size.minDimension * 0.09f
        val stroke = Stroke(sw, cap = StrokeCap.Round, join = StrokeJoin.Round)
        drawRoundRect(tint, Offset(w * 0.08f, h * 0.24f), Size(w * 0.54f, h * 0.44f), CornerRadius(w * 0.06f), stroke)
        val cab = Path().apply {
            moveTo(w * 0.62f, h * 0.38f)
            lineTo(w * 0.80f, h * 0.38f)
            lineTo(w * 0.92f, h * 0.52f)
            lineTo(w * 0.92f, h * 0.68f)
            lineTo(w * 0.62f, h * 0.68f)
        }
        drawPath(cab, tint, style = stroke)
        drawCircle(tint, radius = w * 0.09f, center = Offset(w * 0.28f, h * 0.76f), style = stroke)
        drawCircle(tint, radius = w * 0.09f, center = Offset(w * 0.76f, h * 0.76f), style = stroke)
    }
}

@Composable
fun IconFilter(modifier: Modifier = Modifier, tint: Color) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val sw = size.minDimension * 0.1f
        val path = Path().apply {
            moveTo(w * 0.14f, h * 0.22f)
            lineTo(w * 0.86f, h * 0.22f)
            lineTo(w * 0.58f, h * 0.54f)
            lineTo(w * 0.58f, h * 0.80f)
            lineTo(w * 0.42f, h * 0.72f)
            lineTo(w * 0.42f, h * 0.54f)
            close()
        }
        drawPath(path, tint, style = Stroke(sw, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
fun IconDownload(modifier: Modifier = Modifier, tint: Color) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val sw = size.minDimension * 0.1f
        drawLine(tint, Offset(w * 0.5f, h * 0.16f), Offset(w * 0.5f, h * 0.64f), sw, StrokeCap.Round)
        val arrow = Path().apply {
            moveTo(w * 0.32f, h * 0.48f)
            lineTo(w * 0.50f, h * 0.66f)
            lineTo(w * 0.68f, h * 0.48f)
        }
        drawPath(arrow, tint, style = Stroke(sw, cap = StrokeCap.Round, join = StrokeJoin.Round))
        val tray = Path().apply {
            moveTo(w * 0.18f, h * 0.70f)
            lineTo(w * 0.18f, h * 0.84f)
            lineTo(w * 0.82f, h * 0.84f)
            lineTo(w * 0.82f, h * 0.70f)
        }
        drawPath(tray, tint, style = Stroke(sw, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
fun IconTrash(modifier: Modifier = Modifier, tint: Color) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val sw = size.minDimension * 0.09f
        val stroke = Stroke(sw, cap = StrokeCap.Round, join = StrokeJoin.Round)
        drawLine(tint, Offset(w * 0.18f, h * 0.26f), Offset(w * 0.82f, h * 0.26f), sw, StrokeCap.Round)
        drawLine(tint, Offset(w * 0.38f, h * 0.14f), Offset(w * 0.62f, h * 0.14f), sw, StrokeCap.Round)
        drawRoundRect(tint, Offset(w * 0.26f, h * 0.26f), Size(w * 0.48f, h * 0.60f), CornerRadius(w * 0.08f), stroke)
        drawLine(tint, Offset(w * 0.42f, h * 0.42f), Offset(w * 0.42f, h * 0.72f), sw, StrokeCap.Round)
        drawLine(tint, Offset(w * 0.58f, h * 0.42f), Offset(w * 0.58f, h * 0.72f), sw, StrokeCap.Round)
    }
}

@Composable
fun IconQrScan(modifier: Modifier = Modifier, tint: Color) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val sw = size.minDimension * 0.1f
        val stroke = Stroke(sw, cap = StrokeCap.Round, join = StrokeJoin.Round)
        val c = w * 0.22f
        val p = w * 0.14f
        drawPath(Path().apply { moveTo(p, p + c); lineTo(p, p); lineTo(p + c, p) }, tint, style = stroke)
        drawPath(Path().apply { moveTo(w - p - c, p); lineTo(w - p, p); lineTo(w - p, p + c) }, tint, style = stroke)
        drawPath(Path().apply { moveTo(p, h - p - c); lineTo(p, h - p); lineTo(p + c, h - p) }, tint, style = stroke)
        drawPath(Path().apply { moveTo(w - p - c, h - p); lineTo(w - p, h - p); lineTo(w - p, h - p - c) }, tint, style = stroke)
        drawLine(tint, Offset(w * 0.28f, h * 0.5f), Offset(w * 0.72f, h * 0.5f), sw, StrokeCap.Round)
    }
}

@Composable
fun IconChat(modifier: Modifier = Modifier, tint: Color) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val sw = size.minDimension * 0.09f
        val stroke = Stroke(sw, cap = StrokeCap.Round, join = StrokeJoin.Round)
        drawRoundRect(tint, Offset(w * 0.14f, h * 0.18f), Size(w * 0.72f, h * 0.52f), CornerRadius(w * 0.14f), stroke)
        drawLine(tint, Offset(w * 0.30f, h * 0.38f), Offset(w * 0.70f, h * 0.38f), sw, StrokeCap.Round)
        drawLine(tint, Offset(w * 0.30f, h * 0.52f), Offset(w * 0.56f, h * 0.52f), sw, StrokeCap.Round)
        val tail = Path().apply {
            moveTo(w * 0.32f, h * 0.70f)
            lineTo(w * 0.24f, h * 0.86f)
            lineTo(w * 0.48f, h * 0.70f)
        }
        drawPath(tail, tint, style = stroke)
    }
}

@Composable
fun IconCheckCircle(modifier: Modifier = Modifier, tint: Color) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val sw = size.minDimension * 0.095f
        val stroke = Stroke(sw, cap = StrokeCap.Round, join = StrokeJoin.Round)
        drawCircle(tint, radius = w * 0.40f, center = Offset(w * 0.5f, h * 0.5f), style = stroke)
        val check = Path().apply {
            moveTo(w * 0.32f, h * 0.52f)
            lineTo(w * 0.45f, h * 0.64f)
            lineTo(w * 0.68f, h * 0.38f)
        }
        drawPath(check, tint, style = stroke)
    }
}

@Composable
fun IconBookmark(modifier: Modifier = Modifier, tint: Color, filled: Boolean = false) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val sw = size.minDimension * 0.095f
        val path = Path().apply {
            moveTo(w * 0.24f, h * 0.16f)
            lineTo(w * 0.76f, h * 0.16f)
            lineTo(w * 0.76f, h * 0.86f)
            lineTo(w * 0.50f, h * 0.67f)
            lineTo(w * 0.24f, h * 0.86f)
            close()
        }
        if (filled) {
            drawPath(path, tint, style = Fill)
        } else {
            drawPath(path, tint, style = Stroke(sw, cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
    }
}
