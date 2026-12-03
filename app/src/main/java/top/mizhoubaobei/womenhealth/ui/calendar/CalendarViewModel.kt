package top.mizhoubaobei.womenhealth.ui.calendar

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import top.mizhoubaobei.womenhealth.data.Resource
import top.mizhoubaobei.womenhealth.data.database.PeriodRecord
import top.mizhoubaobei.womenhealth.domain.repository.PeriodRepository
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject

@HiltViewModel
class CalendarViewModel @Inject constructor(
    application: Application,
    private val repository: PeriodRepository
) : AndroidViewModel(application) {

    private val refreshTrigger = MutableStateFlow(0)

    fun retryDatabase() {
        refreshTrigger.value += 1
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    val records: StateFlow<Resource<List<PeriodRecord>>> = refreshTrigger
        .flatMapLatest { repository.allRecords }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = Resource.Loading
        )

    fun addPeriodRecord(startDate: String, endDate: String?, flow: String, symptoms: List<String>, moods: List<String>, notes: String) {
        viewModelScope.launch {
            val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
            val record = PeriodRecord(
                startDate = try { LocalDate.parse(startDate, formatter) } catch(e: Exception) { LocalDate.now() },
                endDate = if (!endDate.isNullOrBlank()) {
                    try { LocalDate.parse(endDate, formatter) } catch(e: Exception) { null }
                } else null,
                flow = flow,
                symptoms = symptoms.joinToString(","),
                mood = moods.joinToString(","),
                notes = notes
            )
            try {
                repository.insert(record)
            } catch (e: Exception) {}
        }
    }

    fun deletePeriodRecord(record: PeriodRecord) {
        viewModelScope.launch {
            try {
                repository.delete(record)
                refreshTrigger.value += 1
            } catch (e: Exception) {}
        }
    }
}
