package top.mizhoubaobei.womenhealth.ui.home.components
import androidx.compose.ui.res.stringResource
import top.mizhoubaobei.womenhealth.R


import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun PhaseAdviceBox(
    currentPhase: String,
    description: String
) {
    val phaseColor = when (currentPhase) {
        "月经期" -> Color(0xFFF48FB1)
        "易孕期", "排卵期" -> Color(0xFF80CBC4)
        "黄体期" -> Color(0xFFFFCC80)
        else -> Color(0xFFCE93D8)
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = phaseColor.copy(alpha = 0.12f),
                shape = RoundedCornerShape(16.dp)
            )
            .border(
                width = 1.dp,
                color = phaseColor.copy(alpha = 0.35f),
                shape = RoundedCornerShape(16.dp)
            )
            .padding(14.dp)
    ) {
        Row(verticalAlignment = Alignment.Top) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .background(phaseColor, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(14.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = "💡 阶段指导 (${currentPhase})",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = description,
                    fontSize = 11.sp,
                    lineHeight = 16.sp,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.75f)
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PhaseAdviceBoxPreview() {
    PhaseAdviceBox(
        currentPhase = "月经期",
        description = "月经期注意保暖，避免剧烈运动。"
    )
}
