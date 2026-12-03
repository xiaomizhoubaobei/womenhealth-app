package top.mizhoubaobei.womenhealth.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.res.stringResource
import top.mizhoubaobei.womenhealth.R
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import top.mizhoubaobei.womenhealth.ui.components.CycleEncyclopediaCard

import android.content.Context
import top.mizhoubaobei.womenhealth.domain.util.SecurePrefs
import top.mizhoubaobei.womenhealth.domain.util.ReminderManager

import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Block
import androidx.compose.ui.viewinterop.AndroidView
import android.widget.TextView
import androidx.core.text.HtmlCompat
import androidx.compose.ui.graphics.toArgb
import top.mizhoubaobei.womenhealth.ui.components.SettingsToggleRow
import top.mizhoubaobei.womenhealth.ui.components.SettingsActionRow
import top.mizhoubaobei.womenhealth.ui.components.dialogs.PrivacyDialog
import top.mizhoubaobei.womenhealth.ui.components.dialogs.UserAgreementDialog
import top.mizhoubaobei.womenhealth.ui.components.dialogs.UserManualDialog
import androidx.compose.ui.window.DialogProperties

import top.mizhoubaobei.womenhealth.domain.util.BiometricHelper
import androidx.compose.material.icons.filled.Fingerprint



@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel = hiltViewModel(),
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val sharedPrefs = remember { SecurePrefs.get(context, "women_health_prefs") }
    
    var isNotificationEnabled by remember { 
        mutableStateOf(sharedPrefs.getBoolean("notifications_enabled", false)) 
    }
    
    var enableBiometric by remember { mutableStateOf(sharedPrefs.getBoolean("enable_biometric_lock", false)) }
    var showDeleteConfirmDialog by remember { mutableStateOf(false) }
    var showPrivacyDialog by remember { mutableStateOf(false) }
    var showUserAgreementDialog by remember { mutableStateOf(false) }
    var showUserManualDialog by remember { mutableStateOf(false) }
    var showPersonalInfoDialog by remember { mutableStateOf(false) }
    var showThirdPartySdkDialog by remember { mutableStateOf(false) }
    var showRevokeConsentDialog by remember { mutableStateOf(false) }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        if (uri != null) {
            viewModel.exportDataToCsv(uri, context) {
                Toast.makeText(context, "健康数据导出成功！", Toast.LENGTH_SHORT).show()
            }
        }
    }

    var cycleLengthSetting by remember { mutableStateOf(28f) }
    var periodLengthSetting by remember { mutableStateOf(5f) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            isNotificationEnabled = true
            sharedPrefs.edit().putBoolean("notifications_enabled", true).apply()
            ReminderManager.scheduleDailyReminder(context)
            Toast.makeText(context, "通知已开启，将自动守护您的特殊时期", Toast.LENGTH_SHORT).show()
        } else {
            isNotificationEnabled = false
            sharedPrefs.edit().putBoolean("notifications_enabled", false).apply()
            ReminderManager.cancelReminder(context)
            Toast.makeText(context, "未获得通知权限，无法开启提醒", Toast.LENGTH_SHORT).show()
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Text(
                text = "⚙️ 系统设置与生理学堂",
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            // Settings sections
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 20.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "🔔 通知与安全",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    SettingsToggleRow(
                        icon = Icons.Default.Notifications,
                        title = "生理期来临通知提醒",
                        subtitle = "提前7天及当天暖心发送关怀与调护提醒",
                        checked = isNotificationEnabled,
                        onCheckedChange = { checked ->
                            if (checked) {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    when (PackageManager.PERMISSION_GRANTED) {
                                        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) -> {
                                            isNotificationEnabled = true
                                            sharedPrefs.edit().putBoolean("notifications_enabled", true).apply()
                                            ReminderManager.scheduleDailyReminder(context)
                                            Toast.makeText(context, "通知已开启", Toast.LENGTH_SHORT).show()
                                        }
                                        else -> {
                                            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                        }
                                    }
                                } else {
                                    isNotificationEnabled = true
                                    sharedPrefs.edit().putBoolean("notifications_enabled", true).apply()
                                    ReminderManager.scheduleDailyReminder(context)
                                    Toast.makeText(context, "通知已开启", Toast.LENGTH_SHORT).show()
                                }
                            } else {
                                isNotificationEnabled = false
                                sharedPrefs.edit().putBoolean("notifications_enabled", false).apply()
                                ReminderManager.cancelReminder(context)
                                Toast.makeText(context, "通知已关闭", Toast.LENGTH_SHORT).show()
                            }
                        }
                    )

                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))

                    SettingsToggleRow(
                        icon = Icons.Default.Fingerprint,
                        title = "App 启动密码锁 (指纹/面容)",
                        subtitle = "在应用启动时验证生物特征，保护您的健康隐私数据",
                        checked = enableBiometric,
                        onCheckedChange = { 
                            if (it) {
                                if (BiometricHelper.isBiometricAvailable(context)) {
                                    enableBiometric = true
                                    sharedPrefs.edit().putBoolean("enable_biometric_lock", true).apply()
                                    Toast.makeText(context, "已开启启动验证", Toast.LENGTH_SHORT).show()
                                } else {
                                    Toast.makeText(context, "当前设备不支持或未录入指纹/面容", Toast.LENGTH_SHORT).show()
                                }
                            } else {
                                enableBiometric = false
                                sharedPrefs.edit().putBoolean("enable_biometric_lock", false).apply()
                            }
                        }
                    )
                    
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                                        SettingsActionRow(
                        icon = Icons.Default.Download,
                        title = "导出健康数据 (CSV)",
                        subtitle = "将本地经期与症状记录导出为表格",
                        onClick = {
                            val timeStr = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"))
                            exportLauncher.launch("WomenHealth_Data_$timeStr.csv")
                        }
                    )
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                    SettingsActionRow(
                        icon = Icons.Default.Description,
                        title = "用户协议 (User Agreement)",
                        subtitle = "了解本应用的服务条款及医疗免责声明",
                        onClick = { showUserAgreementDialog = true }
                    )
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                    SettingsActionRow(
                        icon = Icons.Default.Policy,
                        title = "隐私协议 (Privacy Policy)",
                        subtitle = "查看应用如何保护您的本地生理健康数据",
                        onClick = { showPrivacyDialog = true }
                    )
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                    SettingsActionRow(
                        icon = Icons.Default.MenuBook,
                        title = "用户文档 (User Manual)",
                        subtitle = "查看使用帮助及主要功能说明",
                        onClick = { showUserManualDialog = true }
                    )
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                    SettingsActionRow(
                        icon = Icons.Default.Info,
                        title = "个人信息收集清单",
                        subtitle = "查看应用收集的各项个人信息明细",
                        onClick = { showPersonalInfoDialog = true }
                    )
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                    SettingsActionRow(
                        icon = Icons.Default.Share,
                        title = "第三方共享个人信息清单",
                        subtitle = "查看应用接入的第三方 SDK 详情",
                        onClick = { showThirdPartySdkDialog = true }
                    )
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                    SettingsActionRow(
                        icon = Icons.Default.Block,
                        title = "撤回同意隐私政策",
                        subtitle = "撤销对《隐私政策》的同意，应用将停止收集数据并退出",
                        onClick = { showRevokeConsentDialog = true }
                    )
                }
            }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 20.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "📅 周期与身体默认参数",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("默认月经周期长度", fontSize = 14.sp, fontWeight = FontWeight.Medium)
                            Text("${cycleLengthSetting.toInt()} 天", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        }
                        Slider(
                            value = cycleLengthSetting,
                            onValueChange = { 
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                cycleLengthSetting = it 
                            },
                            valueRange = 21f..45f,
                            steps = 24
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("默认行经天数", fontSize = 14.sp, fontWeight = FontWeight.Medium)
                            Text("${periodLengthSetting.toInt()} 天", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        }
                        Slider(
                            value = periodLengthSetting,
                            onValueChange = { 
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                periodLengthSetting = it 
                            },
                            valueRange = 2f..15f,
                            steps = 13
                        )
                    }
                }
            }

            // Encyclopedia

            // Danger Zone
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 20.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.3f)
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "⚠️ 危险操作",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                    Card(
                        modifier = Modifier.fillMaxWidth().clickable { 
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            showDeleteConfirmDialog = true 
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.6f)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.DeleteForever, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                            Spacer(modifier = Modifier.width(16.dp))
                            Column {
                                Text("清空所有健康数据", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error)
                                Text("删除历史经期、症状及所有本地记录", fontSize = 12.sp, color = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }

            if (showRevokeConsentDialog) {
                AlertDialog(
                    onDismissRequest = { showRevokeConsentDialog = false },
                    icon = { Icon(Icons.Default.Block, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
                    title = { Text("撤回同意隐私政策") },
                    text = { Text("撤回同意后，我们将停止收集您的相关信息（包括撤销对通知和第三方SDK的授权）。为保障应用核心功能所需的合规性，应用将清空授权记录并退出。下次启动时需重新授权。") },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                sharedPrefs.edit().putBoolean("has_agreed_compliance", false).apply()
                                showRevokeConsentDialog = false
                                Toast.makeText(context, "已撤销授权，应用即将退出", Toast.LENGTH_SHORT).show()
                                (context as? android.app.Activity)?.finishAffinity()
                                kotlin.system.exitProcess(0)
                            }
                        ) {
                            Text("确认撤回并退出", color = MaterialTheme.colorScheme.error)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showRevokeConsentDialog = false }) {
                            Text("取消")
                        }
                    }
                )
            }

            if (showDeleteConfirmDialog) {
                AlertDialog(
                    onDismissRequest = { showDeleteConfirmDialog = false },
                    icon = { Icon(Icons.Default.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
                    title = { Text("不可逆操作警告") },
                    text = { Text("您正在尝试清空设备上的所有生理期、心情、症状和日记记录。您的数据都经过高强度本地加密，一旦删除将永久消失，无法恢复。是否确认清空？") },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                viewModel.clearAllData {
                                    showDeleteConfirmDialog = false
                                    Toast.makeText(context, "所有健康数据已彻底销毁", Toast.LENGTH_SHORT).show()
                                }
                            }
                        ) {
                            Text("确认销毁", color = MaterialTheme.colorScheme.error)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showDeleteConfirmDialog = false }) {
                            Text("取消")
                        }
                    }
                )
            }


                        
            PrivacyDialog(
                showDialog = showPrivacyDialog,
                onDismiss = { showPrivacyDialog = false }
            )
            
            UserAgreementDialog(
                showDialog = showUserAgreementDialog,
                onDismiss = { showUserAgreementDialog = false }
            )

            UserManualDialog(
                showDialog = showUserManualDialog,
                onDismiss = { showUserManualDialog = false }
            )
            
            top.mizhoubaobei.womenhealth.ui.components.dialogs.PersonalInfoDialog(
                showDialog = showPersonalInfoDialog,
                onDismiss = { showPersonalInfoDialog = false }
            )
            
            top.mizhoubaobei.womenhealth.ui.components.dialogs.ThirdPartySdkDialog(
                showDialog = showThirdPartySdkDialog,
                onDismiss = { showThirdPartySdkDialog = false }
            )

            CycleEncyclopediaCard()

            Spacer(modifier = Modifier.height(20.dp))

            // About Box
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 20.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "妙周期 (Women Health)",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "版本 v1.2.0 • 关爱女性生理健康新力量 • 2026",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SettingsScreenPreview() {
    SettingsScreen()
}
