package com.example.registro

import android.Manifest
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.util.Base64
import android.widget.Button
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.google.android.material.textfield.TextInputEditText
import java.io.ByteArrayOutputStream
import java.text.SimpleDateFormat
import java.util.*
import java.util.regex.Pattern

class MainActivity : AppCompatActivity() {

    private lateinit var etNombreUsuario: TextInputEditText
    private lateinit var etCorreo: TextInputEditText
    private lateinit var etContrasena: TextInputEditText
    private lateinit var btnRegistrar: Button
    private lateinit var btnLimpiar: Button
    private lateinit var ivFotoPerfil: ImageView
    private lateinit var btnSeleccionarFoto: Button

    private lateinit var sharedPreferences: SharedPreferences
    private var fotoBase64: String = ""

    // Launcher para seleccionar imagen de galería
    private val galleryLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            cargarImagenDesdeUri(it)
        }
    }

    // Launcher para tomar foto con cámara
    private val cameraLauncher = registerForActivityResult(
        ActivityResultContracts.TakePicturePreview()
    ) { bitmap: Bitmap? ->
        bitmap?.let {
            ivFotoPerfil.setImageBitmap(it)
            fotoBase64 = bitmapToBase64(it)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Inicializar SharedPreferences
        sharedPreferences = getSharedPreferences("user_prefs", MODE_PRIVATE)

        // Verificar si el usuario ya está registrado
        if (usuarioEstaRegistrado()) {
            navegarAPerfil()
            return
        }

        setContentView(R.layout.activity_main)

        // Inicializar vistas
        initViews()

        // Configurar listeners
        setupListeners()
    }

    private fun initViews() {
        etNombreUsuario = findViewById(R.id.etNombreUsuario)
        etCorreo = findViewById(R.id.etCorreo)
        etContrasena = findViewById(R.id.etContrasena)
        btnRegistrar = findViewById(R.id.btnRegistrar)
        btnLimpiar = findViewById(R.id.btnLimpiar)
        ivFotoPerfil = findViewById(R.id.ivFotoPerfil)
        btnSeleccionarFoto = findViewById(R.id.btnSeleccionarFoto)
    }

    private fun setupListeners() {
        btnRegistrar.setOnClickListener {
            registrarUsuario()
        }

        btnLimpiar.setOnClickListener {
            limpiarCampos()
        }

        btnSeleccionarFoto.setOnClickListener {
            mostrarOpcionesFoto()
        }
    }

    private fun registrarUsuario() {
        val nombreUsuario = etNombreUsuario.text.toString().trim()
        val correo = etCorreo.text.toString().trim()
        val contrasena = etContrasena.text.toString().trim()

        // Validar campos
        if (!validarCampos(nombreUsuario, correo, contrasena)) {
            return
        }

        // Si todas las validaciones pasan, proceder con el registro
        // Aquí puedes agregar la lógica para guardar en base de datos o servidor
        procesarRegistro(nombreUsuario, correo, contrasena)
    }

    private fun validarCampos(nombreUsuario: String, correo: String, contrasena: String): Boolean {
        // Validar nombre de usuario
        if (nombreUsuario.isEmpty()) {
            showError("El nombre de usuario es requerido")
            etNombreUsuario.requestFocus()
            return false
        }

        if (nombreUsuario.length < 3) {
            showError("El nombre de usuario debe tener al menos 3 caracteres")
            etNombreUsuario.requestFocus()
            return false
        }

        // Validar correo electrónico
        if (correo.isEmpty()) {
            showError("El correo electrónico es requerido")
            etCorreo.requestFocus()
            return false
        }

        if (!esCorreoValido(correo)) {
            showError("Ingresa un correo electrónico válido")
            etCorreo.requestFocus()
            return false
        }

        // Validar contraseña
        if (contrasena.isEmpty()) {
            showError("La contraseña es requerida")
            etContrasena.requestFocus()
            return false
        }

        if (contrasena.length < 6) {
            showError("La contraseña debe tener al menos 6 caracteres")
            etContrasena.requestFocus()
            return false
        }

        return true
    }

    private fun esCorreoValido(correo: String): Boolean {
        val patron = Pattern.compile(
            "[a-zA-Z0-9+._%\\-]{1,256}" +
                    "@" +
                    "[a-zA-Z0-9][a-zA-Z0-9\\-]{0,64}" +
                    "(" +
                    "\\." +
                    "[a-zA-Z0-9][a-zA-Z0-9\\-]{0,25}" +
                    ")+"
        )
        return patron.matcher(correo).matches()
    }

    private fun procesarRegistro(nombreUsuario: String, correo: String, contrasena: String) {
        try {
            // Guardar datos en SharedPreferences
            val editor = sharedPreferences.edit()
            editor.putString("nombre_usuario", nombreUsuario)
            editor.putString("correo", correo)
            editor.putString("contrasena", contrasena)
            editor.putString("foto_perfil", fotoBase64)
            editor.putString("fecha_registro", obtenerFechaActual())
            editor.putBoolean("usuario_registrado", true)
            editor.apply()

            // Mostrar mensaje de éxito
            showSuccess("¡Usuario registrado exitosamente!")

            // Navegar a la vista de perfil
            navegarAPerfil()

        } catch (e: Exception) {
            showError("Error al procesar el registro: ${e.message}")
        }
    }

    private fun limpiarCampos() {
        etNombreUsuario.text?.clear()
        etCorreo.text?.clear()
        etContrasena.text?.clear()
        etNombreUsuario.requestFocus()

        // Limpiar foto de perfil
        ivFotoPerfil.setImageResource(R.drawable.ic_person)
        fotoBase64 = ""
    }

    private fun showError(mensaje: String) {
        Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show()
    }

    private fun showSuccess(mensaje: String) {
        Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show()
    }

    // Nuevas funciones para manejo de fotos
    private fun mostrarOpcionesFoto() {
        val opciones = arrayOf("Cámara", "Galería")
        val builder = androidx.appcompat.app.AlertDialog.Builder(this)
        builder.setTitle("Seleccionar foto")
        builder.setItems(opciones) { _, which ->
            when (which) {
                0 -> abrirCamara()
                1 -> abrirGaleria()
            }
        }
        builder.show()
    }

    private fun abrirCamara() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
            != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.CAMERA), 100)
        } else {
            cameraLauncher.launch(null)
        }
    }

    private fun abrirGaleria() {
        galleryLauncher.launch("image/*")
    }

    private fun cargarImagenDesdeUri(uri: Uri) {
        try {
            val inputStream = contentResolver.openInputStream(uri)
            val bitmap = BitmapFactory.decodeStream(inputStream)
            ivFotoPerfil.setImageBitmap(bitmap)
            fotoBase64 = bitmapToBase64(bitmap)
        } catch (e: Exception) {
            showError("Error al cargar la imagen: ${e.message}")
        }
    }

    private fun bitmapToBase64(bitmap: Bitmap): String {
        val outputStream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 80, outputStream)
        val byteArray = outputStream.toByteArray()
        return Base64.encodeToString(byteArray, Base64.DEFAULT)
    }

    private fun obtenerFechaActual(): String {
        val formato = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
        return formato.format(Date())
    }

    private fun usuarioEstaRegistrado(): Boolean {
        return sharedPreferences.getBoolean("usuario_registrado", false)
    }

    private fun navegarAPerfil() {
        val intent = Intent(this, PerfilActivity::class.java)
        startActivity(intent)
        finish()
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 100 && grantResults.isNotEmpty()
            && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            cameraLauncher.launch(null)
        }
    }
}