package com.galaxy.project

import android.app.ActivityManager
import android.content.Context
import android.os.Build
import android.os.Bundle
import android.os.StatFs
import android.view.LayoutInflater
import androidx.appcompat.app.AppCompatActivity
import com.galaxy.project.databinding.ActivityInfoBinding
import com.galaxy.project.databinding.ItemInfoRowBinding
import java.util.Locale

class InfoActivity : AppCompatActivity() {

    private lateinit var binding: ActivityInfoBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityInfoBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.tvToolbarTitle.text = "Info HP"
        binding.btnBackToolbar.setOnClickListener { finish() }

        HistoryManager.logActivity(this, "Membuka Info HP")

        loadDeviceInfo()
    }

    private fun loadDeviceInfo() {
        binding.containerInfo.removeAllViews()

        addInfoRow("Model Perangkat", "${Build.MANUFACTURER} ${Build.MODEL}")
        addInfoRow("Brand", Build.BRAND)
        addInfoRow("Versi Android", "Android ${Build.VERSION.RELEASE} (SDK ${Build.VERSION.SDK_INT})")
        addInfoRow("Board / Hardware", "${Build.BOARD} / ${Build.HARDWARE}")

        val ramInfo = getRamInfo()
        addInfoRow("Total RAM", ramInfo.first)
        addInfoRow("RAM Tersedia", ramInfo.second)

        val storageInfo = getStorageInfo()
        addInfoRow("Total Penyimpanan", storageInfo.first)
        addInfoRow("Penyimpanan Tersisa", storageInfo.second)
    }

    private fun addInfoRow(label: String, value: String) {
        val rowBinding = ItemInfoRowBinding.inflate(
            LayoutInflater.from(this), binding.containerInfo, false
        )
        rowBinding.tvInfoLabel.text = label
        rowBinding.tvInfoValue.text = value
        binding.containerInfo.addView(rowBinding.root)
    }

    private fun getRamInfo(): Pair<String, String> {
        return try {
            val activityManager = getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
            val memInfo = ActivityManager.MemoryInfo()
            activityManager.getMemoryInfo(memInfo)
            val totalGb = memInfo.totalMem / (1024.0 * 1024.0 * 1024.0)
            val availGb = memInfo.availMem / (1024.0 * 1024.0 * 1024.0)
            Pair(
                String.format(Locale.US, "%.2f GB", totalGb),
                String.format(Locale.US, "%.2f GB", availGb)
            )
        } catch (e: Exception) {
            Pair("Tidak diketahui", "Tidak diketahui")
        }
    }

    private fun getStorageInfo(): Pair<String, String> {
        return try {
            val statFs = StatFs(android.os.Environment.getDataDirectory().path)
            val totalBytes = statFs.blockCountLong * statFs.blockSizeLong
            val freeBytes = statFs.availableBlocksLong * statFs.blockSizeLong
            val totalGb = totalBytes / (1024.0 * 1024.0 * 1024.0)
            val freeGb = freeBytes / (1024.0 * 1024.0 * 1024.0)
            Pair(
                String.format(Locale.US, "%.2f GB", totalGb),
                String.format(Locale.US, "%.2f GB", freeGb)
            )
        } catch (e: Exception) {
            Pair("Tidak diketahui", "Tidak diketahui")
        }
    }
}
