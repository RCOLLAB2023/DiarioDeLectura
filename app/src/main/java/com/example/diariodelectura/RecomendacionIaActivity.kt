package com.example.diariodelectura // paquete donde vive esta clase

import android.os.Bundle // estado guardado de la pantalla
import android.view.View // tipo del elemento tocado
import androidx.activity.enableEdgeToEdge // dibuja bajo las barras del sistema
import androidx.appcompat.app.AppCompatActivity // clase base de las pantallas
import androidx.core.view.ViewCompat // ayuda para vistas
import androidx.core.view.WindowInsetsCompat // medidas de las barras del sistema

class RecomendacionIaActivity : AppCompatActivity() { // pantalla de recomendación
    override fun onCreate(savedInstanceState: Bundle?) { // se ejecuta al crear la pantalla
        super.onCreate(savedInstanceState) // código base de Android
        enableEdgeToEdge() // pantalla completa
        setContentView(R.layout.activity_recomendacion_ia) // dibuja activity_recomendacion_ia.xml
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets -> // escucha los márgenes del sistema
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars()) // mide las barras
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom) // deja ese espacio libre
            insets // devuelve las medidas usadas
        }
    }

    fun volver(view: View) { // la llama android:onClick="volver" de la X
        finish() // cierra la IA y reaparece la Lista
    }
}