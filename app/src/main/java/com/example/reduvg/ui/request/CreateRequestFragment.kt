package com.example.reduvg.ui.request

import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.reduvg.data.model.ProjectRequest
import com.example.reduvg.data.model.ProjectRequestInsert
import com.example.reduvg.data.model.ProjectRequestImage
import com.example.reduvg.data.model.ProjectIntegrante
import com.example.reduvg.data.repository.ProjectRepository
import com.example.reduvg.databinding.FragmentCreateRequestBinding
import kotlinx.coroutines.launch
import java.io.File
import android.widget.ArrayAdapter
import com.example.reduvg.data.model.Carrera
import com.example.reduvg.data.model.UserSimple
import com.example.reduvg.util.SessionManager
import java.util.Calendar

class CreateRequestFragment : Fragment() {

    private var _binding: FragmentCreateRequestBinding? = null
    private val binding get() = _binding!!
    private lateinit var repository: ProjectRepository
    private val usuariosSeleccionados = mutableListOf<Int>()
    private var usuarios = emptyList<UserSimple>()
    private val selectedImages = mutableListOf<Uri>()
    
    private var carrerasList = emptyList<Carrera>()
    private var selectedCarreraId: Int? = null

    private val imagePicker = registerForActivityResult(
        ActivityResultContracts.GetMultipleContents()
    ) { uris ->
        if (uris.isNotEmpty()) {
            selectedImages.clear()
            selectedImages.addAll(uris)
            binding.ivPreview.setImageURI(uris.first())
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCreateRequestBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        repository = ProjectRepository()
        
        setupDropdowns()
        loadInitialData()

        binding.btnSelectImage.setOnClickListener { imagePicker.launch("image/*") }
        binding.btnSubmitRequest.setOnClickListener { submitRequest() }
    }

    private fun setupDropdowns() {
        // Años: 1996 al actual
        val currentYear = Calendar.getInstance().get(Calendar.YEAR)
        val years = (currentYear downTo 1996).map { it.toString() }
        val yearsAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, years)
        binding.actYear.setAdapter(yearsAdapter)
        binding.actYear.setText(currentYear.toString(), false)

        // Semestres: 1 y 2
        val semesters = listOf("1", "2")
        val semestersAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, semesters)
        binding.actSemester.setAdapter(semestersAdapter)
        binding.actSemester.setText("1", false)
    }

    private fun loadInitialData() {
        lifecycleScope.launch {
            // Cargar Usuarios para relacionados
            repository.getUsers().onSuccess { users ->
                usuarios = users
                val nombres = users.map { it.nombreCompleto }
                val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, nombres)
                binding.actUsuariosRelacionados.setAdapter(adapter)
                binding.actUsuariosRelacionados.setOnItemClickListener { _, _, position, _ ->
                    val usuario = usuarios[position]
                    if (!usuariosSeleccionados.contains(usuario.id)) {
                        usuariosSeleccionados.add(usuario.id)
                        Toast.makeText(context, "Agregado: ${usuario.nombreCompleto}", Toast.LENGTH_SHORT).show()
                    }
                    binding.actUsuariosRelacionados.setText("")
                }
            }

            // Cargar Carreras
            repository.getCarreras().onSuccess { carreras ->
                carrerasList = carreras
                val nombres = carreras.map { it.nombre }
                val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, nombres)
                binding.actCarrera.setAdapter(adapter)
                
                // Pre-seleccionar carrera del usuario actual si existe
                val user = SessionManager(requireContext()).getUser()
                user?.carreraId?.let { userCarreraId ->
                    val userCarrera = carreras.find { it.id == userCarreraId }
                    userCarrera?.let {
                        binding.actCarrera.setText(it.nombre, false)
                        selectedCarreraId = it.id
                    }
                }

                binding.actCarrera.setOnItemClickListener { _, _, position, _ ->
                    // Find the carrera object by the selected name to get correct ID
                    val selectedName = binding.actCarrera.text.toString()
                    val carrera = carrerasList.find { it.nombre == selectedName }
                    selectedCarreraId = carrera?.id
                }
            }
        }
    }

    private fun submitRequest() {
        val sessionManager = SessionManager(requireContext())
        val currentUser = sessionManager.getUser()

        val title = binding.etTitle.text.toString().trim()
        val description = binding.etDescription.text.toString().trim()
        val course = binding.etCourse.text.toString().trim()
        val year = binding.actYear.text.toString().toIntOrNull() ?: 0
        val semester = binding.actSemester.text.toString().toIntOrNull() ?: 0
        val documentation = binding.etDocumentation.text.toString().trim()
        
        if (title.isEmpty() || description.isEmpty() || selectedCarreraId == null) {
            Toast.makeText(context, "Por favor complete los campos obligatorios", Toast.LENGTH_SHORT).show()
            return
        }

        val integrantesExternosStr = binding.etIntegrantes.text.toString()
            .split(",").map { it.trim() }.filter { it.isNotEmpty() }

        if (selectedImages.isEmpty()) {
            Toast.makeText(context, "Selecciona al menos una imagen", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            try {
                val uploadedImages = mutableListOf<ProjectRequestImage>()

                // 1. Subir imágenes a Supabase Storage
                selectedImages.forEachIndexed { index, uri ->
                    val inputStream = requireContext().contentResolver.openInputStream(uri)
                    val bytes = inputStream?.readBytes() ?: return@forEachIndexed
                    
                    val fileName = "request_${System.currentTimeMillis()}_$index.jpg"
                    val uploadResult = repository.uploadFile("solicitudes", fileName, bytes)
                    
                    val publicUrl = uploadResult.getOrNull() ?: ""
                    uploadedImages.add(ProjectRequestImage(imagenUrl = publicUrl, orden = index + 1))
                }

                // 2. Preparar integrantes (Relacionados + Externos)
                val totalIntegrantes = mutableListOf<ProjectIntegrante>()
                
                // Agregar al autor
                totalIntegrantes.add(ProjectIntegrante(
                    usuarioId = currentUser?.id,
                    esAutorPrincipal = true
                ))

                // Agregar usuarios relacionados (del sistema)
                usuariosSeleccionados.forEach { id ->
                    totalIntegrantes.add(ProjectIntegrante(
                        usuarioId = id,
                        esAutorPrincipal = false
                    ))
                }

                // Agregar integrantes externos
                integrantesExternosStr.forEach { nombre ->
                    totalIntegrantes.add(ProjectIntegrante(
                        nombreExterno = nombre,
                        esAutorPrincipal = false
                    ))
                }

                // 3. Crear solicitud en Supabase usando el DTO de inserción
                val request = ProjectRequestInsert(
                    usuarioId = currentUser?.id ?: 0,
                    titulo = title,
                    descripcion = description,
                    carreraId = selectedCarreraId ?: 0,
                    curso = course,
                    anio = year,
                    semestre = semester,
                    enlacesDocumentacion = if (documentation.isEmpty()) null else documentation
                )

                val result = repository.createProjectRequest(request, totalIntegrantes, uploadedImages)

                result.onSuccess {
                    Toast.makeText(context, "Solicitud enviada con éxito", Toast.LENGTH_SHORT).show()
                    parentFragmentManager.popBackStack()
                }.onFailure {
                    Toast.makeText(context, "Error: ${it.message}", Toast.LENGTH_LONG).show()
                }

            } catch (e: Exception) {
                Toast.makeText(context, "Error en el proceso: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
