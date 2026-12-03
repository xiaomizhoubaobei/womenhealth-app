package top.mizhoubaobei.womenhealth.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "water_records")
data class WaterRecord(
    @PrimaryKey val dateStr: String, // "yyyy-MM-dd"
    val cups: Int,
    val beverage: String
)
