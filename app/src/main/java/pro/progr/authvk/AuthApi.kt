package pro.progr.authvk

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApi {
    suspend fun signIn(body: AuthVkRequest): Response<AuthVkResponse>
    suspend fun deleteAccount(body: VkAccountDeletionRequest): Response<VkAccountDeletionResponse>
    suspend fun logout(): Response<Unit>
}

internal interface KeyServiceApi {
    @POST("auth/vk")
    suspend fun signIn(@Body body: AuthVkRequest): Response<AuthVkResponse>

    @POST("auth/vk/delete")
    suspend fun deleteAccount(@Body body: VkAccountDeletionRequest): Response<VkAccountDeletionResponse>
}

internal interface AuthSessionApi {
    @POST("auth/logout")
    suspend fun logout(): Response<Unit>
}
