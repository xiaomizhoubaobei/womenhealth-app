package top.mizhoubaobei.womenhealth.domain.worker

object HmsReflectionTest {
    fun getMethods(): String {
        return try {
            val clazz = Class.forName("com.huawei.hms.kit.awareness.status.BehaviorResponse")
            clazz.methods.joinToString("\n") { it.name }
        } catch (e: Exception) {
            e.toString()
        }
    }
}
