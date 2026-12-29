package io.github.tuxlux40.unitrigger.pickers

import android.content.Context
import android.content.pm.ActivityInfo
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import io.github.tuxlux40.unitrigger.databinding.ListItemBinding

class ActivityInfoAdapter(
    private val context: Context,
    val onItemClick: (ActivityInfo) -> Unit
) : RecyclerView.Adapter<ActivityInfoAdapter.ListItemViewHolder>() {

    var items: Array<ActivityInfo> = emptyArray()

    override fun getItemCount(): Int = items.size

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ListItemViewHolder {
        val binding = ListItemBinding.inflate(LayoutInflater.from(context), parent, false)
        return ListItemViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ListItemViewHolder, position: Int) {
        val item = items[position]
        holder.binding.image.setImageDrawable(item.loadIcon(context.packageManager))
        holder.binding.subtitle.text = item.name
        holder.binding.label.text = item.loadLabel(context.packageManager)
    }

    inner class ListItemViewHolder(val binding: ListItemBinding) : RecyclerView.ViewHolder(binding.root) {
        init {
            binding.root.setOnClickListener {
                val position = bindingAdapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    onItemClick(items[position])
                }
            }
        }
    }
}
