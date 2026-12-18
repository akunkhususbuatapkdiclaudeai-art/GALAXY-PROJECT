package com.galaxy.project

import android.Manifest
import android.content.pm.PackageManager
import android.hardware.camera2.CameraAccessException
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.os.Bundle
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.galaxy.project.databinding.ActivityFlashBinding

class FlashActivity : AppCompatActivity() {

    private lateinit var binding: ActivityFlashBinding
    private lateinit var cameraManager: CameraManager
    private var cameraId: String? = null
    private var isFlashOn = false
    private var isTorchSupported = true

    companion object {
        private const val REQUEST_CODE_CAMERA_PERMISSION = 1001
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFlashBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.tvToolbarTitle.text = "Senter"
        binding.btnBackToolbar.setOnClickListener { finish() }

        HistoryManager.logActivity(this, "Membuka Senter")

        cameraManager = getSystemService(CAMERA_SERVICE) as CameraManager
        setupCameraId()

        binding.btnToggleFlash.setOnClickListener {
            if (!isTorchSupported) {
                showUnsupportedDialog()
                return@setOnClickListener
            }
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED
            ) {
                requestCameraPermission()
            } else {
                toggleTorch()
            }
        }
    }

    private fun setupCameraId() {
        try {
            for (id in cameraManager.cameraIdList) {
                val characteristics = cameraManager.getCameraCharacteristics(id)
                val hasFlash = characteristics.get(CameraCharacteristics.FLASH_INFO_AVAILABLE)
                val lensFacing = characteristics.get(CameraCharacteristics.LENS_FACING)
                if (hasFlash == true && lensFacing == CameraCharacteristics.LENS_FACING_BACK) {
                    cameraId = id
                    break
                }
            }
            if (cameraId == null) {
                isTorchSupported = false
            }
        } catch (e: CameraAccessException) {
            isTorchSupported = false
        } catch (e: Exception) {
            isTorchSupported = false
        }
    }

    private fun requestCameraPermission() {
        ActivityCompat.requestPermissions(
            this,
            arrayOf(Manifest.permission.CAMERA),
            REQUEST_CODE_CAMERA_PERMISSION
        )
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQUEST_CODE_CAMERA_PERMISSION) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                toggleTorch()
            } else {
                AlertDialog.Builder(this)
                    .setTitle("Izin Dibutuhkan")
                    .setMessage("Izin kamera dibutuhkan untuk menyalakan senter.")
                    .setPositiveButton("OK", null)
                    .show()
            }
        }
    }

    private fun toggleTorch() {
        val id = cameraId ?: return
        try {
            isFlashOn = !isFlashOn
            cameraManager.setTorchMode(id, isFlashOn)
            updateUi()
        } catch (e: CameraAccessException) {
            isFlashOn = false
            showUnsupportedDialog()
        } catch (e: Exception) {
            isFlashOn = false
            showUnsupportedDialog()
        }
    }

    private fun updateUi() {
        if (isFlashOn) {
            binding.btnToggleFlash.setBackgroundResource(R.drawable.bg_flash_on)
            binding.tvFlashStatus.text = "Senter Menyala"
            binding.tvFlashHint.text = "Ketuk lagi untuk mematikan senter"
        } else {
            binding.btnToggleFlash.setBackgroundResource(R.drawable.bg_flash_off)
            binding.tvFlashStatus.text = "Senter Mati"
            binding.tvFlashHint.text = "Ketuk lingkaran untuk menyalakan senter"
        }
    }

    private fun showUnsupportedDialog() {
        AlertDialog.Builder(this)
            .setTitle("Tidak Didukung")
            .setMessage("Perangkat ini tidak memiliki senter / flash kamera yang dapat diakses.")
            .setPositiveButton("OK", null)
            .show()
    }

    override fun onPause() {
        super.onPause()
        if (isFlashOn) {
            try {
                cameraId?.let { cameraManager.setTorchMode(it, false) }
            } catch (e: Exception) {
                // Abaikan
            }
            isFlashOn = false
        }
    }
}
