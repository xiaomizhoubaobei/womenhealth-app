package top.mizhoubaobei.womenhealth.ui.home
import top.mizhoubaobei.womenhealth.R
import androidx.compose.ui.res.stringResource

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import top.mizhoubaobei.womenhealth.data.Resource
import top.mizhoubaobei.womenhealth.domain.model.CycleAnalysis
import top.mizhoubaobei.womenhealth.ui.calendar.CalendarViewModel
import top.mizhoubaobei.womenhealth.ui.home.components.*

@Composable
fun HomeScreen(
    analysis: CycleAnalysis,
    currentMode: String,
    onUpdateMode: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    var selectedHomeTabIndex by remember { mutableStateOf(0) }
    val homeTabs = listOf(stringResource(R.string.home_tab_cycle), stringResource(R.string.home_tab_predictions))
    val calendarVm: CalendarViewModel = hiltViewModel()
    val recordsRes by calendarVm.records.collectAsStateWithLifecycle()
    val records = (recordsRes as? Resource.Success)?.data ?: emptyList()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        AppHeaderBanner(currentPhase = analysis.currentPhase)

        // 1. Interactive Mode Switcher at top
        ModeSwitcherBar(
            currentMode = currentMode,
            onModeChanged = onUpdateMode,
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        TabRow(
            selectedTabIndex = selectedHomeTabIndex,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            containerColor = Color.Transparent,
            indicator = { tabPositions ->
                if (selectedHomeTabIndex < tabPositions.size) {
                    TabRowDefaults.Indicator(
                        modifier = Modifier.tabIndicatorOffset(tabPositions[selectedHomeTabIndex]),
                        color = MaterialTheme.colorScheme.primary,
                        height = 3.dp
                    )
                }
            }
        ) {
            homeTabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedHomeTabIndex == index,
                    onClick = { 
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        selectedHomeTabIndex = index 
                    },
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
                when (selectedHomeTabIndex) {
                    0 -> {
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            CycleWheel(analysis = analysis)
                        }
                        Spacer(modifier = Modifier.height(80.dp))
                    }
                    1 -> {
                        NextPeriodPredictionCard(
                            records = records,
                            analysis = analysis
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        PhaseAdviceBox(
                            currentPhase = analysis.currentPhase,
                            description = if (currentMode == "CONCEPTION" && analysis.currentPhase in listOf("易孕期", "排卵期")) {
                                "✨ 黄金备孕提醒：您当前正处于【黄金排卵准备期】！体温可能轻微上升，宫颈白带拉丝。正是受孕概率的巅峰，保持心情舒畅、注意腹部温敷、补充叶酸，爱人共同配合，好孕连连哦！👶"
                            } else if (currentMode == "CONCEPTION") {
                                "${analysis.phaseDescription} 💡 温馨备孕推荐：补充优质蛋白质，每天温水泡脚20分钟暖宫，为下一次新周期积蓄饱满生命力量。"
                            } else {
                                analysis.phaseDescription
                            }
                        )
                        Spacer(modifier = Modifier.height(80.dp))
                    }
                }
            }
        }
    }
}
