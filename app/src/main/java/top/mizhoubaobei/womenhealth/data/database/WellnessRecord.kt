package top.mizhoubaobei.womenhealth.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "wellness_records")
data class WellnessRecord(
    @PrimaryKey val dateStr: String, // "yyyy-MM-dd"
    val warmth: String,
    val moxaFootBath: Boolean,
    val acupointMassage: Boolean,
    val herbalDiet: Boolean,
    val exercise: String? = ""
)
