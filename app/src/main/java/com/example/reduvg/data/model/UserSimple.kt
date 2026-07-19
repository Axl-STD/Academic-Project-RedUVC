package com.example.reduvg.data.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
@JsonClass(generateAdapter = true)
data class UserSimple(

    @SerialName("id")
    @Json(name = "id")
    val id: Int,

    @SerialName("nombre_completo")
    @Json(name = "nombre_completo")
    val nombreCompleto: String
)