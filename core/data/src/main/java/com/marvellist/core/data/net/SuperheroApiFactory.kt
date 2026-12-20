package com.marvellist.core.data.net

import com.marvellist.core.data.BuildConfig
import com.marvellist.core.domain.exception.ErrorHandler
import com.marvellist.core.domain.exception.HostException
import com.marvellist.core.domain.exception.NoInternetException
import com.marvellist.core.domain.exception.TimeoutException
import com.marvellist.core.domain.manager.NetworkManager
import kotlinx.serialization.json.Json
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Response
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.create
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.util.concurrent.TimeUnit
import javax.inject.Inject

private const val TIMEOUT_SECONDS = 30L

class SuperheroApiFactory @Inject constructor(
    private val networkManager: NetworkManager,
    private val errorHandler: ErrorHandler
) {

    fun create(baseUrl: String = BuildConfig.SUPERHERO_API_URL): SuperheroApi {
        return Retrofit.Builder()
            .baseUrl(baseUrl)
            .addConverterFactory(createJson().asConverterFactory("application/json".toMediaType()))
            .client(createHttpClient())
            .build()
            .create()
    }

    private fun createJson(): Json {
        return Json {
            ignoreUnknownKeys = true
            explicitNulls = false
        }
    }

    private fun createHttpClient(): OkHttpClient {
        return OkHttpClient.Builder()
            .connectTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .readTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .writeTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .addInterceptor(createErrorInterceptor())
            .addInterceptor(createLoggingInterceptor())
            .build()
    }

    private fun createLoggingInterceptor(): Interceptor {
        return HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.BASIC
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
        }
    }

    private fun createErrorInterceptor(): Interceptor {
        return Interceptor { chain ->
            if (!networkManager.isNetworkAvailable()) throw NoInternetException()

            val response = chain.proceedMappingErrors()
            if (!response.isSuccessful) {
                response.close()
                throw errorHandler.getException(response.code)
            }
            response
        }
    }

    private fun Interceptor.Chain.proceedMappingErrors(): Response {
        return try {
            proceed(request())
        } catch (e: UnknownHostException) {
            throw HostException(cause = e)
        } catch (e: SocketTimeoutException) {
            throw TimeoutException(cause = e)
        }
    }
}
