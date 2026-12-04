package top.mizhoubaobei.womenhealth.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import top.mizhoubaobei.womenhealth.data.database.AppDatabase
import top.mizhoubaobei.womenhealth.data.database.PeriodRecord
import top.mizhoubaobei.womenhealth.data.repository.CycleAnalysis
import top.mizhoubaobei.womenhealth.data.repository.PeriodRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter

data class BbtWeightPoint(
    val dateStr: String, // "yyyy-MM-dd"
    val bbt: Float,     // Body temperature (0 means unrecorded)
    val weight: Float   // Weight in kg (0 means unrecorded)
)

class PeriodViewModel(
    application: Application,
    private val repository: PeriodRepository
) : AndroidViewModel(application) {

    private val prefs = application.getSharedPreferences("lumin_core_prefs", android.content.Context.MODE_PRIVATE)
    private val todayStr = LocalDate.now().toString()

    private val _currentMode = MutableStateFlow(prefs.getString("current_mode", "CONTRACEPTION") ?: "CONTRACEPTION")
    val currentMode: StateFlow<String> = _currentMode.asStateFlow()

    private val _waterCups = MutableStateFlow(prefs.getInt("water_cups_$todayStr", 0))
    val waterCups: StateFlow<Int> = _waterCups.asStateFlow()

    private val _beverageType = MutableStateFlow(prefs.getString("beverage_type_$todayStr", "温开水 💧") ?: "温开水 💧")
    val beverageType: StateFlow<String> = _beverageType.asStateFlow()

    private val _sleepQuality = MutableStateFlow(prefs.getString("sleep_quality_$todayStr", "一般") ?: "一般")
    val sleepQuality: StateFlow<String> = _sleepQuality.asStateFlow()

    private val _warmthLevel = MutableStateFlow(prefs.getString("warmth_level_$todayStr", "适中") ?: "适中")
    val warmthLevel: StateFlow<String> = _warmthLevel.asStateFlow()

    private val _moxaFootBath = MutableStateFlow(prefs.getBoolean("moxa_foot_bath_$todayStr", false))
    val moxaFootBath: StateFlow<Boolean> = _moxaFootBath.asStateFlow()

    private val _acupointMassage = MutableStateFlow(prefs.getBoolean("acupoint_massage_$todayStr", false))
    val acupointMassage: StateFlow<Boolean> = _acupointMassage.asStateFlow()

    private val _herbalDiet = MutableStateFlow(prefs.getBoolean("herbal_diet_$todayStr", false))
    val herbalDiet: StateFlow<Boolean> = _herbalDiet.asStateFlow()

    // Basal Body Temperature and Weight States
    private val _todayBbt = MutableStateFlow(prefs.getFloat("bbt_$todayStr", 36.5f))
    val todayBbt: StateFlow<Float> = _todayBbt.asStateFlow()

    private val _todayWeight = MutableStateFlow(prefs.getFloat("weight_$todayStr", 52.0f))
    val todayWeight: StateFlow<Float> = _todayWeight.asStateFlow()

    private val _bbtWeightHistory = MutableStateFlow<List<BbtWeightPoint>>(emptyList())
    val bbtWeightHistory: StateFlow<List<BbtWeightPoint>> = _bbtWeightHistory.asStateFlow()

    fun updateMode(mode: String) {
        prefs.edit().putString("current_mode", mode).apply()
        _currentMode.value = mode
    }

    fun updateWaterCups(cups: Int) {
        val nonNegativeCups = cups.coerceAtLeast(0)
        prefs.edit().putInt("water_cups_$todayStr", nonNegativeCups).apply()
        _waterCups.value = nonNegativeCups
    }

    fun updateBeverageType(beverage: String) {
        prefs.edit().putString("beverage_type_$todayStr", beverage).apply()
        _beverageType.value = beverage
    }

    fun updateSleepQuality(quality: String) {
        prefs.edit().putString("sleep_quality_$todayStr", quality).apply()
        _sleepQuality.value = quality
    }

    fun updateWarmthLevel(warmth: String) {
        prefs.edit().putString("warmth_level_$todayStr", warmth).apply()
        _warmthLevel.value = warmth
    }

    fun toggleMoxaFootBath() {
        val nextVal = !_moxaFootBath.value
        prefs.edit().putBoolean("moxa_foot_bath_$todayStr", nextVal).apply()
        _moxaFootBath.value = nextVal
    }

    fun toggleAcupointMassage() {
        val nextVal = !_acupointMassage.value
        prefs.edit().putBoolean("acupoint_massage_$todayStr", nextVal).apply()
        _acupointMassage.value = nextVal
    }

    fun toggleHerbalDiet() {
        val nextVal = !_herbalDiet.value
        prefs.edit().putBoolean("herbal_diet_$todayStr", nextVal).apply()
        _herbalDiet.value = nextVal
    }

    fun updateBbt(value: Float) {
        prefs.edit().putFloat("bbt_$todayStr", value).apply()
        _todayBbt.value = value
        refreshBbtWeightHistory()
    }

    fun updateWeight(value: Float) {
        prefs.edit().putFloat("weight_$todayStr", value).apply()
        _todayWeight.value = value
        refreshBbtWeightHistory()
    }

    fun refreshBbtWeightHistory() {
        val list = mutableListOf<BbtWeightPoint>()
        val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
        val today = LocalDate.now()
        for (i in 6 downTo 0) {
            val d = today.minusDays(i.toLong())
            val dStr = d.format(formatter)
            val b = prefs.getFloat("bbt_$dStr", 0f)
            val w = prefs.getFloat("weight_$dStr", 0f)
            list.add(BbtWeightPoint(dStr, b, w))
        }
        _bbtWeightHistory.value = list
    }

    // Period History records from local storage
    val records: StateFlow<List<PeriodRecord>> = repository.allRecords
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Derived period analysis (averages, predictions, phases)
    val analysis: StateFlow<CycleAnalysis> = records
        .map { recordList ->
            repository.calculateCycleAnalysis(recordList, LocalDate.now())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = repository.calculateCycleAnalysis(emptyList(), LocalDate.now())
        )

    init {
        // Seed some highly realistic mock periods on very first boot so the visual chart elements are active!
        viewModelScope.launch {
            val directRecords = repository.getAllRecordsDirect()
            if (directRecords.isEmpty()) {
                val today = LocalDate.now()

                // Register 1: A period starting 10 days ago, lasting 5 days (currently day 11 of cycle, in follicar phase!)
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

                // Register 2: A past period starting 38 days ago, lasting 5 days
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

                repository.insert(record2)
                repository.insert(record1)
            }
        }

        // Seed realistic temperature/weight history for the last 7 days if empty
        val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
        val today = LocalDate.now()
        var hasAnySeed = false
        for (i in 0..6) {
            val dStr = today.minusDays(i.toLong()).format(formatter)
            if (prefs.getFloat("bbt_$dStr", 0f) > 0f) {
                hasAnySeed = true
            }
        }
        if (!hasAnySeed) {
            val seedTemps = listOf(36.42f, 36.38f, 36.45f, 36.25f, 36.68f, 36.75f, 36.82f)
            val seedWeights = listOf(52.4f, 52.3f, 52.5f, 52.2f, 52.0f, 52.1f, 52.3f)
            for (i in 0..6) {
                val dStr = today.minusDays((6 - i).toLong()).format(formatter)
                prefs.edit()
                    .putFloat("bbt_$dStr", seedTemps[i])
                    .putFloat("weight_$dStr", seedWeights[i])
                    .apply()
            }
            _todayBbt.value = seedTemps.last()
            _todayWeight.value = seedWeights.last()
        }
        refreshBbtWeightHistory()
    }

    fun addPeriodRecord(startDate: String, endDate: String?, flow: String, symptoms: List<String>, moods: List<String>, notes: String) {
        viewModelScope.launch {
            val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
            val record = PeriodRecord(
                startDate = try { LocalDate.parse(startDate, formatter) } catch(e: Exception) { LocalDate.now() },
                endDate = if (!endDate.isNullOrBlank()) {
                    try { LocalDate.parse(endDate, formatter) } catch(e: Exception) { null }
                } else null,
                flow = flow,
                symptoms = symptoms.joinToString(","),
                mood = moods.joinToString(","),
                notes = notes
            )
            repository.insert(record)
        }
    }

    fun deletePeriodRecord(record: PeriodRecord) {
        viewModelScope.launch {
            repository.delete(record)
        }
    }

}

class PeriodViewModelFactory(
    private val application: Application,
    private val repository: PeriodRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(PeriodViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return PeriodViewModel(application, repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
