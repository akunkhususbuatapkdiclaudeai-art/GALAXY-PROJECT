package com.galaxy.project

import android.os.Bundle
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.galaxy.project.databinding.ActivityHistoryBinding

class HistoryActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHistoryBinding
    private lateinit var adapter: HistoryAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHistoryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnBackToolbar.setOnClickListener { finish() }
        binding.btnClearHistory.setOnClickListener { confirmClearHistory() }

        setupRecyclerView()
        refreshHistory()
    }

    private fun setupRecyclerView() {
        adapter = HistoryAdapter(HistoryManager.getAll(this))
        binding.rvHistory.layoutManager = LinearLayoutManager(this)
        binding.rvHistory.adapter = adapter
    }

    private fun refreshHistory() {
        val list = HistoryManager.getAll(this)
        adapter.updateData(list)
        binding.tvHistoryEmpty.visibility = if (list.isEmpty()) {
            android.view.View.VISIBLE
        } else {
            android.view.View.GONE
        }
    }

    private fun confirmClearHistory() {
        AlertDialog.Builder(this)
            .setTitle("Hapus Semua Riwayat")
            .setMessage("Semua riwayat aktivitas akan dihapus permanen. Lanjutkan?")
            .setPositiveButton("Hapus") { _, _ ->
                HistoryManager.clearAll(this)
                refreshHistory()
            }
            .setNegativeButton("Batal", null)
            .show()
    }
}
