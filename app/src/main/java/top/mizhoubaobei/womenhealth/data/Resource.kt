package top.mizhoubaobei.womenhealth.data

sealed class Resource<out T> {
    data class Success<out T>(val data: T) : Resource<T>()
    data class Error(val message: String, val exception: Throwable? = null) : Resource<Nothing>()
    data object Loading : Resource<Nothing>()

    companion object {
        fun <T> fromException(e: Throwable): Resource<T> {
            val message = when (e) {
                is java.net.UnknownHostException -> "网络不可用，请检查网络设置 🔌"
                is java.net.SocketTimeoutException -> "网络请求超时，请稍后重试 ⏱️"
                is IllegalArgumentException -> "业务逻辑错误: ${e.localizedMessage} 🔍"
                is android.database.sqlite.SQLiteConstraintException -> "数据库约束冲突：已存在相同或冲突的记录 ⚠️"
                is android.database.SQLException -> "数据库读写异常: ${e.localizedMessage} 💾"
                else -> {
                    val className = e.javaClass.name
                    if (className.contains("HttpException")) {
                        "服务器响应出错了，可能由于API Key无效，请稍后重试 ☁️"
                    } else {
                        "发生了错误: ${e.localizedMessage ?: "未知异常"}"
                    }
                }
            }
            return Resource.Error(message, e)
        }
    }
}
