package top.mizhoubaobei.womenhealth

import android.app.Application
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.util.Log
import dagger.hilt.android.HiltAndroidApp
import top.mizhoubaobei.womenhealth.data.api.HttpDnsManager

@HiltAndroidApp
class WomenHealthApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        // 启动链路防御：任何初始化失败都不允许拖垮整个 APP。
        // 1) 捕获所有 Throwable（含 Error），防止第三方 SDK 在 VPN/弱网等环境下抛出未受检异常导致启动即闪退；
        // 2) 检测到 VPN 时跳过 HTTPDNS 初始化——VPN 已接管 DNS，HTTPDNS 拿到的 IP 直连在 VPN 隧道下没有意义，
        //    且拦截器 OkHttpDnsInterceptor 内部有系统 DNS 兜底，跳过不会影响任何功能。
        try {
            if (isVpnActive(this)) {
                Log.w(TAG, "VPN active, skip HttpDNS init (use system DNS)")
            } else {
                HttpDnsManager.init(this)
            }
        } catch (t: Throwable) {
            Log.w(TAG, "HttpDNS init failed, fallback to system DNS", t)
        }
    }

    private fun isVpnActive(context: Context): Boolean {
        return try {
            val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            cm?.allNetworks?.any { network ->
                val caps = cm.getNetworkCapabilities(network)
                caps?.hasTransport(NetworkCapabilities.TRANSPORT_VPN) == true
            } ?: false
        } catch (t: Throwable) {
            false
        }
    }

    private companion object {
        const val TAG = "LuminCore"
    }
}
