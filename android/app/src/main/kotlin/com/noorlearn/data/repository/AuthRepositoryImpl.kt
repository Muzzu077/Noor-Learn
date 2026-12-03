package com.noorlearn.data.repository

import com.noorlearn.BuildConfig
import com.noorlearn.domain.model.User
import com.noorlearn.domain.repository.AuthRepository
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.postgrest.postgrest
import io.ktor.client.HttpClient
import io.ktor.client.engine.android.Android
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.statement.bodyAsText
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val supabaseClient: SupabaseClient
) : AuthRepository {

    companion object {
        private const val AUTH_CALLBACK_URL = "noorlearn://auth/callback"

        private val httpClient = HttpClient(Android) {
            install(HttpTimeout) {
                connectTimeoutMillis = 15_000
                requestTimeoutMillis = 20_000
                socketTimeoutMillis = 20_000
            }
        }
    }

    override suspend fun signIn(email: String, password: String): Result<User> = withContext(Dispatchers.IO) {
        try {
            supabaseClient.auth.signInWith(Email) {
                this.email = email
                this.password = password
            }
            val currentUser = supabaseClient.auth.currentUserOrNull()
                ?: return@withContext Result.failure(Exception("Sign in failed: no user returned"))
            Result.success(
                User(
                    id = currentUser.id,
                    name = currentUser.userMetadata?.get("name")?.toString()?.trim('"') ?: "",
                    email = currentUser.email ?: email,
                    roleMode = "adult",
                    streakDays = 0,
                    isPremium = false,
                    createdAt = currentUser.createdAt.toString()
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun signUp(email: String, password: String, name: String): Result<User> = withContext(Dispatchers.IO) {
        try {
            val response = supabaseClient.auth.signUpWith(Email) {
                this.email = email
                this.password = password
                this.data = kotlinx.serialization.json.buildJsonObject {
                    put("name", kotlinx.serialization.json.JsonPrimitive(name))
                }
            }
            val currentUser = supabaseClient.auth.currentUserOrNull()
            if (currentUser != null) {
                Result.success(
                    User(
                        id = currentUser.id,
                        name = name,
                        email = currentUser.email ?: email,
                        roleMode = "adult",
                        streakDays = 0,
                        isPremium = false,
                        createdAt = currentUser.createdAt.toString()
                    )
                )
            } else {
                Result.failure(Exception("Verification email sent! Please check your inbox to verify your account before logging in."))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun signInWithGoogle(idToken: String): Result<User> = withContext(Dispatchers.IO) {
        try {
            supabaseClient.auth.signInWith(io.github.jan.supabase.auth.providers.builtin.IDToken) {
                this.idToken = idToken
                this.provider = io.github.jan.supabase.auth.providers.Google
            }
            val currentUser = supabaseClient.auth.currentUserOrNull()
                ?: return@withContext Result.failure(Exception("Google Sign in failed: no user returned"))
            Result.success(
                User(
                    id = currentUser.id,
                    name = currentUser.userMetadata?.get("name")?.toString()?.trim('"') ?: "",
                    email = currentUser.email ?: "",
                    roleMode = "adult",
                    streakDays = 0,
                    isPremium = false,
                    createdAt = currentUser.createdAt.toString()
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getCurrentUser(): User? = withContext(Dispatchers.IO) {
        try {
            supabaseClient.auth.awaitInitialization()
        } catch (e: Exception) {
            if (com.noorlearn.BuildConfig.DEBUG) {
                android.util.Log.e("AuthRepository", "Supabase init error", e)
            }
        }
        val currentUser = supabaseClient.auth.currentUserOrNull() ?: return@withContext null
        User(
            id = currentUser.id,
            name = currentUser.userMetadata?.get("name")?.toString()?.trim('"') ?: "",
            email = currentUser.email ?: "",
            roleMode = "adult",
            streakDays = 0,
            isPremium = false,
            createdAt = currentUser.createdAt.toString()
        )
    }

    override suspend fun signOut() = withContext(Dispatchers.IO) {
        supabaseClient.auth.signOut()
    }

    override suspend fun sendPasswordResetEmail(email: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            supabaseClient.auth.resetPasswordForEmail(
                email = email,
                redirectUrl = AUTH_CALLBACK_URL
            )
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteAccount(): Result<Unit> = withContext(Dispatchers.IO) {
        val currentUser = supabaseClient.auth.currentUserOrNull()
        val accessToken = supabaseClient.auth.currentAccessTokenOrNull()
        if (currentUser == null || accessToken.isNullOrBlank()) {
            return@withContext Result.failure(
                Exception("Cloud account deletion requires an active signed-in account.")
            )
        }

        val baseUrl = BuildConfig.SUPABASE_URL.trimEnd('/')
        var edgeError: String? = null
        if (baseUrl.isNotBlank() && BuildConfig.SUPABASE_KEY.isNotBlank()) {
            try {
                val response = httpClient.post("$baseUrl/functions/v1/delete-account") {
                    header("apikey", BuildConfig.SUPABASE_KEY)
                    header("Authorization", "Bearer $accessToken")
                }
                if (response.status.value in 200..299) {
                    runCatching { supabaseClient.auth.signOut() }
                    return@withContext Result.success(Unit)
                }
                val bodyText = response.bodyAsText()
                edgeError = runCatching { JSONObject(bodyText).optString("error") }
                    .getOrNull()
                    ?.takeIf { it.isNotBlank() }
                    ?: "Edge function HTTP ${response.status.value}"
            } catch (e: Exception) {
                edgeError = e.message
            }
        }

        try {
            supabaseClient.postgrest.rpc("delete_user_account")
            runCatching { supabaseClient.auth.signOut() }
            Result.success(Unit)
        } catch (rpcEx: Exception) {
            val message = rpcEx.message
                ?: edgeError
                ?: "Failed to delete account on server. Please contact support or retry."
            Result.failure(Exception("Account deletion failed: $message"))
        }
    }
}
