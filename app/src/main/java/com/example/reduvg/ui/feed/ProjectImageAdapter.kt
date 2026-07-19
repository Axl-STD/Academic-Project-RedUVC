package com.example.reduvg.ui.feed

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.example.reduvg.R
import com.example.reduvg.data.model.ProjectImage
import com.example.reduvg.databinding.ItemProjectImageBinding

class ProjectImageAdapter(
    private val images: List<ProjectImage>
) : RecyclerView.Adapter<ProjectImageAdapter.ImageViewHolder>() {

    inner class ImageViewHolder(
        private val binding: ItemProjectImageBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(image: ProjectImage) {

            binding.ivImage.load(
                image.imagenUrl
            ) {

                crossfade(true)

                allowHardware(false)

                placeholder(R.drawable.placeholder)
1
                error(R.drawable.placeholder)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ImageViewHolder {

        val binding = ItemProjectImageBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )

        return ImageViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ImageViewHolder, position: Int) {

        holder.bind(images[position])
    }

    override fun getItemCount(): Int = images.size
}