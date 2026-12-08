package com.fana06.ternakku.data.model

import com.google.gson.annotations.SerializedName

data class LoginRequest(
    val email: String,
    val password: String
)

data class RegisterRequest(
    val username: String,
    val email: String,
    val password: String
)

data class AuthUser(
    val id: String = "",
    val username: String = ""
)

data class RegisteredUser(
    val id: String = "",
    val username: String = "",
    val email: String = ""
)

data class LoginResponse(
    val message: String = "",
    val token: String = "",
    val user: AuthUser = AuthUser()
)

data class RegisterResponse(
    val message: String = "",
    val data: RegisteredUser? = null
)

data class Hewan(
    val id: Int = 0,
    val nama: String = "",
    val jenis: String = "",
    @SerializedName("tanggal_lahir") val tanggalLahir: String? = null,
    val harga: Int = 0,
    val status: String = "tersedia",
    val createdAt: String? = null,
    val updatedAt: String? = null
)

data class HewanRequest(
    val nama: String,
    val jenis: String,
    @SerializedName("tanggal_lahir") val tanggalLahir: String?,
    val harga: Int,
    val status: String
)

data class HewanListResponse(
    val success: Boolean = false,
    val message: String = "",
    val data: List<Hewan> = emptyList()
)

data class HewanDetailResponse(
    val success: Boolean = false,
    val message: String = "",
    val data: Hewan? = null
)

data class HewanMutationResponse(
    val success: Boolean = false,
    val message: String = "",
    val data: Hewan? = null
)

data class ApiMessageResponse(
    val success: Boolean = false,
    val message: String = ""
)
