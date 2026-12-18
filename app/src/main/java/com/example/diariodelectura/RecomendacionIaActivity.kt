package com.example.diariodelectura // paquete (carpeta lógica) donde vive esta clase

import android.os.Bundle // Bundle: estado guardado de la pantalla
import android.view.View // View: tipo del elemento tocado
import android.widget.EditText // EditText: campo de texto donde se escribe
import android.widget.TextView // TextView: texto que solo se muestra
import androidx.activity.enableEdgeToEdge // dibuja bajo las barras del sistema
import androidx.appcompat.app.AppCompatActivity // clase base de las pantallas
import androidx.core.view.ViewCompat // ayuda para trabajar con vistas
import androidx.core.view.WindowInsetsCompat // medidas de las barras del sistema
import androidx.lifecycle.lifecycleScope // lifecycleScope: espacio para tareas que esperan (como llamar a Gemini) y se cancelan si la pantalla se cierra
import com.google.firebase.Firebase // Firebase: punto de entrada a los servicios de Firebase
import com.google.firebase.ai.ai // ai: extensión que da acceso a Firebase AI Logic (Gemini)
import com.google.firebase.ai.type.GenerativeBackend // GenerativeBackend: elige qué servicio de Gemini se usa
import com.google.firebase.auth.FirebaseAuth // FirebaseAuth: para saber quién tiene la sesión abierta
import com.google.firebase.firestore.FirebaseFirestore // FirebaseFirestore: la base de datos en la nube
import kotlinx.coroutines.launch // launch: inicia una tarea que puede esperar sin congelar la pantalla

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
            return // sale de la función: no consulta Firestore ni llama a Gemini
        }

        val txtRespuesta = findViewById<TextView>(R.id.txtRespuestaIA) // busca el texto de la respuesta

        // NUEVO: si no hay internet, avisa en la zona de respuesta y no consulta nada
        if (!Conexion.hayInternet(this)) { // revisa la conexión
            txtRespuesta.text = getString(R.string.err_sin_conexion) // muestra "Sin conexión a internet..."
            return // sale de la función: no consulta Firestore ni llama a Gemini
        }

        txtRespuesta.text = getString(R.string.ia_leyendo) // texto de espera mientras se leen los libros
        view.isEnabled = false // desactiva el botón para evitar toques repetidos mientras se espera

        leerLibros(prompt, view) // lee los libros de Firestore y después pide la recomendación
    }

    // Lee los libros de la cuenta en Firestore (siempre datos frescos: se hace get() en cada pedido)
    private fun leerLibros(prompt: String, boton: View) {
        val txtRespuesta = findViewById<TextView>(R.id.txtRespuestaIA) // busca el texto de la respuesta
        val uid = FirebaseAuth.getInstance().currentUser!!.uid // UID de la cuenta; solo se usa para la ruta, no se envía a Gemini
        FirebaseFirestore.getInstance() // trae la base de datos del proyecto
            .collection("usuarios").document(uid).collection("libros") // la ruta: usuarios / UID / libros
            .get() // pide los documentos una vez
            .addOnCompleteListener(this) { respuesta -> // lo de las llaves corre cuando Firestore responde
                if (respuesta.isSuccessful) { // si Firestore respondió bien
                    val lista = StringBuilder() // texto donde se arma la lista de libros, una línea por libro
                    for (documento in respuesta.result) { // recorre cada libro recibido
                        val titulo = documento.getString("titulo") ?: "" // título; vacío si no existe
                        val autor = documento.getString("autor") ?: "" // autor; vacío si no existe
                        val genero = documento.getString("genero") ?: "" // género; vacío si no existe
                        val nota = (documento.getLong("nota") ?: 0L).toInt() // nota de 1 a 5, de Long a Int
                        val leidos = (documento.getLong("capitulosLeidos") ?: 0L).toInt() // capítulos leídos
                        val total = (documento.getLong("totalCapitulos") ?: 0L).toInt() // total de capítulos
                        // una línea por libro con sus datos; no incluye correo ni UID
                        lista.append("- $titulo, de $autor, género $genero, nota $nota de 5, capítulos leídos $leidos de $total\n")
                    }
                    if (lista.isEmpty()) { // si la cuenta no tiene libros
                        txtRespuesta.text = getString(R.string.ia_sin_libros) // avisa y NO llama a Gemini
                        boton.isEnabled = true // vuelve a activar el botón
                    } else { // si hay libros
                        txtRespuesta.text = getString(R.string.ia_pensando) // texto de espera mientras Gemini responde
                        pedirRecomendacion(prompt, lista.toString(), boton) // ahora sí se llama a Gemini
                    }
                } else { // si Firestore falló (sin internet, reglas, etc.)
                    val motivo = respuesta.exception?.message ?: "" // motivo del error; vacío si no hay
                    txtRespuesta.text = getString(R.string.ia_error, motivo) // muestra el error, sin cerrar la app
                    boton.isEnabled = true // vuelve a activar el botón
                }
            }
    }

    // Llama a Gemini con la instrucción armada con lo que escribió la persona y la lista de sus libros
    private fun pedirRecomendacion(prompt: String, libros: String, boton: View) {
        val txtRespuesta = findViewById<TextView>(R.id.txtRespuestaIA) // busca el texto de la respuesta
        // crea el modelo de Gemini; el nombre del modelo viene de strings.xml, no del código
        val modelo = Firebase.ai(backend = GenerativeBackend.googleAI())
            .generativeModel(getString(R.string.ia_modelo))
        // arma la instrucción: %1$s es lo que escribió la persona y %2$s es la lista de libros
        val instruccion = getString(R.string.ia_instruccion, prompt, libros)
        lifecycleScope.launch { // tarea que espera la respuesta sin congelar la pantalla
            try { // intenta pedir la respuesta
                val respuesta = modelo.generateContent(instruccion) // envía la instrucción a Gemini y espera
                txtRespuesta.text = respuesta.text ?: "" // muestra la respuesta; vacío si no llegó texto
            } catch (e: Exception) { // si falla (sin internet, cuota, etc.) la app no se cierra
                txtRespuesta.text = getString(R.string.ia_error, e.message ?: "") // muestra el error
            }
            boton.isEnabled = true // al terminar, vuelve a activar el botón
        }
    }

    fun volver(view: View) { // la llama android:onClick="volver" de la X
        finish() // cierra la IA y reaparece la Lista
    }
}