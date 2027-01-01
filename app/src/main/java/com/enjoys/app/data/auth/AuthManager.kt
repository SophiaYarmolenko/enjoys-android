package com.enjoys.app.data.auth

import android.content.Context
import android.content.SharedPreferences
import android.net.Uri
import android.util.Base64
import androidx.browser.customtabs.CustomTabsIntent
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import okhttp3.FormBody
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject

object AuthManager {

    private const val AUTH_DOMAIN = "https://auth.enjoys-restaurant.com"
    private const val CLIENT_ID = "a50mtslsd0a21rgioovmfoh27"
    private const val REDIRECT_URI = "enjoys://callback"
    private const val SCOPES = "openid email profile"

    private const val PREFS_NAME = "enjoys_auth"
    private const val KEY_ACCESS_TOKEN = "access_token"
    private const val KEY_ID_TOKEN = "id_token"
    private const val KEY_REFRESH_TOKEN = "refresh_token"
    private const val KEY_EMAIL = "email"

    private lateinit var prefs: SharedPreferences
    private val client = OkHttpClient()
    private val gson = Gson()

    private val _isLoggedIn = MutableStateFlow(false)
    val isLoggedIn = _isLoggedIn.asStateFlow()

    private val _email = MutableStateFlow<String?>(null)
    val email = _email.asStateFlow()

    fun init(context: Context) {
        val masterKey = MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()
        prefs = EncryptedSharedPreferences.create(
            context,
            "enjoys_auth",
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
        _isLoggedIn.value = prefs.getString(KEY_ACCESS_TOKEN, null) != null
        _email.value = prefs.getString(KEY_EMAIL, null)
    }

    /**
     * Opens Chrome Custom Tab with Cognito hosted UI, forcing Google as IdP.
     */
    fun signIn(context: Context) {
        val uri = Uri.parse(AUTH_DOMAIN).buildUpon()
            .appendPath("oauth2")
            .appendPath("authorize")
            .appendQueryParameter("response_type", "code")
            .appendQueryParameter("client_id", CLIENT_ID)
            .appendQueryParameter("redirect_uri", REDIRECT_URI)
            .appendQueryParameter("scope", SCOPES)
            .appendQueryParameter("identity_provider", "Google")
            .build()

        val customTabsIntent = CustomTabsIntent.Builder().build()
        customTabsIntent.launchUrl(context, uri)
    }

    /**
     * Extracts the authorization code from the callback URI.
     * Returns null if the URI doesn't contain a code.
     */
    fun extractCode(uri: Uri?): String? {
        if (uri == null) return null
        if (uri.scheme != "enjoys" || uri.host != "callback") return null
        return uri.getQueryParameter("code")
    }

    /**
     * Exchanges the authorization code for tokens via Cognito's /oauth2/token endpoint.
     */
    suspend fun exchangeCode(code: String): Boolean = withContext(Dispatchers.IO) {
        try {
            val formBody = FormBody.Builder()
                .add("grant_type", "authorization_code")
                .add("client_id", CLIENT_ID)
                .add("redirect_uri", REDIRECT_URI)
                .add("code", code)
                .build()

            val request = Request.Builder()
                .url("$AUTH_DOMAIN/oauth2/token")
                .post(formBody)
                .build()

            val response = client.newCall(request).execute()
            if (!response.isSuccessful) return@withContext false

            val body = response.body?.string() ?: return@withContext false
            val tokenResponse = gson.fromJson(body, TokenResponse::class.java)

            // Decode email from id_token JWT
            val email = decodeEmailFromJwt(tokenResponse.idToken)

            prefs.edit()
                .putString(KEY_ACCESS_TOKEN, tokenResponse.accessToken)
                .putString(KEY_ID_TOKEN, tokenResponse.idToken)
                .putString(KEY_REFRESH_TOKEN, tokenResponse.refreshToken)
                .putString(KEY_EMAIL, email)
                .apply()

            _isLoggedIn.value = true
            _email.value = email
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    fun getEmail(): String? = prefs.getString(KEY_EMAIL, null)

    /**
     * Extracts the "sub" claim from the id_token JWT.
     * This is the Cognito user ID used as X-User-Id header.
     */
    fun getUserId(): String? {
        val idToken = prefs.getString(KEY_ID_TOKEN, null) ?: return null
        return decodeClaimFromJwt(idToken, "sub")
    }

    fun signOut() {
        prefs.edit().clear().apply()
        _isLoggedIn.value = false
        _email.value = null
    }

    /**
     * Decodes a specific claim from a JWT token (no signature verification --
     * Cognito already verified it, we just need to read claims).
     */
    private fun decodeClaimFromJwt(jwt: String, claim: String): String? {
        return try {
            val parts = jwt.split(".")
            if (parts.size < 2) return null
            val payload = String(Base64.decode(parts[1], Base64.URL_SAFE or Base64.NO_PADDING or Base64.NO_WRAP))
            val json = JSONObject(payload)
            val value = json.optString(claim)
            if (value.isNullOrEmpty()) null else value
        } catch (e: Exception) {
            null
        }
    }

    private fun decodeEmailFromJwt(jwt: String): String? {
        return decodeClaimFromJwt(jwt, "email")
    }

    private data class TokenResponse(
        @SerializedName("access_token") val accessToken: String,
        @SerializedName("id_token") val idToken: String,
        @SerializedName("refresh_token") val refreshToken: String?,
        @SerializedName("token_type") val tokenType: String,
        @SerializedName("expires_in") val expiresIn: Int
    )
}
