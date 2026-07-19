package com.example.reduvg.data.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
@JsonClass(generateAdapter = true)
data class Project(

    @SerialName("id")
    @Json(name = "id")
    val id: Int?,

    @SerialName("titulo")
    @Json(name = "titulo")
    val titulo: String?,

    @SerialName("descripcion")
    @Json(name = "descripcion")
    val descripcion: String?,

    @SerialName("autor_id")
    @Json(name = "autor_id")
    val autorId: Int?,

    @SerialName("carrera_id")
    @Json(name = "carrera_id")
    val carreraId: Int?,

    @SerialName("anio")
    @Json(name = "anio")
    val anio: Int?,

    @SerialName("semestre")
    @Json(name = "semestre")
    val semestre: Int?,

    @SerialName("curso")
    @Json(name = "curso")
    val curso: String?,

    @SerialName("enlaces_documentacion")
    @Json(name = "enlaces_documentacion")
    val enlacesDocumentacion: String?,

    @SerialName("fecha_publicacion")
    @Json(name = "fecha_publicacion")
    val fechaPublicacion: String?,

    @SerialName("situacion")
    @Json(name = "situacion")
    val situacion: String?,

    @SerialName("autor_nombre")
    val autorJoin: AutorJoin? = null,

    @SerialName("carrera_nombre")
    val carreraJoin: CarreraJoin? = null,

    @SerialName("likes_count")
    val likesCountJoin: List<CountJoin>? = null,

    @SerialName("imagenes")
    @Json(name = "imagenes")
    val imagenes: List<ProjectImage>? = emptyList(),

    @SerialName("liked_by_user")
    @Json(name = "liked_by_user")
    var likedByUser: Boolean? = false,

    @SerialName("comments_count")
    val commentsCountJoin: List<CountJoin>? = null,

    @SerialName("integrantes")
    @Json(name = "integrantes")
    val integrantes:
    List<ProjectIntegrante> = emptyList()
) {
    val autorNombre: String? get() = autorJoin?.nombreCompleto
    val carreraNombre: String? get() = carreraJoin?.nombre
    
    var likesCount: Int?
        get() = likesCountJoin?.firstOrNull()?.count ?: 0
        set(value) { /* Para compatibilidad si se edita en UI */ }

    var commentsCount: Int?
        get() = commentsCountJoin?.firstOrNull()?.count ?: 0
        set(value) { /* Para compatibilidad si se edita en UI */ }

    @Serializable
    data class AutorJoin(
        @SerialName("nombre_completo") val nombreCompleto: String
    )

    @Serializable
    data class CarreraJoin(
        @SerialName("nombre") val nombre: String
    )

    @Serializable
    data class CountJoin(
        @SerialName("count") val count: Int
    )
}
