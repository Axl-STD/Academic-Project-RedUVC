package com.example.reduvg.ui.feed

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.reduvg.data.model.Comment
import com.example.reduvg.data.repository.ProjectRepository
import com.example.reduvg.databinding.DialogAddCommentBinding
import com.example.reduvg.util.ProfanityFilter
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import kotlinx.coroutines.launch
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog

class CommentDialogFragment(
    private val projectId: Int,
    private val currentCommentCount: Int,
    private val onCommentAdded: (Comment) -> Unit
) : BottomSheetDialogFragment() {

    private var _binding: DialogAddCommentBinding? = null

    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        _binding =
            DialogAddCommentBinding.inflate(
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

        binding.rvComments.layoutManager =
            LinearLayoutManager(context)

        loadComments()

        binding.btnSubmit.setOnClickListener {

            val commentText =
                binding.etComment.text
                    .toString()
                    .trim()

            if (commentText.isEmpty()) {

                Toast.makeText(
                    context,
                    "El comentario no puede estar vacío",
                    Toast.LENGTH_SHORT
                ).show()

                return@setOnClickListener
            }

            if (currentCommentCount >= 3) {

                Toast.makeText(
                    context,
                    "Máximo 3 comentarios permitidos por proyecto",
                    Toast.LENGTH_SHORT
                ).show()

                return@setOnClickListener
            }

            if (ProfanityFilter.hasProfanity(commentText)) {

                Toast.makeText(
                    context,
                    "El comentario contiene lenguaje inapropiado",
                    Toast.LENGTH_SHORT
                ).show()

                return@setOnClickListener
            }

            val newComment = Comment(

                id = 0,

                proyectoId =
                    projectId,

                usuarioId = 1,

                contenido = commentText,

                fechaPublicacion = "",

                moderado = true,

                usuarioJoin = null,

                fotoUrl = null
            )

            onCommentAdded(newComment)

            dismiss()
        }
    }
    override fun onStart() {

        super.onStart()

        val dialog =
            dialog as BottomSheetDialog

        val bottomSheet =
            dialog.findViewById<View>(
                com.google.android.material.R.id.design_bottom_sheet
            )

        bottomSheet?.let {

            val behavior =
                BottomSheetBehavior.from(it)

            behavior.state =
                BottomSheetBehavior.STATE_EXPANDED
        }
    }

    private fun loadComments() {

        lifecycleScope.launch {

            val repository =
                ProjectRepository()

            repository.getProjectComments(projectId)

                .onSuccess { comments ->

                    binding.rvComments.adapter =
                        CommentAdapter(comments)
                }
        }
    }

    override fun onDestroyView() {

        super.onDestroyView()

        _binding = null
    }

    companion object {

        const val TAG =
            "CommentDialogFragment"
    }
}