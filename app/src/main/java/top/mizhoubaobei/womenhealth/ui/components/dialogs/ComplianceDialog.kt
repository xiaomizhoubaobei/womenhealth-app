package top.mizhoubaobei.womenhealth.ui.components.dialogs

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Article
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties

/**
 * 符合华为应用市场 (AppGallery) 审核规范及国内工信部合规要求的首次启动隐私协议与用户协议弹窗。
 *
 * 合规要点：
 * 1. 明确的弹窗标题（《用户协议与隐私政策》）
 * 2. 详细披露收集目的、存储方式（纯本地AES-256加密）、权限申请（通知权限）、第三方SDK（华为HMS Core感知SDK）
 * 3. 完整提供《用户协议》《隐私政策》《个人信息收集清单》《第三方共享个人信息清单》四项法律文本的直接查阅入口
 * 4. 明确的“同意并继续”与“不同意”双向选择，杜绝默认勾选
 * 5. 用户点击“不同意”时触发友好的二次确认说明弹窗，防止误操作或无故粗暴闪退
 */
@Composable
fun ComplianceDialog(
    showDialog: Boolean,
    onAgree: () -> Unit,
    onDisagree: () -> Unit
) {
    var showPrivacy by remember { mutableStateOf(false) }
    var showUserAgreement by remember { mutableStateOf(false) }
    var showPersonalInfo by remember { mutableStateOf(false) }
    var showThirdPartySdk by remember { mutableStateOf(false) }
    var showDisagreeConfirm by remember { mutableStateOf(false) }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { /* 华为合规规范：首次启动弹窗禁止点击外部或返回键跳过 */ },
            properties = DialogProperties(
                dismissOnBackPress = false,
                dismissOnClickOutside = false,
                usePlatformDefaultWidth = false
            ),
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .fillMaxHeight(0.88f),
            title = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Security,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "用户协议与隐私政策",
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "妙周期 (Women Health) 隐私安全与合规指引",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Medium
                    )
                }
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                ) {
                    Text(
                        text = "感谢您信任并使用「妙周期」！我们十分重视您的个人信息与隐私安全。在您使用本应用前，请仔细阅读并充分理解《用户协议》和《隐私政策》各条款内容。",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 20.sp
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // 核心承诺卡片
                    ComplianceSummaryCard(
                        icon = Icons.Default.Check,
                        title = "离线优先与高强度加密",
                        description = "本应用为纯单机离线架构，您的经期、体温、体重、症状等全部数据均使用金融级 AES-256 加密保存在您的设备本地。无任何云端中心服务器，绝不上报您的个人健康隐私。"
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    ComplianceSummaryCard(
                        icon = Icons.Default.NotificationsActive,
                        title = "权限申请与使用目的",
                        description = "为向您提供经期周期预测提醒与暖心关怀，应用需申请【通知权限 (POST_NOTIFICATIONS)】，提醒计算全程在手机本地比对执行，不上传任何数据。"
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    ComplianceSummaryCard(
                        icon = Icons.Default.Share,
                        title = "第三方 SDK 共享说明",
                        description = "为提供时段场景健康问候，应用接入了【华为 HMS Core 情景感知 SDK】。SDK 仅在授权后获取设备传感器与网络状态，不包含营销广告 SDK。"
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "您可以点击下方链接查阅详细协议与清单内容：",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // 四大法律文本直达入口
                    DocumentLinkRow(
                        title = "《用户协议》",
                        subtitle = "服务条款及医疗免责声明",
                        onClick = { showUserAgreement = true }
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    DocumentLinkRow(
                        title = "《隐私政策》",
                        subtitle = "数据加密、权限及第三方服务说明",
                        onClick = { showPrivacy = true }
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    DocumentLinkRow(
                        title = "《个人信息收集清单》",
                        subtitle = "生理数据、体征打卡等本地记录类型",
                        onClick = { showPersonalInfo = true }
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    DocumentLinkRow(
                        title = "《第三方共享个人信息清单》",
                        subtitle = "华为 HMS Core SDK 接入详情及隐私声明",
                        onClick = { showThirdPartySdk = true }
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "若您同意上述条款，请点击“同意并继续”开始使用；您随时可以在应用【设置 - 隐私与安全】中查阅协议或撤回同意。",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                        lineHeight = 18.sp
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = onAgree,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Text("同意并继续", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { showDisagreeConfirm = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp),
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Text(
                        text = "不同意",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 14.sp
                    )
                }
            }
        )
    }

    // 华为合规要求：用户点击“不同意”时的二次友好说明与确认弹窗
    if (showDisagreeConfirm) {
        AlertDialog(
            onDismissRequest = { showDisagreeConfirm = false },
            properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false),
            icon = {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error
                )
            },
            title = {
                Text(
                    text = "用户协议与隐私政策提示",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    textAlign = TextAlign.Center
                )
            },
            text = {
                Text(
                    text = "如您不同意《用户协议与隐私政策》，应用将无法为您提供生理周期记录、排卵期预测及健康提醒等核心功能，且无法继续进入应用。\n\n您可再次查阅条款并决定是否开启您的健康之旅。",
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDisagreeConfirm = false
                        onAgree()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("同意并继续")
                }
            },
            dismissButton = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    TextButton(onClick = { showDisagreeConfirm = false }) {
                        Text("返回阅读")
                    }
                    TextButton(onClick = {
                        showDisagreeConfirm = false
                        onDisagree()
                    }) {
                        Text("退出应用", color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        )
    }

    // 嵌套的法律文本查看弹窗
    if (showPrivacy) {
        PrivacyDialog(showDialog = true, onDismiss = { showPrivacy = false })
    }
    if (showUserAgreement) {
        UserAgreementDialog(showDialog = true, onDismiss = { showUserAgreement = false })
    }
    if (showPersonalInfo) {
        PersonalInfoDialog(showDialog = true, onDismiss = { showPersonalInfo = false })
    }
    if (showThirdPartySdk) {
        ThirdPartySdkDialog(showDialog = true, onDismiss = { showThirdPartySdk = false })
    }
}

@Composable
private fun ComplianceSummaryCard(
    icon: ImageVector,
    title: String,
    description: String
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .size(20.dp)
                    .padding(top = 2.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = title,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = description,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 17.sp
                )
            }
        }
    }
}

@Composable
private fun DocumentLinkRow(
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Article,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = title,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = subtitle,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
