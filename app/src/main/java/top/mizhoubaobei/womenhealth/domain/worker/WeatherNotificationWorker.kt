package top.mizhoubaobei.womenhealth.domain.worker

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.huawei.hms.kit.awareness.Awareness
import kotlinx.coroutines.suspendCancellableCoroutine
import top.mizhoubaobei.womenhealth.MainActivity
import kotlin.coroutines.resume

class WeatherNotificationWorker(
    private val context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        return try {
            val hasLocationPerm = ContextCompat.checkSelfPermission(context, android.Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
                                  ContextCompat.checkSelfPermission(context, android.Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
            
            if (!hasLocationPerm) {
                return Result.failure()
            }

            val weatherText = suspendCancellableCoroutine<String?> { continuation ->
                Awareness.getCaptureClient(context).weatherByDevice
                    .addOnSuccessListener { response ->
                        val weatherStatus = response.weatherStatus
                        val situation = weatherStatus.weatherSituation.situation
                        val city = weatherStatus.weatherSituation.city?.name ?: "您所在的城市"
                        
                        val temp = situation?.temperatureC ?: 0
                        val humidity = situation?.humidity ?: "0"
                        val weatherId = situation?.weatherId ?: 1
                        val weatherStr = getWeatherDesc(weatherId)
                        
                        val liveInfoList = weatherStatus.liveInfo ?: emptyList()
                        var clothingAdvice = ""
                        var uvAdvice = ""
                        var coldAdvice = ""
                        
                        for (info in liveInfoList) {
                            val code = info.code
                            val level = info.levelList?.firstOrNull()?.level
                            when (code) {
                                com.huawei.hms.kit.awareness.status.WeatherStatus.CLOTHING_INDEX -> {
                                    clothingAdvice = when(level) {
                                        com.huawei.hms.kit.awareness.status.WeatherStatus.DOWN_JACKET -> "建议穿羽绒服"
                                        com.huawei.hms.kit.awareness.status.WeatherStatus.HEAVY_COAT -> "建议穿大衣保暖"
                                        com.huawei.hms.kit.awareness.status.WeatherStatus.SWEATER -> "建议穿毛衣"
                                        com.huawei.hms.kit.awareness.status.WeatherStatus.THIN_COAT -> "建议穿薄外套"
                                        com.huawei.hms.kit.awareness.status.WeatherStatus.LONG_SLEEVES -> "建议穿长袖"
                                        com.huawei.hms.kit.awareness.status.WeatherStatus.SHORT_SLEEVE -> "建议穿短袖"
                                        com.huawei.hms.kit.awareness.status.WeatherStatus.THIN_SHORT_SLEEVE -> "建议穿轻薄短袖"
                                        else -> ""
                                    }
                                }
                                com.huawei.hms.kit.awareness.status.WeatherStatus.UV_INDEX -> {
                                    uvAdvice = when(level) {
                                        com.huawei.hms.kit.awareness.status.WeatherStatus.STRONG, 
                                        com.huawei.hms.kit.awareness.status.WeatherStatus.VERY_STRONG -> "紫外线强，注意防晒"
                                        else -> ""
                                    }
                                }
                                com.huawei.hms.kit.awareness.status.WeatherStatus.COLD_INDEX -> {
                                    coldAdvice = when(level) {
                                        com.huawei.hms.kit.awareness.status.WeatherStatus.BE_SUSCEPTIBLE_COLD,
                                        com.huawei.hms.kit.awareness.status.WeatherStatus.EXTREMELY_SUSCEPTIBLE_COLD,
                                        com.huawei.hms.kit.awareness.status.WeatherStatus.EASIER_CATCH_COLD -> "近期易感冒，请注意防护"
                                        else -> ""
                                    }
                                }
                            }
                        }
                        
                        val advices = listOfNotNull(
                            clothingAdvice.takeIf { it.isNotEmpty() },
                            uvAdvice.takeIf { it.isNotEmpty() },
                            coldAdvice.takeIf { it.isNotEmpty() }
                        )
                        
                        var adviceStr = "今天也要元气满满哦🌸"
                        if (advices.isNotEmpty()) {
                            adviceStr = advices.joinToString("；") + "。"
                        }
                        
                        continuation.resume("早上好！$city 今日天气 $weatherStr，气温 ${temp}℃，湿度 ${humidity}%。$adviceStr")
                    }
                    .addOnFailureListener {
                        continuation.resume(null)
                    }
            }

            if (weatherText != null) {
                showNotification(weatherText)
            }
            
            Result.success()
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure()
        }
    }

    private fun showNotification(text: String) {
        val channelId = "weather_daily_channel"
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = "每日天气推送"
            val descriptionText = "每天早上推送当天的天气预报"
            val importance = NotificationManager.IMPORTANCE_DEFAULT
            val channel = NotificationChannel(channelId, name, importance).apply {
                description = descriptionText
            }
            val notificationManager: NotificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent: PendingIntent = PendingIntent.getActivity(
            context, 0, intent, PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_info) 
            .setContentTitle("🌤️ 今日天气关怀")
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)

        if (ContextCompat.checkSelfPermission(context, android.Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) {
            NotificationManagerCompat.from(context).notify(2001, builder.build())
        }
    }
    
    private fun getWeatherDesc(weatherId: Int): String {
        return when (weatherId) {
            1 -> "晴天"
            2 -> "多云"
            3 -> "阴天"
            4 -> "阵雨"
            5 -> "雷阵雨"
            6 -> "雷阵雨伴有冰雹"
            7 -> "雨夹雪"
            8 -> "小雨"
            9 -> "中雨"
            10 -> "大雨"
            11 -> "暴雨"
            12 -> "大暴雨"
            13 -> "特大暴雨"
            14 -> "阵雪"
            15 -> "小雪"
            16 -> "中雪"
            17 -> "大雪"
            18 -> "暴雪"
            19 -> "雾"
            20 -> "冻雨"
            21 -> "沙尘暴"
            22 -> "小雨-中雨"
            23 -> "中雨-大雨"
            24 -> "大雨-暴雨"
            25 -> "暴雨-大暴雨"
            26 -> "大暴雨-特大暴雨"
            27 -> "小雪-中雪"
            28 -> "中雪-大雪"
            29 -> "大雪-暴雪"
            30 -> "浮尘"
            31 -> "扬沙"
            32 -> "强沙尘暴"
            33 -> "霾"
            else -> "未知天气"
        }
    }
}
