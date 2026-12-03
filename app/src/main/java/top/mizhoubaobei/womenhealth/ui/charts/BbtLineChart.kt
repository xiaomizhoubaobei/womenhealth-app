package top.mizhoubaobei.womenhealth.ui.charts

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import top.mizhoubaobei.womenhealth.domain.model.BbtWeightPoint
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun BbtLineChart(
    history: List<BbtWeightPoint>,
    modifier: Modifier = Modifier
) {
    if (history.isEmpty()) return
    
    val primaryColor = MaterialTheme.colorScheme.primary
    val onSurface = MaterialTheme.colorScheme.onSurface
    
    val maxTemp = history.maxOfOrNull { it.bbt } ?: 37f
    val minTemp = history.minOfOrNull { it.bbt } ?: 36f
    
    val yMax = maxOf(maxTemp + 0.2f, 37.5f)
    val yMin = minOf(minTemp - 0.2f, 35.8f)
    
    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height
        
        val pointSpacing = width / (history.size.coerceAtLeast(2) - 1).toFloat()
        
        val path = Path()
        
        history.forEachIndexed { index, point ->
            val x = index * pointSpacing
            val y = height - ((point.bbt - yMin) / (yMax - yMin)) * height
            
            if (index == 0) {
                path.moveTo(x, y)
            } else {
                path.lineTo(x, y)
            }
            
            drawCircle(
                color = primaryColor,
                radius = 6.dp.toPx(),
                center = Offset(x, y)
            )
            
            val paint = android.graphics.Paint().apply {
                color = android.graphics.Color.GRAY
                textSize = 10.sp.toPx()
                textAlign = android.graphics.Paint.Align.CENTER
            }
            
            try {
                val d = LocalDate.parse(point.dateStr, DateTimeFormatter.ofPattern("yyyy-MM-dd"))
                drawContext.canvas.nativeCanvas.drawText(
                    "${d.monthValue}/${d.dayOfMonth}",
                    x,
                    height + 16.dp.toPx(),
                    paint
                )
            } catch (e: Exception) {}
        }
        
        drawPath(
            path = path,
            color = primaryColor,
            style = Stroke(width = 3.dp.toPx())
        )
    }
}
