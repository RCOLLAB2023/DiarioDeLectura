package com.example.diariodelectura // paquete (carpeta lógica) donde vive esta clase

import android.content.Intent // Intent: mensaje que le pide a Android abrir otra pantalla
import android.os.Bundle // Bundle: estado guardado de la pantalla, llega a onCreate
import android.view.View // View: tipo del botón o texto que se toca y llama a la función
import androidx.activity.enableEdgeToEdge // permite dibujar la app bajo las barras del sistema
import androidx.appcompat.app.AppCompatActivity // clase base de todas las pantallas
import androidx.core.view.ViewCompat // ayuda para trabajar con vistas
import androidx.core.view.WindowInsetsCompat // medidas de las barras del sistema

class MainActivity : AppCompatActivity() { // MainActivity es la pantalla de Login
    override fun onCreate(savedInstanceState: Bundle?) { // Android la llama al crear la pantalla
        super.onCreate(savedInstanceState) // ejecuta el código base de Android
        enableEdgeToEdge() // la app ocupa toda la pantalla
        setContentView(R.layout.activity_main) // dibuja el XML activity_main.xml
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets -> // escucha los márgenes del sistema
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars()) // mide barra de estado y de navegación
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom) // deja ese espacio libre
            insets // devuelve las medidas ya usadas
        }
    }

    fun irARegistro(view: View) { // la llama android:onClick="irARegistro" del texto del Login
        val intentRegistro = Intent(this, RegistroActivity::class.java) // Intent explícito: de esta pantalla a Registro
        startActivity(intentRegistro) // abre la pantalla de Registro (el Login queda debajo)
    }

    fun ingresar(view: View) { // la llama android:onClick="ingresar" del botón Ingresar
        val intentLista = Intent(this, ListaLibrosActivity::class.java) // Intent explícito: de Login a la Lista
        startActivity(intentLista) // abre la Lista (por ahora sin validar; se valida en el Commit 4)
        finish() // cierra el Login: el botón atrás ya no vuelve aquí
    }
}