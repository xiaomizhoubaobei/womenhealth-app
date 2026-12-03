package top.mizhoubaobei.womenhealth.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "bbt_records")
data class BbtRecord(
    @PrimaryKey val dateStr: String, // "yyyy-MM-dd"
    val bbt: Float,
    val notes: String? = ""
)
