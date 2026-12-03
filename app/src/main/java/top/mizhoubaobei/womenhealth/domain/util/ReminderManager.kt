package top.mizhoubaobei.womenhealth.domain.util

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import top.mizhoubaobei.womenhealth.domain.worker.PeriodReminderWorker
import top.mizhoubaobei.womenhealth.domain.worker.HealthAnomalyWorker
import java.util.concurrent.TimeUnit

object ReminderManager {
    private const val REMINDER_WORK_NAME = "PeriodReminderWork"

    fun scheduleDailyReminder(context: Context) {
        val constraints = Constraints.Builder()
            .setRequiresBatteryNotLow(true)
            .build()

        val periodicWorkRequest = PeriodicWorkRequestBuilder<PeriodReminderWorker>(1, TimeUnit.DAYS)
            .setConstraints(constraints)
            .build()
            
        val anomalyWorkRequest = PeriodicWorkRequestBuilder<HealthAnomalyWorker>(1, TimeUnit.DAYS)
            .setConstraints(constraints)
            .build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            REMINDER_WORK_NAME,
            ExistingPeriodicWorkPolicy.UPDATE,
            periodicWorkRequest
        )
        
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            "HealthAnomalyWork",
            ExistingPeriodicWorkPolicy.UPDATE,
            anomalyWorkRequest
        )
    }

    fun cancelReminder(context: Context) {
        WorkManager.getInstance(context).cancelUniqueWork(REMINDER_WORK_NAME)
        WorkManager.getInstance(context).cancelUniqueWork("HealthAnomalyWork")
    }
}
