package top.mizhoubaobei.womenhealth.domain.util

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import top.mizhoubaobei.womenhealth.utils.CrashDiag

object SecurePrefs {
    fun get(context: Context, prefName: String): SharedPreferences {
        // 安全偏好构造是常见闪退点（特定机型 Keystore 异常），记录关键节点
        CrashDiag.log("SecurePrefs.get start: $prefName")
        return try {
            val masterKey = MasterKey.Builder(context)
                .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                .build()

            EncryptedSharedPreferences.create(
                context,
                prefName,
                masterKey,
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            ).also {
                CrashDiag.log("SecurePrefs.get success: $prefName")
            }
        } catch (t: Throwable) {
            CrashDiag.logError("SecurePrefs.get failed: $prefName", t)
            throw t
        }
    }
}
