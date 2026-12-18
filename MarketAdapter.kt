package com.galaxy.project

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import java.util.Locale

class MarketAdapter(
    private val items: List<MarketItem>
) : RecyclerView.Adapter<MarketAdapter.MarketViewHolder>() {

    class MarketViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvIcon: TextView = view.findViewById(R.id.tvMarketIcon)
        val tvName: TextView = view.findViewById(R.id.tvMarketName)
        val tvCode: TextView = view.findViewById(R.id.tvMarketCode)
        val tvPrice: TextView = view.findViewById(R.id.tvMarketPrice)
        val tvChange: TextView = view.findViewById(R.id.tvMarketChange)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MarketViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_market, parent, false)
        return MarketViewHolder(view)
    }

    override fun onBindViewHolder(holder: MarketViewHolder, position: Int) {
        val item = items[position]
        holder.tvIcon.text = item.icon
        holder.tvName.text = item.name
        holder.tvCode.text = item.code
        holder.tvPrice.text = item.price

        val isUp = item.changePercent >= 0
        val sign = if (isUp) "+" else ""
        holder.tvChange.text = String.format(Locale.US, "%s%.2f%%", sign, item.changePercent)
        val color = if (isUp) R.color.green_ok else R.color.red_bad
        holder.tvChange.setTextColor(ContextCompat.getColor(holder.itemView.context, color))
    }

    override fun getItemCount(): Int = items.size
}
