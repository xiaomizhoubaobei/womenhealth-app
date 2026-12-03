package top.mizhoubaobei.womenhealth.ui.components

import android.content.Context
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.res.stringResource
import top.mizhoubaobei.womenhealth.R
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import top.mizhoubaobei.womenhealth.data.database.PeriodRecord
import top.mizhoubaobei.womenhealth.ui.charts.SymptomHeatmapMatrix
import top.mizhoubaobei.womenhealth.ui.charts.SymptomStreamChart
import top.mizhoubaobei.womenhealth.domain.util.StatsUtils
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SymptomMoodD3VisualizerCard(
    past90DaysData: List<top.mizhoubaobei.womenhealth.domain.model.DayPatternStats>,
    modifier: Modifier = Modifier
) {
    val displayFormatter = remember { DateTimeFormatter.ofPattern("yyyy年MM月dd日") }
    var activeTab by remember { mutableStateOf("STREAM") }

    var selectedDayIndex by remember(past90DaysData) {
        mutableStateOf(if (past90DaysData.isNotEmpty()) past90DaysData.size - 1 else 0)
    }
    val activeDayStats = past90DaysData.getOrNull(selectedDayIndex)

    var triggerVisualAnim by remember { mutableStateOf(false) }
    LaunchedEffect(activeTab) {
        triggerVisualAnim = true
    }
    val animProgress = animateFloatAsState(
        targetValue = if (triggerVisualAnim) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessMedium),
        label = "d3_curves_loading"
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("symptom_mood_d3_chart_card"),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.5.dp),
        shape = RoundedCornerShape(26.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "三月痛感与情绪多重趋势图 (D3)",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "基于最新 D3.js 交叉演算法进行经后气血与情绪规律映射",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
                    .padding(3.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(9.dp))
                        .background(if (activeTab == "STREAM") MaterialTheme.colorScheme.surface else Color.Transparent)
                        .clickable { activeTab = "STREAM" }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Timeline,
                            contentDescription = null,
                            tint = if (activeTab == "STREAM") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "双轨波动流图 (Stream)",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (activeTab == "STREAM") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(9.dp))
                        .background(if (activeTab == "HEATMAP") MaterialTheme.colorScheme.surface else Color.Transparent)
                        .clickable { activeTab = "HEATMAP" }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.GridOn,
                            contentDescription = null,
                            tint = if (activeTab == "HEATMAP") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "90天相关阵列 (Matrix)",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (activeTab == "HEATMAP") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp),
                contentAlignment = Alignment.Center
            ) {
                if (activeTab == "STREAM") {
                    SymptomStreamChart(
                        past90DaysData = past90DaysData,
                        animProgress = animProgress,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    SymptomHeatmapMatrix(
                        past90DaysData = past90DaysData,
                        selectedDayIndex = selectedDayIndex,
                        onDaySelected = { selectedDayIndex = it },
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            activeDayStats?.let { stats ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.DateRange,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stats.date.format(displayFormatter),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (stats.hasManualLog) {
                                Spacer(modifier = Modifier.width(8.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(Color(0xFF10B981).copy(alpha = 0.15f))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text("用户手记", fontSize = 9.sp, color = Color(0xFF059669), fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                        
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { 
                                    if (selectedDayIndex > 0) selectedDayIndex-- 
                                },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(Icons.Default.ChevronLeft, "Previous", tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            IconButton(
                                onClick = { 
                                    if (selectedDayIndex < past90DaysData.size - 1) selectedDayIndex++ 
                                },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(Icons.Default.ChevronRight, "Next", tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("🩸 经血流量", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(stats.flow, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                        }
                        
                        Column(modifier = Modifier.weight(1f)) {
                            Text("🌩️ 身体症状", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(if (stats.symptoms.isEmpty()) "无" else stats.symptoms.joinToString(" "), fontSize = 13.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("🎭 当日心情", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(if (stats.moods.isEmpty()) "平静" else stats.moods.joinToString(" "), fontSize = 13.sp, fontWeight = FontWeight.Medium)
                        }
                        
                        Column(modifier = Modifier.weight(1f)) {
                            Text("📝 备忘录", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(if (stats.notes.isBlank()) "无" else stats.notes, fontSize = 13.sp, fontWeight = FontWeight.Medium, maxLines = 2)
                        }
                    }
                }
            }
        }
    }
}
