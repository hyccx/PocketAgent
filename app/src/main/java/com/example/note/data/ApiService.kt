package com.example.note.data

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.Headers
import retrofit2.http.POST
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit

interface ApiService {
    @Headers("Content-Type: application/json")
    @POST("v1/chat/completions")
    suspend fun getChatCompletion(
        @retrofit2.http.Header("Authorization") auth: String,
        @Body request: ChatRequest
    ): ChatResponse
    
    // 查询余额
    @retrofit2.http.GET("v1/user/balance")
    suspend fun getBalance(
        @retrofit2.http.Header("Authorization") auth: String
    ): BalanceResponse
}

data class ChatRequest(
    val model: String = "gpt-3.5-turbo",
    val messages: List<Message>
)

data class Message(
    val role: String,
    val content: String
)

data class ChatResponse(
    val choices: List<Choice>
)

data class Choice(
    val message: Message
)

data class BalanceResponse(
    val balance: Double? = null,
    val total_usage: Double? = null,
    val available_balance: Double? = null,
    val currency: String? = null
)

object RetrofitInstance {
    val api: ApiService by lazy {
        val client = OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)  // 增加读取超时时间到60秒，因为大模型响应可能较长
            .writeTimeout(30, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            .build()

        Retrofit.Builder()
            .baseUrl("https://api.deepseek.com/")
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}
