package top.mizhoubaobei.womenhealth.ui.components
import androidx.compose.ui.res.stringResource
import top.mizhoubaobei.womenhealth.R


import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import top.mizhoubaobei.womenhealth.data.database.PeriodRecord
import java.time.LocalDate
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.material.icons.filled.Warning


@Composable
fun HistoryRecordsList(
    records: List<PeriodRecord>,
    onDeleteRecord: (PeriodRecord) -> Unit
) {
    var recordToDelete by remember { mutableStateOf<PeriodRecord?>(null) }

    if (records.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(16.dp)
                )
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "还没有登记过生理卡片哦~ 赶紧点击右下角登记一个吧！",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.45f),
                textAlign = TextAlign.Center
            )
        }
    } else {
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            records.forEach { record ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("history_record_card_${record.id}"),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.5.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "📅 ${record.startDate} " + if (record.endDate != null) "至 ${record.endDate}" else "(持续进行中)",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )

                            val haptic = LocalHapticFeedback.current
                            IconButton(
                                onClick = { 
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    recordToDelete = record 
                                },
                                modifier = Modifier
                                    .size(24.dp)
                                    .testTag("delete_record_btn_${record.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.DeleteOutline,
                                    contentDescription = "删除记录",
                                    tint = MaterialTheme.colorScheme.error.copy(alpha = 0.8f)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Attributes row
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Flow volume Badge
                            Box(
                                modifier = Modifier
                                    .background(
                                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                                        shape = RoundedCornerShape(6.dp)
                                    )
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "流量: ${record.flow}",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }

                            // Symptoms list
                            if (record.symptoms.isNotBlank() && record.symptoms != "无症状") {
                                record.symptoms.split(",").forEach { s ->
                                    Box(
                                        modifier = Modifier
                                            .background(
                                                color = Color(0x15AB47BC), // purple-transparent
                                                shape = RoundedCornerShape(6.dp)
                                            )
                                            .padding(horizontal = 8.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = s,
                                            fontSize = 10.sp,
                                            color = Color(0xFF8E24AA)
                                        )
                                    }
                                }
                            }

                            // Moods list
                            if (record.mood.isNotBlank() && record.mood != "平静") {
                                record.mood.split(",").forEach { m ->
                                    Box(
                                        modifier = Modifier
                                            .background(
                                                color = Color(0x15FF8A80), // peach-transparent
                                                shape = RoundedCornerShape(6.dp)
                                            )
                                            .padding(horizontal = 8.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = m,
                                            fontSize = 10.sp,
                                            color = Color(0xFFD84315)
                                        )
                                    }
                                }
                            }
                        }

                        // Notes if available
                        if (record.notes.isNotBlank()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.22f),
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .padding(8.dp)
                            ) {
                                Text(
                                    text = "📝 备忘：${record.notes}",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                                    lineHeight = 15.sp
                                )
                            }
                        }
                    }
                }
            }

        }
        
        if (recordToDelete != null) {
            AlertDialog(
                onDismissRequest = { recordToDelete = null },
                icon = { Icon(Icons.Default.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
                title = { Text("删除记录") },
                text = { Text("确定要删除这条生理期记录吗（${recordToDelete?.startDate}）？删除后，预测算法可能受影响，且不可恢复。") },
                confirmButton = {
                    TextButton(
                        onClick = {
                            recordToDelete?.let { onDeleteRecord(it) }
                            recordToDelete = null
                        }
                    ) {
                        Text("确定删除", color = MaterialTheme.colorScheme.error)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { recordToDelete = null }) {
                        Text("取消")
                    }
                }
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HistoryRecordsListPreview() {
    HistoryRecordsList(
        records = listOf(
            PeriodRecord(
                id = 1,
                startDate = LocalDate.parse("2026-06-01"),
                endDate = LocalDate.parse("2026-06-05"),
                flow = "中等",
                symptoms = "痛经,头痛",
                mood = "焦虑,烦躁",
                notes = "多喝温水",
                temperature = 36.5
            )
        ),
        onDeleteRecord = {}
    )
}
