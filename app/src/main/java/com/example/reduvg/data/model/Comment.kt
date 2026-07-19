package com.example.reduvg.data.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
@JsonClass(generateAdapter = true)
data class Comment(

    @SerialName("id")
    @Json(name = "id")
    val id: Int,

    @SerialName("proyecto_id")
    @Json(name = "proyecto_id")
    val proyectoId: Int,

    @SerialName("usuario_id")
    @Json(name = "usuario_id")
    val usuarioId: Int,

    @SerialName("contenido")
    @Json(name = "contenido")
    val contenido: String,

    @SerialName("fecha_publicacion")
    @Json(name = "fecha_publicacion")
    val fechaPublicacion: String = "",

    @SerialName("moderado")
    @Json(name = "moderado")
    val moderado: Boolean = true,

    @SerialName("usuario_nombre")
    val usuarioJoin: UsuarioJoin? = null,

    @SerialName("foto_url")
    @Json(name = "foto_url")
    val fotoUrl: String? = null
) {
    val usuarioNombre: String? get() = usuarioJoin?.nombreCompleto

    @Serializable
    data class UsuarioJoin(
        @SerialName("nombre_completo") val nombreCompleto: String
    )
}
