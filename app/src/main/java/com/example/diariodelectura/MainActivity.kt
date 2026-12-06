package com.example.diariodelectura // paquete (carpeta lógica) donde vive esta clase

import android.content.Intent // Intent: mensaje que le pide a Android abrir otra pantalla
import android.os.Bundle // Bundle: estado guardado de la pantalla, llega a onCreate
import android.util.Patterns // Patterns: formatos ya hechos por Android, como el del correo
import android.view.View // View: tipo del botón o texto que se toca y llama a la función
import android.widget.EditText // EditText: campo donde se escribe
import androidx.activity.enableEdgeToEdge // permite dibujar la app bajo las barras del sistema
import androidx.appcompat.app.AppCompatActivity // clase base de todas las pantallas
import androidx.core.view.ViewCompat // ayuda para trabajar con vistas
import androidx.core.view.WindowInsetsCompat // medidas de las barras del sistema

class MainActivity : AppCompatActivity() { // MainActivity es la pantalla de Login
    override fun onCreate(savedInstanceState: Bundle?) { // Android la llama al crear la pantalla
        super.onCreate(savedInstanceState) // ejecuta el código base de Android
        enableEdgeToEdge() // la app ocupa toda la pantalla
        setContentView(R.layout.activity_main) // dibuja el XML activity_main.xml
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets -> // escucha los márgenes de las barras
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars()) // mide las barras
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom) // deja ese espacio libre
            insets // devuelve las medidas ya usadas
        }
    }

    fun irARegistro(view: View) { // la llama android:onClick="irARegistro" del texto "Regístrate"
        startActivity(Intent(this, RegistroActivity::class.java)) // abre la pantalla de Registro
    }

    fun ingresar(view: View) { // la llama android:onClick="ingresar" del botón Ingresar
        val edtCorreo = findViewById<EditText>(R.id.edtCorreo) // busca el campo del correo
        val edtClave = findViewById<EditText>(R.id.edtClave) // busca el campo de la contraseña

        val correo = edtCorreo.text.toString().trim() // lee el correo y quita espacios de los bordes
        val clave = edtClave.text.toString() // lee la contraseña (sin trim: los espacios podrían ser parte de ella)

        if (correo.isEmpty()) { // si el correo está vacío
            edtCorreo.error = getString(R.string.err_correo_vacio) // muestra el error en el campo
            edtCorreo.requestFocus() // lleva el cursor al campo
            return // sale de la función: no sigue
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(correo).matches()) { // si el texto NO tiene forma de correo
            edtCorreo.error = getString(R.string.err_correo_invalido) // muestra el error en el campo
            edtCorreo.requestFocus() // lleva el cursor al campo
            return // sale de la función
        }

        if (clave.isEmpty()) { // si la contraseña está vacía
            edtClave.error = getString(R.string.err_clave_vacia) // muestra el error en el campo
            edtClave.requestFocus() // lleva el cursor al campo
            return // sale de la función
        }

        // Todo está bien. Por ahora entra directo; en el Commit 10 aquí se llamará a Firebase.
        startActivity(Intent(this, ListaLibrosActivity::class.java)) // abre la Lista de libros
        finish() // cierra el Login para que "atrás" no vuelva a él
    }
}