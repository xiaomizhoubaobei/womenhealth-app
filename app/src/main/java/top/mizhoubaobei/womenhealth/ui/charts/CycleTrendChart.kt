package top.mizhoubaobei.womenhealth.ui.charts
import androidx.compose.ui.res.stringResource
import top.mizhoubaobei.womenhealth.R


import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import top.mizhoubaobei.womenhealth.domain.model.CyclePoint

@Composable
fun CycleTrendChart(
    cycleTrendData: List<CyclePoint>,
    animatedProgress: Float,
    modifier: Modifier = Modifier
) {
    val textMeasurer = rememberTextMeasurer()
    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val surfaceColor = MaterialTheme.colorScheme.surface
    val neutralLabelColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
    val textStyle = TextStyle(
        fontSize = 10.sp,
        fontWeight = FontWeight.Medium,
        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height

        val leftPadding = 32.dp.toPx()
        val rightPadding = 16.dp.toPx()
        val topPadding = 20.dp.toPx()
        val bottomPadding = 24.dp.toPx()

        val chartWidth = width - leftPadding - rightPadding
        val chartHeight = height - topPadding - bottomPadding

        val minY = 15f
        val maxY = 45f
        val daysRange = maxY - minY

        fun getPixelY(days: Float): Float {
            val percentage = (days - minY) / daysRange
            return topPadding + chartHeight * (1f - percentage)
        }

        val normalYStart = getPixelY(35f)
        val normalYEnd = getPixelY(21f)
        drawRect(
            color = Color(0xFFE6F4EA).copy(alpha = 0.45f),
            topLeft = Offset(leftPadding, normalYStart),
            size = Size(chartWidth, normalYEnd - normalYStart)
        )

        drawText(
            textMeasurer = textMeasurer,
            text = "健康规律带 (21~35 天)",
            style = textStyle.copy(color = Color(0xFF137333), fontSize = 8.sp),
            topLeft = Offset(leftPadding + 8.dp.toPx(), normalYStart + 4.dp.toPx())
        )

        val gridDays = listOf(15f, 21f, 28f, 35f, 45f)
        gridDays.forEach { days ->
            val py = getPixelY(days)
            drawLine(
                color = if (days == 28f) primaryColor.copy(alpha = 0.35f) else Color.LightGray.copy(alpha = 0.5f),
                start = Offset(leftPadding, py),
                end = Offset(width - rightPadding, py),
                strokeWidth = if (days == 28f) 1.5.dp.toPx() else 1.dp.toPx(),
                pathEffect = if (days == 28f) PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f) else null
            )

            drawText(
                textMeasurer = textMeasurer,
                text = "${days.toInt()}d",
                style = textStyle,
                topLeft = Offset(4.dp.toPx(), py - 6.dp.toPx())
            )
        }

        drawText(
            textMeasurer = textMeasurer,
            text = "经典标准 28 天",
            style = textStyle.copy(color = primaryColor, fontWeight = FontWeight.SemiBold, fontSize = 9.sp),
            topLeft = Offset(width - 92.dp.toPx(), getPixelY(28f) - 14.dp.toPx())
        )

        if (cycleTrendData.isEmpty()) {
            val mockPoints = listOf(28f, 29f, 28f, 27f, 28f, 28f)
            val pointsCount = mockPoints.size
            val strokePath = Path()
            val fillPath = Path()

            for (i in 0 until pointsCount) {
                val px = leftPadding + i * (chartWidth / (pointsCount - 1))
                val py = getPixelY(mockPoints[i])
                if (i == 0) {
                    strokePath.moveTo(px, py)
                    fillPath.moveTo(px, py)
                } else {
                    val prevPx = leftPadding + (i - 1) * (chartWidth / (pointsCount - 1))
                    val prevPy = getPixelY(mockPoints[i - 1])
                    strokePath.cubicTo(
                        prevPx + (px - prevPx) / 2f, prevPy,
                        prevPx + (px - prevPx) / 2f, py,
                        px, py
                    )
                    fillPath.cubicTo(
                        prevPx + (px - prevPx) / 2f, prevPy,
                        prevPx + (px - prevPx) / 2f, py,
                        px, py
                    )
                }
                if (i == pointsCount - 1) {
                    fillPath.lineTo(px, height - bottomPadding)
                    fillPath.lineTo(leftPadding, height - bottomPadding)
                    fillPath.close()
                }
            }

            drawPath(
                path = strokePath,
                color = primaryColor.copy(alpha = 0.2f),
                style = Stroke(
                    width = 3.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
                )
            )

            drawText(
                textMeasurer = textMeasurer,
                text = "趋势范例图 (首度记录起算)",
                style = textStyle.copy(color = Color.Gray, fontWeight = FontWeight.Bold, fontSize = 9.sp),
                topLeft = Offset(leftPadding + chartWidth / 3f, getPixelY(23f))
            )

            for (i in 0 until pointsCount) {
                val px = leftPadding + i * (chartWidth / (pointsCount - 1))
                drawText(
                    textMeasurer = textMeasurer,
                    text = "期-${pointsCount - i}",
                    style = textStyle,
                    topLeft = Offset(px - 10.dp.toPx(), height - 16.dp.toPx())
                )
            }
        } else {
            val count = cycleTrendData.size
            val baseSegmentWidth = if (count > 1) chartWidth / (count - 1) else chartWidth

            val actualPoints = cycleTrendData.mapIndexed { idx, pt ->
                val px = leftPadding + idx * baseSegmentWidth
                val py = getPixelY(pt.cycleDays.toFloat())
                Offset(px, py)
            }

            val strokePath = Path()
            val fillPath = Path()
            val drawLimit = (actualPoints.size - 1) * animatedProgress

            for (i in actualPoints.indices) {
                if (i == 0) {
                    strokePath.moveTo(actualPoints[i].x, actualPoints[i].y)
                    fillPath.moveTo(actualPoints[i].x, actualPoints[i].y)
                } else if (i <= drawLimit.toInt() + 1) {
                    val prev = actualPoints[i - 1]
                    val current = actualPoints[i]
                    val t = if (i <= drawLimit) 1f else (drawLimit % 1f)

                    val currX = prev.x + (current.x - prev.x) * t
                    val currY = prev.y + (current.y - prev.y) * t

                    strokePath.cubicTo(
                        prev.x + (currX - prev.x) / 2f, prev.y,
                        prev.x + (currX - prev.x) / 2f, currY,
                        currX, currY
                    )

                    fillPath.cubicTo(
                        prev.x + (currX - prev.x) / 2f, prev.y,
                        prev.x + (currX - prev.x) / 2f, currY,
                        currX, currY
                    )
                }
                if (i == actualPoints.lastIndex) {
                    fillPath.lineTo(actualPoints.last().x, height - bottomPadding)
                    fillPath.lineTo(actualPoints.first().x, height - bottomPadding)
                    fillPath.close()
                }
            }

            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(
                    colors = listOf(primaryColor.copy(alpha = 0.35f), Color.Transparent),
                    startY = topPadding,
                    endY = height - bottomPadding
                )
            )

            drawPath(
                path = strokePath,
                color = primaryColor,
                style = Stroke(width = 3.dp.toPx())
            )

            for (i in 0..drawLimit.toInt()) {
                val pt = actualPoints[i]
                val pointData = cycleTrendData[i]
                
                val pointColor = when {
                    pointData.cycleDays < 21 -> Color(0xFFE53935)
                    pointData.cycleDays > 35 -> Color(0xFFFDD835)
                    else -> secondaryColor
                }

                drawCircle(
                    color = surfaceColor,
                    radius = 5.dp.toPx(),
                    center = pt
                )
                drawCircle(
                    color = pointColor,
                    radius = 3.dp.toPx(),
                    center = pt
                )

                val labelX = pt.x - 12.dp.toPx()
                val labelY = pt.y - 20.dp.toPx()
                
                drawText(
                    textMeasurer = textMeasurer,
                    text = "${pointData.cycleDays}天",
                    style = textStyle.copy(
                        color = pointColor,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    ),
                    topLeft = Offset(labelX, labelY)
                )

                drawText(
                    textMeasurer = textMeasurer,
                    text = pointData.label,
                    style = textStyle,
                    topLeft = Offset(pt.x - 14.dp.toPx(), height - 16.dp.toPx())
                )
            }
        }
    }
}
