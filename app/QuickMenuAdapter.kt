package com.galaxy.project

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class QuickMenuAdapter(
    private val items: List<QuickMenuItem>
) : RecyclerView.Adapter<QuickMenuAdapter.QuickMenuViewHolder>() {

    class QuickMenuViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvIcon: TextView = view.findViewById(R.id.tvIconQuickMenu)
        val tvTitle: TextView = view.findViewById(R.id.tvTitleQuickMenu)
        val container: View = view.findViewById(R.id.containerQuickMenu)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): QuickMenuViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_quick_menu, parent, false)
        return QuickMenuViewHolder(view)
    }

    override fun onBindViewHolder(holder: QuickMenuViewHolder, position: Int) {
        val item = items[position]
        holder.tvIcon.text = item.icon
        holder.tvTitle.text = item.title
        holder.container.setOnClickListener {
            val target = item.targetActivity
            if (target != null) {
                val context = holder.itemView.context
                HistoryManager.logActivity(context, "Membuka ${item.title}")
                context.startActivity(Intent(context, target))
            }
        }
    }

    override fun getItemCount(): Int = items.size
}
