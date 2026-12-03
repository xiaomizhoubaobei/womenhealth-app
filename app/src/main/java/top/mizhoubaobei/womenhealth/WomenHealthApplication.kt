package top.mizhoubaobei.womenhealth

import android.app.Application
import dagger.hilt.android.HiltAndroidApp
import top.mizhoubaobei.womenhealth.data.api.HttpDnsManager

@HiltAndroidApp
class WomenHealthApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        HttpDnsManager.init(this)
    }
}
