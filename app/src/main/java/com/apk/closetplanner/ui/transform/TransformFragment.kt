package com.apk.closetplanner.ui.transform

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.apk.closetplanner.R
import com.apk.closetplanner.data.model.ClothingItem
import com.apk.closetplanner.databinding.FragmentTransformBinding
import com.apk.closetplanner.databinding.ItemClothingBinding
import java.io.File

/**
 * Fragment displaying the user's closet with all clothing items
 */
class TransformFragment : Fragment() {

    private var _binding: FragmentTransformBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: TransformViewModel
    private lateinit var adapter: ClothingItemAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTransformBinding.inflate(inflater, container, false)
        viewModel = ViewModelProvider(this)[TransformViewModel::class.java]

        setupRecyclerView()
        observeData()

        return binding.root
    }

    private fun setupRecyclerView() {
        adapter = ClothingItemAdapter(
            onItemClick = { item ->
                // TODO: Navigate to item detail screen
            },
            onFavoriteClick = { item ->
                viewModel.toggleFavorite(item)
            }
        )

        binding.recyclerviewTransform.apply {
            this.adapter = this@TransformFragment.adapter
            val spanCount = if (resources.configuration.screenWidthDp >= 600) 3 else 2
            (layoutManager as? GridLayoutManager)?.spanCount = spanCount
        }
    }

    private fun observeData() {
        viewModel.allItems.observe(viewLifecycleOwner) { items ->
            adapter.submitList(items)
            binding.textViewEmptyState.isVisible = items.isEmpty()
            binding.recyclerviewTransform.isVisible = items.isNotEmpty()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    class ClothingItemAdapter(
        private val onItemClick: (ClothingItem) -> Unit,
        private val onFavoriteClick: (ClothingItem) -> Unit
    ) : ListAdapter<ClothingItem, ClothingItemViewHolder>(ClothingItemDiffCallback()) {

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ClothingItemViewHolder {
            val binding = ItemClothingBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
            return ClothingItemViewHolder(binding, onItemClick, onFavoriteClick)
        }

        override fun onBindViewHolder(holder: ClothingItemViewHolder, position: Int) {
            holder.bind(getItem(position))
        }
    }

    class ClothingItemViewHolder(
        private val binding: ItemClothingBinding,
        private val onItemClick: (ClothingItem) -> Unit,
        private val onFavoriteClick: (ClothingItem) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: ClothingItem) {
            binding.textViewItemName.text = item.name
            binding.textViewItemCategory.text = "${item.category.displayName} • ${item.season.displayName}"

            // Load image using Coil
            binding.imageViewClothingItem.load(File(item.imagePath)) {
                crossfade(true)
                placeholder(R.drawable.ic_camera_black_24dp)
                error(R.drawable.ic_camera_black_24dp)
            }

            // Show favorite icon if item is favorited
            binding.iconFavorite.isVisible = item.isFavorite
            if (item.isFavorite) {
                binding.iconFavorite.setImageResource(android.R.drawable.star_big_on)
            }

            binding.root.setOnClickListener {
                onItemClick(item)
            }

            binding.imageViewClothingItem.setOnLongClickListener {
                onFavoriteClick(item)
                true
            }
        }
    }

    class ClothingItemDiffCallback : DiffUtil.ItemCallback<ClothingItem>() {
        override fun areItemsTheSame(oldItem: ClothingItem, newItem: ClothingItem): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: ClothingItem, newItem: ClothingItem): Boolean {
            return oldItem == newItem
        }
    }
}