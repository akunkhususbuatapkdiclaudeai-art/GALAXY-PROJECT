package com.galaxy.project

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.galaxy.project.databinding.ActivityBatteryBinding
import java.util.Locale

class BatteryActivity : AppCompatActivity() {

    private lateinit var binding: ActivityBatteryBinding

    private val batteryReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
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
        val filter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        registerReceiver(batteryReceiver, filter)
    }

    override fun onPause() {
        super.onPause()
        try {
            unregisterReceiver(batteryReceiver)
        } catch (e: IllegalArgumentException) {
            // Receiver belum terdaftar, aman diabaikan
        }
    }

    private fun updateBatteryInfo(intent: Intent) {
        val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
        val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
        val percent = if (level >= 0 && scale > 0) (level * 100 / scale) else 0

        val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
        val statusText = when (status) {
            BatteryManager.BATTERY_STATUS_CHARGING -> "Mengisi"
            BatteryManager.BATTERY_STATUS_FULL -> "Penuh"
            BatteryManager.BATTERY_STATUS_DISCHARGING,
            BatteryManager.BATTERY_STATUS_NOT_CHARGING -> "Tidak Mengisi"
            else -> "Tidak Diketahui"
        }

        val tempTenths = intent.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0)
        val tempCelsius = tempTenths / 10.0

        val voltageMilli = intent.getIntExtra(BatteryManager.EXTRA_VOLTAGE, 0)
        val voltage = voltageMilli / 1000.0

        val health = intent.getIntExtra(BatteryManager.EXTRA_HEALTH, -1)
        val healthText = when (health) {
            BatteryManager.BATTERY_HEALTH_GOOD -> "Baik"
            BatteryManager.BATTERY_HEALTH_OVERHEAT -> "Terlalu Panas"
            BatteryManager.BATTERY_HEALTH_DEAD -> "Rusak"
            BatteryManager.BATTERY_HEALTH_OVER_VOLTAGE -> "Over Voltage"
            BatteryManager.BATTERY_HEALTH_COLD -> "Terlalu Dingin"
            BatteryManager.BATTERY_HEALTH_UNSPECIFIED_FAILURE -> "Tidak Diketahui"
            else -> "Tidak Diketahui"
        }

        val plugged = intent.getIntExtra(BatteryManager.EXTRA_PLUGGED, -1)
        val sourceText = when (plugged) {
            BatteryManager.BATTERY_PLUGGED_AC -> "Charger AC"
            BatteryManager.BATTERY_PLUGGED_USB -> "USB"
            BatteryManager.BATTERY_PLUGGED_WIRELESS -> "Wireless"
            else -> "Baterai"
        }

        binding.tvBatteryPercent.text = "$percent%"
        binding.progressBattery.progress = percent
        binding.tvBatteryStatus.text = statusText
        binding.tvBatterySuhu.text = String.format(Locale.US, "%.1f°C", tempCelsius)
        binding.tvBatteryVolt.text = String.format(Locale.US, "%.2f V", voltage)
        binding.tvBatteryHealth.text = healthText
        binding.tvBatterySource.text = sourceText

        val healthColor = if (health == BatteryManager.BATTERY_HEALTH_GOOD) R.color.green_ok else R.color.yellow_warn
        binding.tvBatteryHealth.setTextColor(ContextCompat.getColor(this, healthColor))
    }
}
