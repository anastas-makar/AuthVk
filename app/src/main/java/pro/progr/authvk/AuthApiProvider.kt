package pro.progr.authvk

import com.google.gson.GsonBuilder
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import pro.progr.authapi.AuthInterface
import pro.progr.authapi.UnauthorizedInterceptor
import pro.progr.authapi.signingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object AuthApiProvider {
    fun api(auth: AuthInterface, config: AuthVkConfig): AuthApi {
        val keyServiceHttp = OkHttpClient.Builder()
            .connectTimeout(5, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(10, TimeUnit.SECONDS)
            .apply {
                if (BuildConfig.DEBUG) {
                    // BODY/HEADERS запрещены: ответ содержит ключи и секрет сессии.
                    addInterceptor(HttpLoggingInterceptor().setLevel(HttpLoggingInterceptor.Level.BASIC))
                }
            }
            .build()

        val authHttp = OkHttpClient.Builder()
            .connectTimeout(5, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(10, TimeUnit.SECONDS)
            .addInterceptor(signingInterceptor(auth))
            .addInterceptor(UnauthorizedInterceptor(auth))
            .build()

        val gson = GsonConverterFactory.create(GsonBuilder().create())
        val keyServiceApi = Retrofit.Builder()
            .baseUrl(config.keyServiceBaseUrl)
            .client(keyServiceHttp)
            .addConverterFactory(gson)
            .build()
            .create(KeyServiceApi::class.java)

        val authSessionApi = Retrofit.Builder()
            .baseUrl(config.authApiBaseUrl)
            .client(authHttp)
            .addConverterFactory(gson)
            .build()
            .create(AuthSessionApi::class.java)

        return object : AuthApi {
            override suspend fun signIn(body: AuthVkRequest) = keyServiceApi.signIn(body)
            override suspend fun deleteAccount(body: VkAccountDeletionRequest) = keyServiceApi.deleteAccount(body)
            override suspend fun logout() = authSessionApi.logout()
        }
    }
}
