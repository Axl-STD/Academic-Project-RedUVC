package com.example.reduvg.data.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
@JsonClass(generateAdapter = true)
data class Carrera(
    @SerialName("id")
    @Json(name = "id") val id: Int,

    @SerialName("nombre")
    @Json(name = "nombre") val nombre: String
)