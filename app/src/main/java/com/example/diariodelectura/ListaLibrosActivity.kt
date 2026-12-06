package com.example.diariodelectura // paquete donde vive esta clase

import android.content.Intent // mensaje para abrir otra pantalla
import android.os.Bundle // estado guardado de la pantalla
import android.view.View // tipo del elemento tocado
import androidx.activity.enableEdgeToEdge // dibuja bajo las barras del sistema
import androidx.appcompat.app.AppCompatActivity // clase base de las pantallas
import androidx.core.view.ViewCompat // ayuda para vistas
import androidx.core.view.WindowInsetsCompat // medidas de las barras del sistema

class ListaLibrosActivity : AppCompatActivity() { // pantalla principal con la lista de libros
    override fun onCreate(savedInstanceState: Bundle?) { // se ejecuta al crear la pantalla
        super.onCreate(savedInstanceState) // código base de Android
        enableEdgeToEdge() // pantalla completa
        setContentView(R.layout.activity_lista_libros) // dibuja activity_lista_libros.xml
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets -> // escucha los márgenes del sistema
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars()) // mide las barras
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom) // deja ese espacio libre
            insets // devuelve las medidas usadas
        }
    }

    fun irAAgregar(view: View) { // la llama android:onClick="irAAgregar" del botón "+ Agregar"
        val intentAgregar = Intent(this, AgregarLibroActivity::class.java) // Intent explícito hacia Agregar
        startActivity(intentAgregar) // abre Agregar (la Lista queda debajo)
    }

    fun irARecomendacion(view: View) { // la llama android:onClick="irARecomendacion" del botón "Pedir IA"
        val intentIa = Intent(this, RecomendacionIaActivity::class.java) // Intent explícito hacia la IA
        startActivity(intentIa) // abre la pantalla de IA
    }

    fun cerrarSesion(view: View) { // la llama android:onClick="cerrarSesion" de la X (más adelante hará signOut)
        val intentLogin = Intent(this, MainActivity::class.java) // Intent explícito de vuelta al Login
        intentLogin.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK // borra las pantallas anteriores
        startActivity(intentLogin) // abre el Login como pantalla nueva; la Lista se cierra sola
    }
}