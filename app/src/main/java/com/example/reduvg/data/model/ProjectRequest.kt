package com.example.reduvg.data.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
@JsonClass(generateAdapter = true)
data class ProjectRequest(

    @SerialName("id")
    @Json(name = "id")
    val id: Int? = null,

    @SerialName("usuario_id")
    @Json(name = "usuario_id")
    val usuarioId: Int,

    @SerialName("titulo")
    @Json(name = "titulo")
    val titulo: String,

    @SerialName("descripcion")
    @Json(name = "descripcion")
    val descripcion: String,

    @SerialName("carrera_id")
    @Json(name = "carrera_id")
    val carreraId: Int,

    @SerialName("curso")
    @Json(name = "curso")
    val curso: String,

    @SerialName("anio")
    @Json(name = "anio")
    val anio: Int,

    @SerialName("semestre")
    @Json(name = "semestre")
    val semestre: Int,

    @SerialName("enlaces_documentacion")
    @Json(name = "enlaces_documentacion")
    val enlacesDocumentacion: String?,

    @SerialName("estado")
    @Json(name = "estado")
    val estado: String = "pendiente",

    @SerialName("observaciones_admin")
    @Json(name = "observaciones_admin")
    val observacionesAdmin: String? = null,

    @SerialName("fecha_solicitud")
    @Json(name = "fecha_solicitud")
    val fechaSolicitud: String? = null,

    @SerialName("usuario_nombre")
    val usuarioJoin: UsuarioJoin? = null,

    @SerialName("carrera_nombre")
    val carreraJoin: CarreraJoin? = null,

    @SerialName("imagenes")
    @Json(name = "imagenes")
    val imagenes: List<ProjectRequestImage> = emptyList()
) {
    val usuarioNombre: String? get() = usuarioJoin?.nombreCompleto
    val carreraNombre: String? get() = carreraJoin?.nombre

    @Serializable
    data class UsuarioJoin(
        @SerialName("nombre_completo") val nombreCompleto: String
    )

    @Serializable
    data class CarreraJoin(
        @SerialName("nombre") val nombre: String
    )
}

@Serializable
data class ProjectRequestInsert(
    @SerialName("usuario_id") val usuarioId: Int,
    @SerialName("titulo") val titulo: String,
    @SerialName("descripcion") val descripcion: String,
    @SerialName("carrera_id") val carreraId: Int,
    @SerialName("curso") val curso: String,
    @SerialName("anio") val anio: Int,
    @SerialName("semestre") val semestre: Int,
    @SerialName("enlaces_documentacion") val enlacesDocumentacion: String? = null, // Default to null
    @SerialName("estado") val estado: String = "pendiente"
)
