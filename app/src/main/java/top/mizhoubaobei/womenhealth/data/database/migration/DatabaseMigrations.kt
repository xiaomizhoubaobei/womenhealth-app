package top.mizhoubaobei.womenhealth.data.database.migration

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

object DatabaseMigrations {
    val MIGRATION_1_2 = object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE period_records ADD COLUMN temperature REAL NOT NULL DEFAULT 0.0")
        }
    }

    val MIGRATION_2_3 = object : Migration(2, 3) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("CREATE TABLE IF NOT EXISTS `bbt_records` (`dateStr` TEXT NOT NULL, `bbt` REAL NOT NULL, `notes` TEXT, PRIMARY KEY(`dateStr`))")
            db.execSQL("CREATE TABLE IF NOT EXISTS `weight_records` (`dateStr` TEXT NOT NULL, `weight` REAL NOT NULL, `notes` TEXT, PRIMARY KEY(`dateStr`))")
            db.execSQL("CREATE TABLE IF NOT EXISTS `water_records` (`dateStr` TEXT NOT NULL, `cups` INTEGER NOT NULL, `beverage` TEXT NOT NULL, PRIMARY KEY(`dateStr`))")
            db.execSQL("CREATE TABLE IF NOT EXISTS `sleep_records` (`dateStr` TEXT NOT NULL, `duration` REAL NOT NULL, `quality` TEXT NOT NULL, PRIMARY KEY(`dateStr`))")
            db.execSQL("CREATE TABLE IF NOT EXISTS `wellness_records` (`dateStr` TEXT NOT NULL, `warmth` TEXT NOT NULL, `moxaFootBath` INTEGER NOT NULL, `acupointMassage` INTEGER NOT NULL, `herbalDiet` INTEGER NOT NULL, `exercise` TEXT, PRIMARY KEY(`dateStr`))")
        }
    }

    val MIGRATION_3_4 = object : Migration(3, 4) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("""
                CREATE TABLE IF NOT EXISTS `period_records_new` (
                    `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, 
                    `startDate` INTEGER NOT NULL, 
                    `endDate` INTEGER, 
                    `flow` TEXT NOT NULL, 
                    `symptoms` TEXT NOT NULL, 
                    `mood` TEXT NOT NULL, 
                    `notes` TEXT NOT NULL,
                    `temperature` REAL NOT NULL DEFAULT 0.0
                )
            """.trimIndent())

            db.execSQL("""
                INSERT INTO `period_records_new` (`id`, `startDate`, `endDate`, `flow`, `symptoms`, `mood`, `notes`, `temperature`)
                SELECT 
                    `id`, 
                    CAST(strftime('%s', `startDate`) / 86400 AS INTEGER),
                    CASE 
                        WHEN `endDate` IS NOT NULL AND `endDate` != '' 
                        THEN CAST(strftime('%s', `endDate`) / 86400 AS INTEGER) 
                        ELSE NULL 
                    END,
                    `flow`, 
                    `symptoms`, 
                    `mood`, 
                    `notes`, 
                    `temperature`
                FROM `period_records`
            """.trimIndent())

            db.execSQL("DROP TABLE `period_records`")
            db.execSQL("ALTER TABLE `period_records_new` RENAME TO `period_records`")
        }
    }
}
