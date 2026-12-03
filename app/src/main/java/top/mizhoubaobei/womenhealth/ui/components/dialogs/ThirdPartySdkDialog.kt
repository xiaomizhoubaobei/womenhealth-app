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
fun ThirdPartySdkDialog(
    showDialog: Boolean,
    onDismiss: () -> Unit
) {
    if (showDialog) {
        AlertDialog(
            onDismissRequest = onDismiss,
            properties = DialogProperties(usePlatformDefaultWidth = false),
            modifier = Modifier.fillMaxWidth(0.9f).fillMaxHeight(0.85f),
            title = {
                Text("第三方共享个人信息清单", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                ) {
                    HtmlText(
                        html = """
                            <p>为保障应用相关功能的实现与安全稳定运行，我们可能会接入由第三方提供的软件开发包（SDK）。我们仅会在您明确同意后调用以下第三方服务：</p>
                            
                            <h3>1. 华为 HMS Core 情景感知 (Awareness) SDK</h3>
                            <p><b>所属公司：</b> 华为软件技术有限公司</p>
                            <p><b>使用目的：</b> 提供时间情景感知（节假日、早晚时段）及用户状态感知（步行、静止等状态），以为您提供智能化的动态健康问候。</p>
                            <p><b>收集的个人信息类型：</b> 设备传感器信息、位置信息（如果开启对应感知模块）、时间与网络状态。</p>
                            <p><b>第三方隐私政策链接：</b> <a href="https://consumer.huawei.com/cn/privacy/privacy-policy/">《华为消费者业务隐私声明》</a></p>
                            
                            <p><b>说明：</b> 除此之外，本应用没有任何第三方广告 SDK、统计分析 SDK 或社交分享 SDK。我们绝不会为了商业营销目的向任何第三方共享您的生理健康数据。</p>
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
