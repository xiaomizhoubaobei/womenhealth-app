package top.mizhoubaobei.womenhealth.domain.worker

import android.content.Context
import android.util.Log
import com.huawei.hms.kit.awareness.Awareness
import com.huawei.hms.kit.awareness.barrier.TimeBarrier

fun testAwareness(context: Context) {
    Awareness.getCaptureClient(context).timeCategories
        .addOnSuccessListener { response ->
            val categories = response.timeCategories
            if (categories.isTimeCategory(TimeBarrier.TIME_CATEGORY_MORNING)) {
                Log.d("TEST", "MORNING")
            }
        }
}
