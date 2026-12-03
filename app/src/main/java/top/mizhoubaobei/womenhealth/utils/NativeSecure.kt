package top.mizhoubaobei.womenhealth.utils

object NativeSecure {
    init {
        System.loadLibrary("lumin_secure")
    }
    
    external fun getAppId(): String
    external fun getAuthQuery(host: String, path: String): String
}
