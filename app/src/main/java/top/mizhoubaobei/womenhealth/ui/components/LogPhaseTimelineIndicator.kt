package top.mizhoubaobei.womenhealth.ui.components
import androidx.compose.ui.res.stringResource
import top.mizhoubaobei.womenhealth.R


import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun LogPhaseTimelineIndicator(
    resolvedPhase: String,
    cycleDay: Int,
    avgCycleLength: Int,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.15f))
            .border(
                1.dp,
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                RoundedCornerShape(16.dp)
            )
            .padding(14.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "🎯 选中日预计属于：${resolvedPhase}",
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = when (resolvedPhase) {
                        "月经期" -> Color(0xFFE11D48)
                        "易孕期" -> Color(0xFF6366F1)
                        "黄体期" -> Color(0xFFD97706)
                        else -> Color(0xFF059669)
                    }
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "第 $cycleDay / $avgCycleLength 天",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(Color.LightGray.copy(alpha = 0.2f))
            ) {
                Box(
                    modifier = Modifier
                        .weight(1.8f)
                        .fillMaxHeight()
                        .background(
                            if (resolvedPhase == "月经期") Color(0xFFFB7185) else Color(0xFFFB7185).copy(alpha = 0.25f)
                        )
                )
                Spacer(modifier = Modifier.width(3.dp))
                Box(
                    modifier = Modifier
                        .weight(2.2f)
                        .fillMaxHeight()
                        .background(
                            if (resolvedPhase == "卵泡期") Color(0xFF34D399) else Color(0xFF34D399).copy(alpha = 0.25f)
                        )
                )
                Spacer(modifier = Modifier.width(3.dp))
                Box(
                    modifier = Modifier
                        .weight(2.0f)
                        .fillMaxHeight()
                        .background(
                            if (resolvedPhase == "易孕期") Color(0xFF818CF8) else Color(0xFF818CF8).copy(alpha = 0.25f)
                        )
                )
                Spacer(modifier = Modifier.width(3.dp))
                Box(
                    modifier = Modifier
                        .weight(4.0f)
                        .fillMaxHeight()
                        .background(
                            if (resolvedPhase == "黄体期") Color(0xFFFBBF24) else Color(0xFFFBBF24).copy(alpha = 0.25f)
                        )
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            val phaseHormoneAdvice = when (resolvedPhase) {
                "月经期" -> "🩸 激素平淡，行经代谢中。首选温水泡脚通经、腹部贴热帖，避免偏寒、多冰食物。"
                "易孕期" -> "⚡ 促黄体生成素（LH）与雌二醇攀升，代谢旺盛。适合规律有氧，并多饮淡白开水。"
                "黄体期" -> "🌿 孕酮主导。皮肤容易偏油生痘、情绪敏感，宜少盐控水肿、泡脚按涌泉穴安神。"
                else -> "🌸 雌激素由谷底平稳回升。各脏器代谢活跃，生命能量满溢，适合多摄入豆类高膳食纤维。"
            }
            Text(
                text = phaseHormoneAdvice,
                fontSize = 10.5.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.72f),
                lineHeight = 14.sp
            )
        }
    }
}
