package top.mizhoubaobei.womenhealth.utils

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log

/**
 * 闪退诊断日志工具。
 *
 * 用统一的 TAG 输出启动关键节点，并接管全局未捕获异常：
 * 一旦发生崩溃，先把机型 / 系统版本 / 完整堆栈打到 logcat，再交回系统默认处理器，
 * 便于在不拿到实机 logcat 的情况下也能从日志定位闪退根因。
 */
object CrashDiag {
    const val TAG = "LuminCoreDiag"

    /** 输出一条诊断日志（信息级）。 */
    fun log(message: String) {
        Log.i(TAG, message)
    }

    /** 输出一条带异常堆栈的诊断日志（错误级）。 */
    fun logError(message: String, throwable: Throwable? = null) {
        if (throwable == null) {
            Log.e(TAG, message)
        } else {
            Log.e(TAG, message, throwable)
        }
    }

    /**
     * 安装全局未捕获异常处理器。
     * 先记录设备与异常信息，再委托给系统默认处理器，保证原有崩溃行为不变。
     */
    fun installGlobalExceptionHandler(context: Context) {
        val defaultHandler = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            try {
                @Suppress("DEPRECATION")
                val versionName = try {
                    context.packageManager.getPackageInfo(context.packageName, 0).versionName
                } catch (_: PackageManager.NameNotFoundException) {
                    "unknown"
                }
                Log.e(
                    TAG,
                    "FATAL: thread=${thread.name}, ver=$versionName, " +
                        "api=${Build.VERSION.SDK_INT}, model=${Build.MODEL}, brand=${Build.BRAND}",
                    throwable
                )
            } catch (_: Exception) {
                // 诊断日志本身不得影响崩溃流程
            }
            defaultHandler?.uncaughtException(thread, throwable)
        }
    }
}
