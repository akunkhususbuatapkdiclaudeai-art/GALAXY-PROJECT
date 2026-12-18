package com.galaxy.project

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import com.galaxy.project.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupVideoBackground()
        setupSplashActions()
        setupDashboard()
    }

    // ================= VIDEO BACKGROUND =================
    private fun setupVideoBackground() {
        try {
            val videoResId = resources.getIdentifier("bg_video", "raw", packageName)
            if (videoResId == 0) {
                showFallbackBackground()
                return
            }
            val uri = Uri.parse("android.resource://$packageName/$videoResId")
            binding.videoBackground.setVideoURI(uri)
            binding.videoBackground.setOnPreparedListener { mp ->
                try {
                    mp.isLooping = true
                    mp.setVolume(0f, 0f)
                } catch (e: Exception) {
                    showFallbackBackground()
                }
            }
            binding.videoBackground.setOnErrorListener { _, _, _ ->
                showFallbackBackground()
                true
            }
            binding.videoBackground.start()
        } catch (e: Exception) {
            showFallbackBackground()
        }
    }

    private fun showFallbackBackground() {
        runOnUiThread {
            binding.videoBackground.visibility = android.view.View.GONE
            binding.viewFallbackBg.visibility = android.view.View.VISIBLE
        }
    }

    override fun onResume() {
        super.onResume()
        try {
            if (binding.videoBackground.visibility == android.view.View.VISIBLE) {
                binding.videoBackground.start()
            }
        } catch (e: Exception) {
            // Abaikan, video optional
        }
    }

    override fun onPause() {
        super.onPause()
        try {
            if (binding.videoBackground.isPlaying) {
                binding.videoBackground.pause()
            }
        } catch (e: Exception) {
            // Abaikan
        }
    }

    // ================= SPLASH =================
    private fun setupSplashActions() {
        binding.btnTelegram.setOnClickListener {
            openUrl("https://t.me/galaxyproject")
        }
        binding.btnTiktok.setOnClickListener {
            openUrl("https://www.tiktok.com/@galaxyproject")
        }
        binding.btnCheckPricing.setOnClickListener {
            showPricingDialog()
        }
        binding.btnMasukSekarang.setOnClickListener {
            binding.splashContainer.visibility = android.view.View.GONE
            binding.dashboardContainer.visibility = android.view.View.VISIBLE
        }
    }

    private fun openUrl(url: String) {
        try {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        } catch (e: Exception) {
            // Tidak ada browser / app terkait, abaikan dengan aman
        }
    }

    private fun showPricingDialog() {
        val message = """
            Basic — Gratis
            • Akses tools dasar

            Pro — Rp 25.000 / bulan
            • Semua tools premium
            • Dukungan prioritas

            Lifetime — Rp 150.000
            • Semua fitur selamanya
        """.trimIndent()

        AlertDialog.Builder(this)
            .setTitle("Pricing")
            .setMessage(message)
            .setPositiveButton("Tutup", null)
            .show()
    }

    // ================= DASHBOARD =================
    private fun setupDashboard() {
        setupQuickMenu()
        setupMarketPreview()
        setupBottomNav()
        // Jadwal sholat di dashboard sudah statis lewat XML, tidak perlu di-set ulang.
    }

    private fun setupQuickMenu() {
        val items = listOf(
            QuickMenuItem("📱", "Info HP", InfoActivity::class.java),
            QuickMenuItem("🔦", "Senter", FlashActivity::class.java),
            QuickMenuItem("🧮", "Kalkulator", CalculatorActivity::class.java),
            QuickMenuItem("📝", "Catatan", NotesActivity::class.java),
            QuickMenuItem("🔋", "Batre Pengguna", BatteryActivity::class.java),
            QuickMenuItem("🕒", "Jam Pengguna", JamActivity::class.java),
            QuickMenuItem("🕌", "Jadwal Sholat", ScheduleActivity::class.java),
            QuickMenuItem("📈", "Market", MarketActivity::class.java),
            QuickMenuItem("📜", "Riwayat", HistoryActivity::class.java)
        )
        binding.rvQuickMenu.layoutManager = GridLayoutManager(this, 2)
        binding.rvQuickMenu.adapter = QuickMenuAdapter(items)
        binding.rvQuickMenu.isNestedScrollingEnabled = false
        binding.rvQuickMenu.setHasFixedSize(false)

        binding.tvSholatMore.setOnClickListener {
            HistoryManager.logActivity(this, "Membuka Jadwal Sholat")
            startActivity(Intent(this, ScheduleActivity::class.java))
        }
    }

    private fun setupMarketPreview() {
        val sampleData = listOf(
            MarketItem("🍎", "Apple Inc", "AAPL", "$189.84", 1.24),
            MarketItem("🔠", "Alphabet Inc", "GOOGL", "$141.80", -0.56)
        )
        binding.containerMarketPreview.removeAllViews()
        val inflater = layoutInflater
        for (item in sampleData) {
            val itemView = inflater.inflate(R.layout.item_market, binding.containerMarketPreview, false)
            itemView.findViewById<android.widget.TextView>(R.id.tvMarketIcon).text = item.icon
            itemView.findViewById<android.widget.TextView>(R.id.tvMarketName).text = item.name
            itemView.findViewById<android.widget.TextView>(R.id.tvMarketCode).text = item.code
            itemView.findViewById<android.widget.TextView>(R.id.tvMarketPrice).text = item.price
            val tvChange = itemView.findViewById<android.widget.TextView>(R.id.tvMarketChange)
            val isUp = item.changePercent >= 0
            val sign = if (isUp) "+" else ""
            tvChange.text = String.format(java.util.Locale.US, "%s%.2f%%", sign, item.changePercent)
            tvChange.setTextColor(
                androidx.core.content.ContextCompat.getColor(
                    this,
                    if (isUp) R.color.green_ok else R.color.red_bad
                )
            )
            itemView.setOnClickListener {
                startActivity(Intent(this, MarketActivity::class.java))
            }
            binding.containerMarketPreview.addView(itemView)
        }
    }

    private fun setupBottomNav() {
        binding.navHome.setOnClickListener {
            // Sudah di Home / Dashboard, tidak ada aksi tambahan.
        }
        binding.navJam.setOnClickListener {
            HistoryManager.logActivity(this, "Membuka Jam Pengguna")
            startActivity(Intent(this, JamActivity::class.java))
        }
        binding.navMarket.setOnClickListener {
            HistoryManager.logActivity(this, "Membuka Market")
            startActivity(Intent(this, MarketActivity::class.java))
        }
        binding.navRiwayat.setOnClickListener {
            startActivity(Intent(this, HistoryActivity::class.java))
        }
    }
}
