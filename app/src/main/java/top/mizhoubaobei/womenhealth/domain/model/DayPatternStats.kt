package top.mizhoubaobei.womenhealth.domain.model

import java.time.LocalDate

data class DayPatternStats(
    val date: LocalDate,
    val hasManualLog: Boolean,
    val flow: String,
    val symptoms: List<String>,
    val moods: List<String>,
    val notes: String,
    val discomfortScore: Float, 
    val moodScore: Float
)
