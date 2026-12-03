package top.mizhoubaobei.womenhealth.data.api

import android.content.Context
import android.util.Log
import com.tencent.msdk.dns.DnsConfig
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
            
        MSDKDnsResolver.getInstance().init(context, dnsConfigBuilder)
        initialized = true
    }

    fun getInstance(): MSDKDnsResolver {
        return MSDKDnsResolver.getInstance()
    }
}
