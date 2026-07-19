package com.example.reduvg.ui.request

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.reduvg.data.repository.ProjectRepository
import com.example.reduvg.databinding.FragmentAdminRequestsBinding
import kotlinx.coroutines.launch

class AdminRequestsFragment : Fragment() {

    private var _binding:
            FragmentAdminRequestsBinding? = null

    private val binding get() = _binding!!

    private lateinit var repository:
            ProjectRepository

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        _binding =
            FragmentAdminRequestsBinding.inflate(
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

        binding.rvRequests.layoutManager =
            LinearLayoutManager(context)

        loadRequests()
    }

    private fun loadRequests() {

        lifecycleScope.launch {

            val result =
                repository.getProjectRequests()

            result.onSuccess { requests ->

                binding.rvRequests.adapter =
                    RequestAdapter(
                        requests
                    ) { request ->

                        lifecycleScope.launch {

                            val result =
                                repository.approveProjectRequest(
                                    request.id ?: 0
                                )

                            result.onSuccess {

                                Toast.makeText(
                                    context,
                                    "Solicitud aprobada",
                                    Toast.LENGTH_SHORT
                                ).show()

                                loadRequests()

                            }.onFailure {

                                Toast.makeText(
                                    context,
                                    "Error aprobando solicitud",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                    }

            }.onFailure {

                Toast.makeText(
                    context,
                    "Error cargando solicitudes",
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