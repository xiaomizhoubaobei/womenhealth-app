package top.mizhoubaobei.womenhealth.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.res.stringResource
import top.mizhoubaobei.womenhealth.R
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import top.mizhoubaobei.womenhealth.data.database.PeriodRecord
import top.mizhoubaobei.womenhealth.domain.model.CycleAnalysis
import top.mizhoubaobei.womenhealth.ui.components.CalendarSection
import top.mizhoubaobei.womenhealth.ui.components.HistoryRecordsList
import java.time.LocalDate

@Composable
fun CalendarScreen(
    records: List<PeriodRecord>,
    analysis: CycleAnalysis,
    onDeleteRecord: (PeriodRecord) -> Unit,
    onAddRecordClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedCalendarDate by remember { mutableStateOf<LocalDate?>(LocalDate.now()) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Text(
                text = "📅 生理周期日历",
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            // Calendar Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                ),
                shape = MaterialTheme.shapes.large
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    CalendarSection(
                        records = records,
                        analysis = analysis,
                        onDateSelected = { date ->
                            selectedCalendarDate = date
                        }
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "🩸 经期历史记录 (共 ${records.size} 次)",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )

                val haptic = LocalHapticFeedback.current
                FilledTonalButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onAddRecordClick()
                    },
                    modifier = Modifier.testTag("calendar_add_record_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "登记经期",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("登记经期", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }

            // History Records List
            HistoryRecordsList(
                records = records,
                onDeleteRecord = onDeleteRecord
            )

            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}

@Preview(showBackground = true)
@Composable
fun CalendarScreenPreview() {
    CalendarScreen(
        records = emptyList(),
        analysis = CycleAnalysis(
            currentCycleDay = 1,
            currentPhase = "卵泡期",
            phaseDescription = "新周期开始啦",
            daysUntilNextPeriod = 14,
            nextPeriodDate = LocalDate.now().plusDays(14).toString(),
            ovulationDate = LocalDate.now().toString(),
            fertileWindowStart = LocalDate.now().minusDays(5).toString(),
            fertileWindowEnd = LocalDate.now().plusDays(1).toString(),
            avgCycleLength = 28,
            avgPeriodLength = 5,
            isCurrentlyInPeriod = false
        ),
        onDeleteRecord = {},
        onAddRecordClick = {}
    )
}
