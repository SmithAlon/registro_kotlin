package com.example.registro

import android.content.Intent
import android.content.SharedPreferences
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Bundle
import android.util.Base64
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class PerfilActivity : AppCompatActivity() {

    private lateinit var ivPerfilFoto: ImageView
    private lateinit var tvNombreUsuario: TextView
    private lateinit var tvCorreo: TextView
    private lateinit var tvFechaRegistro: TextView
    private lateinit var btnCerrarSesion: Button

    private lateinit var sharedPreferences: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_perfil)

        // Inicializar SharedPreferences
        sharedPreferences = getSharedPreferences("user_prefs", MODE_PRIVATE)

        // Inicializar vistas
        initViews()

        // Cargar datos del usuario
        cargarDatosUsuario()

        // Configurar listeners
        setupListeners()
    }

    private fun initViews() {
        ivPerfilFoto = findViewById(R.id.ivPerfilFoto)
        tvNombreUsuario = findViewById(R.id.tvNombreUsuario)
        tvCorreo = findViewById(R.id.tvCorreo)
        tvFechaRegistro = findViewById(R.id.tvFechaRegistro)
        btnCerrarSesion = findViewById(R.id.btnCerrarSesion)
    }

    private fun cargarDatosUsuario() {
        // Cargar datos desde SharedPreferences
        val nombreUsuario = sharedPreferences.getString("nombre_usuario", "") ?: ""
        val correo = sharedPreferences.getString("correo", "") ?: ""
        val fechaRegistro = sharedPreferences.getString("fecha_registro", "") ?: ""
        val fotoBase64 = sharedPreferences.getString("foto_perfil", "") ?: ""

        // Mostrar datos en las vistas
        tvNombreUsuario.text = nombreUsuario
        tvCorreo.text = correo
        tvFechaRegistro.text = fechaRegistro

        // Cargar foto de perfil si existe
        if (fotoBase64.isNotEmpty()) {
            try {
                val bitmap = base64ToBitmap(fotoBase64)
                ivPerfilFoto.setImageBitmap(bitmap)
            } catch (e: Exception) {
                // Si hay error al cargar la foto, usar imagen por defecto
                ivPerfilFoto.setImageResource(R.drawable.ic_person)
            }
        } else {
            ivPerfilFoto.setImageResource(R.drawable.ic_person)
        }
    }

    private fun setupListeners() {
        btnCerrarSesion.setOnClickListener {
            cerrarSesion()
        }
    }

    private fun cerrarSesion() {
        // Mostrar diálogo de confirmación
        val builder = androidx.appcompat.app.AlertDialog.Builder(this)
        builder.setTitle("Cerrar Sesión")
        builder.setMessage("¿Estás seguro de que deseas cerrar sesión?")
        builder.setPositiveButton("Sí") { _, _ ->
            // Limpiar datos de SharedPreferences
            val editor = sharedPreferences.edit()
            editor.clear()
            editor.apply()

            // Navegar de vuelta al MainActivity
            val intent = Intent(this, MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }
        builder.setNegativeButton("Cancelar", null)
        builder.show()
    }

    private fun base64ToBitmap(base64String: String): Bitmap {
        val decodedBytes = Base64.decode(base64String, Base64.DEFAULT)
        return BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.size)
    }



    // Evitar que el usuario regrese con el botón de atrás
    override fun onBackPressed() {
        // No hacer nada o mostrar un mensaje
        finishAffinity()
    }
}