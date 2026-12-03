package top.mizhoubaobei.womenhealth.ui.components

import android.content.Context
import top.mizhoubaobei.womenhealth.domain.util.SecurePrefs
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.res.stringResource
import top.mizhoubaobei.womenhealth.R
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import top.mizhoubaobei.womenhealth.data.database.PeriodRecord
import top.mizhoubaobei.womenhealth.domain.model.CycleAnalysis
import top.mizhoubaobei.womenhealth.domain.util.*
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun DailySymptomLogCard(
    records: List<PeriodRecord>,
    analysis: CycleAnalysis,
    onLogSaved: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val sharedPrefs = remember {
        SecurePrefs.get(context, "lumin_core_prefs")
    }

    val formatter = remember { DateTimeFormatter.ofPattern("yyyy-MM-dd") }
    val displayFormatter = remember { DateTimeFormatter.ofPattern("MM月dd日") }

    var selectedDate by remember { mutableStateOf(LocalDate.now()) }
    var selectedFlow by remember { mutableStateOf("无经血") }
    val selectedSymptoms = remember { mutableStateListOf<String>() }
    val selectedMoods = remember { mutableStateListOf<String>() }
    var noteText by remember { mutableStateOf("") }

    val scope = rememberCoroutineScope()
    var successVisible by remember { mutableStateOf(false) }

    val flowList = listOf(
        "无经血" to "⚪ 无",
        "极少" to "💧 漏红",
        "较少" to "🩸 偏少",
        "正常" to "🩸🩸 正常",
        "较多" to "🩸🩸🩸 偏多"
    )

    val symptomsList = listOf(
        "痛经" to "⚡ 痛经",
        "头胀" to "💆‍♀️ 头酸胀",
        "腹胀" to "🎈 小腹坠胀",
        "乳房胀痛" to "🍒 乳房胀痛",
        "排卵痛" to "🔥 排卵痛",
        "白带拉丝" to "💧 白带拉丝",
        "腰酸" to "🧘 腰酸背痛",
        "疲惫" to "🔋 疲惫无力",
        "粉刺" to "🧼 长粉刺",
        "无明显不适" to "✅ 状态良好"
    )

    val moodsList = listOf(
        "平静" to "🧘‍♀️ 平静",
        "开朗" to "😊 快乐",
        "敏感" to "🥺 敏感",
        "郁闷" to "😔 郁闷",
        "易怒" to "😡 烦躁",
        "疲惫" to "🥱 劳累"
    )

    LaunchedEffect(selectedDate) {
        val dateKey = selectedDate.format(formatter)
        selectedFlow = sharedPrefs.getString("daily_flow_$dateKey", "无经血") ?: "无经血"

        val savedSyms = sharedPrefs.getString("daily_symptoms_$dateKey", "") ?: ""
        selectedSymptoms.clear()
        if (savedSyms.isNotBlank()) {
            selectedSymptoms.addAll(savedSyms.split(","))
        } else {
            selectedSymptoms.add("无明显不适")
        }

        val savedMoods = sharedPrefs.getString("daily_moods_$dateKey", "") ?: ""
        selectedMoods.clear()
        if (savedMoods.isNotBlank()) {
            selectedMoods.addAll(savedMoods.split(","))
        } else {
            selectedMoods.add("平静")
        }

        noteText = sharedPrefs.getString("daily_notes_$dateKey", "") ?: ""
    }

    val recentDates = remember {
        val today = LocalDate.now()
        listOf(
            today.minusDays(4),
            today.minusDays(3),
            today.minusDays(2),
            today.minusDays(1),
            today
        )
    }

    val resolvedPhase = remember(selectedDate, records, analysis) {
        getPhaseForDate(selectedDate, records, analysis)
    }

    val cycleDay = remember(selectedDate, records, analysis) {
        getCycleDayForDate(selectedDate, records, analysis)
    }

    val correlationResult = remember(selectedDate, selectedSymptoms, selectedMoods, records) {
        val phase = getPhaseForDate(selectedDate, records, analysis)
        var totalPhaseLogs = 0
        var matchingSymCount = 0
        val historySymFrequency = mutableMapOf<String, Int>()

        for (i in 0..120) {
            val d = LocalDate.now().minusDays(i.toLong())
            val p = getPhaseForDate(d, records, analysis)
            if (p == phase) {
                val dKey = d.format(formatter)
                val syms = sharedPrefs.getString("daily_symptoms_$dKey", "") ?: ""
                if (syms.isNotBlank()) {
                    totalPhaseLogs++
                    syms.split(",").forEach { s ->
                        if (s.isNotBlank() && s != "无明显不适") {
                            historySymFrequency[s] = (historySymFrequency[s] ?: 0) + 1
                            if (selectedSymptoms.contains(s)) {
                                matchingSymCount++
                            }
                        }
                    }
                }
            }
        }

        val topHistorySym = historySymFrequency.maxByOrNull { it.value }?.key

        val isStateClear = selectedSymptoms.isEmpty() || selectedSymptoms.contains("无明显不适")
        val correlationPct = if (isStateClear) {
            0
        } else {
            val rawRatio = if (totalPhaseLogs > 0) {
                (matchingSymCount.toFloat() / (selectedSymptoms.size * 1.5f).coerceAtLeast(1f)).coerceIn(0f, 1f)
            } else {
                0.6f
            }
            val base = when (phase) {
                "月经期" -> if (selectedSymptoms.contains("痛经") || selectedSymptoms.contains("腹胀")) 75 else 55
                "黄体期" -> if (selectedSymptoms.contains("乳房胀痛") || selectedSymptoms.contains("腰酸") || selectedMoods.contains("郁闷") || selectedMoods.contains("易怒")) 80 else 60
                else -> 45
            }
            (base + (rawRatio * 15).toInt()).coerceIn(35, 98)
        }

        object {
            val phaseName = phase
            val topHistorySymptom = topHistorySym
            val score = correlationPct
        }
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("daily_symptoms_log_card"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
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
                            imageVector = Icons.Default.Favorite,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "✍️ 每日健康状态与症状打卡",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "记录今日经量、身体异常并智能关联生理期相位",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            LogDateSelectionTrack(
                recentDates = recentDates,
                selectedDate = selectedDate,
                onDateSelected = { selectedDate = it },
                displayFormatter = displayFormatter
            )

            Spacer(modifier = Modifier.height(14.dp))

            LogPhaseTimelineIndicator(
                resolvedPhase = resolvedPhase,
                cycleDay = cycleDay,
                avgCycleLength = analysis.avgCycleLength
            )

            Spacer(modifier = Modifier.height(18.dp))

            LogFlowIntensitySelector(
                flowList = flowList,
                selectedFlow = selectedFlow,
                onFlowSelected = { selectedFlow = it }
            )

            Spacer(modifier = Modifier.height(18.dp))

            LogSymptomCheckboxGroup(
                symptomsList = symptomsList,
                selectedSymptoms = selectedSymptoms
            )

            Spacer(modifier = Modifier.height(18.dp))

            LogMoodSelectorGroup(
                moodsList = moodsList,
                selectedMoods = selectedMoods
            )

            LogCorrelationDiagnosisBox(
                score = correlationResult.score,
                phaseName = correlationResult.phaseName,
                topHistorySymptom = correlationResult.topHistorySymptom
            )

            Spacer(modifier = Modifier.height(18.dp))

            LogNoteInputBlock(
                noteText = noteText,
                onNoteChanged = { noteText = it }
            )

            Spacer(modifier = Modifier.height(18.dp))

            val haptic = LocalHapticFeedback.current
            Button(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    val dateKey = selectedDate.format(formatter)
                    sharedPrefs.edit()
                        .putString("daily_flow_$dateKey", selectedFlow)
                        .putString("daily_symptoms_$dateKey", selectedSymptoms.joinToString(","))
                        .putString("daily_moods_$dateKey", selectedMoods.joinToString(","))
                        .putString("daily_notes_$dateKey", noteText)
                        .apply()

                    onLogSaved()

                    scope.launch {
                        successVisible = true
                        delay(2200)
                        successVisible = false
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
                    .testTag("save_daily_symptoms_btn"),
                shape = RoundedCornerShape(23.dp)
            ) {
                Text("确认保存今日健康状况", fontSize = 13.5.sp, fontWeight = FontWeight.Bold)
            }

            AnimatedVisibility(
                visible = successVisible,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFE6F4EA))
                        .padding(10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "🎉 成功录入 ${selectedDate.format(displayFormatter)} 的健康状况！统计已高度同步",
                        color = Color(0xFF137333),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
        }
    }
}
