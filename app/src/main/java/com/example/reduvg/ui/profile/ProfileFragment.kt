package com.example.reduvg.ui.profile

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import coil.load
import coil.transform.CircleCropTransformation
import com.example.reduvg.LoginActivity
import com.example.reduvg.R
import com.example.reduvg.data.model.User
import com.example.reduvg.data.repository.ProjectRepository
import com.example.reduvg.databinding.FragmentProfileBinding
import com.example.reduvg.ui.feed.ProjectAdapter
import com.example.reduvg.util.SessionManager
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File

class ProfileFragment : Fragment() {

    private var _binding:
            FragmentProfileBinding? = null

    private val binding get() = _binding!!

    private val repository by lazy {
        ProjectRepository()
    }

    private lateinit var projectAdapter:
            ProjectAdapter

    private lateinit var sessionManager:
            SessionManager

    // =========================
    // IMAGE PICKER
    // =========================

    private val imagePicker =
        registerForActivityResult(

            ActivityResultContracts.GetContent()

        ) { uri ->

            uri?.let {

                uploadProfileImage(it)
            }
        }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        _binding =
            FragmentProfileBinding.inflate(
                inflater,
                container,
                false
            )

        return binding.root
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {

        super.onViewCreated(
            view,
            savedInstanceState
        )

        sessionManager =
            SessionManager(
                requireContext()
            )

        setupRecyclerView()

        loadUserProfile()
    }

    // =========================
    // RECYCLER
    // =========================

    private fun setupRecyclerView() {

        val currentUser =
            sessionManager.getUser()

        projectAdapter =
            ProjectAdapter(

                onLikeClick = { project ->

                    lifecycleScope.launch {

                        val projectId =
                            project.id ?: 0

                        currentUser?.id?.let { userId ->

                            repository.toggleLike(
                                userId,
                                projectId
                            )
                        }
                    }
                },

                onCommentClick = {

                },

                onUserClick = { userId ->

                    val fragment =
                        OtherUserProfileFragment()

                    fragment.arguments =
                        Bundle().apply {

                            putInt(
                                "user_id",
                                userId
                            )
                        }

                    parentFragmentManager
                        .beginTransaction()

                        .replace(
                            com.example.reduvg.R.id.nav_host_fragment,
                            fragment
                        )

                        .addToBackStack(null)

                        .commit()
                }
            )

        binding.rvUserProjects.apply {

            layoutManager =
                LinearLayoutManager(context)

            adapter =
                projectAdapter
        }
    }

    // =========================
    // LOAD PROFILE
    // =========================

    private fun loadUserProfile() {

        val currentUser =
            sessionManager.getUser()
                ?: return

        lifecycleScope.launch {

            repository.getUserProfile(
                currentUser.id
            )

                .onSuccess { user ->

                    displayUser(user)

                    loadUserProjects(
                        user.id
                    )
                }

                .onFailure {

                    Toast.makeText(

                        context,

                        "Error al cargar perfil",

                        Toast.LENGTH_SHORT

                    ).show()
                }
        }
    }

    // =========================
    // LOAD PROJECTS
    // =========================

    private fun loadUserProjects(
        userId: Int
    ) {

        lifecycleScope.launch {

            repository.getProjects()

                .onSuccess { projects ->

                    val userProjects =
                        projects.filter { project ->

                            val isAuthor =

                                project.autorId == userId

                            val isCollaborator =

                                project.integrantes.any {

                                    it.usuarioId == userId
                                }

                            isAuthor || isCollaborator
                        }

                    projectAdapter.submitList(
                        userProjects
                    )
                }
        }
    }

    // =========================
    // DISPLAY USER
    // =========================

    private fun displayUser(
        user: User
    ) {

        binding.apply {

            tvProfileName.text =
                user.nombreCompleto

            tvProfileRole.text =
                user.rol

            tvProfileCareer.text =
                user.carreraNombre
                    ?: "Carrera no disponible"

            tvProfileDetails.text =
                getString(

                    R.string.perfil_detalles,

                    user.anioActual ?: 0,

                    user.situacion ?: "N/A"
                )

            val imageUrl =

                if (!user.fotoUrl.isNullOrEmpty()) {

                    user.fotoUrl

                } else {

                    "https://ui-avatars.com/api/?name=${user.nombreCompleto.replace(" ", "+")}&background=random"
                }

            ivProfilePicture.load(
                imageUrl
            ) {

                crossfade(true)

                placeholder(
                    R.drawable.ic_launcher_foreground
                )

                error(
                    R.drawable.ic_launcher_foreground
                )

                transformations(
                    CircleCropTransformation()
                )
            }

            // =========================
            // CHANGE PROFILE IMAGE
            // =========================

            ivProfilePicture.setOnClickListener {

                imagePicker.launch("image/*")
            }

            // =========================
            // LOGOUT
            // =========================

            btnLogout.setOnClickListener {

                sessionManager.logout()

                val intent = Intent(

                    requireContext(),

                    LoginActivity::class.java
                )

                intent.flags =

                    Intent.FLAG_ACTIVITY_NEW_TASK or

                            Intent.FLAG_ACTIVITY_CLEAR_TASK

                startActivity(intent)
            }
        }
    }

    // =========================
    // UPLOAD PROFILE IMAGE
    // =========================

    private fun uploadProfileImage(
        uri: Uri
    ) {

        lifecycleScope.launch {

            try {

                val currentUser =
                    sessionManager.getUser()
                        ?: return@launch

                val inputStream =
                    requireContext()
                        .contentResolver
                        .openInputStream(uri)

                val bytes = inputStream?.readBytes() ?: return@launch

                val result =
                    repository.uploadProfileImage(
                        bytes,
                        currentUser.id
                    )

                result.onSuccess { newUrl ->

                    Toast.makeText(
                        context,
                        "Foto actualizada",
                        Toast.LENGTH_SHORT
                    ).show()

                    loadUserProfile()

                }.onFailure { error ->
                    
                    Toast.makeText(
                        context,
                        "Error subiendo foto: ${error.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                }

            } catch (e: Exception) {

                Toast.makeText(

                    context,

                    "Error seleccionando imagen",

                    Toast.LENGTH_SHORT

                ).show()
            }
        }
    }

    override fun onDestroyView() {

        super.onDestroyView()

        _binding = null
    }
}