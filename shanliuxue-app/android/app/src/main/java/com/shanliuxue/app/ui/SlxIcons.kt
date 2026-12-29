package com.shanliuxue.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.StrokeCap as Cap
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.sin

/**
 * H5 同款 2px 线性图标（Canvas 手绘，避免依赖额外 icon 包、避免文字符号变形）。
 * kind 见 when 分支；坐标系按 24x24 归一化后缩放到 size。
 */
@Composable
fun SlxIcon(
    kind: String,
    size: Dp = 22.dp,
    color: Color = SlxColors.BrandBlack,
    filled: Boolean = false,
    strokeWidth: Dp = 1.8.dp,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.then(Modifier.size(size))) {
        val s = this.size.minDimension
        val sw = strokeWidth.toPx()
        val st = Stroke(width = sw, cap = Cap.Round, join = StrokeJoin.Round)
        fun o(x: Float, y: Float) = Offset(x / 24f * s, y / 24f * s)
        fun line(x1: Float, y1: Float, x2: Float, y2: Float) =
            drawLine(color, o(x1, y1), o(x2, y2), strokeWidth = sw, cap = Cap.Round)
        fun path(points: List<Pair<Float, Float>>, close: Boolean = false, fill: Boolean = false) {
            val p = Path()
            points.forEachIndexed { i, (x, y) -> if (i == 0) p.moveTo(x / 24f * s, y / 24f * s) else p.lineTo(x / 24f * s, y / 24f * s) }
            if (close) p.close()
            drawPath(p, color, style = if (fill) Fill else st)
        }
        fun circle(cx: Float, cy: Float, r: Float, fill: Boolean = false) =
            drawCircle(color, radius = r / 24f * s, center = o(cx, cy), style = if (fill) Fill else st)
        fun roundRect(l: Float, t: Float, r: Float, b: Float, rad: Float, fill: Boolean = false) =
            drawRoundRect(color, topLeft = o(l, t), size = Size((r - l) / 24f * s, (b - t) / 24f * s),
                cornerRadius = CornerRadius(rad / 24f * s, rad / 24f * s), style = if (fill) Fill else st)

        when (kind) {
            "back" -> path(listOf(15f to 5f, 8f to 12f, 15f to 19f))
            "chevronRight", "arrowRightThin" -> path(listOf(9f to 5f, 16f to 12f, 9f to 19f))
            "arrowDown" -> path(listOf(6f to 9f, 12f to 15f, 18f to 9f))
            "arrowUp" -> path(listOf(6f to 15f, 12f to 9f, 18f to 15f))
            "arrowRight" -> { line(4f, 12f, 19f, 12f); path(listOf(13f to 6f, 19f to 12f, 13f to 18f)) }
            "search" -> { circle(11f, 11f, 6.4f); line(15.6f, 15.6f, 20f, 20f) }
            "plus" -> { line(12f, 5f, 12f, 19f); line(5f, 12f, 19f, 12f) }
            "close" -> { line(6f, 6f, 18f, 18f); line(18f, 6f, 6f, 18f) }
            "chat" -> {
                circle(12f, 11f, 8f)
                path(listOf(6.5f to 17.3f, 4.4f to 21f, 10.6f to 18.5f))
                circle(8.6f, 11f, 0.9f, true); circle(12f, 11f, 0.9f, true); circle(15.4f, 11f, 0.9f, true)
            }
            "heart" -> {
                val p = Path().apply {
                    moveTo(12f / 24f * s, 20f / 24f * s)
                    cubicTo(5f / 24f * s, 15.3f / 24f * s, 3f / 24f * s, 11.5f / 24f * s, 5f / 24f * s, 8.2f / 24f * s)
                    cubicTo(6.8f / 24f * s, 5.6f / 24f * s, 10.2f / 24f * s, 5.7f / 24f * s, 12f / 24f * s, 8.4f / 24f * s)
                    cubicTo(13.8f / 24f * s, 5.7f / 24f * s, 17.2f / 24f * s, 5.6f / 24f * s, 19f / 24f * s, 8.2f / 24f * s)
                    cubicTo(21f / 24f * s, 11.5f / 24f * s, 19f / 24f * s, 15.3f / 24f * s, 12f / 24f * s, 20f / 24f * s)
                    close()
                }
                drawPath(p, color, style = if (filled) Fill else st)
            }
            "comment" -> {
                roundRect(4f, 5f, 20f, 17f, 3f)
                line(8f, 9.5f, 16f, 9.5f); line(8f, 12.8f, 13.5f, 12.8f)
                path(listOf(8.5f to 17f, 8.5f to 20.2f, 12.5f to 17f))
            }
            "star" -> {
                val p = Path()
                for (i in 0 until 10) {
                    val r = if (i % 2 == 0) 8.6f else 3.7f
                    val a = Math.toRadians(-90.0 + i * 36.0)
                    val x = (12f + r * cos(a)).toFloat() / 24f * s
                    val y = (12.4f + r * sin(a)).toFloat() / 24f * s
                    if (i == 0) p.moveTo(x, y) else p.lineTo(x, y)
                }
                p.close()
                drawPath(p, color, style = if (filled) Fill else st)
            }
            "scan" -> {
                path(listOf(9f to 4f, 4f to 4f, 4f to 9f)); path(listOf(15f to 4f, 20f to 4f, 20f to 9f))
                path(listOf(20f to 15f, 20f to 20f, 15f to 20f)); path(listOf(9f to 20f, 4f to 20f, 4f to 15f))
                line(8f, 12f, 16f, 12f)
            }
            "headset" -> {
                drawArc(color, startAngle = 180f, sweepAngle = 180f, useCenter = false,
                    topLeft = o(4.5f, 4.5f), size = Size(15f / 24f * s, 15f / 24f * s), style = st)
                roundRect(3.2f, 13f, 6.6f, 20f, 1.6f)
                roundRect(17.4f, 13f, 20.8f, 20f, 1.6f)
                path(listOf(18f to 20f, 18f to 21.4f, 14.5f to 21.4f))
            }
            "sun" -> {
                circle(12f, 12f, 4.2f)
                for (i in 0 until 8) {
                    val a = Math.toRadians(i * 45.0)
                    line((12 + 7.3 * cos(a)).toFloat(), (12 + 7.3 * sin(a)).toFloat(),
                        (12 + 10 * cos(a)).toFloat(), (12 + 10 * sin(a)).toFloat())
                }
            }
            "bag" -> {
                roundRect(5f, 8f, 19f, 20f, 2.5f)
                path(listOf(8.5f to 8f, 8.5f to 6.5f))
                drawArc(color, 180f, 180f, false, topLeft = o(8.5f, 4.8f), size = Size(7f / 24f * s, 7f / 24f * s), style = st)
                path(listOf(15.5f to 8f, 15.5f to 6.5f))
            }
            "idcard" -> {
                roundRect(3f, 5f, 21f, 19f, 2.5f)
                circle(8.2f, 11f, 2f)
                line(13f, 10f, 18f, 10f); line(13f, 14f, 17f, 14f); line(6f, 16f, 10.5f, 16f)
            }
            "clock" -> {
                circle(12f, 12f, 8.2f); path(listOf(12f to 7.5f, 12f to 12f, 15.5f to 14f))
            }
            "camera" -> {
                roundRect(4f, 7f, 20f, 20f, 3f)
                path(listOf(8f to 7f, 9.4f to 4.6f, 14.6f to 4.6f, 16f to 7f))
                circle(12f, 13.5f, 3.4f)
            }
            "swap" -> {
                line(5f, 9f, 19f, 9f); path(listOf(15f to 5.5f, 19f to 9f, 15f to 12.5f))
                line(19f, 15f, 5f, 15f); path(listOf(9f to 11.5f, 5f to 15f, 9f to 18.5f))
            }
            "edit" -> {
                path(listOf(4f to 20f, 7.2f to 19f, 19f to 7.2f, 16.8f to 5f, 5f to 16.8f, 4f to 20f), close = false)
                line(14.8f, 7f, 17f, 9.2f)
            }
            "pie" -> {
                circle(12f, 12f, 8.2f)
                line(12f, 12f, 12f, 3.8f)
                line(12f, 12f, 18.5f, 16f)
            }
            "refresh" -> {
                drawArc(color, -60f, 285f, false, topLeft = o(4.5f, 4.5f), size = Size(15f / 24f * s, 15f / 24f * s), style = st)
                path(listOf(14.8f to 4f, 19.5f to 6.6f, 16.5f to 10.5f))
            }
            "users" -> {
                circle(9f, 8.5f, 3f)
                drawArc(color, 190f, 160f, false, topLeft = o(3f, 11f), size = Size(12f / 24f * s, 11f / 24f * s), style = st)
                circle(16.5f, 8.5f, 2.4f)
                drawArc(color, 200f, 140f, false, topLeft = o(12.5f, 11.5f), size = Size(9f / 24f * s, 9f / 24f * s), style = st)
            }
            "bagGift" -> {
                roundRect(5f, 8f, 19f, 20f, 2.5f)
                line(5f, 12f, 19f, 12f); line(12f, 8f, 12f, 20f)
                drawArc(color, 180f, 180f, false, topLeft = o(7f, 4.5f), size = Size(5f / 24f * s, 6f / 24f * s), style = st)
                drawArc(color, 0f, 180f, false, topLeft = o(12f, 4.5f), size = Size(5f / 24f * s, 6f / 24f * s), style = st)
            }
            "card" -> {
                roundRect(3.5f, 5.5f, 20.5f, 18.5f, 2.5f)
                line(3.5f, 10f, 20.5f, 10f); line(7f, 14.5f, 11f, 14.5f)
            }
            "doc" -> {
                path(listOf(6f to 3.5f, 14f to 3.5f, 19f to 8.5f, 19f to 20.5f, 6f to 20.5f, 6f to 3.5f))
                path(listOf(14f to 3.5f, 14f to 8.5f, 19f to 8.5f))
                line(9f, 12.5f, 16f, 12.5f); line(9f, 16f, 14f, 16f)
            }
            "check" -> path(listOf(5f to 12.5f, 10f to 17.5f, 19f to 7f))
            "circleCheck" -> {
                circle(12f, 12f, 8.5f); path(listOf(8f to 12f, 11f to 15f, 16f to 9.2f))
            }
            "more" -> {
                circle(5.5f, 12f, 1.5f, true); circle(12f, 12f, 1.5f, true); circle(18.5f, 12f, 1.5f, true)
            }
            "message" -> {
                roundRect(3.5f, 5f, 20.5f, 17.5f, 4f)
                path(listOf(8f to 17.5f, 6.5f to 21f, 11.5f to 17.5f))
            }
            "send" -> {
                roundRect(4f, 6f, 20f, 18f, 3f)
                path(listOf(4.5f to 7f, 12f to 13f, 19.5f to 7f))
            }
            "image" -> {
                roundRect(4f, 5f, 20f, 19f, 2.5f); circle(9f, 10f, 1.6f)
                path(listOf(4.8f to 17f, 9.5f to 13f, 13f to 16f, 16f to 13.5f, 19.2f to 16.5f))
            }
            "bookmark" -> {
                path(listOf(6f to 4f, 18f to 4f, 18f to 20.5f, 12f to 16.5f, 6f to 20.5f, 6f to 4f))
            }
            "building" -> {
                roundRect(4f, 7f, 20f, 20f, 2f)
                path(listOf(12f to 4f, 12f to 7f))
                line(9f, 11f, 9f, 12f); line(15f, 11f, 15f, 12f)
                line(9f, 15f, 9f, 16f); line(15f, 15f, 15f, 16f)
                path(listOf(10f to 20f, 10f to 17f, 14f to 17f, 14f to 20f))
            }
            "user" -> {
                circle(12f, 8f, 3.6f)
                drawArc(color, 190f, 160f, false, topLeft = o(4f, 12f), size = Size(16f / 24f * s, 12f / 24f * s), style = st)
            }
            "cap" -> {
                path(listOf(2.8f to 9f, 12f to 4.5f, 21.2f to 9f, 12f to 13.5f, 2.8f to 9f))
                path(listOf(6.5f to 11f, 6.5f to 16f, 12f to 19f, 17.5f to 16f, 17.5f to 11f))
                line(20.2f, 9.2f, 20.2f, 15f)
            }
            "spark" -> {
                line(12f, 3f, 12f, 7f); line(12f, 17f, 12f, 21f); line(3f, 12f, 7f, 12f)
                line(17f, 12f, 21f, 12f); line(5.6f, 5.6f, 8.4f, 8.4f); line(15.6f, 15.6f, 18.4f, 18.4f)
                line(18.4f, 5.6f, 15.6f, 8.4f); line(8.4f, 15.6f, 5.6f, 18.4f)
            }
            "shield" -> {
                path(listOf(12f to 3.5f, 19f to 6.2f, 19f to 11.5f, 16f to 17f, 12f to 20.5f, 8f to 17f, 5f to 11.5f, 5f to 6.2f, 12f to 3.5f))
                path(listOf(8.6f to 12f, 11f to 14.4f, 15.5f to 9.5f))
            }
            "mic" -> {
                roundRect(9f, 3.5f, 15f, 14f, 3f)
                drawArc(color, 0f, 180f, false, topLeft = o(5.5f, 8f), size = Size(13f / 24f * s, 11f / 24f * s), style = st)
                line(12f, 19f, 12f, 21.5f); line(8.5f, 21.5f, 15.5f, 21.5f)
            }
            else -> circle(12f, 12f, 7f)
        }
    }
}