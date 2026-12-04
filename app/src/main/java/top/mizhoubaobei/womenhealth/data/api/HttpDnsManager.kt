package top.mizhoubaobei.womenhealth.data.api

import android.content.Context
import android.util.Log
import com.tencent.msdk.dns.DnsConfig
import top.mizhoubaobei.womenhealth.utils.CrashDiag
import com.tencent.msdk.dns.MSDKDnsResolver

object HttpDnsManager {

    private var initialized = false

    fun init(context: Context) {
        if (initialized) return

        val dnsConfigBuilder = DnsConfig.Builder()
            .dnsId("44255")
            .dnsKey("C3FWgP9GUFktIJF7")
            .aesHttp()
            .logLevel(Log.VERBOSE)
            .build()
            
        CrashDiag.log("HttpDns init start")
        try {
            MSDKDnsResolver.getInstance().init(context, dnsConfigBuilder)
            initialized = true
            CrashDiag.log("HttpDns init success")
        } catch (t: Throwable) {
            // HTTPDNS 初始化失败不应阻断启动，记录堆栈便于闪退排查
            CrashDiag.logError("HttpDns init failed", t)
        }
    }

    fun getInstance(): MSDKDnsResolver {
        return MSDKDnsResolver.getInstance()
    }
}
