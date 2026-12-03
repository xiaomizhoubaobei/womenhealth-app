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
fun UserAgreementDialog(
    showDialog: Boolean,
    onDismiss: () -> Unit
) {
    if (showDialog) {
        AlertDialog(
            onDismissRequest = onDismiss,
            properties = DialogProperties(usePlatformDefaultWidth = false),
            modifier = Modifier.fillMaxWidth(0.9f).fillMaxHeight(0.85f),
            title = {
                Text("妙周期 用户协议", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                ) {
                    HtmlText(
                        html = """
                            <p><b>最后更新时间：2026年8月17日</b></p>
                            <p>欢迎您使用「妙周期 (Women Health)」。请您在使用前仔细阅读并充分理解以下条款：</p>
                            <h3>1. 服务说明与医疗免责声明（重要）</h3>
                            <p>本应用提供生理期记录、周期预测、症状打卡与科普资讯等辅助工具功能。</p>
                            <p><font color="#D32F2F"><b>⚠️ 本应用生成的所有预测数据（如下次月经、排卵期、易孕期等）及内置的生理学堂知识，【仅供您日常参考，不构成任何专业的医疗建议、诊断或治疗方案】。</b></font></p>
                            <p>如您有任何疾病症状、备孕需求或避孕需求，请务必咨询专业医师或采用专业的医疗手段。本应用不对因依赖系统预测结果而产生的任何健康或安全后果负责。</p>
                            <h3>2. 本地数据与账户安全</h3>
                            <p>本应用采用彻底的“离线单机”模式。您产生的所有健康数据均高强度加密存储在您的设备本地。</p>
                            <p>由于我们不提供云端同步服务，您应当妥善保管您的设备。如果设备丢失、损坏、刷机或您主动卸载了本应用，您的所有记录将永久丢失。您主动点击“清空所有健康数据”也会导致数据永久不可恢复，对此造成的损失需您自行承担。</p>
                            <h3>3. 合法使用与反破解</h3>
                            <p>您承诺遵守所在国家和地区的法律法规，不利用本应用从事任何违法违规行为。您不得对本应用进行反向工程、反向编译或尝试提取源代码及内部加密机制。</p>
                            <h3>4. 协议的修改</h3>
                            <p>我们可能在必要时修改本用户协议。继续使用本应用即视为您接受修改后的相关协议。</p>
                        """.trimIndent()
                    )
                }
            },
            confirmButton = {
                Button(onClick = onDismiss) {
                    Text("我已阅读并同意")
                }
            }
        )
    }
}
