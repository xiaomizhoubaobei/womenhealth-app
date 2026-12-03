package top.mizhoubaobei.womenhealth.data.database

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface HealthRecordDao {
    // BBT
    @Query("SELECT * FROM bbt_records ORDER BY dateStr DESC")
    fun getAllBbtRecordsFlow(): Flow<List<BbtRecord>>

    @Query("SELECT * FROM bbt_records WHERE dateStr = :dateStr")
    suspend fun getBbtRecordByDate(dateStr: String): BbtRecord?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBbt(record: BbtRecord)

    // Weight
    @Query("SELECT * FROM weight_records ORDER BY dateStr DESC")
    fun getAllWeightRecordsFlow(): Flow<List<WeightRecord>>

    @Query("SELECT * FROM weight_records WHERE dateStr = :dateStr")
    suspend fun getWeightRecordByDate(dateStr: String): WeightRecord?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWeight(record: WeightRecord)

    // Water
    @Query("SELECT * FROM water_records ORDER BY dateStr DESC")
    fun getAllWaterRecordsFlow(): Flow<List<WaterRecord>>

    @Query("SELECT * FROM water_records WHERE dateStr = :dateStr")
    suspend fun getWaterRecordByDate(dateStr: String): WaterRecord?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWater(record: WaterRecord)

    // Sleep
    @Query("SELECT * FROM sleep_records ORDER BY dateStr DESC")
    fun getAllSleepRecordsFlow(): Flow<List<SleepRecord>>

    @Query("SELECT * FROM sleep_records WHERE dateStr = :dateStr")
    suspend fun getSleepRecordByDate(dateStr: String): SleepRecord?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSleep(record: SleepRecord)

    // Wellness
    @Query("SELECT * FROM wellness_records ORDER BY dateStr DESC")
    fun getAllWellnessRecordsFlow(): Flow<List<WellnessRecord>>

    @Query("SELECT * FROM wellness_records WHERE dateStr = :dateStr")
    suspend fun getWellnessRecordByDate(dateStr: String): WellnessRecord?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWellness(record: WellnessRecord)

    // Direct lists for non-blocking initialization checks
    @Query("SELECT * FROM bbt_records")
    suspend fun getAllBbtRecordsDirect(): List<BbtRecord>

    @Query("SELECT * FROM weight_records")
    suspend fun getAllWeightRecordsDirect(): List<WeightRecord>

    @Query("SELECT * FROM water_records")
    suspend fun getAllWaterRecordsDirect(): List<WaterRecord>

    @Query("SELECT * FROM sleep_records")
    suspend fun getAllSleepRecordsDirect(): List<SleepRecord>

    @Query("SELECT * FROM wellness_records")
    suspend fun getAllWellnessRecordsDirect(): List<WellnessRecord>

    @Query("DELETE FROM bbt_records")
    suspend fun deleteAllBbt()
    @Query("DELETE FROM weight_records")
    suspend fun deleteAllWeight()
    @Query("DELETE FROM water_records")
    suspend fun deleteAllWater()
    @Query("DELETE FROM sleep_records")
    suspend fun deleteAllSleep()
    @Query("DELETE FROM wellness_records")
    suspend fun deleteAllWellness()

}
