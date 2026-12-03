package top.mizhoubaobei.womenhealth.domain.repository

import kotlinx.coroutines.flow.Flow
import top.mizhoubaobei.womenhealth.data.Resource
import top.mizhoubaobei.womenhealth.data.database.*

interface HealthRecordRepository {
    val allBbtRecords: Flow<Resource<List<BbtRecord>>>
    val allWeightRecords: Flow<Resource<List<WeightRecord>>>
    val allWaterRecords: Flow<Resource<List<WaterRecord>>>
    val allSleepRecords: Flow<Resource<List<SleepRecord>>>
    val allWellnessRecords: Flow<Resource<List<WellnessRecord>>>

    suspend fun getBbtRecordByDate(dateStr: String): BbtRecord?
    suspend fun insertBbt(record: BbtRecord)
    
    suspend fun getWeightRecordByDate(dateStr: String): WeightRecord?
    suspend fun insertWeight(record: WeightRecord)
    
    suspend fun getWaterRecordByDate(dateStr: String): WaterRecord?
    suspend fun insertWater(record: WaterRecord)
    
    suspend fun getSleepRecordByDate(dateStr: String): SleepRecord?
    suspend fun insertSleep(record: SleepRecord)
    
    suspend fun getWellnessRecordByDate(dateStr: String): WellnessRecord?
    suspend fun insertWellness(record: WellnessRecord)
    
    suspend fun getAllBbtRecordsDirect(): List<BbtRecord>
    suspend fun getAllWeightRecordsDirect(): List<WeightRecord>
    suspend fun getAllWaterRecordsDirect(): List<WaterRecord>
    suspend fun getAllSleepRecordsDirect(): List<SleepRecord>
    suspend fun getAllWellnessRecordsDirect(): List<WellnessRecord>
}
