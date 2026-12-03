package top.mizhoubaobei.womenhealth.ui.charts

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import top.mizhoubaobei.womenhealth.domain.model.DayPatternStats

@Composable
fun SymptomHeatmapMatrix(
    past90DaysData: List<DayPatternStats>,
    selectedDayIndex: Int,
    onDaySelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    if (past90DaysData.isEmpty()) return
    Row(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val columns = 13
        val rows = 7
        val totalCells = columns * rows

        for (col in 0 until columns) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                for (row in 0 until rows) {
                    val index = col * rows + row
                    val dataIndex = (past90DaysData.size - totalCells + index).coerceIn(0, past90DaysData.size - 1)
                    val dayData = past90DaysData[dataIndex]

                    val isSelected = selectedDayIndex == dataIndex

                    val cellColor = remember(dayData) {
                        val disc = dayData.discomfortScore
                        when {
                            disc >= 8f -> Color(0xFFE11D48)
                            disc >= 5.5f -> Color(0xFFF43F5E).copy(alpha = 0.82f)
                            disc >= 3f -> Color(0xFFFDA4AF).copy(alpha = 0.75f)
                            disc >= 1f -> Color(0xFFFFE4E6)
                            else -> {
                                val mood = dayData.moodScore
                                when {
                                    mood >= 8f -> Color(0xFFC7D2FE)
                                    mood < 3f -> Color(0xFFEEF2F6)
                                    else -> Color(0xFFF1F5F9)
                                }
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .aspectRatio(1f)
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(3.dp))
                            .background(
                                if (isSelected) Color(0xFF4F46E5) else cellColor
                            )
                            .clickable {
                                onDaySelected(dataIndex)
                            }
                    )
                }
            }
        }
    }
}
