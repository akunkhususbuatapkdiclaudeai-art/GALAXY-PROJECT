package com.galaxy.project

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.galaxy.project.databinding.ActivityMarketBinding

class MarketActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMarketBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMarketBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.tvToolbarTitle.text = "Market"
        binding.btnBackToolbar.setOnClickListener { finish() }

        HistoryManager.logActivity(this, "Membuka Market")

        setupRecyclerView()

        binding.swipeRefreshMarket.setOnRefreshListener {
            setupRecyclerView()
            binding.swipeRefreshMarket.isRefreshing = false
        }
    }

    private fun setupRecyclerView() {
        val data = listOf(
            MarketItem("🍎", "Apple Inc", "AAPL", "$189.84", 1.24),
            MarketItem("🔠", "Alphabet Inc", "GOOGL", "$141.80", -0.56),
            MarketItem("🪟", "Microsoft Corp", "MSFT", "$412.30", 0.87),
            MarketItem("🛒", "Amazon.com Inc", "AMZN", "$178.22", 2.05),
            MarketItem("🚗", "Tesla Inc", "TSLA", "$251.10", -1.42)
        )
        binding.rvMarket.layoutManager = LinearLayoutManager(this)
        binding.rvMarket.adapter = MarketAdapter(data)
    }
}
