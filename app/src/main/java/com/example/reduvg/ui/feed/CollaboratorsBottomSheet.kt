package com.example.reduvg.ui.feed

import android.app.Dialog
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.reduvg.data.model.ProjectIntegrante
import com.example.reduvg.databinding.BottomSheetCollaboratorsBinding
import com.example.reduvg.ui.profile.OtherUserProfileFragment
import com.google.android.material.bottomsheet.BottomSheetDialogFragment


class CollaboratorsBottomSheet(

    private val integrantes: List<ProjectIntegrante>

) : BottomSheetDialogFragment() {

    private var _binding:
            BottomSheetCollaboratorsBinding? = null

    private val binding get() = _binding!!

    override fun onCreateDialog(
        savedInstanceState: Bundle?
    ): Dialog {

        _binding =
            BottomSheetCollaboratorsBinding.inflate(
                LayoutInflater.from(context)
            )

        val dialog =
            super.onCreateDialog(savedInstanceState)

        dialog.setContentView(binding.root)

        setupRecycler()

        return dialog
    }

    private fun setupRecycler() {

        val adapter =
            CollaboratorAdapter(

                integrantes

            ) { integrante ->

                integrante.usuarioId?.let { userId ->

                    val fragment =
                        OtherUserProfileFragment()

                    fragment.arguments =
                        Bundle().apply {

                            putInt(
                                "user_id",
                                userId
                            )
                        }

                    dismiss()

                    (activity as androidx.fragment.app.FragmentActivity)
                        .supportFragmentManager
                        .beginTransaction()

                        .replace(
                            com.example.reduvg.R.id.nav_host_fragment,
                            fragment
                        )

                        .addToBackStack(null)

                        .commit()
                }
            }

        binding.rvCollaborators.layoutManager =
            LinearLayoutManager(context)

        binding.rvCollaborators.adapter =
            adapter
    }

    override fun onDestroyView() {

        super.onDestroyView()

        _binding = null
    }
}