package com.example.reduvg.ui.feed

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import androidx.fragment.app.FragmentActivity
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2
import coil.load
import coil.transform.CircleCropTransformation
import com.example.reduvg.R
import com.example.reduvg.data.model.Project
import com.example.reduvg.databinding.ItemProjectBinding

class ProjectAdapter(

    private val onLikeClick: (Project) -> Unit,

    private val onCommentClick: (Project) -> Unit,

    private val onUserClick: (Int) -> Unit

) : ListAdapter<Project,
        ProjectAdapter.ProjectViewHolder>(
    ProjectDiffCallback()
) {

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ProjectViewHolder {

        val binding =
            ItemProjectBinding.inflate(

                LayoutInflater.from(parent.context),

                parent,

                false
            )

        return ProjectViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: ProjectViewHolder,
        position: Int
    ) {

        holder.bind(getItem(position))
    }

    inner class ProjectViewHolder(
        private val binding: ItemProjectBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(project: Project) {

            val context =
                binding.root.context

            binding.tvProjectTitle.text =
                project.titulo

            binding.tvAuthorName.text =
                project.autorNombre
                    ?: context.getString(
                        R.string.autor_id,
                        project.autorId
                    )

            binding.tvDescription.text =
                project.descripcion

            binding.tvLikesCount.text =
                "${project.likesCount ?: 0} likes"

            binding.tvCommentsLink.text =
                "Ver los ${project.commentsCount ?: 0} comentarios..."

            if (project.likedByUser == true) {

                binding.btnLike.setImageResource(
                    R.drawable.ic_favorite
                )

            } else {

                binding.btnLike.setImageResource(
                    R.drawable.ic_favorite_border
                )
            }

            binding.btnLike.setOnClickListener {

                onLikeClick(project)
            }

            binding.btnComment.setOnClickListener {

                onCommentClick(project)
            }

            binding.ivAuthorAvatar.load(

                "https://ui-avatars.com/api/?name=${project.autorNombre}"

            ) {

                transformations(
                    CircleCropTransformation()
                )
            }

            binding.layoutIntegrantesAvatars
                .removeAllViews()

            if (project.integrantes.isNotEmpty()) {

                binding.layoutIntegrantesAvatars
                    .visibility = View.VISIBLE

                binding.tvOpenCollaborators
                    .visibility = View.VISIBLE

                binding.tvOpenCollaborators.text =
                    "Ver ${project.integrantes.size} colaboradores"

                binding.tvOpenCollaborators
                    .setOnClickListener {

                        CollaboratorsBottomSheet(

                            project.integrantes

                        ).show(

                            (context as FragmentActivity)
                                .supportFragmentManager,

                            "collaborators"
                        )
                    }

                project.integrantes.take(5)
                    .forEach { integrante ->

                        val imageView =
                            ImageView(context)

                        val params =
                            LinearLayout.LayoutParams(
                                44,
                                44
                            )

                        params.marginEnd = 8

                        params.marginStart = -10

                        imageView.layoutParams =
                            params

                        imageView.load(

                            integrante.fotoUrl
                                ?: "https://ui-avatars.com/api/?name=${integrante.nombreCompleto}"

                        ) {

                            transformations(
                                CircleCropTransformation()
                            )
                        }

                        imageView.setOnClickListener {

                            integrante.usuarioId?.let { userId ->

                                onUserClick(userId)
                            }
                        }

                        binding.layoutIntegrantesAvatars
                            .addView(imageView)
                    }

            } else {

                binding.layoutIntegrantesAvatars
                    .visibility = View.GONE

                binding.tvOpenCollaborators
                    .visibility = View.GONE
            }

            val imageAdapter =
                ProjectImageAdapter(
                    project.imagenes ?: emptyList()
                )

            binding.vpProjectImages.adapter =
                imageAdapter

            setupIndicators(
                project.imagenes?.size ?: 0
            )

            binding.vpProjectImages
                .registerOnPageChangeCallback(

                    object : ViewPager2.OnPageChangeCallback() {

                        override fun onPageSelected(
                            position: Int
                        ) {

                            super.onPageSelected(position)

                            setCurrentIndicator(position)
                        }
                    }
                )
        }

        private fun setupIndicators(
            count: Int
        ) {

            if (count <= 0) {

                binding.vpProjectImages.visibility =
                    View.GONE

                binding.layoutIndicators.visibility =
                    View.GONE

                return
            }

            binding.vpProjectImages.visibility =
                View.VISIBLE

            binding.layoutIndicators.visibility =
                View.VISIBLE

            binding.layoutIndicators.removeAllViews()

            val indicators =
                arrayOfNulls<ImageView>(count)

            val params =
                LinearLayout.LayoutParams(

                    LinearLayout.LayoutParams.WRAP_CONTENT,

                    LinearLayout.LayoutParams.WRAP_CONTENT
                )

            params.setMargins(4, 0, 4, 0)

            for (i in indicators.indices) {

                indicators[i] =
                    ImageView(binding.root.context)

                indicators[i]?.setImageResource(
                    R.drawable.indicator_inactive
                )

                indicators[i]?.layoutParams =
                    params

                binding.layoutIndicators
                    .addView(indicators[i])
            }

            indicators[0]?.setImageResource(
                R.drawable.indicator_active
            )
        }

        private fun setCurrentIndicator(
            position: Int
        ) {

            val childCount =
                binding.layoutIndicators.childCount

            for (i in 0 until childCount) {

                val imageView =
                    binding.layoutIndicators
                        .getChildAt(i) as ImageView

                if (i == position) {

                    imageView.setImageResource(
                        R.drawable.indicator_active
                    )

                } else {

                    imageView.setImageResource(
                        R.drawable.indicator_inactive
                    )
                }
            }
        }
    }

    class ProjectDiffCallback :
        DiffUtil.ItemCallback<Project>() {

        override fun areItemsTheSame(
            oldItem: Project,
            newItem: Project
        ): Boolean {

            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(
            oldItem: Project,
            newItem: Project
        ): Boolean {

            return oldItem == newItem
        }
    }
}