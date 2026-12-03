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

class PeriodReminderWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    @EntryPoint
    @InstallIn(SingletonComponent::class)
    interface WorkerEntryPoint {
        fun periodDao(): PeriodDao
        fun calculateCycleAnalysisUseCase(): CalculateCycleAnalysisUseCase
    }

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        try {
            val entryPoint = EntryPointAccessors.fromApplication(
                applicationContext,
                WorkerEntryPoint::class.java
            )
            
            val periodDao = entryPoint.periodDao()
            val calculateCycleAnalysisUseCase = entryPoint.calculateCycleAnalysisUseCase()

            val records = periodDao.getAllRecordsDirect()
            
            if (records.isNotEmpty()) {
                val analysis = calculateCycleAnalysisUseCase(records, LocalDate.now())
                val daysUntil = analysis.daysUntilNextPeriod
                
                // 拓展提醒范围，从前7天开始，并涵盖超期未至的情况
                if (daysUntil in -7..7 && !analysis.isCurrentlyInPeriod) {
                    val title = when {
                        daysUntil < 0 -> "🌸 经期迟到提醒"
                        daysUntil == 0 -> "🌸 经期预计今日开启"
                        else -> "🌸 经期临近提醒"
                    }
                    val content = when {
                        daysUntil == 7 -> "距离您的特殊日子还有 1 周左右，现在是调整作息的好时机，保持充足睡眠，不要过度劳累哦。🌙"
                        daysUntil in 4..6 -> "距离您的特殊日子还有 $daysUntil 天，身体开始进入黄体期后半段，可以适当注意保暖和清淡饮食了哦。🍲"
                        daysUntil == 3 -> "距离您的特殊日子大约还有 3 天，这几天请尽量避免生冷食物，注意小腹保暖哦。🍵"
                        daysUntil == 2 -> "大姨妈预计还有 2 天就要来访啦！建议在包包里备好日用卫生巾以防万一。👜"
                        daysUntil == 1 -> "预计明天就是经期的第一天了，今晚记得早点休息，避免熬夜和剧烈运动哦。😴"
                        daysUntil == 0 -> "预计今天大姨妈就会降临，请保持心情愉悦，如果出现不适可以喝点热姜茶缓解。☕"
                        daysUntil < 0 -> "您的经期似乎比预计迟到了 ${-daysUntil} 天。不过别太担心，压力、作息甚至近期饮食都可能导致偶尔的波动，请保持好心态。如果推迟超过一周且有性生活，请注意排查怀孕可能；若无，建议关注身体状态。💆‍♀️"
                        else -> ""
                    }
                    if (content.isNotEmpty()) {
                        NotificationHelper.createNotificationChannel(applicationContext)
                        NotificationHelper.showNotification(applicationContext, title, content)
                    }
                }
            }
            Result.success()
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure()
        }
    }
}
