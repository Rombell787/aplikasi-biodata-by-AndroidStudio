package com.biodataku

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import com.biodataku.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var storage: BiodataStorage

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT))
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        storage = BiodataStorage(applicationContext)

        val headerTop = binding.header.paddingTop
        val kontenBottom = binding.konten.paddingBottom
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { _, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            binding.header.updatePadding(top = headerTop + bars.top)
            binding.konten.updatePadding(bottom = kontenBottom + bars.bottom)
            insets
        }

        binding.btnEdit.setOnClickListener {
            startActivity(Intent(this, EditActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        tampilkan(storage.load())
    }

    private fun tampilkan(data: Biodata) {
        val kosong = getString(R.string.belum_diisi)
        binding.txtNama.text = data.nama.ifBlank { getString(R.string.nama_kosong) }
        binding.txtEmail.text = data.email.ifBlank { kosong }
        binding.txtTelepon.text = data.telepon.ifBlank { kosong }
        binding.txtAlamat.text = data.alamat.ifBlank { kosong }
        binding.txtBio.text = data.bio.ifBlank { kosong }
        binding.imgFoto.setFoto(data.foto)
    }
}
