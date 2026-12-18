package com.galaxy.project

import android.os.Bundle
import android.view.LayoutInflater
import androidx.appcompat.app.AppCompatActivity
import com.galaxy.project.databinding.ActivityScheduleBinding
import com.galaxy.project.databinding.ItemScheduleRowBinding

class ScheduleActivity : AppCompatActivity() {

    private lateinit var binding: ActivityScheduleBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityScheduleBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.tvToolbarTitle.text = "Jadwal Sholat"
        binding.btnBackToolbar.setOnClickListener { finish() }

        HistoryManager.logActivity(this, "Membuka Jadwal Sholat")

        loadSchedule()
    }

    private fun loadSchedule() {
        // Jadwal statis untuk wilayah Jakarta.
        val schedule = listOf(
            "Imsak" to "04:30",
            "Subuh" to "04:40",
            "Terbit" to "05:55",
            "Dzuhur" to "11:55",
            "Ashar" to "15:15",
            "Maghrib" to "17:45",
            "Isya" to "19:00"
        )

        binding.containerSchedule.removeAllViews()
        for ((name, time) in schedule) {
            val rowBinding = ItemScheduleRowBinding.inflate(
                LayoutInflater.from(this), binding.containerSchedule, false
            )
            rowBinding.tvScheduleName.text = name
            rowBinding.tvScheduleTime.text = time
            binding.containerSchedule.addView(rowBinding.root)
        }
    }
}
