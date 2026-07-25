package com.sm.blockchainlearning.ui.main

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.sm.blockchainlearning.R
import com.sm.blockchainlearning.databinding.ItemMarketAssetBinding
import com.sm.blockchainlearning.domain.model.MarketAsset
import java.util.Locale

class MarketAdapter : ListAdapter<MarketAsset, MarketAdapter.AssetViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AssetViewHolder {
        val binding = ItemMarketAssetBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return AssetViewHolder(binding)
    }

    override fun onBindViewHolder(holder: AssetViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class AssetViewHolder(
        private val binding: ItemMarketAssetBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(asset: MarketAsset) {
            binding.tvSymbol.text = asset.symbol.take(3)
            binding.tvName.text = asset.name
            binding.tvPair.text = asset.pair
            binding.tvPrice.text = asset.priceLabel

            val positive = asset.changePercent >= 0
            val changeColor = ContextCompat.getColor(
                binding.root.context,
                if (positive) R.color.nova_mint else R.color.nova_rose
            )
            binding.tvChange.setTextColor(changeColor)
            binding.tvChange.text = String.format(
                Locale.US,
                "%s%.1f%%",
                if (positive) "+" else "",
                asset.changePercent
            )
        }
    }

    private companion object DiffCallback : DiffUtil.ItemCallback<MarketAsset>() {
        override fun areItemsTheSame(oldItem: MarketAsset, newItem: MarketAsset): Boolean =
            oldItem.symbol == newItem.symbol

        override fun areContentsTheSame(oldItem: MarketAsset, newItem: MarketAsset): Boolean =
            oldItem == newItem
    }
}
