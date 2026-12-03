package top.mizhoubaobei.womenhealth.domain.util

import android.content.SharedPreferences
import top.mizhoubaobei.womenhealth.data.database.PeriodRecord
import top.mizhoubaobei.womenhealth.domain.model.DayPatternStats
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

object StatsUtils {
    fun generatePast90DaysData(
        records: List<PeriodRecord>,
        sharedPrefs: SharedPreferences,
        formatter: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
    ): List<DayPatternStats> {
        val today = LocalDate.now()
        val list = mutableListOf<DayPatternStats>()
        for (i in 89 downTo 0) {
            val date = today.minusDays(i.toLong())
            val dateKey = date.format(formatter)

            val hasManualLog = sharedPrefs.contains("daily_flow_$dateKey") || sharedPrefs.contains("daily_symptoms_$dateKey")

            val flow: String
            val symptoms: List<String>
            val moods: List<String>
            val notes: String

            if (hasManualLog) {
                flow = sharedPrefs.getString("daily_flow_$dateKey", "无经血") ?: "无经血"
                val symsStr = sharedPrefs.getString("daily_symptoms_$dateKey", "") ?: ""
                symptoms = if (symsStr.isNotBlank()) symsStr.split(",") else emptyList()
                val moodsStr = sharedPrefs.getString("daily_moods_$dateKey", "") ?: ""
                moods = if (moodsStr.isNotBlank()) moodsStr.split(",") else emptyList()
                notes = sharedPrefs.getString("daily_notes_$dateKey", "") ?: ""
            } else {
                val overlapRecord = records.find { rec ->
                    val start = rec.startDate
                    val end = rec.endDate ?: start.plusDays(4)
                    !date.isBefore(start) && !date.isAfter(end)
                }

                if (overlapRecord != null) {
                    flow = overlapRecord.flow
                    symptoms = if (overlapRecord.symptoms.isNotBlank() && overlapRecord.symptoms != "无症状") overlapRecord.symptoms.split(",") else listOf("痛经", "腹胀")
                    moods = if (overlapRecord.mood.isNotBlank()) overlapRecord.mood.split(",") else listOf("敏感")
                    notes = overlapRecord.notes
                } else {
                    val nearestPrev = records.filter {
                        it.startDate.isBefore(date)
                    }.maxByOrNull {
                        it.startDate
                    }

                    if (nearestPrev != null) {
                        val start = nearestPrev.startDate
                        val daysDiff = ChronoUnit.DAYS.between(start, date).toInt()
                        val dayOfCycle = daysDiff % 28

                        when {
                            dayOfCycle in 0..4 -> {
                                flow = "正常"
                                symptoms = listOf("腹胀", "疲惫")
                                moods = listOf("疲惫")
                                notes = "系统推算行经日（基于历史周期规律预测）"
                            }
                            dayOfCycle in 12..15 -> {
                                flow = "无经血"
                                symptoms = emptyList()
                                moods = listOf("开朗")
                                notes = "推估排卵黄金日，身心畅旺"
                            }
                            dayOfCycle in 22..27 -> {
                                flow = "无经血"
                                symptoms = listOf("乳房胀痛", "腰酸")
                                moods = listOf("敏感", "情绪起伏")
                                notes = "黄体期（经前备战状态）"
                            }
                            else -> {
                                flow = "无经血"
                                symptoms = emptyList()
                                moods = listOf("平静")
                                notes = "基础卵泡稳态期"
                            }
                        }
                    } else {
                        flow = "无经血"
                        symptoms = emptyList()
                        moods = listOf("平静")
                        notes = "基础物理态"
                    }
                }
            }

            var discomfortScore = 0f
            when (flow) {
                "极少" -> discomfortScore += 1.5f
                "较少" -> discomfortScore += 3.2f
                "正常" -> discomfortScore += 5.5f
                "较多" -> discomfortScore += 7.8f
            }
            symptoms.forEach {
                discomfortScore += when (it) {
                    "痛经" -> 4.5f
                    "头胀" -> 2.4f
                    "腹胀" -> 2.1f
                    "乳房胀痛" -> 1.8f
                    "腰酸" -> 2.0f
                    "疲惫" -> 1.5f
                    "粉刺" -> 1.0f
                    else -> 0f
                }
            }
            discomfortScore = discomfortScore.coerceIn(0f, 10f)

            var moodScore = 5.0f
            moods.forEach {
                moodScore += when (it) {
                    "开朗" -> 2.8f
                    "平静" -> 1.0f
                    "敏感" -> -1.2f
                    "疲惫" -> -1.5f
                    "郁闷" -> -2.4f
                    "易怒" -> -3.6f
                    else -> 0f
                }
            }
            moodScore = moodScore.coerceIn(0f, 10f)

            list.add(
                DayPatternStats(
                    date = date,
                    hasManualLog = hasManualLog,
                    flow = flow,
                    symptoms = symptoms,
                    moods = moods,
                    notes = notes,
                    discomfortScore = discomfortScore,
                    moodScore = moodScore
                )
            )
        }
        return list
    }
}
