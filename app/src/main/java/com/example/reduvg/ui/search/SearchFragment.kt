package com.example.reduvg.ui.search

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.reduvg.data.repository.ProjectRepository
import com.example.reduvg.databinding.FragmentSearchBinding
import com.example.reduvg.ui.feed.ProjectAdapter
import kotlinx.coroutines.launch

class SearchFragment : Fragment() {

    private var _binding:
            FragmentSearchBinding? = null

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
            FragmentSearchBinding.inflate(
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

        setupSearch()

        loadProjects()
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

        binding.rvSearchResults.layoutManager =
            LinearLayoutManager(context)

        binding.rvSearchResults.adapter =
            adapter
    }

    private fun setupSearch() {

        binding.etSearch
            .addTextChangedListener { text ->

                searchProjects(
                    text.toString()
                )
            }

        binding.cgFilters
            .setOnCheckedStateChangeListener { _, _ ->

                searchProjects(
                    binding.etSearch.text.toString()
                )
            }
    }

    private fun loadProjects() {

        lifecycleScope.launch {

            val result =
                repository.getProjects()

            result.onSuccess { projects ->

                adapter.submitList(
                    projects
                )

            }.onFailure {

                Toast.makeText(

                    context,

                    "Error al cargar proyectos",

                    Toast.LENGTH_SHORT

                ).show()
            }
        }
    }

    private fun searchProjects(
        query: String
    ) {

        lifecycleScope.launch {

            val result =
                repository.getProjects(query)

            result.onSuccess { projects ->

                adapter.submitList(
                    projects
                )

            }.onFailure {

                Toast.makeText(

                    context,

                    "Error en búsqueda",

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