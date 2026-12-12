package pro.progr.authvk

/** Runtime service endpoints supplied by the host application's composition root. */
data class AuthVkConfig(
    val keyServiceBaseUrl: String,
    val authApiBaseUrl: String,
    /** Called by the host app after remote account deletion has succeeded. */
    val onAccountDeleted: suspend () -> Unit = {}
) {
    init {
        require(keyServiceBaseUrl.endsWith('/')) { "keyServiceBaseUrl must end with '/'" }
        require(authApiBaseUrl.endsWith('/')) { "authApiBaseUrl must end with '/'" }
        require(keyServiceBaseUrl.startsWith("https://") && authApiBaseUrl.startsWith("https://")) {
            "AuthVk endpoints must use HTTPS"
        }
    }
}
