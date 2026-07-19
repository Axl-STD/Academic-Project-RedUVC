package com.example.reduvg.data.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
@JsonClass(generateAdapter = true)
data class ProjectImage(

    @SerialName("id")
    @Json(name = "id")
    val id: Int?,

    @SerialName("imagen_url")
    @Json(name = "imagen_url")
    val imagenUrl: String?,

    @SerialName("orden")
    @Json(name = "orden")
    val orden: Int?
)
