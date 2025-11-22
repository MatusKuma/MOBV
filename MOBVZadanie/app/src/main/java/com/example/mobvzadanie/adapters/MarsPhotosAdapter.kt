package com.example.mobvzadanie.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.mobvzadanie.R
import com.example.mobvzadanie.model.MarsPhoto

class MarsPhotosAdapter : ListAdapter<MarsPhoto, MarsPhotosAdapter.MarsViewHolder>(
    object : DiffUtil.ItemCallback<MarsPhoto>() {
        override fun areItemsTheSame(oldItem: MarsPhoto, newItem: MarsPhoto) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: MarsPhoto, newItem: MarsPhoto) = oldItem == newItem
    }
) {
    inner class MarsViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        private val imageView: ImageView = view.findViewById(R.id.imageViewMars)
        private val textView: TextView = view.findViewById(R.id.textViewMars)

        fun bind(photo: MarsPhoto) {
            textView.text = "ID: ${photo.id}"
            Glide.with(imageView.context)
                .load(photo.imgSrc)
                .centerCrop()
                .into(imageView)
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MarsViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_mars_photo, parent, false)
        return MarsViewHolder(view)
    }

    override fun onBindViewHolder(holder: MarsViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
}
