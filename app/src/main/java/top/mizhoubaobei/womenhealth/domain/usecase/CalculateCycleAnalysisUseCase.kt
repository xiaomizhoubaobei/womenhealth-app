package top.mizhoubaobei.womenhealth.domain.usecase

import top.mizhoubaobei.womenhealth.data.database.PeriodRecord
import top.mizhoubaobei.womenhealth.domain.model.CycleAnalysis
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import javax.inject.Inject

class CalculateCycleAnalysisUseCase @Inject constructor() {
    operator fun invoke(records: List<PeriodRecord>, today: LocalDate = LocalDate.now()): CycleAnalysis {
        val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")

        // 1. If NO records, provide default state
        if (records.isEmpty()) {
            val defaultNextPeriod = today.plusDays(14) // default 14 days later
            val defaultOvulation = defaultNextPeriod.minusDays(14)
            return CycleAnalysis(
                currentCycleDay = 1,
                currentPhase = "卵泡期",
                phaseDescription = "开始新周期的旅程，适合规划和学习。",
                daysUntilNextPeriod = 14,
                nextPeriodDate = defaultNextPeriod.format(formatter),
                ovulationDate = defaultOvulation.format(formatter),
                fertileWindowStart = defaultOvulation.minusDays(5).format(formatter),
                fertileWindowEnd = defaultOvulation.plusDays(1).format(formatter),
                avgCycleLength = 28,
                avgPeriodLength = 5,
                isCurrentlyInPeriod = false
            )
        }

        // Records are sorted DESC by startDate (records[0] is latest)
        val sortedRecords = records.sortedByDescending { it.startDate }
        val latestRecord = sortedRecords[0]
        val latestStart = latestRecord.startDate

        // 2. Compute Average Period Length (Duration of bleeding)
        var totalPeriodDays = 0L
        var validPeriodCount = 0
        for (record in sortedRecords) {
            val end = record.endDate
            if (end != null) {
                if (!end.isBefore(record.startDate)) {
                    val duration = ChronoUnit.DAYS.between(record.startDate, end) + 1
                    totalPeriodDays += duration
                    validPeriodCount++
                }
            }
        }
        val avgPeriodLength = if (validPeriodCount > 0) {
            (totalPeriodDays.toFloat() / validPeriodCount).toInt().coerceIn(3, 10)
        } else {
            5
        }

        // 3. Compute Average Cycle Length (Interval between period starts)
        var totalCycleDays = 0L
        var validCycleCount = 0
        for (i in 0 until sortedRecords.size - 1) {
            val currentStart = sortedRecords[i].startDate
            val nextStart = sortedRecords[i + 1].startDate
            val diff = ChronoUnit.DAYS.between(nextStart, currentStart)
            if (diff in 15..50) { // filter out physiological anomalies
                totalCycleDays += diff
                validCycleCount++
            }
        }
        val avgCycleLength = if (validCycleCount > 0) {
            (totalCycleDays.toFloat() / validCycleCount).toInt().coerceIn(21, 45)
        } else {
            28
        }

        // 4. Predict Next Period Date
        val predictedNextPeriod = latestStart.plusDays(avgCycleLength.toLong())
        val daysUntilNextPeriod = ChronoUnit.DAYS.between(today, predictedNextPeriod).toInt()

        // 5. Predict Ovulation and Fertile Window (14 days before next period start)
        val predictedOvulation = predictedNextPeriod.minusDays(14)
        val fertileStart = predictedOvulation.minusDays(5)
        val fertileEnd = predictedOvulation.plusDays(1)

        // 6. Current Cycle Day representation
        val currentCycleDay = (ChronoUnit.DAYS.between(latestStart, today).toInt() + 1).coerceAtLeast(1)

        // 7. Determine state and phase
        // Is user currently bleeding (in period)?
        val isCurrentlyInPeriod = if (latestRecord.endDate == null) {
            // No end date logged, count in period if today is within average period range from start
            currentCycleDay <= avgPeriodLength
        } else {
            // End date logged, check if today is between start and end date
            val endDate = latestRecord.endDate
            !today.isBefore(latestStart) && !today.isAfter(endDate)
        }

        val currentPhase: String
        val phaseDescription: String
        
        when {
            isCurrentlyInPeriod -> {
                currentPhase = "月经期"
                phaseDescription = "🩸 【排毒修护期】身体免疫力相对下降。请务必注意腹部与足部保暖，避免剧烈运动及生冷辛辣。多喝热水，给自己一个放松休息的名分。"
            }
            !today.isBefore(fertileStart) && !today.isAfter(fertileEnd) -> {
                currentPhase = "易孕期"
                phaseDescription = "🌟 【黄金受孕期】雌激素达到巅峰，此时精力充沛、皮肤状态极佳，是展现魅力的好时机。若是没有生育计划，请务必做好科学的避孕措施哦。"
            }
            today.isAfter(predictedOvulation.plusDays(1)) -> {
                currentPhase = "黄体期"
                phaseDescription = "🧘‍♀️ 【经前缓冲期】孕激素占据主导地位。容易出现情绪起伏、皮肤泛油、身体水肿或疲惫（PMS）。这是身体在索求关爱，适合轻柔瑜伽、听音乐冥想，对情绪波动多一点包容。"
            }
            else -> {
                currentPhase = "卵泡期"
                phaseDescription = "🌱 【元气复苏期】经期刚刚结束，雌激素稳步回升。这是新陈代谢最旺盛、心情最愉悦的『黄金阶段』！非常适合启动运动塑形、安排重要工作和学习计划。"
            }
        }

        return CycleAnalysis(
            currentCycleDay = currentCycleDay,
            currentPhase = currentPhase,
            phaseDescription = phaseDescription,
            daysUntilNextPeriod = daysUntilNextPeriod,
            nextPeriodDate = predictedNextPeriod.format(formatter),
            ovulationDate = predictedOvulation.format(formatter),
            fertileWindowStart = fertileStart.format(formatter),
            fertileWindowEnd = fertileEnd.format(formatter),
            avgCycleLength = avgCycleLength,
            avgPeriodLength = avgPeriodLength,
            isCurrentlyInPeriod = isCurrentlyInPeriod
        )
    }
}
