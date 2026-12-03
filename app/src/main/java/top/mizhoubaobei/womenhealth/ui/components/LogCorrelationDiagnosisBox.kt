package top.mizhoubaobei.womenhealth.ui.components
import androidx.compose.ui.res.stringResource
import top.mizhoubaobei.womenhealth.R


import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Icon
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
fun LogCorrelationDiagnosisBox(
    score: Int,
    phaseName: String,
    topHistorySymptom: String?,
    modifier: Modifier = Modifier
) {
    if (score > 0) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFFFEE2E2).copy(alpha = 0.6f))
                .border(1.dp, Color(0xFFFECACA).copy(alpha = 0.8f), RoundedCornerShape(16.dp))
                .padding(14.dp)
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = Color(0xFFDC2626),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "📊 生理期关联指数：${score}%",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF991B1B)
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "检测到您登记的身体不适症状与您的历史「${phaseName}」具有高度对应吻合关系。${
                        if (topHistorySymptom != null) {
                            "历史数据显示此时最瞩目的多发不适为「${topHistorySymptom}」。"
                        } else ""
                    }建议针对性补充温热姜茶暖宫、调节温养睡眠，并在行经前避免过度熬夜劳累。",
                    fontSize = 11.sp,
                    lineHeight = 15.sp,
                    color = Color(0xFF7F1D1D)
                )
            }
        }
    }
}
