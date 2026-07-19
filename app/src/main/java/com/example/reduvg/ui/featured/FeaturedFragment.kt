package com.example.reduvg.ui.featured

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.reduvg.data.repository.ProjectRepository
import com.example.reduvg.databinding.FragmentFeaturedBinding
import com.example.reduvg.ui.feed.ProjectAdapter
import kotlinx.coroutines.launch

class FeaturedFragment : Fragment() {

    private var _binding:
            FragmentFeaturedBinding? = null

    private val binding get() = _binding!!

    private lateinit var adapter:
            ProjectAdapter

    private lateinit var repository:
            ProjectRepository

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        _binding =
            FragmentFeaturedBinding.inflate(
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

        setupRecyclerView()

        loadFeaturedProjects()
    }

    private fun setupRecyclerView() {

        adapter =
            ProjectAdapter(

                onLikeClick = {

                    // Handle like
                },

                onCommentClick = {

                    // Handle comment
                },

                onUserClick = { userId ->

                    Toast.makeText(

                        context,

                        "Abrir perfil usuario $userId",

                        Toast.LENGTH_SHORT

                    ).show()
                }
            )

        binding.rvFeaturedProjects.layoutManager =
            LinearLayoutManager(context)

        binding.rvFeaturedProjects.adapter =
            adapter
    }

    private fun loadFeaturedProjects() {

        lifecycleScope.launch {

            val result =
                repository.getProjects()

            result.onSuccess { projects ->

                val featured =
                    projects.take(5)

                adapter.submitList(
                    featured
                )

            }.onFailure {

                Toast.makeText(

                    context,

                    "Error al cargar destacados",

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