package com.example.reduvg.ui.feed

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import coil.load
import coil.transform.CircleCropTransformation
import com.example.reduvg.data.model.Comment
import com.example.reduvg.databinding.ItemCommentBinding

class CommentAdapter(
    private val comments: List<Comment>
) : RecyclerView.Adapter<CommentAdapter.CommentViewHolder>() {

    inner class CommentViewHolder(
        private val binding: ItemCommentBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(comment: Comment) {

            binding.tvCommentUser.text =
                comment.usuarioNombre

            binding.tvCommentContent.text =
                comment.contenido

            binding.ivCommentUser.load(
                if (!comment.fotoUrl.isNullOrEmpty()) comment.fotoUrl else "https://ui-avatars.com/api/?name=${comment.usuarioNombre?.replace(" ", "+") ?: "U"}&background=random"
            ) {

                transformations(
                    CircleCropTransformation()
                )
            }
        }
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): CommentViewHolder {

        val binding = ItemCommentBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )

        return CommentViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: CommentViewHolder,
        position: Int
    ) {

        holder.bind(comments[position])
    }

    override fun getItemCount(): Int {

        return comments.size
    }
}