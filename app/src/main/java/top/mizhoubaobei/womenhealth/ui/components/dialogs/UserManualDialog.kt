package top.mizhoubaobei.womenhealth.ui.components.dialogs

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.window.DialogProperties
import top.mizhoubaobei.womenhealth.ui.components.HtmlText

@Composable
fun UserManualDialog(
    showDialog: Boolean,
    onDismiss: () -> Unit
) {
    if (showDialog) {
        AlertDialog(
            onDismissRequest = onDismiss,
            properties = DialogProperties(usePlatformDefaultWidth = false),
            modifier = Modifier.fillMaxWidth(0.9f).fillMaxHeight(0.85f),
            title = {
                Text("妙周期 用户文档", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                ) {
                    HtmlText(
                        html = """
                            <p><b>欢迎使用妙周期 (Women Health)</b></p>
                            <p>这是一款专注于女性健康、经期追踪及症状记录的隐私优先应用。以下是主要功能的使用指南：</p>
                            
                            <h3>1. 经期记录与预测 (首页 & 日历)</h3>
                            <p><b>记录经期：</b> 在“日历”页面点击右下角的“+”按钮，或在首页点击快捷记录，选择您的经期开始与结束日期，并可添加流量、症状（如痛经、头痛）及心情。</p>
                            <p><b>周期预测：</b> 首页会根据您的历史记录，智能预测下一次经期的到来时间以及排卵期。您可以在“设置”中手动调整“默认周期长度”和“默认经期长度”以提高预测准确度。</p>
                            <p><b>不同阶段展示：</b> 首页的卡片会根据您当前处于经期、排卵期还是黄体期，动态改变颜色与提示语，帮助您更好地了解身体状态。</p>
                            
                            <h3>2. 体温与症状追踪 (追踪页)</h3>
                            <p><b>基础体温 (BBT) & 体重：</b> 在“追踪”页面可以录入每日的基础体温和体重。这些数据能够帮助您更精确地推测排卵日，并生成相应的历史折线图供您参考。</p>
                            <p><b>日常打卡：</b> 您可以在追踪页面记录每日饮水杯数、饮品种类（温水/茶/咖啡等）、睡眠质量以及保暖情况，全方位跟踪日常作息。</p>
                            <p><b>环境感知：</b> 借助底层的智能算法，追踪页面还会感知当前时间段、光照情况及您的运动状态（如步行、静止），为您提供个性化的环境健康问候。</p>
                            
                            <h3>3. 数据分析 (分析页)</h3>
                            <p>“分析”页面会自动汇总您最近 6 个月的经期长度、周期长度，并统计高频出现的症状与心情，以可视化的条形图与标签云呈现，帮助您洞察长期的健康趋势。</p>
                            
                            <h3>4. 数据安全与隐私</h3>
                            <p><b>生物识别锁：</b> 为了保护您的隐私，您可以在“设置”中开启“App 启动指纹/面容锁”，每次打开应用均需验证身份。</p>
                            <p><b>数据导出：</b> 您的所有数据均加密保存在本地。您可以在“设置”中选择“导出健康数据 (CSV)”，将所有记录备份至手机存储中。</p>
                        """.trimIndent()
                    )
                }
            },
            confirmButton = {
                Button(onClick = onDismiss) {
                    Text("知道了")
                }
            }
        )
    }
}
