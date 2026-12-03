package top.mizhoubaobei.womenhealth.domain.worker

import android.app.Activity
import com.huawei.hms.api.HuaweiApiAvailability
import com.huawei.hms.api.ConnectionResult

fun testHmsAvailability(activity: Activity) {
    val api = HuaweiApiAvailability.getInstance()
    val resultCode = api.isHuaweiMobileServicesAvailable(activity)
    if (resultCode != ConnectionResult.SUCCESS) {
        if (api.isUserResolvableError(resultCode)) {
            api.getErrorDialog(activity, resultCode, 1001)?.show()
        }
    }
}
