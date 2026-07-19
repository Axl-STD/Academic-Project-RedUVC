package com.example.reduvg.ui.feed

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import coil.load
import coil.transform.CircleCropTransformation
import com.example.reduvg.data.model.ProjectIntegrante
import com.example.reduvg.databinding.ItemCollaboratorBinding

class CollaboratorAdapter(

    private val integrantes:
    List<ProjectIntegrante>,

    private val onClick:
        (ProjectIntegrante) -> Unit

) : RecyclerView.Adapter<
        CollaboratorAdapter.CollaboratorViewHolder>() {

    inner class CollaboratorViewHolder(

        private val binding:
        ItemCollaboratorBinding

    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(
            integrante: ProjectIntegrante
        ) {

            binding.tvName.text =

                integrante.nombreCompleto
                    ?: integrante.nombreExterno
                            ?: "Usuario"

            binding.ivAvatar.load(

                integrante.fotoUrl
                    ?: "https://ui-avatars.com/api/?name=${integrante.nombreCompleto}"

            ) {

                transformations(
                    CircleCropTransformation()
                )
            }

            binding.root.setOnClickListener {

                onClick(integrante)
            }
        }
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): CollaboratorViewHolder {

        val binding =
            ItemCollaboratorBinding.inflate(

                LayoutInflater.from(parent.context),

                parent,

                false
            )

        return CollaboratorViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: CollaboratorViewHolder,
        position: Int
    ) {

        holder.bind(
            integrantes[position]
        )
    }

    override fun getItemCount(): Int {

        return integrantes.size
    }
}