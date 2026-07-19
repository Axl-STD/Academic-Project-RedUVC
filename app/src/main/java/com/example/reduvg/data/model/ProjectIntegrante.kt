package com.example.reduvg.data.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
@JsonClass(generateAdapter = true)
data class ProjectIntegrante(

    @SerialName("usuario_id")
    @Json(name = "usuario_id")
    val usuarioId: Int? = null, // Changed from String to Int

    @SerialName("nombre_externo")
    @Json(name = "nombre_externo")
    val nombreExterno: String? = null,

    @SerialName("usuario")
    val usuarioJoin: UsuarioJoin? = null,

    @SerialName("foto_url")
    @Json(name = "foto_url")
    val fotoUrl: String? = null,

    @SerialName("es_autor_principal")
    @Json(name = "es_autor_principal")
    val esAutorPrincipal: Boolean? = null
) {
    val nombreCompleto: String? get() = usuarioJoin?.nombreCompleto ?: nombreExterno

    @Serializable
    data class UsuarioJoin(
        @SerialName("nombre_completo") val nombreCompleto: String
    )
}
