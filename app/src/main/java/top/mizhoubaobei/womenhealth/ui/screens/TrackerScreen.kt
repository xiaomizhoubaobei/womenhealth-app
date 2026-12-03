package top.mizhoubaobei.womenhealth.ui.screens
import top.mizhoubaobei.womenhealth.R
import androidx.compose.ui.res.stringResource


import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import top.mizhoubaobei.womenhealth.data.database.PeriodRecord
import top.mizhoubaobei.womenhealth.domain.model.CycleAnalysis
import top.mizhoubaobei.womenhealth.ui.components.BbtWeightTrackerCard
import top.mizhoubaobei.womenhealth.ui.components.DailySymptomLogCard
import top.mizhoubaobei.womenhealth.ui.components.AmbientLightTrackerCard
import top.mizhoubaobei.womenhealth.ui.components.DetectedBehaviorTrackerCard
import top.mizhoubaobei.womenhealth.ui.components.TimeContextTrackerCard
import top.mizhoubaobei.womenhealth.ui.components.WellnessTrackerCard
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.LaunchedEffect
import top.mizhoubaobei.womenhealth.domain.model.BbtWeightPoint
import java.time.LocalDate
import top.mizhoubaobei.womenhealth.domain.util.SecurePrefs

@Composable
fun TrackerScreen(
    waterCups: Int,
    beverageType: String,
    sleepQuality: String,
    warmthLevel: String,
    onUpdateWater: (Int) -> Unit,
    onUpdateBeverage: (String) -> Unit,
    onUpdateSleep: (String) -> Unit,
    onUpdateWarmth: (String) -> Unit,
    records: List<PeriodRecord>,
    analysis: CycleAnalysis,
    bbtWeightHistory: List<BbtWeightPoint>,
    todayBbt: Float,
    todayWeight: Float,
    onUpdateBbt: (Float) -> Unit,
    onUpdateWeight: (Float) -> Unit,
    aiGreeting: String = "🌸 每日健康与体征追踪",
    onTimeContextResolved: (String, String, String, String) -> Unit = { _, _, _, _ -> },
    modifier: Modifier = Modifier
) {
    var selectedTabIndex by remember { mutableStateOf(0) }
    var currentLux by remember { mutableStateOf<Float?>(null) }
    var currentLightStr by remember { mutableStateOf("") }
    var currentBehaviorStr by remember { mutableStateOf("") }
    var currentConfidence by remember { mutableStateOf<Int?>(null) }
    var currentBehaviorTime by remember { mutableStateOf<Long?>(null) }
    var currentProbableBehaviors by remember { mutableStateOf<List<com.huawei.hms.kit.awareness.status.DetectedBehavior>?>(null) }
    var currentTimePrefix by remember { mutableStateOf("") }
    var currentHolidaySuffix by remember { mutableStateOf("") }
    val tabs = listOf(stringResource(R.string.tracker_tab_daily), stringResource(R.string.tracker_tab_bbt))
    val context = LocalContext.current
    
    var permissionRequested by remember { mutableStateOf(
        android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.Q ||
        androidx.core.content.ContextCompat.checkSelfPermission(context, android.Manifest.permission.ACTIVITY_RECOGNITION) == android.content.pm.PackageManager.PERMISSION_GRANTED
    ) }

    val permissionLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.RequestPermission()
    ) { _ ->
        permissionRequested = true
    }

    LaunchedEffect(permissionRequested) {
        if (!permissionRequested && android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
            permissionLauncher.launch(android.Manifest.permission.ACTIVITY_RECOGNITION)
            return@LaunchedEffect
        }
        
        try {
            val apiAvailability = com.huawei.hms.api.HuaweiApiAvailability.getInstance()
            val resultCode = apiAvailability.isHuaweiMobileServicesAvailable(context)
            
            if (resultCode != com.huawei.hms.api.ConnectionResult.SUCCESS) {
                // If HMS Core is missing/disabled/outdated
                val prefs = SecurePrefs.get(context, "women_health_prefs")
                val hasPrompted = prefs.getBoolean("has_prompted_hms_install", false)
                
                if (!hasPrompted && apiAvailability.isUserResolvableError(resultCode)) {
                    (context as? android.app.Activity)?.let { activity ->
                        apiAvailability.getErrorDialog(activity, resultCode, 1001)?.show()
                    }
                    prefs.edit().putBoolean("has_prompted_hms_install", true).apply()
                }
                
                // Fallback to local time if HMS is not available
                val hour = java.time.LocalTime.now().hour
                val fallbackTimePrefix = when (hour) {
                    in 6..11 -> "早上"
                    in 12..17 -> "下午"
                    in 18..21 -> "傍晚"
                    else -> "夜间"
                }
                
                val dayOfWeek = java.time.LocalDate.now().dayOfWeek
                val fallbackHolidaySuffix = if (dayOfWeek == java.time.DayOfWeek.SATURDAY || dayOfWeek == java.time.DayOfWeek.SUNDAY) {
                    "在周末休息日"
                } else {
                    "在工作日"
                }
                
                onTimeContextResolved(fallbackTimePrefix, fallbackHolidaySuffix, "", "")
                return@LaunchedEffect
            }

            com.huawei.hms.kit.awareness.Awareness.getCaptureClient(context).timeCategories
                .addOnSuccessListener { response ->
                    val categories = response.timeCategories
                    
                    val timePrefix = when {
                        categories.isTimeCategory(com.huawei.hms.kit.awareness.barrier.TimeBarrier.TIME_CATEGORY_MORNING) -> "早上"
                        categories.isTimeCategory(com.huawei.hms.kit.awareness.barrier.TimeBarrier.TIME_CATEGORY_AFTERNOON) -> "下午"
                        categories.isTimeCategory(com.huawei.hms.kit.awareness.barrier.TimeBarrier.TIME_CATEGORY_EVENING) -> "傍晚"
                        categories.isTimeCategory(com.huawei.hms.kit.awareness.barrier.TimeBarrier.TIME_CATEGORY_NIGHT) -> "夜间"
                        else -> "白天"
                    }

                    val holidaySuffix = when {
                        categories.isTimeCategory(com.huawei.hms.kit.awareness.barrier.TimeBarrier.TIME_CATEGORY_HOLIDAY) -> "在法定节假日"
                        categories.isTimeCategory(com.huawei.hms.kit.awareness.barrier.TimeBarrier.TIME_CATEGORY_WEEKEND) -> "在周末休息日"
                        else -> "在工作日"
                    }
                    
                    currentTimePrefix = timePrefix
                    currentHolidaySuffix = holidaySuffix
                    
                    // After time, query behavior if permission granted
                    val hasPerm = android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.Q ||
                                  androidx.core.content.ContextCompat.checkSelfPermission(context, android.Manifest.permission.ACTIVITY_RECOGNITION) == android.content.pm.PackageManager.PERMISSION_GRANTED
                                  
                    if (hasPerm) {
                        com.huawei.hms.kit.awareness.Awareness.getCaptureClient(context).behavior
                            .addOnSuccessListener { behResp ->
                                val mostLikely = behResp.behaviorStatus.mostLikelyBehavior
                                val behType = mostLikely.type
                                val conf = mostLikely.confidence
                                val behStr = when(behType) {
                                    com.huawei.hms.kit.awareness.barrier.BehaviorBarrier.BEHAVIOR_IN_VEHICLE -> "正在乘车通勤"
                                    com.huawei.hms.kit.awareness.barrier.BehaviorBarrier.BEHAVIOR_ON_BICYCLE -> "正在骑行"
                                    com.huawei.hms.kit.awareness.barrier.BehaviorBarrier.BEHAVIOR_ON_FOOT,
                                    com.huawei.hms.kit.awareness.barrier.BehaviorBarrier.BEHAVIOR_WALKING -> "正在走路活动"
                                    com.huawei.hms.kit.awareness.barrier.BehaviorBarrier.BEHAVIOR_RUNNING -> "正在跑步锻炼"
                                    com.huawei.hms.kit.awareness.barrier.BehaviorBarrier.BEHAVIOR_STILL -> "处于静止休息状态"
                                    else -> ""
                                }
                                
                                currentBehaviorStr = behStr
                                currentConfidence = conf
                                currentBehaviorTime = behResp.behaviorStatus.time
                                currentProbableBehaviors = behResp.behaviorStatus.probableBehavior
                                
                                // Finally, query ambient light
                                com.huawei.hms.kit.awareness.Awareness.getCaptureClient(context).lightIntensity
                                    .addOnSuccessListener { lightResp ->
                                        val lux = lightResp.ambientLightStatus.lightIntensity
                                        val lightStr = when {
                                            lux <= 10f -> "环境光线十分昏暗"
                                            lux <= 100f -> "环境光线较暗"
                                            lux <= 500f -> "光线舒适"
                                            lux <= 3000f -> "环境光线明亮"
                                            else -> "环境光线很强"
                                        }
                                        currentLux = lux
                                        currentLightStr = lightStr
                                        onTimeContextResolved(timePrefix, holidaySuffix, behStr, lightStr)
                                    }
                                    .addOnFailureListener {
                                        onTimeContextResolved(timePrefix, holidaySuffix, behStr, "")
                                    }
                            }
                            .addOnFailureListener {
                                // If behavior fails, just query light anyway
                                com.huawei.hms.kit.awareness.Awareness.getCaptureClient(context).lightIntensity
                                    .addOnSuccessListener { lightResp ->
                                        val lux = lightResp.ambientLightStatus.lightIntensity
                                        val lightStr = when {
                                            lux <= 10f -> "环境光线十分昏暗"
                                            lux <= 100f -> "环境光线较暗"
                                            lux <= 500f -> "光线舒适"
                                            lux <= 3000f -> "环境光线明亮"
                                            else -> "环境光线很强"
                                            
                                        }
                                        currentLux = lux
                                        currentLightStr = lightStr
                                        onTimeContextResolved(timePrefix, holidaySuffix, "", lightStr)
                                    }
                                    .addOnFailureListener {
                                        onTimeContextResolved(timePrefix, holidaySuffix, "", "")
                                    }
                            }
                    } else {
                        // Without permission for behavior, just query light
                        com.huawei.hms.kit.awareness.Awareness.getCaptureClient(context).lightIntensity
                            .addOnSuccessListener { lightResp ->
                                val lux = lightResp.ambientLightStatus.lightIntensity
                                val lightStr = when {
                                    lux <= 10f -> "环境光线十分昏暗"
                                            lux <= 100f -> "环境光线较暗"
                                            lux <= 500f -> "光线舒适"
                                            lux <= 3000f -> "环境光线明亮"
                                    else -> "环境光线很强"
                                    
                                }
                                currentLux = lux
                                currentLightStr = lightStr
                                onTimeContextResolved(timePrefix, holidaySuffix, "", lightStr)
                            }
                            .addOnFailureListener {
                                onTimeContextResolved(timePrefix, holidaySuffix, "", "")
                            }
                    }
                }
                .addOnFailureListener {
                    // Fail silently and keep the default greeting if Huawei Core services are not available
                }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Text(
            text = aiGreeting,
            fontSize = 20.sp,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 8.dp)
        )
        
        TabRow(selectedTabIndex = selectedTabIndex) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTabIndex == index,
                    onClick = { selectedTabIndex = index },
                    text = { Text(title, fontWeight = FontWeight.Bold) }
                )
            }
        }
        
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                when (selectedTabIndex) {
                    0 -> {
                        TimeContextTrackerCard(
                            timePrefix = currentTimePrefix,
                            holidaySuffix = currentHolidaySuffix
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        AmbientLightTrackerCard(
                            lux = currentLux,
                            lightStr = currentLightStr
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        DetectedBehaviorTrackerCard(
                            behaviorStr = currentBehaviorStr,
                            confidence = currentConfidence,
                            behaviorTime = currentBehaviorTime,
                            probableBehaviors = currentProbableBehaviors
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        WellnessTrackerCard(
                            waterCups = waterCups,
                            beverageType = beverageType,
                            sleepQuality = sleepQuality,
                            warmthLevel = warmthLevel,
                            onUpdateWater = onUpdateWater,
                            onUpdateBeverage = onUpdateBeverage,
                            onUpdateSleep = onUpdateSleep,
                            onUpdateWarmth = onUpdateWarmth
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        DailySymptomLogCard(
                            records = records,
                            analysis = analysis
                        )
                        Spacer(modifier = Modifier.height(80.dp))
                    }
                    1 -> {
                        BbtWeightTrackerCard(
                            history = bbtWeightHistory,
                            todayBbt = todayBbt,
                            todayWeight = todayWeight,
                            onUpdateBbt = onUpdateBbt,
                            onUpdateWeight = onUpdateWeight
                        )
                        Spacer(modifier = Modifier.height(80.dp))
                    }

                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun TrackerScreenPreview() {
    TrackerScreen(
        waterCups = 3,
        beverageType = "白开水",
        sleepQuality = "好",
        warmthLevel = "温暖",
        onUpdateWater = {},
        onUpdateBeverage = {},
        onUpdateSleep = {},
        onUpdateWarmth = {},
        records = emptyList(),
        analysis = CycleAnalysis(
            currentCycleDay = 1,
            currentPhase = "卵泡期",
            phaseDescription = "新周期阶段啦",
            daysUntilNextPeriod = 14,
            nextPeriodDate = LocalDate.now().plusDays(14).toString(),
            ovulationDate = LocalDate.now().toString(),
            fertileWindowStart = LocalDate.now().minusDays(5).toString(),
            fertileWindowEnd = LocalDate.now().plusDays(1).toString(),
            avgCycleLength = 28,
            avgPeriodLength = 5,
            isCurrentlyInPeriod = false
        ),
        bbtWeightHistory = emptyList(),
        todayBbt = 36.5f,
        todayWeight = 50.0f,
        onUpdateBbt = {},
        onUpdateWeight = {}
    )
}
