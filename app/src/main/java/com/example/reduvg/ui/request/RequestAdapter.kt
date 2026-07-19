package com.example.reduvg.ui.request

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.reduvg.data.model.ProjectRequest
import com.example.reduvg.databinding.ItemRequestBinding
import com.example.reduvg.ui.feed.ProjectImageAdapter

class RequestAdapter(

    private val requests: List<ProjectRequest>,

    private val onApprove:
        (ProjectRequest) -> Unit
) : RecyclerView.Adapter<RequestAdapter.RequestViewHolder>() {

    inner class RequestViewHolder(
        private val binding: ItemRequestBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(request: ProjectRequest) {

            binding.tvRequestTitle.text =
                request.titulo

            binding.tvRequestUser.text =
                request.usuarioNombre

            binding.tvRequestCareer.text =
                request.carreraNombre

            binding.tvRequestDescription.text =
                request.descripcion

            binding.tvRequestStatus.text =
                "Estado: ${request.estado}"
            binding.btnApprove.setOnClickListener {

                onApprove(request)
            }

            val imageAdapter =
                ProjectImageAdapter(
                    request.imagenes.map {

                        com.example.reduvg.data.model.ProjectImage(
                            id = 0,
                            imagenUrl = it.imagenUrl,
                            orden = it.orden
                        )
                    }
                )

            binding.vpRequestImages.adapter =
                imageAdapter
        }
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): RequestViewHolder {

        val binding =
            ItemRequestBinding.inflate(

                LayoutInflater.from(parent.context),

                parent,

                false
            )

        return RequestViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: RequestViewHolder,
        position: Int
    ) {

        holder.bind(requests[position])
    }

    override fun getItemCount(): Int {

        return requests.size
    }
}