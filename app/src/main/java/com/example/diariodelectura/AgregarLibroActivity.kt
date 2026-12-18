package com.example.diariodelectura // paquete (carpeta lógica) donde vive esta clase

import android.os.Bundle // Bundle: estado guardado de la pantalla
import android.view.View // View: tipo del elemento tocado
import android.widget.EditText // EditText: campo donde se escribe
import android.widget.Spinner // Spinner: lista desplegable
import android.widget.Toast // Toast: mensaje corto que aparece y se va solo
import androidx.activity.enableEdgeToEdge // dibuja bajo las barras del sistema
import androidx.appcompat.app.AppCompatActivity // clase base de las pantallas
import androidx.core.view.ViewCompat // ayuda para trabajar con vistas
import androidx.core.view.WindowInsetsCompat // medidas de las barras del sistema
import com.google.firebase.auth.FirebaseAuth // FirebaseAuth: para saber quién tiene la sesión abierta
import com.google.firebase.firestore.FirebaseFirestore // FirebaseFirestore: la base de datos en la nube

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
        //region Variables
        val edtTitulo = findViewById<EditText>(R.id.edtTituloLibro) // busca el campo del título
        val edtAutor = findViewById<EditText>(R.id.edtAutor) // busca el campo del autor
        val edtTotal = findViewById<EditText>(R.id.edtTotalCapitulos) // busca el campo numérico del total de capítulos
        val edtResena = findViewById<EditText>(R.id.edtResena) // busca el campo de la reseña
        val spnGenero = findViewById<Spinner>(R.id.spnGenero) // busca la lista de géneros
        val spnCalificacion = findViewById<Spinner>(R.id.spnCalificacion) // busca la lista de notas

        val titulo = edtTitulo.text.toString().trim() // lee el título y quita espacios de los bordes
        val autor = edtAutor.text.toString().trim() // lee el autor y quita espacios de los bordes
        val total = edtTotal.text.toString().trim().toIntOrNull() // convierte el texto en número; si está vacío o no es número, da null
        //endregion

        //region Validaciones locales
        if (titulo.isEmpty()) { // si el título está vacío
            edtTitulo.error = getString(R.string.err_titulo_vacio) // muestra el error en el propio campo
            edtTitulo.requestFocus() // lleva el cursor al campo
            return // sale de la función: no sigue
        }
        if (autor.isEmpty()) { // si el autor está vacío
            edtAutor.error = getString(R.string.err_autor_vacio) // muestra el error en el campo del autor
            edtAutor.requestFocus() // lleva el cursor al campo
            return // sale de la función: no sigue
        }
        if (total == null || total < 1) { // si no es un número, o es menor que 1
            edtTotal.error = getString(R.string.err_total_invalido) // muestra el error en el campo numérico
            edtTotal.requestFocus() // lleva el cursor al campo
            return // sale de la función: no sigue
        }
        //endregion

        // NUEVO: si no hay internet, avisa y no intenta guardar (sin red, Firestore dejaría la escritura esperando en silencio)
        if (!Conexion.hayInternet(this)) { // revisa la conexión
            Toast.makeText(this, R.string.err_sin_conexion, Toast.LENGTH_LONG).show() // muestra "Sin conexión a internet..."
            return // sale de la función: no guarda y la app sigue funcionando
        }

        val genero = spnGenero.selectedItem.toString() // opción elegida en la lista de géneros
        val nota = spnCalificacion.selectedItem.toString().toInt() // opción elegida (1 a 5) convertida en número
        val resena = edtResena.text.toString().trim() // lee la reseña (es opcional, puede quedar vacía)

        val uid = FirebaseAuth.getInstance().currentUser!!.uid // UID de la cuenta con sesión abierta; !! porque a esta pantalla solo se llega con sesión
        val datos = hashMapOf<String, Any>( // arma los campos del documento: nombre del campo to valor
            "titulo" to titulo, // campo de texto: título
            "autor" to autor, // campo de texto: autor
            "genero" to genero, // campo de texto: género
            "nota" to nota, // campo numérico: nota de 1 a 5
            "resena" to resena, // campo de texto: reseña
            "totalCapitulos" to total, // campo numérico: lo escribió la persona
            "capitulosLeidos" to 0 // campo numérico: parte en 0 y el botón +1 lo sube
        )

        val db = FirebaseFirestore.getInstance() // trae la base de datos del proyecto
        db.collection("usuarios").document(uid).collection("libros") // la ruta: usuarios / UID / libros
            .add(datos) // crea un documento nuevo con un ID inventado por Firestore
            .addOnCompleteListener(this) { entregado -> // lo de las llaves corre cuando Firestore responde
                if (entregado.isSuccessful) { // si se guardó
                    Toast.makeText(this, R.string.msg_libro_guardado, Toast.LENGTH_SHORT).show() // avisa que se guardó
                    finish() // cierra el formulario y reaparece la Lista
                } else { // si falló
                    val motivo = entregado.exception?.message ?: "" // motivo del error; texto vacío si no hay
                    Toast.makeText(this, getString(R.string.err_no_se_pudo_guardar, motivo), Toast.LENGTH_LONG).show() // muestra el motivo y se queda en el formulario
                }
            }
    }

    fun volver(view: View) { // la llama android:onClick="volver" del botón Volver
        finish() // cierra esta pantalla y reaparece la Lista
    }
}