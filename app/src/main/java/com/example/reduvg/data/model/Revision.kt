package com.example.reduvg.data.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
@JsonClass(generateAdapter = true)
data class Revision(
    @SerialName("id")
    @Json(name = "id") val id: Int,

    @SerialName("proyecto_id")
    @Json(name = "proyecto_id") val proyectoId: Int,

    @SerialName("revisor_id")
    @Json(name = "revisor_id") val revisorId: Int,

    @SerialName("comentario")
    @Json(name = "comentario") val comentario: String?,

    @SerialName("aprobado")
    @Json(name = "aprobado") val aprobado: Boolean,

    @SerialName("fecha_revision")
    @Json(name = "fecha_revision") val fechaRevision: String
)