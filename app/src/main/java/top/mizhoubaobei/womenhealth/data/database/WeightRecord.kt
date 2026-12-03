package top.mizhoubaobei.womenhealth.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "weight_records")
data class WeightRecord(
    @PrimaryKey val dateStr: String, // "yyyy-MM-dd"
    val weight: Float,
    val notes: String? = ""
)
