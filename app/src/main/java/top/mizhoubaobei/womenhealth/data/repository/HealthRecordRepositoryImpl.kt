package top.mizhoubaobei.womenhealth.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import top.mizhoubaobei.womenhealth.data.Resource
import top.mizhoubaobei.womenhealth.data.database.*
import top.mizhoubaobei.womenhealth.domain.repository.HealthRecordRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class HealthRecordRepositoryImpl @Inject constructor(
    private val healthRecordDao: HealthRecordDao
) : HealthRecordRepository {
    override val allBbtRecords: Flow<Resource<List<BbtRecord>>> = healthRecordDao.getAllBbtRecordsFlow()
        .map { Resource.Success(it) as Resource<List<BbtRecord>> }
        .catch { emit(Resource.fromException(Exception(it))) }
        
    override val allWeightRecords: Flow<Resource<List<WeightRecord>>> = healthRecordDao.getAllWeightRecordsFlow()
        .map { Resource.Success(it) as Resource<List<WeightRecord>> }
        .catch { emit(Resource.fromException(Exception(it))) }
        
    override val allWaterRecords: Flow<Resource<List<WaterRecord>>> = healthRecordDao.getAllWaterRecordsFlow()
        .map { Resource.Success(it) as Resource<List<WaterRecord>> }
        .catch { emit(Resource.fromException(Exception(it))) }
        
    override val allSleepRecords: Flow<Resource<List<SleepRecord>>> = healthRecordDao.getAllSleepRecordsFlow()
        .map { Resource.Success(it) as Resource<List<SleepRecord>> }
        .catch { emit(Resource.fromException(Exception(it))) }
        
    override val allWellnessRecords: Flow<Resource<List<WellnessRecord>>> = healthRecordDao.getAllWellnessRecordsFlow()
        .map { Resource.Success(it) as Resource<List<WellnessRecord>> }
        .catch { emit(Resource.fromException(Exception(it))) }

    override suspend fun getBbtRecordByDate(dateStr: String) = healthRecordDao.getBbtRecordByDate(dateStr)
    override suspend fun insertBbt(record: BbtRecord) = healthRecordDao.insertBbt(record)
    
    override suspend fun getWeightRecordByDate(dateStr: String) = healthRecordDao.getWeightRecordByDate(dateStr)
    override suspend fun insertWeight(record: WeightRecord) = healthRecordDao.insertWeight(record)
    
    override suspend fun getWaterRecordByDate(dateStr: String) = healthRecordDao.getWaterRecordByDate(dateStr)
    override suspend fun insertWater(record: WaterRecord) = healthRecordDao.insertWater(record)
    
    override suspend fun getSleepRecordByDate(dateStr: String) = healthRecordDao.getSleepRecordByDate(dateStr)
    override suspend fun insertSleep(record: SleepRecord) = healthRecordDao.insertSleep(record)
    
    override suspend fun getWellnessRecordByDate(dateStr: String) = healthRecordDao.getWellnessRecordByDate(dateStr)
    override suspend fun insertWellness(record: WellnessRecord) = healthRecordDao.insertWellness(record)
    
    override suspend fun getAllBbtRecordsDirect(): List<BbtRecord> = healthRecordDao.getAllBbtRecordsDirect()
    override suspend fun getAllWeightRecordsDirect(): List<WeightRecord> = healthRecordDao.getAllWeightRecordsDirect()
    override suspend fun getAllWaterRecordsDirect(): List<WaterRecord> = healthRecordDao.getAllWaterRecordsDirect()
    override suspend fun getAllSleepRecordsDirect(): List<SleepRecord> = healthRecordDao.getAllSleepRecordsDirect()
    override suspend fun getAllWellnessRecordsDirect(): List<WellnessRecord> = healthRecordDao.getAllWellnessRecordsDirect()
}
