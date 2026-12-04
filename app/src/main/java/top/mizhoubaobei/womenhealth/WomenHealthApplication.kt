package top.mizhoubaobei.womenhealth

import android.app.Application
import android.os.Build
import dagger.hilt.android.HiltAndroidApp
import top.mizhoubaobei.womenhealth.data.api.HttpDnsManager
import top.mizhoubaobei.womenhealth.utils.CrashDiag

@HiltAndroidApp
class WomenHealthApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        // 闪退诊断：先装全局异常捕获，再记录启动环境（API 低于 26 的设备上 java.time 缺失是首要嫌疑）
        CrashDiag.installGlobalExceptionHandler(this)
        CrashDiag.log("Application.onCreate start, api=${Build.VERSION.SDK_INT}, model=${Build.MODEL}")
        try {
            HttpDnsManager.init(this)
            CrashDiag.log("HttpDnsManager.init success")
        } catch (t: Throwable) {
            CrashDiag.logError("HttpDnsManager.init failed", t)
        }
        CrashDiag.log("Application.onCreate done")
    }
}
