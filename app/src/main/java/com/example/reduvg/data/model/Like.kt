package com.example.reduvg.data.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
@JsonClass(generateAdapter = true)
data class Like(
    @SerialName("id")
    @Json(name = "id") val id: Int,

    @SerialName("usuario_id")
    @Json(name = "usuario_id") val usuarioId: Int,

    @SerialName("proyecto_id")
    @Json(name = "proyecto_id") val proyectoId: Int,

    @SerialName("fecha")
    @Json(name = "fecha") val fecha: String? = null
)