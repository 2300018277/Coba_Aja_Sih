package com.hani.cobaajasih

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import coil.load
import com.hani.cobaajasih.databinding.ActivityUploadBinding // Pastikan menggunakan binding untuk UploadActivity

class UploadActivity : AppCompatActivity() {
    // Ganti ke ActivityUploadBinding sesuai nama layout Anda
    private lateinit var binding: ActivityUploadBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Gunakan ActivityUploadBinding untuk mengikat layout activity_upload.xml
        binding = ActivityUploadBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 1. Ambil URL dari Intent
        val imageUrl = intent.getStringExtra(EXTRA_IMAGE_URL)

        binding.imageView.load(imageUrl)
    }
}