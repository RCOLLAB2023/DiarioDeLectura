package com.example.diariodelectura // paquete (carpeta lógica) donde vive esta clase

import android.os.Bundle // Bundle: estado guardado de la pantalla
import android.view.View // View: tipo del elemento tocado
import android.widget.CompoundButton // CompoundButton: clase base de los interruptores (Switch) y casillas
import android.widget.EditText // EditText: campo donde se escribe
import android.widget.Spinner // Spinner: lista desplegable
import android.widget.Toast // Toast: mensaje corto que aparece y se va solo
import androidx.activity.enableEdgeToEdge // dibuja bajo las barras del sistema
import androidx.appcompat.app.AppCompatActivity // clase base de las pantallas
import androidx.core.view.ViewCompat // ayuda para trabajar con vistas
import androidx.core.view.WindowInsetsCompat // medidas de las barras del sistema

class AgregarLibroActivity : AppCompatActivity() { // pantalla para agregar un libro
    override fun onCreate(savedInstanceState: Bundle?) { // se ejecuta al crear la pantalla
        super.onCreate(savedInstanceState) // código base de Android
        enableEdgeToEdge() // pantalla completa
        setContentView(R.layout.activity_agregar_libro) // dibuja activity_agregar_libro.xml
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets -> // escucha los márgenes de las barras
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars()) // mide las barras
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom) // deja ese espacio libre
            insets // devuelve las medidas ya usadas
        }
    }

    fun guardarLibro(view: View) { // la llama android:onClick="guardarLibro" del botón Guardar
        val edtTitulo = findViewById<EditText>(R.id.edtTituloLibro) // busca el campo del título
        val edtAutor = findViewById<EditText>(R.id.edtAutor) // busca el campo del autor
        val spnGenero = findViewById<Spinner>(R.id.spnGenero) // busca la lista de géneros
        val spnCalificacion = findViewById<Spinner>(R.id.spnCalificacion) // busca la lista de notas
        val swFavorito = findViewById<CompoundButton>(R.id.swFavorito) // busca el interruptor de favorito

        val titulo = edtTitulo.text.toString().trim() // lee el título y quita espacios de los bordes
        val autor = edtAutor.text.toString().trim() // lee el autor y quita espacios de los bordes

        if (titulo.isEmpty()) { // si el título está vacío
            edtTitulo.error = getString(R.string.err_titulo_vacio) // muestra el error en el propio campo
            edtTitulo.requestFocus() // lleva el cursor al campo
            return // sale de la función: no sigue
        }

        val genero = spnGenero.selectedItem.toString() // opción elegida en la lista de géneros
        val nota = spnCalificacion.selectedItem.toString() // opción elegida en la lista de notas
        val favorito = if (swFavorito.isChecked) "Sí" else "No" // convierte el interruptor en texto

        val mensaje = getString(R.string.toast_libro_leido, titulo, autor, genero, nota, favorito) // rellena los huecos %1$s...%5$s
        Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show() // muestra el mensaje largo en pantalla
    }

    fun volver(view: View) { // la llama android:onClick="volver" del botón Volver
        finish() // cierra esta pantalla y reaparece la Lista
    }
}