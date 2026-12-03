package top.mizhoubaobei.womenhealth.ui.components
import androidx.compose.ui.res.stringResource
import top.mizhoubaobei.womenhealth.R


import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import top.mizhoubaobei.womenhealth.domain.model.CycleAnalysis
import java.time.LocalDate

@Preview(showBackground = true, backgroundColor = 0xFFF5F5F5)
@Composable
fun CalendarSectionPreview() {
    Surface(modifier = Modifier.padding(16.dp)) {
        CalendarSection(
            records = emptyList(),
            analysis = CycleAnalysis(
                currentCycleDay = 14,
                currentPhase = "易孕期",
                phaseDescription = "处于易孕期",
                daysUntilNextPeriod = 14,
                nextPeriodDate = LocalDate.now().plusDays(14).toString(),
                ovulationDate = LocalDate.now().plusDays(1).toString(),
                fertileWindowStart = LocalDate.now().minusDays(3).toString(),
                fertileWindowEnd = LocalDate.now().plusDays(2).toString(),
                avgCycleLength = 28,
                avgPeriodLength = 5,
                isCurrentlyInPeriod = false
            ),
            onDateSelected = {}
        )
    }
}
