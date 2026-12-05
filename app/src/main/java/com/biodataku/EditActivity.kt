package com.biodataku

import android.graphics.Color
import android.os.Bundle
import android.util.Patterns
import android.widget.Toast
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import com.biodataku.databinding.ActivityEditBinding

class EditActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEditBinding
    private lateinit var storage: BiodataStorage
    private var foto: String = ""

    private val pilihFoto = registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            val hasil = ImageCodec.fromUri(this, uri)
            if (hasil != null) {
                foto = hasil
                tampilkanFoto()
            } else {
                Toast.makeText(this, R.string.foto_gagal, Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT))
        super.onCreate(savedInstanceState)
        binding = ActivityEditBinding.inflate(layoutInflater)
        setContentView(binding.root)
        storage = BiodataStorage(applicationContext)

        val appBarTop = binding.appBar.paddingTop
        val scrollBottom = binding.scroll.paddingBottom
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { _, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            val ime = insets.getInsets(WindowInsetsCompat.Type.ime())
            binding.appBar.updatePadding(top = appBarTop + bars.top)
            binding.scroll.updatePadding(bottom = scrollBottom + maxOf(bars.bottom, ime.bottom))
            insets
        }

        binding.toolbar.setNavigationOnClickListener { finish() }

        if (savedInstanceState == null) {
            val data = storage.load()
            binding.etNama.setText(data.nama)
            binding.etEmail.setText(data.email)
            binding.etTelepon.setText(data.telepon)
            binding.etAlamat.setText(data.alamat)
            binding.etBio.setText(data.bio)
            foto = data.foto
        } else {
            foto = savedInstanceState.getString(KEY_FOTO).orEmpty()
        }
        tampilkanFoto()

        binding.btnPilihFoto.setOnClickListener {
            pilihFoto.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        }
        binding.btnHapusFoto.setOnClickListener {
            foto = ""
            tampilkanFoto()
        }
        binding.btnSimpan.setOnClickListener { simpan() }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(KEY_FOTO, foto)
    }

    private fun tampilkanFoto() {
        binding.imgFoto.setFoto(foto)
        binding.btnHapusFoto.isEnabled = foto.isNotEmpty()
    }

    private fun simpan() {
        val nama = binding.etNama.text?.toString().orEmpty().trim()
        val email = binding.etEmail.text?.toString().orEmpty().trim()
        val telepon = binding.etTelepon.text?.toString().orEmpty().trim()
        val alamat = binding.etAlamat.text?.toString().orEmpty().trim()
        val bio = binding.etBio.text?.toString().orEmpty().trim()

        val emailValid = email.isEmpty() || Patterns.EMAIL_ADDRESS.matcher(email).matches()
        val teleponValid = telepon.isEmpty() || Patterns.PHONE.matcher(telepon).matches()
        binding.tilEmail.error = if (emailValid) null else getString(R.string.email_tidak_valid)
        binding.tilTelepon.error = if (teleponValid) null else getString(R.string.telepon_tidak_valid)
        if (!emailValid || !teleponValid) return

        storage.save(Biodata(nama, email, telepon, alamat, bio, foto))
        Toast.makeText(this, R.string.tersimpan, Toast.LENGTH_SHORT).show()
        finish()
    }

    private companion object {
        const val KEY_FOTO = "foto"
    }
}
