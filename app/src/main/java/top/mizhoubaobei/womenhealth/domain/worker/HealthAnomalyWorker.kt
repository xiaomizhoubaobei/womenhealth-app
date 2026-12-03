package top.mizhoubaobei.womenhealth.domain.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import top.mizhoubaobei.womenhealth.data.database.PeriodDao
import top.mizhoubaobei.womenhealth.domain.usecase.CalculateCycleAnalysisUseCase
import top.mizhoubaobei.womenhealth.domain.util.NotificationHelper
import java.time.LocalDate

class HealthAnomalyWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    @EntryPoint
    @InstallIn(SingletonComponent::class)
    interface HealthAnomalyWorkerEntryPoint {
        fun periodDao(): PeriodDao
        fun calculateCycleAnalysisUseCase(): CalculateCycleAnalysisUseCase
    }

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        try {
            val entryPoint = EntryPointAccessors.fromApplication(
                applicationContext,
                HealthAnomalyWorkerEntryPoint::class.java
            )
            
            val periodDao = entryPoint.periodDao()
            val calculateCycleAnalysisUseCase = entryPoint.calculateCycleAnalysisUseCase()
            val records = periodDao.getAllRecordsDirect()
            
            if (records.isNotEmpty()) {
                val analysis = calculateCycleAnalysisUseCase(records, LocalDate.now())
                
                var title = ""
                var content = ""

                // 异常1: 经期严重推迟 (推迟超过7天)
                if (analysis.daysUntilNextPeriod <= -7 && !analysis.isCurrentlyInPeriod) {
                    title = "⚠️ 健康预警：经期严重推迟"
                    content = "您的经期已经推迟超过 ${-analysis.daysUntilNextPeriod} 天。如果近期有性生活且未采取避孕措施，请排查怀孕可能；若无，可能与近期压力大、作息紊乱、过度节食或多囊卵巢综合征（PCOS）有关。建议调整作息，必要时咨询专业医生。"
                }
                // 异常2: 经期出血时间过长 (超过10天)
                else if (analysis.isCurrentlyInPeriod && analysis.currentCycleDay > 10) {
                    title = "⚠️ 健康预警：经期出血时间过长"
                    content = "您本次经期出血已持续超过 ${analysis.currentCycleDay} 天，超出了正常范围（3-7天）。长期出血可能导致贫血，或暗示子宫肌瘤、内分泌失调等问题，建议尽快就医进行超声检查。"
                }
                // 异常3: 周期过短 (小于21天)
                else if (records.size >= 2) {
                    val latestStart = records[0].startDate
                    val previousStart = records[1].startDate
                    val daysBetween = java.time.temporal.ChronoUnit.DAYS.between(previousStart, latestStart).toInt()
                    
                    // 只有当最新的一次周期确实小于21天，并且目前处于这个新周期的初期（比如前3天）时才提醒，避免每天打扰
                    if (daysBetween < 21 && analysis.currentCycleDay <= 3) {
                        title = "⚠️ 健康预警：月经频发 (周期过短)"
                        content = "您上一次的生理周期仅有 ${daysBetween} 天，属于月经频发。偶尔一次可能受情绪或环境影响，但若频繁出现，可能与黄体功能不足或无排卵有关，请注意观察下个周期。"
                    }
                }

                if (title.isNotEmpty() && content.isNotEmpty()) {
                    NotificationHelper.createNotificationChannel(applicationContext)
                    NotificationHelper.showNotification(applicationContext, title, content, notificationId = 1002) // 使用不同的ID
                }
            }

            Result.success()
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure()
        }
    }
}
