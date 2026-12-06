package com.example.diariodelectura // paquete (carpeta lógica) donde vive esta clase

import android.content.Intent // Intent: mensaje que le pide a Android abrir otra pantalla
import android.os.Bundle // Bundle: estado guardado de la pantalla
import android.view.View // View: tipo del botón tocado
import androidx.activity.enableEdgeToEdge // dibuja bajo las barras del sistema
import androidx.appcompat.app.AppCompatActivity // clase base de las pantallas
import androidx.core.view.ViewCompat // ayuda para trabajar con vistas
import androidx.core.view.WindowInsetsCompat // medidas de las barras del sistema
import androidx.recyclerview.widget.LinearLayoutManager // organiza las filas una debajo de otra
import androidx.recyclerview.widget.RecyclerView // la lista que reutiliza filas
import com.google.firebase.auth.FirebaseAuth // FirebaseAuth: la puerta de entrada a la autenticación de Firebase

class ListaLibrosActivity : AppCompatActivity() { // pantalla con la lista de libros
    override fun onCreate(savedInstanceState: Bundle?) { // se ejecuta al crear la pantalla
        super.onCreate(savedInstanceState) // código base de Android
        enableEdgeToEdge() // pantalla completa
        setContentView(R.layout.activity_lista_libros) // dibuja activity_lista_libros.xml
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets -> // escucha los márgenes de las barras
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars()) // mide las barras
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom) // deja ese espacio libre
            insets // devuelve las medidas ya usadas
        }

        val rvLibros = findViewById<RecyclerView>(R.id.rvLibros) // busca la lista en el layout
        rvLibros.layoutManager = LinearLayoutManager(this) // le dice que ponga las filas en vertical
        // Segundo parámetro: la función que se ejecuta al tocar una tarjeta; "libro" es la tarjeta tocada
        rvLibros.adapter = LibroAdapter(LibrosRepository.libros) { libro -> abrirDetalle(libro) }
    }

    private fun abrirDetalle(libro: Libro) { // arma el viaje al Detalle llevando los datos del libro
        val intent = Intent(this, DetalleLibroActivity::class.java) // mensaje: abrir la pantalla Detalle
        intent.putExtra(DetalleLibroActivity.EXTRA_TITULO, libro.titulo) // mete el título en el mensaje
        intent.putExtra(DetalleLibroActivity.EXTRA_AUTOR, libro.autor) // mete el autor
        intent.putExtra(DetalleLibroActivity.EXTRA_GENERO, libro.genero) // mete el género
        intent.putExtra(DetalleLibroActivity.EXTRA_NOTA, libro.nota) // mete la nota (número)
        intent.putExtra(DetalleLibroActivity.EXTRA_RESENA, libro.resena) // mete la reseña
        intent.putExtra(DetalleLibroActivity.EXTRA_CAPITULOS_LEIDOS, libro.capitulosLeidos) // mete los capítulos leídos (número)
        intent.putExtra(DetalleLibroActivity.EXTRA_TOTAL_CAPITULOS, libro.totalCapitulos) // mete el total de capítulos (número)
        intent.putExtra(DetalleLibroActivity.EXTRA_LEIDO, libro.capitulosLeidos >= libro.totalCapitulos) // true si ya lo terminó
        startActivity(intent) // abre el Detalle
    }

    fun irAAgregar(view: View) { // la llama android:onClick="irAAgregar" del botón + Agregar
        startActivity(Intent(this, AgregarLibroActivity::class.java)) // abre la pantalla Agregar libro
    }

    fun irARecomendacion(view: View) { // la llama android:onClick="irARecomendacion" del botón Pedir IA
        startActivity(Intent(this, RecomendacionIaActivity::class.java)) // abre la pantalla de recomendación
    }

    fun cerrarSesion(view: View) { // la llama android:onClick="cerrarSesion" de la X
        FirebaseAuth.getInstance().signOut() // le dice a Firebase que olvide al usuario: ya no queda sesión guardada
        val intent = Intent(this, MainActivity::class.java) // prepara la ida al Login
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK // borra las pantallas anteriores
        startActivity(intent) // abre el Login
    }
}