package top.mizhoubaobei.womenhealth.domain.repository

import kotlinx.coroutines.flow.Flow
import top.mizhoubaobei.womenhealth.data.Resource
import top.mizhoubaobei.womenhealth.data.database.PeriodRecord

interface PeriodRepository {
    val allRecords: Flow<Resource<List<PeriodRecord>>>
    suspend fun getAllRecordsDirect(): List<PeriodRecord>
    suspend fun insert(record: PeriodRecord)
    suspend fun update(record: PeriodRecord)
    suspend fun delete(record: PeriodRecord)
}
