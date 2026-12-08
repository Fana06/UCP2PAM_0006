package com.fana06.ternakku.data.remote

import com.fana06.ternakku.data.local.TokenDataStore
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(
    private val tokenDataStore: TokenDataStore
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val path = original.url.encodedPath
        val isPublicRequest = path.endsWith("/auth/login") || path.endsWith("/auth/register")
        val token = if (isPublicRequest) null else runBlocking { tokenDataStore.getToken() }
        val request = original.newBuilder().apply {
            if (!token.isNullOrBlank()) header("Authorization", "Bearer $token")
        }.build()
        return chain.proceed(request)
    }
}
