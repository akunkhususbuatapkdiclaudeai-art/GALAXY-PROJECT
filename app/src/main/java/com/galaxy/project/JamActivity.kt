package com.galaxy.project

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import com.galaxy.project.databinding.ActivityJamBinding
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

class JamActivity : AppCompatActivity() {

    private lateinit var binding: ActivityJamBinding
    private val handler = Handler(Looper.getMainLooper())
    private val jakartaTimeZone = TimeZone.getTimeZone("Asia/Jakarta")

    private val timeFormat = SimpleDateFormat("HH:mm:ss", Locale("in", "ID")).apply {
        timeZone = jakartaTimeZone
    }
    private val dateFormat = SimpleDateFormat("EEEE, dd MMMM yyyy", Locale("in", "ID")).apply {
        timeZone = jakartaTimeZone
    }

    private val tickRunnable = object : Runnable {
        override fun run() {
            updateClock()
            handler.postDelayed(this, 1000L)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityJamBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.tvToolbarTitle.text = "Jam Pengguna"
        binding.btnBackToolbar.setOnClickListener { finish() }
        binding.tvZona.text = "Zona Waktu: WIB (Asia/Jakarta)"

        HistoryManager.logActivity(this, "Membuka Jam Pengguna")
    }

    override fun onResume() {
        super.onResume()
        handler.post(tickRunnable)
    }

    override fun onPause() {
        super.onPause()
        handler.removeCallbacks(tickRunnable)
    }

    private fun updateClock() {
        val now = Calendar.getInstance(jakartaTimeZone).time
        binding.tvJamBesar.text = timeFormat.format(now)
        binding.tvTanggal.text = capitalizeFirst(dateFormat.format(now))
    }

    private fun capitalizeFirst(text: String): String {
        return text.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale("in", "ID")) else it.toString() }
    }
}
