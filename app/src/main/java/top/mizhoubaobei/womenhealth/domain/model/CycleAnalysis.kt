package top.mizhoubaobei.womenhealth.domain.model

data class CycleAnalysis(
    val currentCycleDay: Int,            // Current day in the cycle, e.g., Day 8
    val currentPhase: String,            // "月经期", "卵泡期", "排卵期" (or "易孕期"), "黄体期"
    val phaseDescription: String,        // Human readable phase advice
    val daysUntilNextPeriod: Int,        // Days left until next period
    val nextPeriodDate: String,          // "yyyy-MM-dd"
    val ovulationDate: String,           // "yyyy-MM-dd"
    val fertileWindowStart: String,      // "yyyy-MM-dd"
    val fertileWindowEnd: String,        // "yyyy-MM-dd"
    val avgCycleLength: Int,             // computed average, default 28
    val avgPeriodLength: Int,            // computed average, default 5
    val isCurrentlyInPeriod: Boolean     // Whether the user is currently bleeding
)
