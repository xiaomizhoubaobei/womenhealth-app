package top.mizhoubaobei.womenhealth.ui.home
import top.mizhoubaobei.womenhealth.domain.util.SecurePrefs

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import top.mizhoubaobei.womenhealth.data.Resource
import top.mizhoubaobei.womenhealth.data.database.BbtRecord
import top.mizhoubaobei.womenhealth.data.database.PeriodRecord
import top.mizhoubaobei.womenhealth.data.database.SleepRecord
import top.mizhoubaobei.womenhealth.data.database.WaterRecord
import top.mizhoubaobei.womenhealth.data.database.WeightRecord
import top.mizhoubaobei.womenhealth.data.database.WellnessRecord
import top.mizhoubaobei.womenhealth.domain.model.CycleAnalysis
import top.mizhoubaobei.womenhealth.domain.repository.PeriodRepository
import top.mizhoubaobei.womenhealth.domain.usecase.CalculateCycleAnalysisUseCase
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    application: Application,
    private val periodRepository: PeriodRepository, private val healthRecordRepository: top.mizhoubaobei.womenhealth.domain.repository.HealthRecordRepository,
    private val calculateCycleAnalysisUseCase: CalculateCycleAnalysisUseCase
) : AndroidViewModel(application) {

    private val prefs = SecurePrefs.get(application, "lumin_core_prefs")

    private val _currentMode = MutableStateFlow(prefs.getString("current_mode", "CONTRACEPTION") ?: "CONTRACEPTION")
    val currentMode: StateFlow<String> = _currentMode.asStateFlow()

    fun updateMode(mode: String) {
        prefs.edit().putString("current_mode", mode).apply()
        _currentMode.value = mode
    }

    val analysis: StateFlow<Resource<CycleAnalysis>> = periodRepository.allRecords
        .map { resource ->
            when (resource) {
                is Resource.Loading -> Resource.Loading
                is Resource.Error -> Resource.Error(resource.message, resource.exception)
                is Resource.Success -> {
                    try {
                        val result = calculateCycleAnalysisUseCase(resource.data, LocalDate.now())
                        Resource.Success(result)
                    } catch (e: Exception) {
                        Resource.fromException(e)
                    }
                }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = Resource.Loading
        )

    init {
        viewModelScope.launch {
            val directRecords = periodRepository.getAllRecordsDirect()
            if (directRecords.isEmpty() && top.mizhoubaobei.womenhealth.BuildConfig.DEBUG) {
                val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
                val today = LocalDate.now()

                val start1 = today.minusDays(10)
                val end1 = today.minusDays(6)
                val record1 = PeriodRecord(
                    startDate = start1,
                    endDate = end1,
                    flow = "正常",
                    symptoms = "痛经,腹胀",
                    mood = "敏感,疲惫",
                    notes = "这个月肚子有点胀，第一天有点轻微痛经，后面喝了红糖水好了很多。"
                )

                val start2 = today.minusDays(38)
                val end2 = today.minusDays(34)
                val record2 = PeriodRecord(
                    startDate = start2,
                    endDate = end2,
                    flow = "较多",
                    symptoms = "乳房胀痛,粉刺",
                    mood = "郁闷,平静",
                    notes = "工作有点忙，心情比较郁闷，皮肤稍微爆了一两颗痘痘，整体经量比较多。"
                )

                periodRepository.insert(record2)
                periodRepository.insert(record1)
            }
        }

        viewModelScope.launch {
            val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
            val today = LocalDate.now()

            if (!prefs.getBoolean("health_data_migrated_to_room", false)) {
                val allPrefs = prefs.all
                val wellnessMap = mutableMapOf<String, MutableMap<String, Any>>()
                
                allPrefs.forEach { (key, value) ->
                    try {
                        when {
                            key.startsWith("bbt_") && !key.startsWith("bbt_weight_history") -> {
                                val datePart = key.removePrefix("bbt_")
                                if (datePart.matches(Regex("\\d{4}-\\d{2}-\\d{2}"))) {
                                    val bbtVal = when (value) {
                                        is Float -> value
                                        is Double -> value.toFloat()
                                        is String -> value.toFloatOrNull() ?: 36.5f
                                        else -> 36.5f
                                    }
                                    healthRecordRepository.insertBbt(BbtRecord(datePart, bbtVal))
                                }
                            }
                            key.startsWith("weight_") -> {
                                val datePart = key.removePrefix("weight_")
                                if (datePart.matches(Regex("\\d{4}-\\d{2}-\\d{2}"))) {
                                    val weightVal = when (value) {
                                        is Float -> value
                                        is Double -> value.toFloat()
                                        is String -> value.toFloatOrNull() ?: 52.0f
                                        else -> 52.0f
                                    }
                                    healthRecordRepository.insertWeight(WeightRecord(datePart, weightVal))
                                }
                            }
                            key.startsWith("water_cups_") -> {
                                val datePart = key.removePrefix("water_cups_")
                                if (datePart.matches(Regex("\\d{4}-\\d{2}-\\d{2}"))) {
                                    val cupsVal = when (value) {
                                        is Int -> value
                                        is Long -> value.toInt()
                                        else -> 0
                                    }
                                    val beverageKey = "beverage_type_$datePart"
                                    val beverageVal = prefs.getString(beverageKey, "温开水 💧") ?: "温开水 💧"
                                    healthRecordRepository.insertWater(WaterRecord(datePart, cupsVal, beverageVal))
                                }
                            }
                            key.startsWith("sleep_quality_") -> {
                                val datePart = key.removePrefix("sleep_quality_")
                                if (datePart.matches(Regex("\\d{4}-\\d{2}-\\d{2}"))) {
                                    val qualityStr = value as? String ?: "一般"
                                    healthRecordRepository.insertSleep(SleepRecord(datePart, 8.0f, qualityStr))
                                }
                            }
                            key.startsWith("warmth_level_") -> {
                                val datePart = key.removePrefix("warmth_level_")
                                if (datePart.matches(Regex("\\d{4}-\\d{2}-\\d{2}"))) {
                                    wellnessMap.getOrPut(datePart) { mutableMapOf() }["warmth"] = value as? String ?: "适中"
                                }
                            }
                            key.startsWith("moxa_foot_bath_") -> {
                                val datePart = key.removePrefix("moxa_foot_bath_")
                                if (datePart.matches(Regex("\\d{4}-\\d{2}-\\d{2}"))) {
                                    wellnessMap.getOrPut(datePart) { mutableMapOf() }["moxa"] = value as? Boolean ?: false
                                }
                            }
                            key.startsWith("acupoint_massage_") -> {
                                val datePart = key.removePrefix("acupoint_massage_")
                                if (datePart.matches(Regex("\\d{4}-\\d{2}-\\d{2}"))) {
                                    wellnessMap.getOrPut(datePart) { mutableMapOf() }["acupoint"] = value as? Boolean ?: false
                                }
                            }
                            key.startsWith("herbal_diet_") -> {
                                val datePart = key.removePrefix("herbal_diet_")
                                if (datePart.matches(Regex("\\d{4}-\\d{2}-\\d{2}"))) {
                                    wellnessMap.getOrPut(datePart) { mutableMapOf() }["herbal"] = value as? Boolean ?: false
                                }
                            }
                        }
                    } catch (e: Exception) {}
                }
                
                wellnessMap.forEach { (dateStr, fields) ->
                    val warmth = fields["warmth"] as? String ?: "适中"
                    val moxa = fields["moxa"] as? Boolean ?: false
                    val acupoint = fields["acupoint"] as? Boolean ?: false
                    val herbal = fields["herbal"] as? Boolean ?: false
                    healthRecordRepository.insertWellness(WellnessRecord(dateStr, warmth, moxa, acupoint, herbal, ""))
                }
                
                prefs.edit().putBoolean("health_data_migrated_to_room", true).apply()
            }

            try {
                val directBbtRecords = healthRecordRepository.getAllBbtRecordsDirect()
                if (directBbtRecords.isEmpty() && top.mizhoubaobei.womenhealth.BuildConfig.DEBUG) {
                    val seedTemps = listOf(36.42f, 36.38f, 36.45f, 36.25f, 36.68f, 36.75f, 36.82f)
                    val seedWeights = listOf(52.4f, 52.3f, 52.5f, 52.2f, 52.0f, 52.1f, 52.3f)
                    for (i in 0..6) {
                        val dStr = today.minusDays((6 - i).toLong()).format(formatter)
                        healthRecordRepository.insertBbt(BbtRecord(dStr, seedTemps[i]))
                        healthRecordRepository.insertWeight(WeightRecord(dStr, seedWeights[i]))
                        val isToday = (i == 6)
                        val cups = if (isToday) 0 else (i % 4 + 1)
                        val sleep = if (isToday) "一般" else "良"
                        val moxa = if (isToday) false else (i % 2 == 0)
                        val acupoint = if (isToday) false else (i % 3 == 0)
                        val herbal = if (isToday) false else (i % 4 == 0)
                        healthRecordRepository.insertWater(WaterRecord(dStr, cups, "温开水 💧"))
                        healthRecordRepository.insertSleep(SleepRecord(dStr, 7.5f, sleep))
                        healthRecordRepository.insertWellness(WellnessRecord(dStr, "适中", moxa, acupoint, herbal, ""))
                    }
                }
            } catch (e: Exception) {}
        }
    }
}
