package top.mizhoubaobei.womenhealth.data.api

import okhttp3.Dns
import java.net.InetAddress

class OkHttpDnsInterceptor : Dns {
    override fun lookup(hostname: String): List<InetAddress> {
        try {
            val ips = HttpDnsManager.getInstance().getAddrByName(hostname)
            if (!ips.isNullOrEmpty() && ips != "0;0") {
                val inetAddresses = mutableListOf<InetAddress>()
                val ipList = ips.split(";")
                for (ip in ipList) {
                    if (ip.isNotBlank() && ip != "0") {
                        inetAddresses.addAll(InetAddress.getAllByName(ip).toList())
                    }
                }
                if (inetAddresses.isNotEmpty()) {
                    return inetAddresses
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        // Fallback to system DNS
        return Dns.SYSTEM.lookup(hostname)
    }
}
