package top.mizhoubaobei.womenhealth.domain.model

data class CycleTrendStats(
    val cycleTrendData: List<CyclePoint>,
    val averageCycle: Int,
    val maxCycle: Int,
    val minCycle: Int,
    val fluctuation: Double,
    val regularityMessage: String
)
