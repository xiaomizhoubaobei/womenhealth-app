package top.mizhoubaobei.womenhealth

import android.app.Application
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import android.util.Log
import dagger.hilt.android.HiltAndroidApp
import top.mizhoubaobei.womenhealth.data.api.HttpDnsManager
import top.mizhoubaobei.womenhealth.utils.CrashDiag
import top.mizhoubaobei.womenhealth.utils.CrashReporter

@HiltAndroidApp
class WomenHealthApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        // 闪退诊断：先装全局异常捕获，再记录启动环境（API 低于 26 的设备上 java.time 缺失是首要嫌疑）
        CrashDiag.installGlobalExceptionHandler(this)
        CrashDiag.log("Application.onCreate start, api=${Build.VERSION.SDK_INT}, model=${Build.MODEL}")
        CrashReporter.init(this)
        CrashReporter.breadcrumb("Application.onCreate: 开始")
        // 启动链路防御：任何初始化失败都不允许拖垮整个 APP。
        // 1) 捕获所有 Throwable（含 Error），防止第三方 SDK 在 VPN/弱网等环境下抛出未受检异常导致启动即闪退；
        // 2) 检测到 VPN 时跳过 HTTPDNS 初始化——VPN 已接管 DNS，HTTPDNS 直连在隧道下没有意义，
        //    且拦截器 OkHttpDnsInterceptor 内置系统 DNS 兜底，跳过不影响功能。
        try {
            if (isVpnActive(this)) {
                CrashDiag.log("VPN active, skip HttpDns init (use system DNS)")
                CrashReporter.breadcrumb("Application.onCreate: VPN 已激活，跳过 HTTPDNS")
                Log.w(TAG, "VPN active, skip HttpDNS init (use system DNS)")
            } else {
                HttpDnsManager.init(this)
                CrashDiag.log("HttpDnsManager.init success")
                CrashReporter.breadcrumb("Application.onCreate: HTTPDNS 初始化成功")
            }
        } catch (t: Throwable) {
            CrashDiag.logError("HttpDnsManager.init failed", t)
            CrashReporter.breadcrumb("Application.onCreate: HTTPDNS 初始化异常=${t.javaClass.simpleName}: ${t.message}")
            Log.w(TAG, "HttpDNS init failed, fallback to system DNS", t)
        }
        CrashDiag.log("Application.onCreate done")
        CrashReporter.breadcrumb("Application.onCreate: 完成")
    }

    /** 检测是否存在 VPN 传输的网络（API 21+，minSdk 24 可用）。 */
    private fun isVpnActive(context: Context): Boolean {
        return try {
            val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            cm?.allNetworks?.any { network ->
                cm.getNetworkCapabilities(network)?.hasTransport(NetworkCapabilities.TRANSPORT_VPN) == true
            } ?: false
        } catch (t: Throwable) {
            false
        }
    }

    private companion object {
        const val TAG = "LuminCore"
    }
}
