package com.example.reduvg.data.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
@JsonClass(generateAdapter = true)
data class User(
    @SerialName("id")
    @Json(name = "id") val id: Int,

    @SerialName("nombre_completo")
    @Json(name = "nombre_completo") val nombreCompleto: String,

    @SerialName("correo")
    @Json(name = "correo") val correo: String,

    @SerialName("password_hash")
    @Json(name = "password_hash") val passwordHash: String? = null,

    @SerialName("rol")
    @Json(name = "rol") val rol: String,

    @SerialName("carrera_id")
    @Json(name = "carrera_id") val carreraId: Int?,

    @SerialName("activo")
    @Json(name = "activo") val activo: Boolean?, // Changed back to Boolean

    @SerialName("fecha_creacion")
    @Json(name = "fecha_creacion") val fechaCreacion: String?,

    @SerialName("foto_url")
    @Json(name = "foto_url") val fotoUrl: String?,

    @SerialName("anio_actual")
    @Json(name = "anio_actual") val anioActual: Int?,

    @SerialName("situacion")
    @Json(name = "situacion") val situacion: String?,

    @SerialName("ultimo_anio_activo")
    @Json(name = "ultimo_anio_activo") val ultimoAnioActivo: Int?,

    @SerialName("carrera_nombre")
    val carreraJoin: CarreraJoin? = null
) {
    val carreraNombre: String? get() = carreraJoin?.nombre

    @Serializable
    data class CarreraJoin(
        @SerialName("nombre") val nombre: String
    )
}
