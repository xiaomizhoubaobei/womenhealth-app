package top.mizhoubaobei.womenhealth.data.api

import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.io.IOException
import java.util.concurrent.TimeUnit

/**
 * A generic network client utility class.
 * Wraps the OkHttpClient configured with HTTPDNS, and adds a Host header interceptor
 * to handle SNI compatibility issues for HTTPS sites.
 */
object NetworkClient {

    // Interceptor to automatically handle the Host field
    private val hostInterceptor = Interceptor { chain ->
        val originalRequest = chain.request()
        val originalHttpUrl = originalRequest.url
        
        // Explicitly set the Host header to the host from the request URL
        // This is crucial in SNI scenarios when using IP direct connections
        val newRequest = originalRequest.newBuilder()
            .header("Host", originalHttpUrl.host)
            .build()
            
        chain.proceed(newRequest)
    }

    // Interceptor for retrying failed requests automatically
    private val retryInterceptor = Interceptor { chain ->
        var request = chain.request()
        var response: okhttp3.Response? = null
        var tryCount = 0
        val maxLimit = 3
        var exception: IOException? = null
        
        while (tryCount < maxLimit && (response == null || !response.isSuccessful)) {
            try {
                if (response != null) {
                    response.close()
                }
                response = chain.proceed(request)
            } catch (e: IOException) {
                exception = e
            }
            tryCount++
        }
        
        response ?: throw exception ?: IOException("Unknown network error")
    }

    // Logging interceptor for debugging network requests
    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .dns(OkHttpDnsInterceptor()) // Use Tencent Cloud HTTPDNS
            .addInterceptor(hostInterceptor) // Automatically handle Host header
            .addInterceptor(retryInterceptor) // Automatically retry failed requests up to 3 times
            .addInterceptor(loggingInterceptor) // Log network request/response details
            .connectTimeout(60, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(60, TimeUnit.SECONDS)
            .build()
    }

    /**
     * Creates a Retrofit Service
     */
    inline fun <reified T> createService(baseUrl: String): T {
        val retrofit = Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create())
            .build()
        return retrofit.create(T::class.java)
    }
}
