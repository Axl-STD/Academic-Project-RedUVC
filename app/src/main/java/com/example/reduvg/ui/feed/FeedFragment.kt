package com.example.reduvg.ui.feed

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.reduvg.R
import com.example.reduvg.data.repository.ProjectRepository
import com.example.reduvg.databinding.FragmentFeedBinding
import com.example.reduvg.ui.request.AdminRequestsFragment
import com.example.reduvg.ui.request.CreateRequestFragment
import com.example.reduvg.util.SessionManager
import kotlinx.coroutines.launch

class FeedFragment : Fragment() {

    private var _binding:
            FragmentFeedBinding? = null

    private val binding get() = _binding!!

    private lateinit var adapter:
            ProjectAdapter

    private lateinit var repository:
            ProjectRepository

    private lateinit var sessionManager:
            SessionManager

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        _binding =
            FragmentFeedBinding.inflate(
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

        val currentUser =
            sessionManager.getUser()

        val canApprove =
            currentUser?.rol in listOf("administrador", "docente", "director")

        if (canApprove) {

            binding.btnCreateRequest
                .setImageResource(
                    android.R.drawable.ic_menu_agenda
                )

            binding.btnCreateRequest
                .setOnClickListener {

                    parentFragmentManager
                        .beginTransaction()

                        .replace(
                            R.id.nav_host_fragment,
                            AdminRequestsFragment()
                        )

                        .addToBackStack(null)

                        .commit()
                }

        } else {

            binding.btnCreateRequest
                .setImageResource(
                    android.R.drawable.ic_input_add
                )

            binding.btnCreateRequest
                .setOnClickListener {

                    parentFragmentManager
                        .beginTransaction()

                        .replace(
                            R.id.nav_host_fragment,
                            CreateRequestFragment()
                        )

                        .addToBackStack(null)

                        .commit()
                }
        }

        repository =
            ProjectRepository()

        setupRecyclerView()

        loadProjects()
    }

    private fun setupRecyclerView() {

        val currentUser =
            sessionManager.getUser()

        adapter =
            ProjectAdapter(

                onLikeClick = { project ->

                    lifecycleScope.launch {

                        val projectId =
                            project.id ?: 0

                        val userId =
                            currentUser?.id ?: 1

                        val result =
                            repository.toggleLike(
                                userId,
                                projectId
                            )

                        result.onSuccess {

                            val liked =
                                project.likedByUser == true

                            if (liked) {

                                project.likesCount =
                                    (project.likesCount ?: 1) - 1

                            } else {

                                project.likesCount =
                                    (project.likesCount ?: 0) + 1
                            }

                            project.likedByUser =
                                !liked

                            adapter.notifyDataSetChanged()

                        }.onFailure {

                            Toast.makeText(

                                context,

                                "Error al dar like",

                                Toast.LENGTH_SHORT

                            ).show()
                        }
                    }
                },

                onCommentClick = { project ->

                    val projectIdVal =
                        project.id ?: 0

                    val dialog =
                        CommentDialogFragment(

                            projectIdVal,

                            project.commentsCount ?: 0

                        ) { newComment ->

                            lifecycleScope.launch {

                                val result =
                                    repository.addComment(
                                        newComment
                                    )

                                result.onSuccess {

                                    project.commentsCount =
                                        (project.commentsCount ?: 0) + 1

                                    adapter.notifyDataSetChanged()

                                    Toast.makeText(

                                        context,

                                        "Comentario publicado",

                                        Toast.LENGTH_SHORT

                                    ).show()

                                }.onFailure {

                                    Toast.makeText(

                                        context,

                                        "Error al publicar comentario",

                                        Toast.LENGTH_SHORT

                                    ).show()
                                }
                            }
                        }

                    dialog.show(

                        childFragmentManager,

                        CommentDialogFragment.TAG
                    )
                },

                onUserClick = { userId ->

                    Toast.makeText(

                        context,

                        "Abrir perfil usuario $userId",

                        Toast.LENGTH_SHORT

                    ).show()
                }
            )

        binding.rvProjects.layoutManager =
            LinearLayoutManager(context)

        binding.rvProjects.adapter =
            adapter
    }

    private fun loadProjects() {

        lifecycleScope.launch {

            val result =
                repository.getProjects()

            result.onSuccess { projects ->

                adapter.submitList(projects)

            }.onFailure {

                Toast.makeText(

                    context,

                    "Error al cargar proyectos",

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