package com.example.diariodelectura // paquete (carpeta lógica) donde vive esta clase

import android.content.Intent // Intent: mensaje que le pide a Android abrir otra pantalla
import android.os.Bundle // Bundle: estado guardado de la pantalla, llega a onCreate
import android.util.Patterns // Patterns: formatos ya hechos por Android, como el del correo
import android.view.View // View: tipo del botón o texto que se toca y llama a la función
import android.widget.Button // Button: botón
import android.widget.EditText // EditText: campo donde se escribe
import android.widget.Toast // Toast: mensaje corto que aparece y se va solo
import androidx.activity.enableEdgeToEdge // permite dibujar la app bajo las barras del sistema
import androidx.appcompat.app.AppCompatActivity // clase base de todas las pantallas
import androidx.core.view.ViewCompat // ayuda para trabajar con vistas
import androidx.core.view.WindowInsetsCompat // medidas de las barras del sistema
import com.google.firebase.FirebaseNetworkException // error de Firebase: no hay conexión a internet
import com.google.firebase.auth.FirebaseAuth // FirebaseAuth: la puerta de entrada a la autenticación de Firebase
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException // error: contraseña o credenciales incorrectas
import com.google.firebase.auth.FirebaseAuthInvalidUserException // error: esa cuenta no existe o fue deshabilitada

class MainActivity : AppCompatActivity() { // MainActivity es la pantalla de Login
    override fun onCreate(savedInstanceState: Bundle?) { // Android la llama al crear la pantalla
        super.onCreate(savedInstanceState) // ejecuta el código base de Android

        // Sesión recordada: Firebase guarda al usuario en el teléfono; currentUser es null si nadie ha ingresado
        if (FirebaseAuth.getInstance().currentUser != null) { // si ya hay un usuario con sesión iniciada
            startActivity(Intent(this, ListaLibrosActivity::class.java)) // salta el Login y abre la Lista
            finish() // cierra el Login para que "atrás" no vuelva a él
            return // sale de onCreate: no hace falta dibujar el Login
        }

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
        val btnIngresar = findViewById<Button>(R.id.btnIngresar) // busca el botón Ingresar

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

        if (clave.length < 6) { // si la contraseña tiene menos de 6 caracteres (se rechaza sin consultar a Firebase)
            edtClave.error = getString(R.string.err_clave_corta) // muestra el error en el campo
            edtClave.requestFocus() // lleva el cursor al campo
            return // sale de la función
        }

        // Los datos tienen buen formato: ahora se consulta a Firebase.
        btnIngresar.isEnabled = false // desactiva el botón para que no se toque dos veces mientras espera

        FirebaseAuth.getInstance().signInWithEmailAndPassword(correo, clave) // pide a Firebase iniciar sesión (corre en segundo plano)
            .addOnCompleteListener(this) { tarea -> // se ejecuta cuando Firebase responde; "tarea" trae el resultado
                btnIngresar.isEnabled = true // vuelve a activar el botón

                if (tarea.isSuccessful) { // si Firebase aceptó el correo y la contraseña
                    Toast.makeText(this, R.string.msg_bienvenida, Toast.LENGTH_SHORT).show() // Toast de bienvenida
                    startActivity(Intent(this, ListaLibrosActivity::class.java)) // abre la Lista de libros
                    finish() // cierra el Login para que "atrás" no vuelva a él
                } else { // si Firebase devolvió un error
                    val error = tarea.exception // guarda el error para revisar de qué tipo es
                    if (error is FirebaseAuthInvalidCredentialsException || error is FirebaseAuthInvalidUserException) { // contraseña mala o cuenta inexistente
                        Toast.makeText(this, R.string.err_login_invalido, Toast.LENGTH_LONG).show() // Toast de error; se queda en el Login
                    } else if (error is FirebaseNetworkException) { // no hay internet
                        Toast.makeText(this, R.string.err_sin_conexion, Toast.LENGTH_LONG).show() // avisa que falta conexión
                    } else { // cualquier otro error
                        Toast.makeText(this, R.string.err_login_generico, Toast.LENGTH_LONG).show() // mensaje general
                    }
                }
            }
    }
}