package top.mizhoubaobei.womenhealth.utils

import android.content.Context
import java.io.File
import java.io.PrintWriter
import java.io.StringWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * 无电脑环境下的崩溃收集器：
 * - 捕获 Java 层未处理异常，完整堆栈落盘
 * - 记录启动"面包屑"（走到哪一步死的），配合 native 层安全检查的死因落盘，
 *   即使进程被 SIGKILL（无 Java 异常），也能从文件看出死因
 * - 日志文件位置：Android/data/top.mizhoubaobei.womenhealth/files/lumin_crash.log
 *   用系统文件管理器即可查看/分享，无需 adb 与电脑
 */
object CrashReporter {

    private const val FILE_NAME = "lumin_crash.log"
    private var logFile: File? = null

    fun init(context: Context) {
        try {
            val dir = context.getExternalFilesDir(null) ?: context.filesDir
            logFile = File(dir, FILE_NAME)
            val previous = Thread.getDefaultUncaughtExceptionHandler()
            Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
                append("\n=== JAVA CRASH @ ${now()} ===")
                append("thread: ${thread.name}")
                append(stringify(throwable))
                // 交给系统默认处理器，保持崩溃对话框等系统行为不变
                previous?.uncaughtException(thread, throwable)
            }
        } catch (_: Throwable) {
            // 收集器自身绝不能引起崩溃
        }
    }

    /** 记录关键阶段，例如 "Application.onCreate 完成"、"MainActivity UI 就绪" */
    fun breadcrumb(stage: String) {
        append("[${now()}] $stage")
    }

    private fun stringify(t: Throwable): String =
        StringWriter().also { t.printStackTrace(PrintWriter(it)) }.toString()

    private fun append(line: String) {
        try {
            logFile?.appendText(line + "\n")
        } catch (_: Throwable) {
        }
    }

    private fun now(): String =
        SimpleDateFormat("MM-dd HH:mm:ss.SSS", Locale.CHINA).format(Date())
}
