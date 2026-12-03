package top.mizhoubaobei.womenhealth.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import top.mizhoubaobei.womenhealth.data.Resource
import top.mizhoubaobei.womenhealth.data.database.PeriodDao
import top.mizhoubaobei.womenhealth.data.database.PeriodRecord
import top.mizhoubaobei.womenhealth.domain.repository.PeriodRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PeriodRepositoryImpl @Inject constructor(
    private val periodDao: PeriodDao
) : PeriodRepository {
    override val allRecords: Flow<Resource<List<PeriodRecord>>> = periodDao.getAllRecordsFlow()
        .map { Resource.Success(it) as Resource<List<PeriodRecord>> }
        .catch { emit(Resource.fromException(Exception(it))) }

    override suspend fun getAllRecordsDirect(): List<PeriodRecord> = periodDao.getAllRecordsDirect()
    override suspend fun insert(record: PeriodRecord) = periodDao.insert(record)
    override suspend fun update(record: PeriodRecord) = periodDao.update(record)
    override suspend fun delete(record: PeriodRecord) = periodDao.delete(record)
}
