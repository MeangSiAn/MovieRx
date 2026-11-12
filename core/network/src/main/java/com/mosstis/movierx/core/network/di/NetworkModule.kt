package com.mosstis.movierx.core.network.di

import android.util.Log
import java.util.concurrent.*
import com.mosstis.movierx.core.network.AppTokenInterceptor
import com.mosstis.movierx.core.network.BuildConfig
import com.mosstis.movierx.core.network.MovieApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.create
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object NetworkModule {
    @Provides
    @Singleton
    fun provideJson(): Json = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
    }

    @Provides
    @Singleton
    fun provideLoggingInterceptor(): HttpLoggingInterceptor =
        HttpLoggingInterceptor { message ->
            // Logcat은 한 건당 약 4KB(바이트)까지만 남긴다. 한글은 3바이트라 1000글자씩 나눠 찍는다.
            message.chunked(LOG_CHUNK_SIZE).forEach { Log.d(LOG_TAG, it) }
        }.apply {
            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.BODY
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
            redactHeader(AppTokenInterceptor.HEADER)   // 로그에 X-App-Token 값 가리기
        }

    @Provides
    @Singleton
    fun provideOkHttpClient(logging: HttpLoggingInterceptor) : OkHttpClient =
        OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS) // 서버연결 10초
            .readTimeout(15, TimeUnit.SECONDS)    // 응답데이터 15초
            .callTimeout(20, TimeUnit.SECONDS)    // 전체 요청 응답 20초
            .addInterceptor(AppTokenInterceptor(BuildConfig.APP_TOKEN))
            .addInterceptor(logging)
            .build()

    @Provides
    @Singleton
    fun provideRetrofit(
        client: OkHttpClient,
        json: Json
    ) : Retrofit {
        return Retrofit.Builder()
            .baseUrl(BuildConfig.BASE_URL)
            .client(client)
            .addConverterFactory(json.asConverterFactory(JSON_MEDIA_TYPE.toMediaType()))
            .build()
    }

    @Provides
    @Singleton
    fun provideMovieApi(retrofit: Retrofit) : MovieApi = retrofit.create()

    private const val JSON_MEDIA_TYPE = "application/json"
    private const val LOG_TAG = "OkHttp"
    private const val LOG_CHUNK_SIZE = 1000
}