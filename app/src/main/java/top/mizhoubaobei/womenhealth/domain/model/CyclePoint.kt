package top.mizhoubaobei.womenhealth.domain.model

import java.time.LocalDate

data class CyclePoint(
    val label: String,
    val cycleDays: Int,
    val startDate: LocalDate
)
