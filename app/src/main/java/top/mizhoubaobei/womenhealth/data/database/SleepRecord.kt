package top.mizhoubaobei.womenhealth.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sleep_records")
data class SleepRecord(
    @PrimaryKey val dateStr: String, // "yyyy-MM-dd"
    val duration: Float,
    val quality: String
)
