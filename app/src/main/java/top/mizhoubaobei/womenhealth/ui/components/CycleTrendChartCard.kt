package top.mizhoubaobei.womenhealth.ui.components
import top.mizhoubaobei.womenhealth.domain.model.CyclePoint
import top.mizhoubaobei.womenhealth.ui.charts.CycleTrendChart

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.res.stringResource
import top.mizhoubaobei.womenhealth.R
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import top.mizhoubaobei.womenhealth.data.database.PeriodRecord
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import kotlin.math.sqrt

@Composable
fun CycleTrendChartCard(
    stats: top.mizhoubaobei.womenhealth.domain.model.CycleTrendStats,
    modifier: Modifier = Modifier
) {
    val textMeasurer = rememberTextMeasurer()

    val cycleTrendData = stats.cycleTrendData
    val averageCycle = stats.averageCycle
    val maxCycle = stats.maxCycle
    val minCycle = stats.minCycle
    val fluctuation = stats.fluctuation
    val regularityMessage = stats.regularityMessage
    // Standard styling values
    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val surfaceColor = MaterialTheme.colorScheme.surface
    val neutralLabelColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
    val textStyle = TextStyle(
        fontSize = 10.sp,
        fontWeight = FontWeight.Medium,
        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
    )

    // Animation progress for line rendering
    var triggerAnimation by remember { mutableStateOf(false) }
    LaunchedEffect(key1 = cycleTrendData) {
        triggerAnimation = true
    }
    val animatedProgress = animateFloatAsState(
        targetValue = if (triggerAnimation) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.75f, stiffness = Spring.StiffnessLow),
        label = "chart_line_animation"
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("cycle_length_trends_card"),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            // Header Row
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.ShowChart,
                            contentDescription = null,
                            tint = primaryColor,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "六个月生理周期规律性趋势",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "追踪两次行经相隔天数，辨析健康规律度",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Graph visualization area (Canvas)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
            ) {
                CycleTrendChart(
                    cycleTrendData = cycleTrendData,
                    animatedProgress = animatedProgress.value,
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("cycle_trends_canvas")
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Legended info area
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .background(Color(0xFFE6F4EA), RoundedCornerShape(2.dp))
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("规律舒张带 (21~35 天)", fontSize = 9.sp, color = neutralLabelColor)
                }
                Spacer(modifier = Modifier.width(16.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .background(primaryColor, CircleShape)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("记录周期节点", fontSize = 9.sp, color = neutralLabelColor)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Regularity diagnostic feedback component
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        if (cycleTrendData.size >= 2) primaryColor.copy(alpha = 0.05f)
                        else Color(0xFFFFFBEB)
                    )
                    .border(
                        1.dp,
                        if (cycleTrendData.size >= 2) primaryColor.copy(alpha = 0.15f)
                        else Color(0xFFFDE8E1),
                        RoundedCornerShape(14.dp)
                    )
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (cycleTrendData.size >= 2) Icons.Default.Info else Icons.Default.WarningAmber,
                    contentDescription = null,
                    tint = if (cycleTrendData.size >= 2) primaryColor else Color(0xFFD97706),
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = regularityMessage,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (cycleTrendData.size >= 2) MaterialTheme.colorScheme.onSurface else Color(0xFF92400E)
                )
            }

            // Summary Analytics boxes if we have more than 2 records
            if (cycleTrendData.size >= 2) {
                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f))
                            .padding(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("波动区段", fontSize = 9.sp, color = neutralLabelColor)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "$minCycle - $maxCycle 天",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f))
                            .padding(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("平均极差", fontSize = 9.sp, color = neutralLabelColor)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${maxCycle - minCycle} 天",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (maxCycle - minCycle <= 3) Color(0xFF10B981) else Color(0xFFF59E0B)
                        )
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f))
                            .padding(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("规律系数 (CV)", fontSize = 9.sp, color = neutralLabelColor)
                        Spacer(modifier = Modifier.height(2.dp))
                        val cv = (fluctuation / averageCycle) * 100
                        Text(
                            text = String.format("%.1f%%", cv),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (cv <= 5.0) Color(0xFF10B981) else Color(0xFF3B82F6)
                        )
                    }
                }
            }
        }
    }
}
