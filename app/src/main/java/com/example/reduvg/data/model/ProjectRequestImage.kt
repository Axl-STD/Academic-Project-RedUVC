package com.example.reduvg.data.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
@JsonClass(generateAdapter = true)
data class ProjectRequestImage(

    @SerialName("id")
    @Json(name = "id")
    val id: Int? = null,

    @SerialName("solicitud_id")
    @Json(name = "solicitud_id")
    val solicitudId: Int? = null,

    @SerialName("imagen_url")
    @Json(name = "imagen_url")
    val imagenUrl: String,

    @SerialName("orden")
    @Json(name = "orden")
    val orden: Int
)
