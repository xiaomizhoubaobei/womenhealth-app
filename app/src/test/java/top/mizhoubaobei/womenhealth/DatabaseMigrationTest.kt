package top.mizhoubaobei.womenhealth

import android.content.Context
import androidx.room.Room
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import top.mizhoubaobei.womenhealth.data.database.AppDatabase
import java.time.LocalDate

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class DatabaseMigrationTest {

    @Test
    fun testMigration1To2() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dbName = "test_migration_db"

        // 1. Manually create the database with version 1 schema directly in SQLite
        context.deleteDatabase(dbName)
        val openHelper = FrameworkSQLiteOpenHelperFactory().create(
            androidx.sqlite.db.SupportSQLiteOpenHelper.Configuration.builder(context)
                .name(dbName)
                .callback(object : androidx.sqlite.db.SupportSQLiteOpenHelper.Callback(1) {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        db.execSQL(
                            """
                            CREATE TABLE IF NOT EXISTS `period_records` (
                                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, 
                                `startDate` TEXT NOT NULL, 
                                `endDate` TEXT, 
                                `flow` TEXT NOT NULL, 
                                `symptoms` TEXT NOT NULL, 
                                `mood` TEXT NOT NULL, 
                                `notes` TEXT NOT NULL
                            )
                            """.trimIndent()
                        )
                    }

                    override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) {}
                })
                .build()
        )

        val dbV1 = openHelper.writableDatabase
        dbV1.execSQL(
            """
            INSERT INTO `period_records` (`id`, `startDate`, `endDate`, `flow`, `symptoms`, `mood`, `notes`) 
            VALUES (42, '2026-06-01', '2026-06-05', '较多', '痛经', '平静', '测试数据完整性')
            """.trimIndent()
        )
        dbV1.close()

        // 2. Open the database and apply our migrations up to version 4
        val roomDb = Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            dbName
        )
        .addMigrations(AppDatabase.MIGRATION_1_2, AppDatabase.MIGRATION_2_3, AppDatabase.MIGRATION_3_4)
        .build()

        // 3. Verify results using Room DAO
        val records = roomDb.periodDao().getAllRecordsDirect()
        assertEquals(1, records.size)
        val migratedRecord = records[0]

        assertEquals(42, migratedRecord.id)
        assertEquals(LocalDate.parse("2026-06-01"), migratedRecord.startDate)
        assertEquals(LocalDate.parse("2026-06-05"), migratedRecord.endDate)
        assertEquals("较多", migratedRecord.flow)
        assertEquals("痛经", migratedRecord.symptoms)
        assertEquals("平静", migratedRecord.mood)
        assertEquals("测试数据完整性", migratedRecord.notes)
        // Verify temperature defaults to 0.0 as defined by SQLite default and Room's schema default
        assertEquals(0.0, migratedRecord.temperature, 0.001)

        roomDb.close()
    }
}
