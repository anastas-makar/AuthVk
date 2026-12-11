package pro.progr.authvk

data class VkAccountDeletionRequest(val vkAccessToken: String)

data class VkAccountDeletionResponse(val deleted: Boolean)
