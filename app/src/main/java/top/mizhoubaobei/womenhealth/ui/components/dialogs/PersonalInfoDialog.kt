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
fun PersonalInfoDialog(
    showDialog: Boolean,
    onDismiss: () -> Unit
) {
    if (showDialog) {
        AlertDialog(
            onDismissRequest = onDismiss,
            properties = DialogProperties(usePlatformDefaultWidth = false),
            modifier = Modifier.fillMaxWidth(0.9f).fillMaxHeight(0.85f),
            title = {
                Text("个人信息收集清单", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                ) {
                    HtmlText(
                        html = """
                            <p><b>应用名称：</b>妙周期 (Women Health)</p>
                            <p>本应用秉持<b>“绝对离线、本地优先”</b>的原则，以下所有数据均<b>仅保存在您设备本地，绝不上传至任何云端服务器</b>。</p>
                            
                            <h3>1. 基础生理健康数据</h3>
                            <p><b>收集信息：</b> 经期开始/结束日期、月经流量、痛经情况等。</p>
                            <p><b>使用目的：</b> 用于为您预测下一次经期、排卵期及易孕期。</p>
                            <p><b>存储方式：</b> 本地数据库 AES-256 加密存储。</p>
                            
                            <h3>2. 补充健康追踪数据</h3>
                            <p><b>收集信息：</b> 基础体温 (BBT)、体重、每日心情、身体症状（头痛、胸胀等）、饮水量、睡眠质量等。</p>
                            <p><b>使用目的：</b> 为您提供多维度的健康趋势图表，帮助您进行长期的自我健康管理。</p>
                            <p><b>存储方式：</b> 本地数据库 AES-256 加密存储。</p>
                            
                            <h3>3. 权限使用情况</h3>
                            <p><b>通知权限 (POST_NOTIFICATIONS)：</b> 用于向您发送“经期即将到来”等本地定时提醒。该提醒由设备系统层触发，无需网络通信。</p>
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
