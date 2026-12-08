package com.fana06.ternakku.data.repository

import com.fana06.ternakku.data.local.SavedSession
import com.fana06.ternakku.data.local.TokenDataStore
import com.fana06.ternakku.data.model.AuthUser
import com.fana06.ternakku.data.model.LoginRequest
import com.fana06.ternakku.data.model.RegisterRequest
import com.fana06.ternakku.data.remote.ApiErrorParser
import com.fana06.ternakku.data.remote.ApiException
import com.fana06.ternakku.data.remote.ApiService
import kotlinx.coroutines.flow.Flow
import retrofit2.Response

class AuthRepository(
    private val api: ApiService,
    private val tokenDataStore: TokenDataStore
) {
    val session: Flow<SavedSession> = tokenDataStore.session

    suspend fun register(username: String, email: String, password: String): String {
        val response = api.register(
            RegisterRequest(
                username = username.trim(),
                email = email.trim().lowercase(),
                password = password
            )
        )
        val body = requireBody(response)
        return body.message.ifBlank { "Registrasi berhasil. Silakan login." }
    }

    suspend fun login(email: String, password: String): AuthUser {
        val response = api.login(LoginRequest(email.trim().lowercase(), password))
        val body = requireBody(response)
        if (body.token.isBlank()) throw ApiException("Server tidak mengirim token JWT.")
        tokenDataStore.saveSession(body.token, body.user.username)
        return body.user
    }

    suspend fun logout() {
        tokenDataStore.clearSession()
    }

    private fun <T : Any> requireBody(response: Response<T>): T {
        if (!response.isSuccessful) {
            throw ApiException(
                ApiErrorParser.message(response.code(), response.errorBody()?.string()),
                response.code()
            )
        }
        return response.body() ?: throw ApiException("Respons dari server kosong.")
    }
}
