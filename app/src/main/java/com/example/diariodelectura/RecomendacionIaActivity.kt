package com.example.diariodelectura // paquete (carpeta lógica) donde vive esta clase

import android.os.Bundle // Bundle: estado guardado de la pantalla
import android.view.View // View: tipo del elemento tocado
import android.widget.EditText // EditText: campo de texto donde se escribe
import android.widget.TextView // TextView: texto que solo se muestra
import androidx.activity.enableEdgeToEdge // dibuja bajo las barras del sistema
import androidx.appcompat.app.AppCompatActivity // clase base de las pantallas
import androidx.core.view.ViewCompat // ayuda para trabajar con vistas
import androidx.core.view.WindowInsetsCompat // medidas de las barras del sistema

class RecomendacionIaActivity : AppCompatActivity() { // pantalla de recomendación
    override fun onCreate(savedInstanceState: Bundle?) { // se ejecuta al crear la pantalla
        super.onCreate(savedInstanceState) // código base de Android
        enableEdgeToEdge() // pantalla completa
        setContentView(R.layout.activity_recomendacion_ia) // dibuja activity_recomendacion_ia.xml
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets -> // escucha los márgenes de las barras
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars()) // mide las barras
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom) // deja ese espacio libre
            insets // devuelve las medidas ya usadas
        }
    }

    fun recomendar(view: View) { // la llama android:onClick="recomendar" del botón Recomendar
        val edtPrompt = findViewById<EditText>(R.id.edtPromptIA) // busca el campo donde se escribe
        val prompt = edtPrompt.text.toString().trim() // lee el texto y quita espacios de los bordes

        if (prompt.isEmpty()) { // si no escribió nada
            edtPrompt.error = getString(R.string.err_prompt_vacio) // muestra el error en el propio campo
            edtPrompt.requestFocus() // lleva el cursor al campo
            return // sale de la función: no sigue
        }

        val txtRespuesta = findViewById<TextView>(R.id.txtRespuestaIA) // busca el texto de la respuesta
        txtRespuesta.text = getString(R.string.respuesta_ia_ejemplo) // muestra una respuesta de ejemplo
    }

    fun volver(view: View) { // la llama android:onClick="volver" de la X
        finish() // cierra la IA y reaparece la Lista
    }
}