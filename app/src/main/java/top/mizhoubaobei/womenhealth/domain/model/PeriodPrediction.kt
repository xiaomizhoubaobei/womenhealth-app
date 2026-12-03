package top.mizhoubaobei.womenhealth.domain.model

data class PeriodPrediction(
    val nextPeriodDate: String,
    val ovulationDate: String,
    val fertileWindowStart: String,
    val fertileWindowEnd: String
)
