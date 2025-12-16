package com.hani.cobaajasih

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.os.Bundle
import android.util.Log
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import coil.load
import com.cloudinary.android.MediaManager
import com.cloudinary.android.callback.ErrorInfo
import com.cloudinary.android.callback.UploadCallback
import com.hani.cobaajasih.databinding.ActivityMainBinding
import java.io.ByteArrayOutputStream

    const val EXTRA_IMAGE_URL = "extra_image_url"
class MainActivity : AppCompatActivity() {


    private lateinit var binding: ActivityMainBinding
    private var capturedBitmap: Bitmap? = null

    // ================= CLOUDINARY =================
    private fun configCloudinary() {
        val config = HashMap<String, String>()
        config["cloud_name"] = "dhtnf6bxu"
        config["api_key"] = "589651488985428"
        config["api_secret"] = "27HiCxvgaay2Q-n1yEqoyzssP-4"
        MediaManager.init(this, config)
    }

    // ================= PERMISSION =================
    private val cameraPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (granted) {
                openCamera()
            } else {
                binding.tvStatus.text = "Izin kamera ditolak"
            }
        }

    // ================= CAMERA =================
    private val cameraLauncher =
        registerForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap ->
            bitmap?.let {
                capturedBitmap = it
                binding.imageView.setImageBitmap(it)
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        configCloudinary()

        binding.btPickImage.text = "Buka Kamera"
        binding.btPickImage.setOnClickListener {
            checkCameraPermission()
        }

        binding.btSave.text = "Upload"
        binding.btSave.setOnClickListener {
            uploadToCloudinary()

        }
    }

    // ================= CHECK PERMISSION =================
    private fun checkCameraPermission() {
        when {
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED -> {
                openCamera()
            }

            else -> {
                cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
            }
        }
    }

    private fun openCamera() {
        cameraLauncher.launch(null)
    }

    // ================= UPLOAD =================
    private fun uploadToCloudinary() {
        val bitmap = capturedBitmap ?: run {
            binding.tvStatus.text = "Ambil foto dulu"
            return
        }

        val stream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 90, stream)
        val byteArray = stream.toByteArray()

        MediaManager.get()
            .upload(byteArray)
            .callback(object : UploadCallback {

                override fun onStart(requestId: String) {
                    binding.tvStatus.text = "Upload dimulai..."
                }

                override fun onProgress(
                    requestId: String,
                    bytes: Long,
                    totalBytes: Long
                ) {
                    binding.tvStatus.text = "Mengunggah..."
                    binding.imageView.load("https://i.pinimg.com/1200x/da/07/a8/da07a810a210e37988780cbfb691ab9c.jpg")
                }

                override fun onSuccess(
                    requestId: String,
                    resultData: Map<*, *>
                ) {
                    val url = resultData["secure_url"].toString()
                    binding.tvStatus.text = "Berhasil!\n$url"
                    binding.imageView.load(url)
                    Log.d("CLOUDINARY", url)
                    val intent = Intent(this@MainActivity, UploadActivity::class.java)
                    intent.putExtra(EXTRA_IMAGE_URL, url) // Kirim URL
                    startActivity(intent)

                }

                override fun onError(
                    requestId: String,
                    error: ErrorInfo
                ) {
                    binding.tvStatus.text = "Gagal: ${error.description}"
                }

                override fun onReschedule(
                    requestId: String,
                    error: ErrorInfo
                ) {}
            })
            .dispatch()
    }
}