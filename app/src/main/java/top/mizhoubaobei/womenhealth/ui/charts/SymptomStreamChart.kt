package top.mizhoubaobei.womenhealth.ui.charts

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import top.mizhoubaobei.womenhealth.domain.model.DayPatternStats

@Composable
fun SymptomStreamChart(
    past90DaysData: List<DayPatternStats>,
    animProgress: State<Float>,
    modifier: Modifier = Modifier
) {
    if (past90DaysData.isEmpty()) return
    val textMeasurer = rememberTextMeasurer()

    Canvas(
        modifier = modifier.fillMaxSize()
    ) {
        val w = size.width
        val h = size.height

        val paddingLeft = 32.dp.toPx()
        val paddingRight = 16.dp.toPx()
        val paddingTop = 16.dp.toPx()
        val paddingBottom = 24.dp.toPx()

        val chartW = w - paddingLeft - paddingRight
        val chartH = h - paddingTop - paddingBottom

        val samplingSize = 15
        val stepSize = past90DaysData.size / samplingSize
        val drawnPoints = (0 until samplingSize).map { index ->
            val matchIdx = (index * stepSize).coerceAtMost(past90DaysData.size - 1)
            past90DaysData[matchIdx]
        }

        val axisSegments = 4
        for (i in 0..axisSegments) {
            val py = paddingTop + (chartH / axisSegments) * i
            drawLine(
                color = Color.LightGray.copy(alpha = 0.35f),
                start = Offset(paddingLeft, py),
                end = Offset(w - paddingRight, py),
                strokeWidth = 1.dp.toPx()
            )

            val scoreVal = 10f - (i * (10f / axisSegments))
            drawText(
                textMeasurer = textMeasurer,
                text = "${scoreVal.toInt()}",
                style = TextStyle(fontSize = 9.sp, color = Color.Gray),
                topLeft = Offset(8.dp.toPx(), py - 6.dp.toPx())
            )
        }

        fun getCoordinates(index: Int, score: Float, totalCount: Int): Offset {
            val px = paddingLeft + (chartW / (totalCount - 1)) * index
            val percentY = score / 10f
            val py = paddingTop + chartH * (1f - percentY)
            return Offset(px, py)
        }

        val discomfortPoints = drawnPoints.mapIndexed { idx, point ->
            getCoordinates(idx, point.discomfortScore, drawnPoints.size)
        }

        if (discomfortPoints.isNotEmpty()) {
            val pPath = Path()
            val fillPath = Path()

            discomfortPoints.forEachIndexed { idx, pt ->
                val targetY = getCoordinates(idx, 0f, discomfortPoints.size).y
                val animatedY = targetY + (pt.y - targetY) * animProgress.value
                val animatedPt = Offset(pt.x, animatedY)

                if (idx == 0) {
                    pPath.moveTo(animatedPt.x, animatedPt.y)
                    fillPath.moveTo(animatedPt.x, animatedPt.y)
                } else {
                    val prevPt = discomfortPoints[idx - 1]
                    val animatedPrevY = targetY + (prevPt.y - targetY) * animProgress.value
                    val controlX1 = prevPt.x + (animatedPt.x - prevPt.x) / 3f
                    val controlX2 = prevPt.x + 2f * (animatedPt.x - prevPt.x) / 3f

                    pPath.cubicTo(
                        controlX1, animatedPrevY,
                        controlX2, animatedPt.y,
                        animatedPt.x, animatedPt.y
                    )
                    fillPath.cubicTo(
                        controlX1, animatedPrevY,
                        controlX2, animatedPt.y,
                        animatedPt.x, animatedPt.y
                    )
                }

                if (idx == discomfortPoints.size - 1) {
                    fillPath.lineTo(animatedPt.x, h - paddingBottom)
                    fillPath.lineTo(discomfortPoints[0].x, h - paddingBottom)
                    fillPath.close()
                }
            }

            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFFDA4AF).copy(alpha = 0.35f),
                        Color.Transparent
                    )
                )
            )

            drawPath(
                path = pPath,
                color = Color(0xFFF43F5E),
                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }

        val moodPoints = drawnPoints.mapIndexed { idx, point ->
            getCoordinates(idx, point.moodScore, drawnPoints.size)
        }

        if (moodPoints.isNotEmpty()) {
            val moodPath = Path()
            val fillMoodPath = Path()

            moodPoints.forEachIndexed { idx, pt ->
                val targetY = getCoordinates(idx, 5f, moodPoints.size).y
                val animatedY = targetY + (pt.y - targetY) * animProgress.value
                val animatedPt = Offset(pt.x, animatedY)

                if (idx == 0) {
                    moodPath.moveTo(animatedPt.x, animatedPt.y)
                    fillMoodPath.moveTo(animatedPt.x, animatedPt.y)
                } else {
                    val prevPt = moodPoints[idx - 1]
                    val animatedPrevY = targetY + (prevPt.y - targetY) * animProgress.value
                    val controlX1 = prevPt.x + (animatedPt.x - prevPt.x) / 3f
                    val controlX2 = prevPt.x + 2f * (animatedPt.x - prevPt.x) / 3f

                    moodPath.cubicTo(
                        controlX1, animatedPrevY,
                        controlX2, animatedPt.y,
                        animatedPt.x, animatedPt.y
                    )
                    fillMoodPath.cubicTo(
                        controlX1, animatedPrevY,
                        controlX2, animatedPt.y,
                        animatedPt.x, animatedPt.y
                    )
                }

                if (idx == moodPoints.size - 1) {
                    fillMoodPath.lineTo(animatedPt.x, h - paddingBottom)
                    fillMoodPath.lineTo(moodPoints[0].x, h - paddingBottom)
                    fillMoodPath.close()
                }
            }

            drawPath(
                path = fillMoodPath,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF818CF8).copy(alpha = 0.22f),
                        Color.Transparent
                    )
                )
            )

            drawPath(
                path = moodPath,
                color = Color(0xFF6366F1),
                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }

        val startDay = drawnPoints.firstOrNull()?.date
        val endDay = drawnPoints.lastOrNull()?.date
        if (startDay != null && endDay != null) {
            val textPaint = android.graphics.Paint().apply {
                color = android.graphics.Color.GRAY
                textSize = 10.sp.toPx()
                textAlign = android.graphics.Paint.Align.LEFT
            }
            drawContext.canvas.nativeCanvas.drawText(
                "${startDay.monthValue}/${startDay.dayOfMonth}",
                paddingLeft,
                h - 6.dp.toPx(),
                textPaint
            )

            textPaint.textAlign = android.graphics.Paint.Align.RIGHT
            drawContext.canvas.nativeCanvas.drawText(
                "${endDay.monthValue}/${endDay.dayOfMonth}",
                w - paddingRight,
                h - 6.dp.toPx(),
                textPaint
            )
        }
    }
}
