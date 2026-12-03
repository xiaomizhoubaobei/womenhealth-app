package top.mizhoubaobei.womenhealth.data.api

import android.util.Base64
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.channels.awaitClose

import okhttp3.*
import java.net.URL
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.*
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

@JsonClass(generateAdapter = true)
data class WssSparkRequest(val header: WssHeaderReq, val parameter: WssParameterReq, val payload: WssPayloadReq)
@JsonClass(generateAdapter = true)
data class WssHeaderReq(val app_id: String, val uid: String = "12345")
@JsonClass(generateAdapter = true)
data class WssParameterReq(val chat: WssChatReq)
@JsonClass(generateAdapter = true)
data class WssChatReq(val domain: String = "general", val temperature: Double = 0.5, val max_tokens: Int = 2048)
@JsonClass(generateAdapter = true)
data class WssPayloadReq(val message: WssMessageReq)
@JsonClass(generateAdapter = true)
data class WssMessageReq(val text: List<WssTextReq>)
@JsonClass(generateAdapter = true)
data class WssTextReq(val role: String, val content: String)

@JsonClass(generateAdapter = true)
data class WssSparkResponse(val header: WssHeaderRes?, val payload: WssPayloadRes?)
@JsonClass(generateAdapter = true)
data class WssHeaderRes(val code: Int?, val message: String?, val sid: String?, val status: Int?)
@JsonClass(generateAdapter = true)
data class WssPayloadRes(val choices: WssChoicesRes?)
@JsonClass(generateAdapter = true)
data class WssChoicesRes(val status: Int?, val seq: Int?, val text: List<WssTextRes>?)
@JsonClass(generateAdapter = true)
data class WssTextRes(val content: String?, val role: String?, val index: Int?)

@Singleton
class SparkWssClient @Inject constructor(
    private val okHttpClient: OkHttpClient
) {
    private val moshi = Moshi.Builder().build()
    private val reqAdapter = moshi.adapter(WssSparkRequest::class.java)
    private val resAdapter = moshi.adapter(WssSparkResponse::class.java)

        fun getCompletionsStream(appId: String, authUrl: String, prompt: String): kotlinx.coroutines.flow.Flow<String> = kotlinx.coroutines.flow.callbackFlow {
        val request = Request.Builder().url(authUrl).build()
        val listener = object : WebSocketListener() {
            override fun onOpen(webSocket: WebSocket, response: Response) {
                val req = WssSparkRequest(
                    header = WssHeaderReq(app_id = appId),
                    parameter = WssParameterReq(chat = WssChatReq(domain = "general")),
                    payload = WssPayloadReq(message = WssMessageReq(text = listOf(
                        WssTextReq(role = "system", content = "你是一位温柔的女性健康医学专家，请根据用户的输入给出关怀与建议，字数不超过150字。"),
                        WssTextReq(role = "user", content = prompt)
                    )))
                )
                webSocket.send(reqAdapter.toJson(req))
            }
            override fun onMessage(webSocket: WebSocket, text: String) {
                try {
                    val res = resAdapter.fromJson(text)
                    if (res?.header?.code != 0) {
                        close(Exception("Spark Error: ${res?.header?.message}"))
                        webSocket.close(1000, null)
                        return
                    }
                    res.payload?.choices?.text?.forEach {
                        it.content?.let { content -> trySend(content) }
                    }
                    if (res.header.status == 2) {
                        close()
                        webSocket.close(1000, null)
                    }
                } catch (e: Exception) {
                    close(e)
                    webSocket.close(1000, null)
                }
            }
            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                close(t)
            }
        }
        val ws = okHttpClient.newWebSocket(request, listener)
        awaitClose { ws.cancel() }
    }
}
