package com.fana06.ternakku.data.repository

import com.fana06.ternakku.data.model.Hewan
import com.fana06.ternakku.data.model.HewanRequest
import com.fana06.ternakku.data.remote.ApiErrorParser
import com.fana06.ternakku.data.remote.ApiException
import com.fana06.ternakku.data.remote.ApiService
import retrofit2.Response

class HewanRepository(private val api: ApiService) {
    suspend fun getAll(): List<Hewan> {
        return requireBody(api.getAllHewan()).data
    }

    suspend fun getById(id: Int): Hewan {
        return requireBody(api.getHewanById(id)).data
            ?: throw ApiException("Data hewan tidak ditemukan.")
    }

    suspend fun create(request: HewanRequest): Hewan {
        return requireBody(api.createHewan(request)).data
            ?: throw ApiException("Server tidak mengembalikan data hewan.")
    }

    suspend fun update(id: Int, request: HewanRequest): Hewan {
        return requireBody(api.updateHewan(id, request)).data
            ?: throw ApiException("Server tidak mengembalikan data hewan.")
    }

    suspend fun delete(id: Int) {
        requireBody(api.deleteHewan(id))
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
