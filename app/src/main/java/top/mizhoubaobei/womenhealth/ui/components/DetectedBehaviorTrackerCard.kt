package top.mizhoubaobei.womenhealth.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DetectedBehaviorTrackerCard(
    behaviorStr: String,
    confidence: Int?,
    behaviorTime: Long? = null,
    probableBehaviors: List<com.huawei.hms.kit.awareness.status.DetectedBehavior>? = null,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.DirectionsWalk,
                contentDescription = "Detected Behavior",
                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.size(32.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(
                    text = "情景动作感知 (HMS Core)",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
                Spacer(modifier = Modifier.height(4.dp))
                
                if (confidence != null && behaviorStr.isNotEmpty()) {
                    Text(
                        text = "当前主要行为: $behaviorStr",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    Text(
                        text = "置信度: $confidence%",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f)
                    )
                    
                    if (behaviorTime != null && behaviorTime > 0) {
                        val sdf = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
                        val timeStr = sdf.format(Date(behaviorTime))
                        Text(
                            text = "检测时间: $timeStr",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f)
                        )
                    }
                    
                    if (!probableBehaviors.isNullOrEmpty() && probableBehaviors.size > 1) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "其他可能行为:",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        probableBehaviors.drop(1).take(2).forEach { pb ->
                            val pbTypeStr = when(pb.type) {
                                com.huawei.hms.kit.awareness.barrier.BehaviorBarrier.BEHAVIOR_IN_VEHICLE -> "乘车"
                                com.huawei.hms.kit.awareness.barrier.BehaviorBarrier.BEHAVIOR_ON_BICYCLE -> "骑行"
                                com.huawei.hms.kit.awareness.barrier.BehaviorBarrier.BEHAVIOR_ON_FOOT,
                                com.huawei.hms.kit.awareness.barrier.BehaviorBarrier.BEHAVIOR_WALKING -> "步行"
                                com.huawei.hms.kit.awareness.barrier.BehaviorBarrier.BEHAVIOR_RUNNING -> "跑步"
                                com.huawei.hms.kit.awareness.barrier.BehaviorBarrier.BEHAVIOR_STILL -> "静止"
                                else -> "未知"
                            }
                            if (pbTypeStr != "未知") {
                                Text(
                                    text = "- $pbTypeStr (${pb.confidence}%)",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f)
                                )
                            }
                        }
                    }
                } else if (confidence != null) {
                    Text(
                        text = "当前行为: 未知状态 (置信度: $confidence%)",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                } else {
                    Text(
                        text = "正在感知行为状态...",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }
        }
    }
}
