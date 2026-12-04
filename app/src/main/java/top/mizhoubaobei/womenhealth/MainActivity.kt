package top.mizhoubaobei.womenhealth

import android.os.Bundle
import android.view.WindowManager
import androidx.fragment.app.FragmentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import dagger.hilt.android.AndroidEntryPoint
import top.mizhoubaobei.womenhealth.ui.navigation.AppNavigation
import top.mizhoubaobei.womenhealth.ui.theme.MyApplicationTheme

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.material3.*
import androidx.compose.foundation.layout.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import top.mizhoubaobei.womenhealth.domain.util.BiometricHelper
import top.mizhoubaobei.womenhealth.domain.util.SecurePrefs
import top.mizhoubaobei.womenhealth.domain.repository.PeriodRepository
import top.mizhoubaobei.womenhealth.utils.CrashDiag
import top.mizhoubaobei.womenhealth.utils.CrashReporter
import javax.inject.Inject
import java.time.LocalDate
import androidx.compose.runtime.collectAsState

@AndroidEntryPoint
class MainActivity : FragmentActivity() {

    @Inject
    lateinit var periodRepository: PeriodRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        CrashDiag.log("MainActivity.onCreate start")
        CrashReporter.breadcrumb("MainActivity.onCreate: 进入")
        enableEdgeToEdge()

        window.decorView.filterTouchesWhenObscured = true // 防 Tapjacking 劫持

        val prefs = try {
            SecurePrefs.get(this, "women_health_prefs")
        } catch (t: Throwable) {
            CrashDiag.logError("MainActivity: SecurePrefs.get crashed", t)
            throw t
        }
        val hasInitiallyAgreed = prefs.getBoolean("has_agreed_compliance", false)
        CrashDiag.log("MainActivity hasInitiallyAgreed=$hasInitiallyAgreed")
        if (hasInitiallyAgreed) {
            initializeAppFeatures()
        }
        
        setContent {
            CrashReporter.breadcrumb("MainActivity.onCreate: setContent 进入")
            val recordsResource by periodRepository.allRecords.collectAsState(initial = top.mizhoubaobei.womenhealth.data.Resource.Loading)
            val records = (recordsResource as? top.mizhoubaobei.womenhealth.data.Resource.Success)?.data ?: emptyList()
            
            val today = try {
                LocalDate.now().also { CrashDiag.log("MainActivity LocalDate.now ok") }
            } catch (t: Throwable) {
                // java.time 在 API 26 以下缺失，此处记录以确认闪退根因
                CrashDiag.logError("MainActivity LocalDate.now failed (java.time desugaring?)", t)
                throw t
            }
            val isPeriodMode = records.any { rec ->
                val end = rec.endDate ?: rec.startDate.plusDays(4)
                !today.isBefore(rec.startDate) && !today.isAfter(end)
            }
            
            MyApplicationTheme(isPeriodMode = isPeriodMode) {
                var isComplianceAgreed by remember { mutableStateOf(hasInitiallyAgreed) }

                if (!isComplianceAgreed) {
                    top.mizhoubaobei.womenhealth.ui.components.dialogs.ComplianceDialog(
                        showDialog = true,
                        onAgree = {
                            prefs.edit().putBoolean("has_agreed_compliance", true).apply()
                            initializeAppFeatures()
                            isComplianceAgreed = true
                        },
                        onDisagree = {
                            finish()
                        }
                    )
                } else {
                    val isBiometricEnabled = prefs.getBoolean("enable_biometric_lock", false)
                    var isUnlocked by remember { mutableStateOf(!isBiometricEnabled) }

                    LaunchedEffect(isBiometricEnabled) {
                        if (isBiometricEnabled && !isUnlocked) {
                            BiometricHelper.showBiometricPrompt(
                                activity = this@MainActivity,
                                onSuccess = { isUnlocked = true },
                                onError = { }
                            )
                        }
                    }

                    
                    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
                    androidx.compose.runtime.DisposableEffect(lifecycleOwner) {
                        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
                            if (event == androidx.lifecycle.Lifecycle.Event.ON_STOP) {
                                if (prefs.getBoolean("enable_biometric_lock", false)) {
                                    isUnlocked = false
                                }
                            }
                        }
                        lifecycleOwner.lifecycle.addObserver(observer)
                        onDispose {
                            lifecycleOwner.lifecycle.removeObserver(observer)
                        }
                    }

                    if (isUnlocked) {
                        CrashDiag.log("MainActivity navigating to AppNavigation")
                        AppNavigation(modifier = Modifier.fillMaxSize())
                    } else {
                        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(Icons.Default.Lock, contentDescription = "Locked", modifier = Modifier.size(64.dp), tint = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.height(16.dp))
                                Text("应用已锁定", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("为了保护您的隐私健康数据，请解锁", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Spacer(modifier = Modifier.height(32.dp))
                                Button(onClick = {
                                    BiometricHelper.showBiometricPrompt(
                                        activity = this@MainActivity,
                                        onSuccess = { isUnlocked = true },
                                        onError = { }
                                    )
                                }) {
                                    Text("立即解锁")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private fun initializeAppFeatures() {
        CrashDiag.log("initializeAppFeatures start")
        try {
            top.mizhoubaobei.womenhealth.domain.util.NotificationHelper.createNotificationChannel(this)
            CrashDiag.log("NotificationChannel created")
            top.mizhoubaobei.womenhealth.domain.util.ScheduleHelper.scheduleMorningWeather(this)
            CrashDiag.log("WorkManager schedule done")
        } catch (t: Throwable) {
            CrashDiag.logError("initializeAppFeatures failed", t)
        }
    }
}
