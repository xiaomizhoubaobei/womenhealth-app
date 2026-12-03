package top.mizhoubaobei.womenhealth.domain.worker

import com.huawei.hms.kit.awareness.status.BehaviorStatus

class HmsLiveInfoTest {
    fun test(status: BehaviorStatus) {
        val time = status.time
        val probable = status.probableBehavior
    }
}
