package com.example.diariodelectura // paquete (carpeta lógica) donde vive esta clase

import android.os.Bundle // Bundle: estado guardado de la pantalla
import android.widget.CheckBox // CheckBox: casilla que se marca o desmarca
import android.widget.TextView // TextView: texto que solo se muestra
import androidx.activity.enableEdgeToEdge // dibuja bajo las barras del sistema
import androidx.appcompat.app.AppCompatActivity // clase base de las pantallas
import androidx.core.view.ViewCompat // ayuda para trabajar con vistas
import androidx.core.view.WindowInsetsCompat // medidas de las barras del sistema

class DetalleLibroActivity : AppCompatActivity() { // pantalla con el detalle de un libro

    // companion object: valores compartidos que se usan sin crear la pantalla; son los "nombres de las cajas" del Intent
    companion object {
        const val EXTRA_TITULO = "titulo" // nombre de la caja del título
        const val EXTRA_AUTOR = "autor" // nombre de la caja del autor
        const val EXTRA_GENERO = "genero" // nombre de la caja del género
        const val EXTRA_NOTA = "nota" // nombre de la caja de la nota
        const val EXTRA_RESENA = "resena" // nombre de la caja de la reseña
        const val EXTRA_LEIDO = "leido" // nombre de la caja de "ya lo leyó"
        const val EXTRA_CAPITULOS_LEIDOS = "capitulos_leidos" // nombre de la caja de los capítulos leídos
        const val EXTRA_TOTAL_CAPITULOS = "total_capitulos" // nombre de la caja del total de capítulos
    }

    override fun onCreate(savedInstanceState: Bundle?) { // se ejecuta al crear la pantalla
        super.onCreate(savedInstanceState) // código base de Android
        enableEdgeToEdge() // pantalla completa
        setContentView(R.layout.activity_detalle_libro) // dibuja activity_detalle_libro.xml
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets -> // escucha los márgenes de las barras
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars()) // mide las barras
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom) // deja ese espacio libre
            insets // devuelve las medidas ya usadas
        }

        // Saca los datos de las cajas del Intent; "?: ''" pone un texto vacío si la caja llegó sin nada
        val titulo = intent.getStringExtra(EXTRA_TITULO) ?: "" // lee el título
        val autor = intent.getStringExtra(EXTRA_AUTOR) ?: "" // lee el autor
        val genero = intent.getStringExtra(EXTRA_GENERO) ?: "" // lee el género
        val nota = intent.getIntExtra(EXTRA_NOTA, 0) // lee la nota; 0 si no llegó
        val resena = intent.getStringExtra(EXTRA_RESENA) ?: "" // lee la reseña
        val leido = intent.getBooleanExtra(EXTRA_LEIDO, false) // lee si ya lo terminó; false si no llegó
        val capitulosLeidos = intent.getIntExtra(EXTRA_CAPITULOS_LEIDOS, 0) // lee los capítulos leídos; 0 si no llegó
        val totalCapitulos = intent.getIntExtra(EXTRA_TOTAL_CAPITULOS, 0) // lee el total de capítulos; 0 si no llegó

        findViewById<TextView>(R.id.txtTituloDetalle).text = titulo // muestra el título
        findViewById<TextView>(R.id.txtAutorDetalle).text = autor // muestra el autor
        findViewById<TextView>(R.id.txtGeneroDetalle).text = getString(R.string.detalle_genero_fmt, genero) // "Género: Ficción"
        findViewById<TextView>(R.id.txtNotaDetalle).text = getString(R.string.detalle_nota_fmt, nota) // "Nota: 5 de 5"
        findViewById<TextView>(R.id.txtCapitulosDetalle).text = getString(R.string.detalle_capitulos_fmt, capitulosLeidos, totalCapitulos) // "Capítulos leídos: 3 de 10"
        findViewById<TextView>(R.id.txtResenaDetalle).text = resena // muestra la reseña
        findViewById<CheckBox>(R.id.chkLeido).isChecked = leido // marca la casilla si ya lo leyó
    }
}