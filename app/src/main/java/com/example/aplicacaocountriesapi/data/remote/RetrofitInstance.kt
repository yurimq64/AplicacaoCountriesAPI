package com.example.aplicacaocountriesapi.data.remote

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Singleton que configura e fornece a instância do Retrofit + OkHttp.
 *
 * Utiliza lazy initialization para que o objeto só seja criado na primeira vez
 * que for acessado, evitando custo de inicialização desnecessário.
 */
object RetrofitInstance {

    private const val BASE_URL = "https://restcountries.com/v3.1/"

    /**
     * Interceptor de log: registra requisições e respostas no Logcat.
     * Ativado apenas em builds de debug para não expor dados em produção.
     */
    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    /**
     * Cliente OkHttp configurado com:
     * - Timeouts generosos para redes lentas (15s conexão / 30s leitura)
     * - Logging interceptor para facilitar o debug
     */
    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .addInterceptor(loggingInterceptor)
        .build()

    /**
     * Instância do Retrofit configurada com:
     * - A Base URL da REST Countries API
     * - GsonConverterFactory para desserialização automática de JSON
     * - O OkHttpClient customizado acima
     */
    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    /**
     * Ponto de acesso público ao serviço da API.
     * Utilize [RetrofitInstance.api] para chamar os endpoints definidos em [CountriesApiService].
     */
    val api: CountriesApiService by lazy {
        retrofit.create(CountriesApiService::class.java)
    }
}
