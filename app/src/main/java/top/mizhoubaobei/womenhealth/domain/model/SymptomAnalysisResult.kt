package top.mizhoubaobei.womenhealth.domain.model

data class SymptomAnalysisResult(
    val phaseStats: List<PhaseSymptomStats>,
    val insights: List<SymptomInsight>,
    val aiSummary: String? = null,
    val aiDeepReport: String? = null
)

data class PhaseSymptomStats(
    val phaseName: String,
    val totalDaysInPhase: Int,
    val symptomCounts: Map<String, Int>,
    val moodCounts: Map<String, Int>
)

data class SymptomInsight(
    val symptom: String,
    val dominantPhase: String,
    val occurrenceRate: Float, // 0.0 to 1.0
    val suggestion: String
)
