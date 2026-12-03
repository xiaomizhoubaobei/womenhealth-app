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
fun PrivacyDialog(
    showDialog: Boolean,
    onDismiss: () -> Unit
) {
    if (showDialog) {
        AlertDialog(
            onDismissRequest = onDismiss,
            properties = DialogProperties(usePlatformDefaultWidth = false),
            modifier = Modifier.fillMaxWidth(0.9f).fillMaxHeight(0.85f),
            title = {
                Text("妙周期 隐私协议", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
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
                            <p>欢迎使用「妙周期 (Women Health)」。我们深知生理期、基础体温、心情记录等数据对您而言是极其私密的核心隐私。因此，我们确立了<b>【离线优先、本地加密、不索取无关权限】</b>的最高隐私保护原则。</p>
                            <h3>1. 数据存储与加密</h3>
                            <p>您的所有经期、体温、体重、心情等记录数据均<b>【仅保存在您当前使用的设备本地】</b>，我们没有设置任何云端中心服务器来收集您的健康数据。所有本地存入的数据均通过 AES-256 高强度金融级加密标准存放在底层数据库中。除非获得您设备的解锁权限，否则任何第三方均无法窃取您的记录内容。</p>
                            <h3>2. 生物特征解锁</h3>
                            <p>我们提供了“App 启动指纹/面容锁”功能。当您开启后，我们在启动应用时仅调用 Android 系统原生的 Biometric API。我们不会、也无法获取您的指纹或面部面容等原始生物特征文件，仅仅是接收系统返回的“验证成功/失败”结果。</p>
                            <h3>3. 权限申请及用途</h3>
                            <ul>
                                <li><b>通知权限 (POST_NOTIFICATIONS)</b>：仅用于在本地触发“生理期即将到来”的关怀提醒。所有计算和时间比对均在手机本地执行。</li>
                            </ul>
                            <p>除此之外，我们不会向您索取通讯录、位置、摄像头、麦克风等任何与女性健康记录无关的敏感权限。</p>
                            <h3>4. 数据的彻底销毁</h3>
                            <p>您拥有对自己数据的绝对掌控权。您可以在【设置 - 危险操作】中点击“清空所有健康数据”。系统将从底层销毁所有表数据、用户偏好和加密密钥的绑定，该操作不可逆转，数据将在此设备上彻底消失。</p>
                            <h3>5. 第三方服务共享</h3>
                            <p>为保障应用相关功能的实现与稳定运行，我们可能会接入由第三方提供的软件开发包（SDK）。我们仅会在您明确同意后调用第三方服务：</p>
                            <ul>
                                <li><b>SDK名称：</b>华为 HMS Core 情景感知 (Awareness) SDK</li>
                                <li><b>提供方：</b>华为软件技术有限公司</li>
                                <li><b>隐私政策链接：</b><a href="https://consumer.huawei.com/cn/privacy/privacy-policy/">《华为消费者业务隐私声明》</a></li>
                                <li><b>收集的个人信息：</b>设备传感器信息、位置信息（如开启）、时间与网络状态。</li>
                                <li><b>使用目的：</b>提供时间情景感知（节假日、早晚时段）及用户状态感知（步行、静止等），以为您提供智能化的动态健康问候。</li>
                            </ul>
                            <p>除此之外，我们承诺不将您的任何数据出售、交易、或共享给任何第三方广告公司、保险公司或研究机构。由于我们不收集您的数据，如果您卸载重装本应用或更换手机，之前记录的数据将会随之销毁，请您知悉。</p>
                        """.trimIndent()
                    )
                }
            },
            confirmButton = {
                Button(onClick = onDismiss) {
                    Text("我已阅读并了解")
                }
            }
        )
    }
}
