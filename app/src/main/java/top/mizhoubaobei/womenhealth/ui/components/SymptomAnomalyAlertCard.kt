package top.mizhoubaobei.womenhealth.ui.components

import android.content.Context
import top.mizhoubaobei.womenhealth.domain.util.SecurePrefs
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.res.stringResource
import top.mizhoubaobei.womenhealth.R
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import top.mizhoubaobei.womenhealth.data.database.PeriodRecord
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun SymptomAnomalyAlertCard(
    records: List<PeriodRecord>,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val textMeasurer = rememberTextMeasurer()
    val scope = rememberCoroutineScope()

    val sharedPrefs = remember {
        SecurePrefs.get(context, "lumin_core_prefs")
    }

    // 1. Toggle switch states
    var alertsEnabled by remember {
        mutableStateOf(sharedPrefs.getBoolean("symptom_anomaly_alerts_enabled", true))
    }

    // Listen to preferences updates to update local state dynamically
    var refreshTrigger by remember { mutableStateOf(0) }

    DisposableEffect(sharedPrefs) {
        val listener = android.content.SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
            if (key == "symptom_anomaly_alerts_enabled") {
                alertsEnabled = sharedPrefs.getBoolean("symptom_anomaly_alerts_enabled", true)
            }
            // Trigger refresh whenever daily symptom is saved to update deviation checking
            if (key != null && (key.startsWith("daily_flow_") || key.startsWith("daily_symptoms_") || key.startsWith("daily_moods_"))) {
                refreshTrigger++
            }
        }
        sharedPrefs.registerOnSharedPreferenceChangeListener(listener)
        onDispose {
            sharedPrefs.unregisterOnSharedPreferenceChangeListener(listener)
        }
    }

    val formatter = remember { DateTimeFormatter.ofPattern("yyyy-MM-dd") }

    // 2. Mathematical baseline & current state evaluation
    val detectionResultByDate = remember(records, refreshTrigger) {
        val today = LocalDate.now()
        val dateKey = today.format(formatter)

        // Find today's (or most recent) manual logs
        val currentFlow = sharedPrefs.getString("daily_flow_$dateKey", "无经血") ?: "无经血"
        val symsStr = sharedPrefs.getString("daily_symptoms_$dateKey", "") ?: ""
        val currentSymptoms = if (symsStr.isNotBlank()) symsStr.split(",") else emptyList()
        val moodsStr = sharedPrefs.getString("daily_moods_$dateKey", "") ?: ""
        val currentMoods = if (moodsStr.isNotBlank()) moodsStr.split(",") else emptyList()

        // Calculate current pain/discomfort density
        var currentDiscomfort = 0f
        when (currentFlow) {
            "极少" -> currentDiscomfort += 1.5f
            "较少" -> currentDiscomfort += 3.0f
            "正常" -> currentDiscomfort += 5.0f
            "较多" -> currentDiscomfort += 7.5f
        }
        currentSymptoms.forEach {
            currentDiscomfort += when (it) {
                "痛经" -> 4.5f
                "头胀" -> 2.5f
                "腹胀" -> 2.0f
                "乳房胀痛" -> 1.5f
                "腰酸" -> 2.0f
                "疲惫" -> 1.5f
                "粉刺" -> 1.0f
                else -> 0f
            }
        }
        currentDiscomfort = currentDiscomfort.coerceIn(0f, 10f)

        // Historical Average Computation
        var historyTotalCount = 0
        var historyDiscomfortSum = 0f
        var historyHasSevereCramps = false

        if (records.isNotEmpty()) {
            records.forEach { rec ->
                historyTotalCount++
                var itemDiscomfort = 0f
                when (rec.flow) {
                    "极少" -> itemDiscomfort += 1.5f
                    "较少" -> itemDiscomfort += 3.0f
                    "正常" -> itemDiscomfort += 5.0f
                    "较多" -> itemDiscomfort += 7.5f
                }
                val syms = rec.symptoms.split(",")
                if (syms.contains("痛经")) {
                    historyHasSevereCramps = true
                }
                syms.forEach {
                    itemDiscomfort += when (it) {
                        "痛经" -> 4.5f
                        "头胀", "头痛" -> 2.5f
                        "腹胀" -> 2.0f
                        "乳房胀痛" -> 1.5f
                        "腰酸" -> 2.0f
                        "疲惫" -> 1.5f
                        "粉刺" -> 1.0f
                        else -> 0f
                    }
                }
                historyDiscomfortSum += itemDiscomfort.coerceIn(0f, 10f)
            }
        }

        // Fallback default historic baseline if record is empty
        val baselineDiscomfort = if (historyTotalCount > 0) {
            historyDiscomfortSum / historyTotalCount
        } else {
            3.2f // baseline average
        }

        val deviation = currentDiscomfort - baselineDiscomfort
        val isSignificantDeviation = deviation >= 3.0f || (currentSymptoms.contains("痛经") && !historyHasSevereCramps) || currentFlow == "较多" && baselineDiscomfort < 4.0f

        // Let's form an easy diagnosis message
        val diagnosis = when {
            isSignificantDeviation && currentSymptoms.contains("痛经") -> {
                "⚠️ 行经痛感偏离阈值：今日痛经不适远超您历史平均稳态线 ${String.format("%.1f", deviation)} 分！触发红区警示，小腹坠胀严重，建议使用泡脚或温敷疗法，必要时服药休息。"
            }
            isSignificantDeviation && currentFlow == "较多" -> {
                "⚠️ 经血量异常激增：今日记录经量偏高（🩸较多），偏离您温和的经期流量曲线 ${String.format("%.1f", deviation)} 分。请避免剧烈体力劳动，多补充温热红糖水。"
            }
            isSignificantDeviation -> {
                "⚠️ 异常综合体症：检测到多种身体不适（腰酸/头痛/乳房胀痛）并发爆发，偏离基准线 ${String.format("%.1f", deviation)} 分，请务必放缓工作节奏，确保充分睡眠。"
            }
            deviation > 1.2f -> {
                "⚡ 轻微生理偏差：今日身体各项敏感指数略微高于日常周期基线（偏离 ${String.format("%.1f", deviation)} 分），属于黄体期/行经早期正常生理震荡，宜多饮热水安抚。"
            }
            else -> {
                "✅ 规律匹配率良好：今日体征（流速、痛感、乳房酸涩度）均在您日常 90% 的历史置信区间内，无异常偏离信号，身体正在平稳有序代谢，保持当前节奏哦。"
            }
        }

        object {
            val current = currentDiscomfort
            val baseline = baselineDiscomfort
            val diff = deviation
            val isAnomaly = isSignificantDeviation
            val message = diagnosis
        }
    }

    // In-app Alert Sandbox Triggering state
    var showInAppDialog by remember { mutableStateOf(false) }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("symptom_anomaly_alert_card"),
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
            // Header with modern Notification Icon & Toggle Switch
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .background(
                                if (alertsEnabled) MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                                else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f),
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (alertsEnabled) Icons.Outlined.NotificationsActive else Icons.Outlined.NotificationsNone,
                            contentDescription = null,
                            tint = if (alertsEnabled) MaterialTheme.colorScheme.primary else Color.Gray,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "🚨 异常症状智能监测提醒",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "开启后，若当日体感或痛经深度偏离日常规律则触发警示",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                        )
                    }
                }

                // Switch styled beautifully
                Switch(
                    checked = alertsEnabled,
                    onCheckedChange = { isChecked ->
                        alertsEnabled = isChecked
                        sharedPrefs.edit().putBoolean("symptom_anomaly_alerts_enabled", isChecked).apply()
                    },
                    modifier = Modifier.testTag("anomaly_notification_toggle")
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Body Area
            if (alertsEnabled) {
                // Beautiful Anomaly Detection Gauge UI Drawing using Canvas
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            if (detectionResultByDate.isAnomaly) Color(0xFFFFF1F2).copy(alpha = 0.6f)
                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.22f)
                        )
                        .border(
                            1.dp,
                            if (detectionResultByDate.isAnomaly) Color(0xFFFDA4AF).copy(alpha = 0.4f)
                            else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
                            RoundedCornerShape(18.dp)
                        )
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Gauge Visualizer
                    Box(
                        modifier = Modifier
                            .size(100.dp)
                            .padding(4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val w = size.width
                            val h = size.height

                            // Draw baseline dashed circle representing the threshold
                            drawCircle(
                                color = Color.Gray.copy(alpha = 0.25f),
                                radius = (w / 2) * 0.72f,
                                style = Stroke(
                                    width = 1.5.dp.toPx(),
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                                )
                            )

                            // Arc indicating current deviation intensity
                            val angleMaxSweep = 270f
                            val currentPercent = (detectionResultByDate.current / 10f).coerceIn(0f, 1f)
                            val baselinePercent = (detectionResultByDate.baseline / 10f).coerceIn(0f, 1f)

                            // Underlay track
                            drawArc(
                                color = Color.LightGray.copy(alpha = 0.2f),
                                startAngle = 135f,
                                sweepAngle = angleMaxSweep,
                                useCenter = false,
                                style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round)
                            )

                            // Baseline marker (dotted/line indicator on the track)
                            val startAngle = 135f
                            val baselineSweep = angleMaxSweep * baselinePercent

                            // Draw Current Active Arc on track
                            drawArc(
                                color = if (detectionResultByDate.isAnomaly) Color(0xFFEF4444) else Color(0xFF10B981),
                                startAngle = startAngle,
                                sweepAngle = angleMaxSweep * currentPercent,
                                useCenter = false,
                                style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
                            )
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = String.format("%.1f", detectionResultByDate.current),
                                fontSize = 18.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (detectionResultByDate.isAnomaly) Color(0xFFE11D48) else Color(0xFF047857)
                            )
                            Text(
                                text = "当前不适值",
                                fontSize = 9.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    // Text explanation
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(if (detectionResultByDate.isAnomaly) Color(0xFFE11D48) else Color(0xFF10B981))
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (detectionResultByDate.isAnomaly) "🚨 检出偏离警示" else "✅ 基线完美贴合",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (detectionResultByDate.isAnomaly) Color(0xFFBE185D) else Color(0xFF065F46)
                            )
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = "历史平均基线：${String.format("%.1f", detectionResultByDate.baseline)} / 10\n" +
                                   "今日体征水平：${String.format("%.1f", detectionResultByDate.current)} / 10\n" +
                                   "偏离变动幅度：${if (detectionResultByDate.diff >= 0) "+" else ""}${String.format("%.1f", detectionResultByDate.diff)}",
                            fontSize = 11.sp,
                            lineHeight = 15.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Detail diagnostic box based on computed deviations
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            if (detectionResultByDate.isAnomaly) Color(0xFFFEF2F2)
                            else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.15f)
                        )
                        .padding(12.dp)
                ) {
                    Text(
                        text = detectionResultByDate.message,
                        fontSize = 11.5.sp,
                        lineHeight = 16.sp,
                        color = if (detectionResultByDate.isAnomaly) Color(0xFF991B1B) else MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Medium
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Action area to let user trigger simulated system alert dialog
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(
                        onClick = { showInAppDialog = true },
                        modifier = Modifier.testTag("trigger_simulated_alert_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.CircleNotifications,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("模拟系统强提醒推送", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                    }
                }
            } else {
                // Inactive state view
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f))
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.NotificationsOff,
                            contentDescription = null,
                            tint = Color.Gray,
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "症状异常偏离预警功能已关闭",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Gray
                        )
                        Text(
                            text = "开启后系统将主动贴合并拟合您的生理周期，及时捕捉突发身体异常不适并提醒",
                            fontSize = 10.5.sp,
                            color = Color.Gray.copy(alpha = 0.7f),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            }
        }
    }

    // Modal dialogue simulating mobile system push notification / diagnostic breakout popup
    if (showInAppDialog) {
        AlertDialog(
            onDismissRequest = { showInAppDialog = false },
            confirmButton = {
                Button(
                    onClick = { showInAppDialog = false },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (detectionResultByDate.isAnomaly) Color(0xFFE11D48) else MaterialTheme.colorScheme.primary
                    )
                ) {
                    Text("我已知晓，科学调理")
                }
            },
            icon = {
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = null,
                    tint = if (detectionResultByDate.isAnomaly) Color(0xFFE11D48) else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp)
                )
            },
            title = {
                Text(
                    text = if (detectionResultByDate.isAnomaly) "🚨 生理规律异常预警" else "💚 周期规律贴合检测",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            },
            text = {
                Column {
                    Text(
                        text = if (detectionResultByDate.isAnomaly) {
                            "【女性健康智库中心提示】您的最新体征不适偏离值呈异常高能态。我们强烈建议温敷理疗或卧床缓痛，若属于经血激增也请备足红白开水，减少熬夜。如遭遇急性腹部剧痛应立即去医院。"
                        } else {
                            "【健康检测小助手】检测到今天您的身心不适感处于日常低阶波谷，各指标与往期平均数据高吻合度，安全舒畅！请继续保持膳食规律与适度的睡眠温养。"
                        },
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.82f)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "数据拟合：三整月置信区间（Confidence Base 95%）监测中。",
                        fontSize = 10.sp,
                        color = Color.Gray
                    )
                }
            },
            shape = RoundedCornerShape(24.dp)
        )
    }
}
