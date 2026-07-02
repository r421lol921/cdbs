package com.example.data

import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Query
import okhttp3.OkHttpClient
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

import com.squareup.moshi.JsonClass

const val SUPABASE_URL = "https://yttlrabgkfxbkieyrnfx.supabase.co/"
const val SUPABASE_ANON_KEY = "sb_publishable_EfF7wDmoYhkq53rsUGOCkg_GnDcZXDT"

@JsonClass(generateAdapter = true)
data class AuthRequest(
    val email: String,
    val password: String,
    val data: Map<String, String>? = null
)

@JsonClass(generateAdapter = true)
data class AuthResponse(
    val access_token: String? = null,
    val user: SupabaseUser? = null,
    val id: String? = null,
    val email: String? = null,
    val user_metadata: UserMetadata? = null
) {
    val actualUser: SupabaseUser?
        get() = user ?: if (id != null) SupabaseUser(id, email, user_metadata) else null
}

@JsonClass(generateAdapter = true)
data class UserMetadata(
    val username: String? = null,
    val email_verified: Boolean? = null,
    val phone_verified: Boolean? = null,
    val sub: String? = null
)

@JsonClass(generateAdapter = true)
data class SupabaseUser(
    val id: String,
    val email: String?,
    val user_metadata: UserMetadata?
)

@JsonClass(generateAdapter = true)
data class SupabaseChat(
    val id: Int? = null,
    val name: String,
    val isVerified: Boolean = false,
    val lastMessage: String? = null,
    val lastMessageTimestamp: Long = System.currentTimeMillis(),
    val unreadCount: Int = 0,
    val isPinned: Boolean = false,
    val memberCount: Int = 0,
    val avatarInitials: String = name.take(2).uppercase()
)

@JsonClass(generateAdapter = true)
data class SupabaseMessage(
    val id: Int? = null,
    val chatId: Int,
    val content: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = true
)

interface SupabaseApi {
    @POST("auth/v1/signup")
    suspend fun signup(
        @Header("apikey") apiKey: String = SUPABASE_ANON_KEY,
        @Body request: AuthRequest
    ): AuthResponse

    @POST("auth/v1/token")
    suspend fun login(
        @Query("grant_type") grantType: String = "password",
        @Header("apikey") apiKey: String = SUPABASE_ANON_KEY,
        @Body request: AuthRequest
    ): AuthResponse

    @retrofit2.http.GET("rest/v1/chats")
    suspend fun getChats(
        @Header("apikey") apiKey: String = SUPABASE_ANON_KEY,
        @Header("Authorization") authorization: String = "Bearer $SUPABASE_ANON_KEY"
    ): List<SupabaseChat>

    @POST("rest/v1/chats")
    suspend fun insertChat(
        @Body chat: SupabaseChat,
        @Header("apikey") apiKey: String = SUPABASE_ANON_KEY,
        @Header("Authorization") authorization: String = "Bearer $SUPABASE_ANON_KEY"
    ): List<SupabaseChat>

    @retrofit2.http.GET("rest/v1/messages")
    suspend fun getMessages(
        @Header("apikey") apiKey: String = SUPABASE_ANON_KEY,
        @Header("Authorization") authorization: String = "Bearer $SUPABASE_ANON_KEY"
    ): List<SupabaseMessage>

    @POST("rest/v1/messages")
    suspend fun insertMessage(
        @Body message: SupabaseMessage,
        @Header("apikey") apiKey: String = SUPABASE_ANON_KEY,
        @Header("Authorization") authorization: String = "Bearer $SUPABASE_ANON_KEY"
    ): List<SupabaseMessage>
}

object SupabaseService {
    private val moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    val api: SupabaseApi by lazy {
        Retrofit.Builder()
            .baseUrl(SUPABASE_URL)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .client(OkHttpClient.Builder().build())
            .build()
            .create(SupabaseApi::class.java)
    }
}

object AuthState {
    var currentUser by mutableStateOf<SupabaseUser?>(null)
}
