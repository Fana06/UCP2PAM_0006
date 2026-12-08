package com.fana06.ternakku.data.remote

import com.fana06.ternakku.data.model.ApiMessageResponse
import com.fana06.ternakku.data.model.HewanDetailResponse
import com.fana06.ternakku.data.model.HewanListResponse
import com.fana06.ternakku.data.model.HewanMutationResponse
import com.fana06.ternakku.data.model.HewanRequest
import com.fana06.ternakku.data.model.LoginRequest
import com.fana06.ternakku.data.model.LoginResponse
import com.fana06.ternakku.data.model.RegisterRequest
import com.fana06.ternakku.data.model.RegisterResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface ApiService {
    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<RegisterResponse>

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @GET("hewan")
    suspend fun getAllHewan(): Response<HewanListResponse>

    @GET("hewan/{id}")
    suspend fun getHewanById(@Path("id") id: Int): Response<HewanDetailResponse>

    @POST("hewan")
    suspend fun createHewan(@Body request: HewanRequest): Response<HewanMutationResponse>

    @PUT("hewan/{id}")
    suspend fun updateHewan(
        @Path("id") id: Int,
        @Body request: HewanRequest
    ): Response<HewanMutationResponse>

    @DELETE("hewan/{id}")
    suspend fun deleteHewan(@Path("id") id: Int): Response<ApiMessageResponse>
}
