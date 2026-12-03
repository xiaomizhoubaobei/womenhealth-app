package top.mizhoubaobei.womenhealth.ui.screens

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import android.content.Context
import android.net.Uri
import java.io.OutputStreamWriter

import top.mizhoubaobei.womenhealth.data.database.PeriodDao
import top.mizhoubaobei.womenhealth.data.database.HealthRecordDao
import top.mizhoubaobei.womenhealth.domain.util.SecurePrefs
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    application: Application,
    private val periodDao: PeriodDao,
    private val healthRecordDao: HealthRecordDao
) : AndroidViewModel(application) {

    fun exportDataToCsv(uri: Uri, context: Context, onComplete: () -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val periods = periodDao.getAllRecordsDirect()
                val symptoms = healthRecordDao.getAllWellnessRecordsDirect()
                
                context.contentResolver.openOutputStream(uri)?.use { outputStream ->
                    val writer = OutputStreamWriter(outputStream, Charsets.UTF_8)
                    // Write BOM for Excel UTF-8 compatibility
                    writer.write("\ufeff")
                    
                    
                    // Period & Daily Logs
                    writer.write("--- 每日记录 (生理期、症状与心情) ---\n")
                    writer.write("开始日期,结束日期,经血量,基础体温(℃),症状,心情,备注\n")
                    periods.forEach { p ->
                        writer.write("${p.startDate},${p.endDate ?: "未结束"},${p.flow},${p.temperature},${p.symptoms},${p.mood},${p.notes}\n")
                    }
                    writer.write("\n")
                    
                    // Wellness
                    writer.write("--- 养生打卡记录 ---\n")
                    writer.write("日期,保暖程度,泡脚,穴位按摩,食疗养生,运动\n")
                    symptoms.forEach { w ->
                        writer.write("${w.dateStr},${w.warmth},${if(w.moxaFootBath) "是" else "否"},${if(w.acupointMassage) "是" else "否"},${if(w.herbalDiet) "是" else "否"},${w.exercise}\n")
                    }

                    writer.flush()
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
            
            launch(Dispatchers.Main) {
                onComplete()
            }
        }
    }

    fun clearAllData(onComplete: () -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            // Delete room data
            periodDao.deleteAllRecords()
            healthRecordDao.deleteAllBbt()
            healthRecordDao.deleteAllWeight()
            healthRecordDao.deleteAllWater()
            healthRecordDao.deleteAllSleep()
            healthRecordDao.deleteAllWellness()

            // Clear SecurePrefs completely, EXCEPT the passphrase and biometric toggle 
            // (we might want to keep the biometric toggle or maybe user wants to clear everything)
            val prefs = SecurePrefs.get(getApplication(), "women_health_prefs")
            val enableBiometric = prefs.getBoolean("enable_biometric_lock", false)
            
            // Delete all preferences in women_health_prefs
            prefs.edit().clear().apply()
            
            // Re-apply biometric if they wanted it (actually let's just clear EVERYTHING except the db passphrase)
            // wait, the db passphrase is in "db_secure_prefs"
            val dbPrefs = SecurePrefs.get(getApplication(), "db_secure_prefs")
            // DO NOT clear dbPrefs because if they add data again it should still use the secure key, 
            // or if it generates a new one it might not be able to read existing DB structure properly (although DB is empty)
            
            val luminPrefs = SecurePrefs.get(getApplication(), "lumin_core_prefs")
            luminPrefs.edit().clear().apply()

            launch(Dispatchers.Main) {
                onComplete()
            }
        }
    }
}
