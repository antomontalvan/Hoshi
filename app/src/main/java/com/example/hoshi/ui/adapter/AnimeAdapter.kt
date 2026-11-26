package com.example.hoshi.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.hoshi.data.model.Anime
import com.example.hoshi.data.model.toScoreText
import com.example.hoshi.databinding.ItemAnimeBinding
import com.example.hoshi.R
import com.squareup.picasso.Picasso

/**
 * RecyclerView Adapter. It's reused in BOTH screens (explore and favorites).
 *
 * It only "paints" data in each row: poster (Picasso), title and score.
 * It decides nothing: when a row is tapped it calls [onAnimeClick] and the Fragment decides what to do.
 *
 * Uses ListAdapter + DiffUtil: when a new list arrives (submitList), only the rows that changed are redrawn.
 */
class AnimeAdapter(
    // Function received from the Fragment: it's called with the tapped anime.
    private val onAnimeClick: (Anime) -> Unit
) : ListAdapter<Anime, AnimeAdapter.AnimeViewHolder>(DiffCallback) {

    /** ViewHolder: keeps the views of ONE row (item_anime.xml) so they're reused when scrolling. */
    inner class AnimeViewHolder(
        private val binding: ItemAnimeBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        init {
            // The click listener is set only once per ViewHolder (not on every bind).
            binding.root.setOnClickListener {
                val position = bindingAdapterPosition // Which row was tapped
                if (position != RecyclerView.NO_POSITION) {
                    onAnimeClick(getItem(position))
                }
            }
        }

        /** Fills the row with the anime data. */
        fun bind(anime: Anime) {
            binding.tvTitle.text = anime.title
            binding.tvScore.text = itemView.context.getString(R.string.score_format, anime.score.toScoreText())

            Picasso.get()
                .load(anime.posterUrl.ifBlank { null }) // An empty URL makes Picasso crash: null shows the error image
                .placeholder(R.drawable.bg_image_placeholder) // While it downloads
                .error(R.drawable.bg_image_placeholder)       // If it fails (e.g. no internet)
                .fit()
                .centerCrop()
                .into(binding.ivPoster)
        }
    }

    /** Creates a new row (only the ones that fit on screen, then they are reused). */
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AnimeViewHolder {
        val binding = ItemAnimeBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return AnimeViewHolder(binding)
    }

    /** Called by the RecyclerView for each row it must draw: fills it with the anime at that position. */
    override fun onBindViewHolder(holder: AnimeViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    /** Tells DiffUtil how to compare two lists to know which rows changed. */
    private object DiffCallback : DiffUtil.ItemCallback<Anime>() {
        // Same anime? (compares the id)
        override fun areItemsTheSame(oldItem: Anime, newItem: Anime): Boolean =
            oldItem.id == newItem.id

        // Same content? (compares every field, it's a data class)
        override fun areContentsTheSame(oldItem: Anime, newItem: Anime): Boolean =
            oldItem == newItem
    }
}
