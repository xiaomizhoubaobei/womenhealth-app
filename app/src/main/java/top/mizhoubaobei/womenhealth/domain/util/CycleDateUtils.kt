package top.mizhoubaobei.womenhealth.domain.util

import top.mizhoubaobei.womenhealth.data.database.PeriodRecord
import top.mizhoubaobei.womenhealth.domain.model.CycleAnalysis
import java.time.LocalDate
import java.time.temporal.ChronoUnit

fun getCycleDayForDate(date: LocalDate, records: List<PeriodRecord>, analysis: CycleAnalysis): Int {
    val currentRecord = records.firstOrNull { 
        (date.isEqual(it.startDate) || date.isAfter(it.startDate)) && 
        (it.endDate == null || date.isEqual(it.endDate) || date.isBefore(it.endDate)) 
    }
    if (currentRecord != null) {
        return ChronoUnit.DAYS.between(currentRecord.startDate, date).toInt() + 1
    }
    val previousRecord = records.filter { it.startDate.isBefore(date) }.maxByOrNull { it.startDate }
    if (previousRecord != null) {
        return ChronoUnit.DAYS.between(previousRecord.startDate, date).toInt() + 1
    }
    return -1
}

fun getPhaseForDate(date: LocalDate, records: List<PeriodRecord>, analysis: CycleAnalysis): String {
    val day = getCycleDayForDate(date, records, analysis)
    if (day <= 0) return "未知"
    val isBleeding = records.any { 
        (date.isEqual(it.startDate) || date.isAfter(it.startDate)) && 
        (it.endDate == null || date.isEqual(it.endDate) || date.isBefore(it.endDate)) 
    }
    if (isBleeding) return "月经期"
    
    val avgCycle = analysis.avgCycleLength
    val ovulationDay = avgCycle - 14
    val fertileStart = maxOf(1, ovulationDay - 5)
    val fertileEnd = ovulationDay + 1
    
    return when (day) {
        in fertileStart..fertileEnd -> if (day == ovulationDay) "排卵日" else "易孕期"
        in 1 until fertileStart -> "卵泡期"
        else -> "黄体期"
    }
}
