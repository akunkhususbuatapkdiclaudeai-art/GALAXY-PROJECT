package com.galaxy.project

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.galaxy.project.databinding.ActivityBatteryBinding

class BatteryActivity : AppCompatActivity() {

    private lateinit var binding: ActivityBatteryBinding

    private val batteryReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent == null) return
            updateBatteryInfo(intent)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityBatteryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.tvToolbarTitle.text = "Batre Pengguna"
        binding.btnBackToolbar.setOnClickListener { finish() }

        HistoryManager.logActivity(this, "Membuka Batre Pengguna")
    }

    override fun onResume() {
        super.onResume()
        registerReceiver(batteryReceiver, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
    }

    override fun onPause() {
        super.onPause()
        try {
            unregisterReceiver(batteryReceiver)
        } catch (e: Exception) {
        }
    }

    private fun updateBatteryInfo(intent: Intent) {
        val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
        val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
        val percent = if (level >= 0 && scale > 0) (level * 100 / scale) else 0

        binding.tvBatteryPercent.text = "$percent%"
        binding.progressBattery.progress = percent

        val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
        val statusText = when (status) {
            BatteryManager.BATTERY_STATUS_CHARGING -> "Mengisi Daya"
            BatteryManager.BATTERY_STATUS_DISCHARGING -> "Tidak Mengisi"
            BatteryManager.BATTERY_STATUS_FULL -> "Penuh"
            BatteryManager.BATTERY_STATUS_NOT_CHARGING -> "Tidak Mengisi"
            else -> "-"
        }
        binding.tvBatteryStatus.text = "Status: $statusText"

        val temp = intent.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) / 10f
        binding.tvBatterySuhu.text = "Suhu: $temp°C"

        val voltage = intent.getIntExtra(BatteryManager.EXTRA_VOLTAGE, 0) / 1000f
        binding.tvBatteryVolt.text = "Volt: $voltage V"

        val health = intent.getIntExtra(BatteryManager.EXTRA_HEALTH, -1)
        val healthText = when (health) {
            BatteryManager.BATTERY_HEALTH_GOOD -> "Baik"
            BatteryManager.BATTERY_HEALTH_OVERHEAT -> "Overheat"
            BatteryManager.BATTERY_HEALTH_DEAD -> "Rusak"
            BatteryManager.BATTERY_HEALTH_OVER_VOLTAGE -> "Over Voltage"
            BatteryManager.BATTERY_HEALTH_COLD -> "Dingin"
            else -> "-"
        }
        binding.tvBatteryHealth.text = "Kesehatan: $healthText"

        val plugged = intent.getIntExtra(BatteryManager.EXTRA_PLUGGED, -1)
        val sourceText = when (plugged) {
            BatteryManager.BATTERY_PLUGGED_AC -> "Charger AC"
            BatteryManager.BATTERY_PLUGGED_USB -> "USB"
            BatteryManager.BATTERY_PLUGGED_WIRELESS -> "Wireless"
            else -> "Baterai"
        }
        binding.tvBatterySource.text = "Sumber: $sourceText"
    }
}
