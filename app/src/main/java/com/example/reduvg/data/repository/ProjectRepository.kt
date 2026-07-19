package com.example.reduvg.data.repository

import android.util.Log
import at.favre.lib.crypto.bcrypt.BCrypt
import com.example.reduvg.data.model.*
import com.example.reduvg.util.SupabaseManager
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.postgrest.query.Order
import io.github.jan.supabase.storage.storage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MultipartBody
import okhttp3.RequestBody

class ProjectRepository {

    // =========================
    // PROJECTS (FEED)
    // =========================

    suspend fun getProjects(
        search: String? = null
    ): Result<List<Project>> = withContext(Dispatchers.IO) {
        try {
            Log.d("PROJECTS_DEBUG", "Cargando proyectos...")
            val result = SupabaseManager.client.from("proyectos").select(
                columns = Columns.raw("""
                    *,
                    autor_nombre:usuarios(nombre_completo),
                    carrera_nombre:carreras(nombre),
                    imagenes:proyecto_imagenes(*),
                    integrantes:proyecto_integrantes(*, usuario:usuarios(nombre_completo)),
                    likes_count:likes(count),
                    comments_count:comentarios(count)
                """.trimIndent())
            ) {
                if (!search.isNullOrBlank()) {
                    filter {
                        ilike("titulo", "%$search%")
                    }
                }
                order("fecha_publicacion", Order.DESCENDING)
            }
            
            val projects = result.decodeList<Project>()
            Log.d("PROJECTS_DEBUG", "Proyectos decodificados: ${projects.size}")
            Result.success(projects)
        } catch (e: Exception) {
            Log.e("PROJECTS_DEBUG", "Error cargando proyectos: ${e.message}", e)
            Result.failure(e)
        }
    }

    // =========================
    // STORAGE
    // =========================

    suspend fun uploadFile(bucket: String, path: String, byteArray: ByteArray): Result<String> = withContext(Dispatchers.IO) {
        try {
            val bucketObj = SupabaseManager.client.storage.from(bucket)
            bucketObj.upload(path, byteArray) {
                upsert = true
            }
            val url = bucketObj.publicUrl(path)
            Log.d("STORAGE_DEBUG", "Archivo subido a $bucket: $url")
            Result.success(url)
        } catch (e: Exception) {
            Log.e("STORAGE_DEBUG", "Error subiendo archivo a $bucket: ${e.message}", e)
            Result.failure(e)
        }
    }

    // =========================
    // REQUESTS (SOLICITUDES)
    // =========================

    suspend fun createProjectRequest(
        request: ProjectRequestInsert,
        integrantes: List<ProjectIntegrante>,
        imagenes: List<ProjectRequestImage>
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            // 1. Insertar la solicitud base usando el DTO serializable
            val insertedRequest = SupabaseManager.client.from("solicitudes_proyecto")
                .insert(request) {
                    select()
                }.decodeSingle<ProjectRequest>()

            val requestId = insertedRequest.id ?: throw Exception("Error al obtener ID de solicitud")

            // 2. Insertar integrantes relacionados
            if (integrantes.isNotEmpty()) {
                val integrantesData = integrantes.map {
                    mapOf(
                        "solicitud_id" to requestId,
                        "usuario_id" to it.usuarioId,
                        "nombre_externo" to it.nombreExterno,
                        "foto_url" to it.fotoUrl,
                        "es_autor_principal" to (it.esAutorPrincipal ?: false)
                    )
                }
                SupabaseManager.client.from("solicitud_integrantes").insert(integrantesData)
            }

            // 3. Insertar URLs de imágenes
            if (imagenes.isNotEmpty()) {
                val imagenesData = imagenes.map {
                    mapOf(
                        "solicitud_id" to requestId,
                        "imagen_url" to it.imagenUrl,
                        "orden" to it.orden
                    )
                }
                SupabaseManager.client.from("solicitud_imagenes").insert(imagenesData)
            }

            Result.success(Unit)
        } catch (e: Exception) {
            Log.e("REQUEST_DEBUG", "Error creando solicitud: ${e.message}", e)
            Result.failure(e)
        }
    }

    suspend fun getProjectRequests(): Result<List<ProjectRequest>> = withContext(Dispatchers.IO) {
        try {
            val result = SupabaseManager.client.from("solicitudes_proyecto")
                .select(
                    columns = Columns.raw("""
                        *,
                        usuario_nombre:usuarios(nombre_completo),
                        carrera_nombre:carreras(nombre),
                        imagenes:solicitud_imagenes(*)
                    """.trimIndent())
                ) {
                    filter {
                        eq("estado", "pendiente")
                    }
                }
            
            Log.d("REQUESTS_DEBUG", "Solicitudes recibidas: ${result.data}")
            val requests = result.decodeList<ProjectRequest>()
            Result.success(requests)
        } catch (e: Exception) {
            Log.e("REQUESTS_DEBUG", "Error cargando solicitudes: ${e.message}", e)
            Result.failure(e)
        }
    }

    suspend fun approveProjectRequest(solicitudId: Int): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            // 1. Obtener los datos completos de la solicitud
            val solicitud = SupabaseManager.client.from("solicitudes_proyecto")
                .select { filter { eq("id", solicitudId) } }
                .decodeSingle<ProjectRequest>()

            // 2. Insertar en la tabla 'proyectos' (mapeo manual)
            val nuevoProyectoData = mapOf(
                "titulo" to solicitud.titulo,
                "descripcion" to solicitud.descripcion,
                "autor_id" to solicitud.usuarioId,
                "carrera_id" to solicitud.carreraId,
                "anio" to solicitud.anio,
                "semestre" to solicitud.semestre,
                "curso" to solicitud.curso,
                "enlaces_documentacion" to solicitud.enlacesDocumentacion,
                "situacion" to "activo"
            )
            
            val insertedProject = SupabaseManager.client.from("proyectos")
                .insert(nuevoProyectoData) { select() }
                .decodeSingle<Project>()
            
            val projectId = insertedProject.id ?: throw Exception("Error al crear proyecto")

            // 3. Mover integrantes
            val integrantes = SupabaseManager.client.from("solicitud_integrantes")
                .select { filter { eq("solicitud_id", solicitudId) } }
                .decodeList<ProjectIntegrante>()
            
            if (integrantes.isNotEmpty()) {
                val proyectoIntegrantes = integrantes.map {
                    mapOf(
                        "proyecto_id" to projectId,
                        "usuario_id" to it.usuarioId,
                        "nombre_externo" to it.nombreExterno,
                        "foto_url" to it.fotoUrl,
                        "es_autor_principal" to (it.esAutorPrincipal ?: false)
                    )
                }
                SupabaseManager.client.from("proyecto_integrantes").insert(proyectoIntegrantes)
            }

            // 4. Mover imágenes
            val imagenes = SupabaseManager.client.from("solicitud_imagenes")
                .select { filter { eq("solicitud_id", solicitudId) } }
                .decodeList<ProjectRequestImage>()
            
            if (imagenes.isNotEmpty()) {
                val proyectoImagenes = imagenes.map {
                    mapOf(
                        "proyecto_id" to projectId,
                        "imagen_url" to it.imagenUrl,
                        "orden" to it.orden
                    )
                }
                SupabaseManager.client.from("proyecto_imagenes").insert(proyectoImagenes)
            }

            // 5. Actualizar estado de la solicitud
            SupabaseManager.client.from("solicitudes_proyecto").update(
                mapOf("estado" to "aprobado")
            ) { filter { eq("id", solicitudId) } }

            Result.success(Unit)
        } catch (e: Exception) {
            Log.e("APPROVE_DEBUG", "Error aprobando solicitud: ${e.message}", e)
            Result.failure(e)
        }
    }

    suspend fun login(credentials: Map<String, String>): Result<User> = withContext(Dispatchers.IO) {
        try {
            val correo = credentials["correo"] ?: ""
            val password = credentials["password"] ?: ""
            
            Log.d("LOGIN_DEBUG", "Intentando login para: $correo")

            // 1. Intentar obtener el usuario solo por correo para ver si existe
            val user = SupabaseManager.client.from("usuarios")
                .select(
                    columns = Columns.raw("""
                        *,
                        carrera_nombre:carreras(nombre)
                    """.trimIndent())
                ) {
                    filter {
                        eq("correo", correo)
                    }
                }.decodeSingleOrNull<User>()

            if (user == null) {
                Log.e("LOGIN_DEBUG", "Usuario no encontrado: $correo")
                return@withContext Result.failure(Exception("El usuario no existe"))
            }

            Log.d("LOGIN_DEBUG", "Usuario encontrado. Hash en DB: ${user.passwordHash}")

            // 2. Comparación usando BCrypt
            val passwordMatched = if (user.passwordHash?.startsWith("$") == true) {
                // Si parece un hash de BCrypt, verificarlo
                val verifyResult = BCrypt.verifyer().verify(password.toCharArray(), user.passwordHash)
                verifyResult.verified
            } else {
                // Si no es un hash (texto plano), comparar directamente
                user.passwordHash == password
            }

            if (passwordMatched) {
                Log.d("LOGIN_DEBUG", "Login exitoso")
                Result.success(user)
            } else {
                Log.e("LOGIN_DEBUG", "Contraseña incorrecta")
                Result.failure(Exception("Contraseña incorrecta"))
            }
        } catch (e: Exception) {
            Log.e("LOGIN_DEBUG", "Error de conexión o consulta: ${e.message}", e)
            Result.failure(e)
        }
    }

    suspend fun getUserProfile(userId: Int): Result<User> = withContext(Dispatchers.IO) {
        try {
            val user = SupabaseManager.client.from("usuarios")
                .select(
                    columns = Columns.raw("""
                        *,
                        carrera_nombre:carreras(nombre)
                    """.trimIndent())
                ) {
                    filter {
                        eq("id", userId)
                    }
                }.decodeSingle<User>()
            Result.success(user)
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }

    suspend fun getUsers(): Result<List<UserSimple>> = withContext(Dispatchers.IO) {
        try {
            val users = SupabaseManager.client.from("usuarios")
                .select(columns = Columns.list("id", "nombre_completo"))
                .decodeList<UserSimple>()
            Result.success(users)
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }

    suspend fun getCarreras(): Result<List<Carrera>> = withContext(Dispatchers.IO) {
        try {
            val carreras = SupabaseManager.client.from("carreras")
                .select()
                .decodeList<Carrera>()
            Result.success(carreras)
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }

    suspend fun uploadProfileImage(
        byteArray: ByteArray,
        userId: Int
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val fileName = "profile_$userId.jpg"
            val bucketObj = SupabaseManager.client.storage.from("avatars")
            
            // 1. Subir el archivo al Storage
            bucketObj.upload(fileName, byteArray) {
                upsert = true
            }
            
            // 2. Obtener la URL pública
            val publicUrl = bucketObj.publicUrl(fileName)
            
            // 3. Actualizar el campo foto_url en la tabla usuarios
            SupabaseManager.client.from("usuarios").update(
                mapOf("foto_url" to publicUrl)
            ) {
                filter {
                    eq("id", userId)
                }
            }
            
            Result.success(publicUrl)
        } catch (e: Exception) {
            Log.e("UPLOAD_DEBUG", "Error subiendo foto de perfil: ${e.message}", e)
            Result.failure(e)
        }
    }

    // Keep the old one for compatibility while we update UI
    @Deprecated("Use the one with ByteArray and Int")
    suspend fun uploadProfileImage(
        image: MultipartBody.Part,
        usuarioId: RequestBody
    ): Result<UploadResponse> = Result.failure(Exception("Actualice el fragmento para usar la nueva versión de uploadProfileImage"))

    // =========================
    // INTERACTIONS (SUPABASE)
    // =========================

    suspend fun toggleLike(userId: Int, projectId: Int): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val table = SupabaseManager.client.from("likes")
            val existing = table.select {
                filter {
                    eq("usuario_id", userId)
                    eq("proyecto_id", projectId)
                }
            }.decodeSingleOrNull<Like>()

            if (existing != null) {
                table.delete {
                    filter {
                        eq("usuario_id", userId)
                        eq("proyecto_id", projectId)
                    }
                }
            } else {
                table.insert(mapOf(
                    "usuario_id" to userId,
                    "proyecto_id" to projectId
                ))
            }
            Result.success(Unit)
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }

    suspend fun getProjectComments(projectId: Int): Result<List<Comment>> = withContext(Dispatchers.IO) {
        try {
            val comments = SupabaseManager.client.from("comentarios")
                .select(
                    columns = Columns.raw("""
                        *,
                        usuario_nombre:usuarios(nombre_completo)
                    """.trimIndent())
                ) {
                    filter {
                        eq("proyecto_id", projectId)
                    }
                    order("fecha_publicacion", Order.DESCENDING)
                }.decodeList<Comment>()
            Result.success(comments)
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }

    suspend fun addComment(comment: Comment): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            SupabaseManager.client.from("comentarios").insert(mapOf(
                "proyecto_id" to comment.proyectoId,
                "usuario_id" to comment.usuarioId,
                "contenido" to comment.contenido
            ))
            Result.success(Unit)
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }

    suspend fun getProjectRevisions(projectId: Int): Result<List<Revision>> = withContext(Dispatchers.IO) {
        try {
            val revisions = SupabaseManager.client.from("revisiones")
                .select() {
                    filter {
                        eq("proyecto_id", projectId)
                    }
                }.decodeList<Revision>()
            Result.success(revisions)
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }
}
