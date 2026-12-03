package top.mizhoubaobei.womenhealth.data.database

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.time.LocalDate

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class PeriodDaoTest {

    private lateinit var db: AppDatabase
    private lateinit var dao: PeriodDao

    @Before
    fun createDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        dao = db.periodDao()
    }

    @After
    fun closeDb() {
        db.close()
    }

    @Test
    fun testInsertAndGetRecordsFlow() = runBlocking {
        // Given starting database state is empty
        var recordsList = dao.getAllRecordsFlow().first()
        assertTrue(recordsList.isEmpty())

        // When inserting a Record
        val record = PeriodRecord(
            id = 1,
            startDate = LocalDate.parse("2026-06-01"),
            endDate = LocalDate.parse("2026-06-05"),
            flow = "正常",
            symptoms = "痛经",
            mood = "平静",
            notes = "很好",
            temperature = 36.5
        )
        dao.insert(record)

        // Then Flow should emit the new list containing the record
        recordsList = dao.getAllRecordsFlow().first()
        assertEquals(1, recordsList.size)
        assertEquals(record, recordsList[0])
    }

    @Test
    fun testUpdateRecord() = runBlocking {
        // Given an existing record
        val record = PeriodRecord(
            id = 5,
            startDate = LocalDate.parse("2026-06-01"),
            endDate = LocalDate.parse("2026-06-05"),
            flow = "正常",
            symptoms = "痛经",
            mood = "平静",
            notes = "原始记录",
            temperature = 36.2
        )
        dao.insert(record)

        // When updating the record
        val updatedRecord = record.copy(notes = "已更新记录", symptoms = "无症状", flow = "较少", temperature = 36.6)
        dao.update(updatedRecord)

        // Then verify database reflects the updated state
        val directRecords = dao.getAllRecordsDirect()
        assertEquals(1, directRecords.size)
        assertEquals("已更新记录", directRecords[0].notes)
        assertEquals("无症状", directRecords[0].symptoms)
        assertEquals("较少", directRecords[0].flow)
        assertEquals(36.6, directRecords[0].temperature, 0.001)
    }

    @Test
    fun testDeleteRecord() = runBlocking {
        // Given records are inserted
        val r1 = PeriodRecord(id = 1, startDate = LocalDate.parse("2026-06-01"), endDate = LocalDate.parse("2026-06-05"), flow = "正常", symptoms = "", mood = "", notes = "")
        val r2 = PeriodRecord(id = 2, startDate = LocalDate.parse("2026-05-01"), endDate = LocalDate.parse("2026-05-05"), flow = "较多", symptoms = "", mood = "", notes = "")
        dao.insert(r1)
        dao.insert(r2)

        assertEquals(2, dao.getAllRecordsDirect().size)

        // When deleting r1
        dao.delete(r1)

        // Then only r2 remains
        val remaining = dao.getAllRecordsDirect()
        assertEquals(1, remaining.size)
        assertEquals(2, remaining[0].id)
    }

    @Test
    fun testSortingLogic_StartDateDescending() = runBlocking {
        // Given multiple records inserted in completely non-chronological order
        val r1 = PeriodRecord(id = 1, startDate = LocalDate.parse("2026-03-01"), endDate = null, flow = "正常", symptoms = "", mood = "", notes = "")
        val r2 = PeriodRecord(id = 2, startDate = LocalDate.parse("2026-06-10"), endDate = null, flow = "正常", symptoms = "", mood = "", notes = "")
        val r3 = PeriodRecord(id = 3, startDate = LocalDate.parse("2026-05-15"), endDate = null, flow = "正常", symptoms = "", mood = "", notes = "")
        val r4 = PeriodRecord(id = 4, startDate = LocalDate.parse("2026-01-20"), endDate = null, flow = "正常", symptoms = "", mood = "", notes = "")

        dao.insert(r1)
        dao.insert(r2)
        dao.insert(r3)
        dao.insert(r4)

        // When querying direct records list
        val sortedList = dao.getAllRecordsDirect()

        // Then records should be sorted descending by startDate (latest first: r2, then r3, r1, r4)
        assertEquals(4, sortedList.size)
        assertEquals("2026-06-10", sortedList[0].startDate.toString())
        assertEquals("2026-05-15", sortedList[1].startDate.toString())
        assertEquals("2026-03-01", sortedList[2].startDate.toString())
        assertEquals("2026-01-20", sortedList[3].startDate.toString())
    }

    @Test
    fun testGetRecordByIdFlow() = runBlocking {
        val r = PeriodRecord(id = 15, startDate = LocalDate.parse("2026-06-01"), endDate = LocalDate.parse("2026-06-05"), flow = "正常", symptoms = "", mood = "", notes = "")
        dao.insert(r)

        val retrievedFlow = dao.getRecordById(15).first()
        assertNotNull(retrievedFlow)
        assertEquals(15, retrievedFlow?.id)

        val emptyRetrievedFlow = dao.getRecordById(99).first()
        assertNull(emptyRetrievedFlow)
    }
}
