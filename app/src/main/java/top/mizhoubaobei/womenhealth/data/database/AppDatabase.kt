package top.mizhoubaobei.womenhealth.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import net.sqlcipher.database.SupportFactory
import top.mizhoubaobei.womenhealth.domain.util.SecurePrefs


import top.mizhoubaobei.womenhealth.data.database.migration.DatabaseMigrations

@Database(
    entities = [
        PeriodRecord::class,
        BbtRecord::class,
        WeightRecord::class,
        WaterRecord::class,
        SleepRecord::class,
        WellnessRecord::class
    ],
    version = 4,
    exportSchema = false
)
@TypeConverters(DateConverter::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun periodDao(): PeriodDao
    abstract fun healthRecordDao(): HealthRecordDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val prefs = SecurePrefs.get(context, "db_secure_prefs")
                var passphrase = prefs.getString("db_passphrase", null)
                if (passphrase == null) {
                    passphrase = java.util.UUID.randomUUID().toString() + java.util.UUID.randomUUID().toString()
                    prefs.edit().putString("db_passphrase", passphrase).apply()
                }
                
                val factory = SupportFactory(net.sqlcipher.database.SQLiteDatabase.getBytes(passphrase.toCharArray()))
                
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "menstrual_health_secure_db"
                )
                .openHelperFactory(factory)
                .addMigrations(DatabaseMigrations.MIGRATION_1_2, DatabaseMigrations.MIGRATION_2_3, DatabaseMigrations.MIGRATION_3_4)
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
