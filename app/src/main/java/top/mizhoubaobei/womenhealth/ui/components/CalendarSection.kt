package top.mizhoubaobei.womenhealth.ui.components
import top.mizhoubaobei.womenhealth.ui.components.ParentPhaseData

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocalActivity
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.res.stringResource
import top.mizhoubaobei.womenhealth.R
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import top.mizhoubaobei.womenhealth.data.database.PeriodRecord
import top.mizhoubaobei.womenhealth.domain.model.CycleAnalysis
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.*

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun CalendarSection(
    records: List<PeriodRecord>,
    analysis: CycleAnalysis,
    onDateSelected: (LocalDate) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val formatter = remember { DateTimeFormatter.ofPattern("yyyy-MM-dd") }

    var currentMonthState by remember { mutableStateOf(LocalDate.now().withDayOfMonth(1)) }
    val daysInMonth = currentMonthState.lengthOfMonth()
    
    // Day of week offset for the 1st of the month (1 = Monday, 7 = Sunday)
    // We align with Sunday = 0, Monday = 1, ..., Saturday = 6.
    val firstDayOfWeekVal = currentMonthState.dayOfWeek.value // 1 (Mon) - 7 (Sun)
    val startOffset = if (firstDayOfWeekVal == 7) 0 else firstDayOfWeekVal

    val monthName = currentMonthState.month.getDisplayName(TextStyle.FULL, Locale.CHINESE)
    val yearName = currentMonthState.year

    // Distinct Modern Color System
    val loggedColor = Color(0xFFFB7185)       // Vibrant pink-rose for actual logs
    val predictedColor = Color(0xFFFDBA74)    // Warm soft peach-orange for predicted
    val ovulationColor = Color(0xFFC7D2FE)    // Soothing peri-blue for fertile
    val peakOvulationColor = Color(0xFF818CF8) // Deep royal lavender for ovulation peak
    val selectedColor = MaterialTheme.colorScheme.primary

    var focusedDate by remember { mutableStateOf<LocalDate?>(LocalDate.now()) }

    // Pulsing aura animation for the Peak Ovulation Day
    val infiniteTransition = rememberInfiniteTransition(label = "ovulation_pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.9f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ov_pulse_scale"
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("calendar_card"),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(26.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            // Header with Month Controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "$yearName 年 $monthName",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "点击日期可深度探查当日生理激素建议与备孕贴士",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.45f)
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    IconButton(
                        onClick = { 
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            currentMonthState = currentMonthState.minusMonths(1) 
                        },
                        modifier = Modifier
                            .size(36.dp)
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f), CircleShape)
                            .testTag("prev_month_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.ChevronLeft,
                            contentDescription = "上个月",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = { 
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            currentMonthState = currentMonthState.plusMonths(1) 
                        },
                        modifier = Modifier
                            .size(36.dp)
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f), CircleShape)
                            .testTag("next_month_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = "下个月",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Weekday Headers
            val daysOfWeekHeader = listOf("日", "一", "二", "三", "四", "五", "六")
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                daysOfWeekHeader.forEach { dayName ->
                    Text(
                        text = dayName,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Animated Calendar Grid Content container
            AnimatedContent(
                targetState = currentMonthState,
                transitionSpec = {
                    if (targetState.isAfter(initialState)) {
                        (slideInHorizontally { width -> width / 2 } + fadeIn(animationSpec = tween(180)))
                            .togetherWith(slideOutHorizontally { width -> -width / 2 } + fadeOut(animationSpec = tween(150)))
                    } else {
                        (slideInHorizontally { width -> -width / 2 } + fadeIn(animationSpec = tween(180)))
                            .togetherWith(slideOutHorizontally { width -> width / 2 } + fadeOut(animationSpec = tween(150)))
                    }
                },
                label = "CalendarMonthTransition"
            ) { targetMonth ->
                Column {
                    val gridDays = targetMonth.lengthOfMonth()
                    val gridOffset = if (targetMonth.withDayOfMonth(1).dayOfWeek.value == 7) 0 else targetMonth.withDayOfMonth(1).dayOfWeek.value
                    val totalWeeks = kotlin.math.ceil((gridDays + gridOffset).toDouble() / 7.0).toInt()

                    for (weekIdx in 0 until totalWeeks) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            for (dayIdx in 0..6) {
                                val dateCounter = weekIdx * 7 + dayIdx - gridOffset + 1
                                if (dateCounter in 1..gridDays) {
                                    val cellDate = targetMonth.withDayOfMonth(dateCounter)
                                    val cellDateStr = cellDate.format(formatter)

                                    // Evaluation parameters
                                    var isLoggedDay = false
                                    for (rec in records) {
                                        val start = rec.startDate
                                        val end = rec.endDate ?: start.plusDays(analysis.avgPeriodLength.toLong() - 1)
                                        if (!cellDate.isBefore(start) && !cellDate.isAfter(end)) {
                                            isLoggedDay = true
                                            break
                                        }
                                    }

                                    val isPredictedDay = try {
                                        val predStart = LocalDate.parse(analysis.nextPeriodDate, formatter)
                                        val predEnd = predStart.plusDays(analysis.avgPeriodLength.toLong() - 1)
                                        !cellDate.isBefore(predStart) && !cellDate.isAfter(predEnd)
                                    } catch (e: Exception) {
                                        false
                                    }

                                    val isOvulationPeak = cellDateStr == analysis.ovulationDate

                                    val isFertileWindow = try {
                                        val fStart = LocalDate.parse(analysis.fertileWindowStart, formatter)
                                        val fEnd = LocalDate.parse(analysis.fertileWindowEnd, formatter)
                                        !cellDate.isBefore(fStart) && !cellDate.isAfter(fEnd)
                                    } catch (e: Exception) {
                                        false
                                    }

                                    val isToday = cellDate == LocalDate.now()
                                    val isSelected = focusedDate == cellDate

                                    // Build beautiful Cell Layering
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(1f)
                                            .padding(2.5.dp)
                                            .clip(CircleShape)
                                            .background(
                                                color = when {
                                                    isLoggedDay -> loggedColor.copy(alpha = 0.9f)
                                                    isPredictedDay -> predictedColor.copy(alpha = 0.22f)
                                                    isFertileWindow && !isOvulationPeak -> ovulationColor.copy(alpha = 0.35f)
                                                    isOvulationPeak -> peakOvulationColor.copy(alpha = 0.15f)
                                                    else -> Color.Transparent
                                                }
                                            )
                                            .border(
                                                width = when {
                                                    isSelected -> 2.dp
                                                    isToday -> 1.dp
                                                    isPredictedDay -> 1.dp
                                                    else -> 0.dp
                                                },
                                                color = when {
                                                    isSelected -> selectedColor
                                                    isToday -> selectedColor.copy(alpha = 0.5f)
                                                    isPredictedDay -> predictedColor.copy(alpha = 0.8f)
                                                    else -> Color.Transparent
                                                },
                                                shape = CircleShape
                                            )
                                            .clickable {
                                                if (focusedDate != cellDate) {
                                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    focusedDate = cellDate
                                                    onDateSelected(cellDate)
                                                }
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.Center
                                        ) {
                                            // Numeric day
                                            Text(
                                                text = dateCounter.toString(),
                                                fontSize = 13.5.sp,
                                                fontWeight = if (isLoggedDay || isPredictedDay || isToday || isSelected) FontWeight.Bold else FontWeight.Normal,
                                                color = when {
                                                    isLoggedDay -> Color.White
                                                    isSelected -> selectedColor
                                                    isToday -> selectedColor
                                                    isOvulationPeak -> peakOvulationColor
                                                    else -> MaterialTheme.colorScheme.onSurface
                                                }
                                            )

                                            // Modern Status Indicators
                                            Box(
                                                modifier = Modifier.size(5.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                when {
                                                    isOvulationPeak -> {
                                                        Icon(
                                                            imageVector = Icons.Default.AutoAwesome,
                                                            contentDescription = null,
                                                            tint = peakOvulationColor,
                                                            modifier = Modifier
                                                                .size(5.dp)
                                                                .scale(pulseScale)
                                                        )
                                                    }
                                                    isFertileWindow -> {
                                                        Box(
                                                            modifier = Modifier
                                                                .size(3.dp)
                                                                .clip(CircleShape)
                                                                .background(peakOvulationColor)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                } else {
                                    Spacer(modifier = Modifier.weight(1f).aspectRatio(1f))
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Professional Horizontal Legends Map
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LegendPill("行经日", loggedColor)
                LegendPill("预测行经", predictedColor, isBordered = true)
                LegendPill("易孕黄金期", ovulationColor)
                LegendPill("排卵日", peakOvulationColor, isPeakIcon = true)
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Dynamic Focused Day Interactive Lifecycle Advice Dashboard Card
            focusedDate?.let { date ->
                PhaseAdviceDashboardCard(
                    date = date,
                    records = records,
                    analysis = analysis,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

