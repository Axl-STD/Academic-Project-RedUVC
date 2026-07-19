package com.example.reduvg.ui.profile

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import coil.load
import coil.transform.CircleCropTransformation
import com.example.reduvg.R
import com.example.reduvg.data.repository.ProjectRepository
import com.example.reduvg.databinding.FragmentProfileBinding
import com.example.reduvg.ui.feed.ProjectAdapter
import kotlinx.coroutines.launch

class OtherUserProfileFragment : Fragment() {

    private var _binding:
            FragmentProfileBinding? = null

    private val binding get() = _binding!!

    private lateinit var repository:
            ProjectRepository

    private lateinit var adapter:
            ProjectAdapter

    private var userId: Int = 0

    override fun onCreate(
        savedInstanceState: Bundle?
    ) {

        super.onCreate(savedInstanceState)

        userId =
            arguments?.getInt("user_id") ?: 0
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

        repository =
            ProjectRepository()

        setupRecycler()

        loadProfile()
    }

    // =========================
    // RECYCLER
    // =========================

    private fun setupRecycler() {

        adapter =
            ProjectAdapter(

                onLikeClick = {

                },

                onCommentClick = {

                },

                onUserClick = { clickedUserId ->

                    val fragment =
                        OtherUserProfileFragment()

                    fragment.arguments =
                        Bundle().apply {

                            putInt(
                                "user_id",
                                clickedUserId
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

        binding.rvUserProjects.layoutManager =
            LinearLayoutManager(context)

        binding.rvUserProjects.adapter =
            adapter
    }

    // =========================
    // LOAD PROFILE
    // =========================

    private fun loadProfile() {

        lifecycleScope.launch {

            repository.getUserProfile(userId)

                .onSuccess { user ->

                    binding.tvProfileName.text =
                        user.nombreCompleto

                    binding.tvProfileRole.text =
                        user.rol

                    binding.tvProfileCareer.text =
                        user.carreraNombre

                    binding.tvProfileDetails.text =
                        getString(

                            R.string.perfil_detalles,

                            user.anioActual ?: 0,

                            user.situacion ?: "N/A"
                        )

                    // =========================
                    // FOTO PERFIL
                    // =========================

                    val imageUrl =

                        if (!user.fotoUrl.isNullOrEmpty()) {

                            user.fotoUrl

                        } else {

                            "https://ui-avatars.com/api/?name=${user.nombreCompleto.replace(" ", "+")}&background=random"
                        }

                    binding.ivProfilePicture.load(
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
                    // HIDE LOGOUT
                    // =========================

                    binding.btnLogout.visibility =
                        View.GONE

                    loadProjects()
                }

                .onFailure {

                    Toast.makeText(

                        context,

                        "Error cargando perfil",

                        Toast.LENGTH_SHORT

                    ).show()
                }
        }
    }

    // =========================
    // LOAD PROJECTS
    // =========================

    private fun loadProjects() {

        lifecycleScope.launch {

            repository.getProjects()

                .onSuccess { projects ->

                    val filtered =
                        projects.filter { project ->

                            val isAuthor =

                                project.autorId == userId

                            val isCollaborator =

                                project.integrantes.any {

                                    it.usuarioId == userId
                                }

                            isAuthor || isCollaborator
                        }

                    adapter.submitList(filtered)
                }

                .onFailure {

                    Toast.makeText(

                        context,

                        "Error cargando proyectos",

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