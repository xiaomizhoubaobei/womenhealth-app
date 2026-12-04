package top.mizhoubaobei.womenhealth.ui.tracker

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import top.mizhoubaobei.womenhealth.data.Resource
import top.mizhoubaobei.womenhealth.data.database.BbtRecord
import top.mizhoubaobei.womenhealth.data.database.SleepRecord
import top.mizhoubaobei.womenhealth.data.database.WaterRecord
import top.mizhoubaobei.womenhealth.data.database.WeightRecord
import top.mizhoubaobei.womenhealth.data.database.WellnessRecord
import top.mizhoubaobei.womenhealth.domain.model.BbtWeightPoint
import top.mizhoubaobei.womenhealth.domain.repository.PeriodRepository
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject

@HiltViewModel
class TrackerViewModel @Inject constructor(
    application: Application,
    private val periodRepository: PeriodRepository, 
    private val healthRecordRepository: top.mizhoubaobei.womenhealth.domain.repository.HealthRecordRepository,
    private val sparkWssClient: top.mizhoubaobei.womenhealth.data.api.SparkWssClient
) : AndroidViewModel(application) {

    private val todayStr = LocalDate.now().toString()
    
    private val _aiGreeting = MutableStateFlow<String>("🌸 每日健康与体征追踪")
    val aiGreeting = _aiGreeting.asStateFlow()

    fun fetchAIGreeting(timeContext: String, holidayContext: String, behaviorContext: String = "", lightContext: String = "") {
        viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
            try {
                top.mizhoubaobei.womenhealth.utils.CrashReporter.breadcrumb("TrackerViewModel.fetchAIGreeting: 即将加载 native 库")
                val sparkAppId = top.mizhoubaobei.womenhealth.utils.NativeSecure.getAppId()
                top.mizhoubaobei.womenhealth.utils.CrashReporter.breadcrumb("TrackerViewModel.fetchAIGreeting: native 库加载成功")
                val host = "spark-api.xf-yun.com"
                val path = "/v1.1/chat"
                val queryParams = top.mizhoubaobei.womenhealth.utils.NativeSecure.getAuthQuery(host, path)
                val authUrl = "wss://$host$path?$queryParams"

                if (sparkAppId.isNotEmpty() && authUrl.isNotEmpty()) {
                    val prompt = "当前状态：$timeContext $holidayContext $behaviorContext $lightContext。请生成一句15字以内、温暖的女性健康关怀短语作为App首页标题(例如'下午好，伸个懒腰喝杯水吧'或'夜深了，光线有点暗，注意保护眼睛哦'等结合情景的问候)。只需直接输出短语本身，不加标点或多余的话。"
                    
                    var result = ""
                    sparkWssClient.getCompletionsStream(sparkAppId, authUrl, prompt)
                        .collect { chunk ->
                            result += chunk
                            if (result.trim().isNotEmpty()) {
                                _aiGreeting.value = result.trim()
                            }
                        }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    val waterCups: StateFlow<Int> = healthRecordRepository.allWaterRecords
        .map { resource ->
            if (resource is Resource.Success) {
                resource.data.firstOrNull { it.dateStr == todayStr }?.cups ?: 0
            } else {
                0
            }
        }.stateIn(viewModelScope, SharingStarted.Eagerly, 0)

    val beverageType: StateFlow<String> = healthRecordRepository.allWaterRecords
        .map { resource ->
            if (resource is Resource.Success) {
                resource.data.firstOrNull { it.dateStr == todayStr }?.beverage ?: "温开水 💧"
            } else {
                "温开水 💧"
            }
        }.stateIn(viewModelScope, SharingStarted.Eagerly, "温开水 💧")

    val sleepQuality: StateFlow<String> = healthRecordRepository.allSleepRecords
        .map { resource ->
            if (resource is Resource.Success) {
                resource.data.firstOrNull { it.dateStr == todayStr }?.quality ?: "一般"
            } else {
                "一般"
            }
        }.stateIn(viewModelScope, SharingStarted.Eagerly, "一般")

    val warmthLevel: StateFlow<String> = healthRecordRepository.allWellnessRecords
        .map { resource ->
            if (resource is Resource.Success) {
                resource.data.firstOrNull { it.dateStr == todayStr }?.warmth ?: "适中"
            } else {
                "适中"
            }
        }.stateIn(viewModelScope, SharingStarted.Eagerly, "适中")

    val moxaFootBath: StateFlow<Boolean> = healthRecordRepository.allWellnessRecords
        .map { resource ->
            if (resource is Resource.Success) {
                resource.data.firstOrNull { it.dateStr == todayStr }?.moxaFootBath ?: false
            } else {
                false
            }
        }.stateIn(viewModelScope, SharingStarted.Eagerly, false)

    val acupointMassage: StateFlow<Boolean> = healthRecordRepository.allWellnessRecords
        .map { resource ->
            if (resource is Resource.Success) {
                resource.data.firstOrNull { it.dateStr == todayStr }?.acupointMassage ?: false
            } else {
                false
            }
        }.stateIn(viewModelScope, SharingStarted.Eagerly, false)

    val herbalDiet: StateFlow<Boolean> = healthRecordRepository.allWellnessRecords
        .map { resource ->
            if (resource is Resource.Success) {
                resource.data.firstOrNull { it.dateStr == todayStr }?.herbalDiet ?: false
            } else {
                false
            }
        }.stateIn(viewModelScope, SharingStarted.Eagerly, false)

    val todayBbt: StateFlow<Float> = healthRecordRepository.allBbtRecords
        .map { resource ->
            if (resource is Resource.Success) {
                resource.data.firstOrNull { it.dateStr == todayStr }?.bbt ?: 36.5f
            } else {
                36.5f
            }
        }.stateIn(viewModelScope, SharingStarted.Eagerly, 36.5f)

    val todayWeight: StateFlow<Float> = healthRecordRepository.allWeightRecords
        .map { resource ->
            if (resource is Resource.Success) {
                resource.data.firstOrNull { it.dateStr == todayStr }?.weight ?: 52.0f
            } else {
                52.0f
            }
        }.stateIn(viewModelScope, SharingStarted.Eagerly, 52.0f)

    val bbtWeightHistory: StateFlow<List<BbtWeightPoint>> = combine(
        healthRecordRepository.allBbtRecords,
        healthRecordRepository.allWeightRecords
    ) { bbtRes, weightRes ->
        val list = mutableListOf<BbtWeightPoint>()
        val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
        val today = LocalDate.now()
        val bbts = (bbtRes as? Resource.Success)?.data ?: emptyList()
        val weights = (weightRes as? Resource.Success)?.data ?: emptyList()

        for (i in 6 downTo 0) {
            val d = today.minusDays(i.toLong())
            val dStr = d.format(formatter)
            val b = bbts.firstOrNull { it.dateStr == dStr }?.bbt ?: 0f
            val w = weights.firstOrNull { it.dateStr == dStr }?.weight ?: 0f
            list.add(BbtWeightPoint(dStr, b, w))
        }
        list
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    fun updateWaterCups(cups: Int) {
        viewModelScope.launch {
            val nonNegativeCups = cups.coerceAtLeast(0)
            val existing = healthRecordRepository.getWaterRecordByDate(todayStr)
            val beverage = existing?.beverage ?: "温开水 💧"
            healthRecordRepository.insertWater(WaterRecord(todayStr, nonNegativeCups, beverage))
        }
    }

    fun updateBeverageType(beverage: String) {
        viewModelScope.launch {
            val existing = healthRecordRepository.getWaterRecordByDate(todayStr)
            val cups = existing?.cups ?: 0
            healthRecordRepository.insertWater(WaterRecord(todayStr, cups, beverage))
        }
    }

    fun updateSleepQuality(quality: String) {
        viewModelScope.launch {
            val existing = healthRecordRepository.getSleepRecordByDate(todayStr)
            val duration = existing?.duration ?: 8.0f
            healthRecordRepository.insertSleep(SleepRecord(todayStr, duration, quality))
        }
    }

    fun updateWarmthLevel(warmth: String) {
        viewModelScope.launch {
            val existing = healthRecordRepository.getWellnessRecordByDate(todayStr)
            val moxa = existing?.moxaFootBath ?: false
            val acupoint = existing?.acupointMassage ?: false
            val herbal = existing?.herbalDiet ?: false
            val exercise = existing?.exercise ?: ""
            healthRecordRepository.insertWellness(WellnessRecord(todayStr, warmth, moxa, acupoint, herbal, exercise))
        }
    }

    fun toggleMoxaFootBath() {
        viewModelScope.launch {
            val existing = healthRecordRepository.getWellnessRecordByDate(todayStr)
            val warmth = existing?.warmth ?: "适中"
            val moxa = !(existing?.moxaFootBath ?: false)
            val acupoint = existing?.acupointMassage ?: false
            val herbal = existing?.herbalDiet ?: false
            val exercise = existing?.exercise ?: ""
            healthRecordRepository.insertWellness(WellnessRecord(todayStr, warmth, moxa, acupoint, herbal, exercise))
        }
    }

    fun toggleAcupointMassage() {
        viewModelScope.launch {
            val existing = healthRecordRepository.getWellnessRecordByDate(todayStr)
            val warmth = existing?.warmth ?: "适中"
            val moxa = existing?.moxaFootBath ?: false
            val acupoint = !(existing?.acupointMassage ?: false)
            val herbal = existing?.herbalDiet ?: false
            val exercise = existing?.exercise ?: ""
            healthRecordRepository.insertWellness(WellnessRecord(todayStr, warmth, moxa, acupoint, herbal, exercise))
        }
    }

    fun toggleHerbalDiet() {
        viewModelScope.launch {
            val existing = healthRecordRepository.getWellnessRecordByDate(todayStr)
            val warmth = existing?.warmth ?: "适中"
            val moxa = existing?.moxaFootBath ?: false
            val acupoint = existing?.acupointMassage ?: false
            val herbal = !(existing?.herbalDiet ?: false)
            val exercise = existing?.exercise ?: ""
            healthRecordRepository.insertWellness(WellnessRecord(todayStr, warmth, moxa, acupoint, herbal, exercise))
        }
    }

    fun updateBbt(value: Float) {
        viewModelScope.launch {
            healthRecordRepository.insertBbt(BbtRecord(todayStr, value, ""))
        }
    }

    fun updateWeight(value: Float) {
        viewModelScope.launch {
            healthRecordRepository.insertWeight(WeightRecord(todayStr, value, ""))
        }
    }
}
