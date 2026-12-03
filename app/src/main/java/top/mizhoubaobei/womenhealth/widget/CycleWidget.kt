package top.mizhoubaobei.womenhealth.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.padding
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.text.FontWeight
import androidx.glance.unit.ColorProvider
import androidx.compose.ui.graphics.Color
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import top.mizhoubaobei.womenhealth.domain.repository.PeriodRepository
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import top.mizhoubaobei.womenhealth.MainActivity
import androidx.glance.layout.Spacer
import androidx.glance.layout.height
import androidx.glance.appwidget.cornerRadius
import androidx.compose.ui.unit.sp

class CycleWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val entryPoint = EntryPointAccessors.fromApplication(context, WidgetEntryPoint::class.java)
        val repo = entryPoint.periodRepository()
        
        val records = repo.getAllRecordsDirect()
        val latestRecord = records.maxByOrNull { it.startDate }
        
        var dayOfCycle = -1
        if (latestRecord != null) {
             dayOfCycle = ChronoUnit.DAYS.between(latestRecord.startDate, LocalDate.now()).toInt() + 1
        }

        provideContent {
            WidgetContent(dayOfCycle)
        }
    }
}

@Composable
fun WidgetContent(dayOfCycle: Int) {
    val titleText = if (dayOfCycle > 0) "周期第 $dayOfCycle 天" else "暂无记录"
    val subtitleText = if (dayOfCycle > 0) {
        if (dayOfCycle in 1..5) "月经期，注意保暖 ☕️"
        else if (dayOfCycle in 12..16) "排卵期，活力满满 ✨"
        else "基础期，规律生活 🌸"
    } else "点击记录大姨妈"

    Box(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(Color(0xFFFFF8F7))
            .padding(16.dp)
            .cornerRadius(24.dp)
            .clickable(actionStartActivity<MainActivity>()),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = GlanceModifier.fillMaxSize()
        ) {
            Spacer(modifier = GlanceModifier.defaultWeight())
            Text(
                text = titleText,
                style = TextStyle(
                    color = ColorProvider(Color(0xFFF06292)),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            )
            Spacer(modifier = GlanceModifier.height(8.dp))
            Text(
                text = subtitleText,
                style = TextStyle(
                    color = ColorProvider(Color(0xFFAB47BC)),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
            )
            Spacer(modifier = GlanceModifier.defaultWeight())
        }
    }
}

@EntryPoint
@InstallIn(SingletonComponent::class)
interface WidgetEntryPoint {
    fun periodRepository(): PeriodRepository
}

class CycleWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = CycleWidget()
}
