package com.autotech.android.data.remote.plate

import com.squareup.moshi.Json
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

// #TCC api da placa / simples api / RF-02
interface SimplesApi {

    @POST("v1/vehicle/plate")
    suspend fun lookupPlate(
        @Header("Authorization") authorization: String,
        @Body body: PlateLookupRequest
    ): Response<PlateLookupResponse>
}

data class PlateLookupRequest(
    val plate: String
)

data class PlateLookupResponse(
    val plate: String?,
    @Json(name = "vehicle_info") val vehicleInfo: VehicleInfoDto?
)

// #TCC api da placa / resposta / dados do veiculo
data class VehicleInfoDto(
    val brand: String?,
    val model: String?,
    val version: String?,
    val year: Int?,
    @Json(name = "model_year") val modelYear: Int?,
    val color: String?,
    val fuel: String?
)

data class SimplesApiErrorDto(
    val error: Boolean?,
    val code: String?,
    val message: String?
)
