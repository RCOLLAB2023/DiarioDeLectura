package com.example.diariodelectura // paquete (carpeta lógica) donde vive esta clase

import android.os.Bundle // Bundle: estado guardado de la pantalla
import android.util.Patterns // Patterns: formatos ya hechos por Android, como el del correo
import android.view.View // View: tipo del elemento tocado
import android.widget.Button // Button: botón
import android.widget.CheckBox // CheckBox: casilla que se marca o desmarca
import android.widget.EditText // EditText: campo donde se escribe
import android.widget.RadioGroup // RadioGroup: grupo de opciones donde solo se elige una
import android.widget.Toast // Toast: mensaje corto que aparece y se va solo
import androidx.activity.enableEdgeToEdge // dibuja bajo las barras del sistema
import androidx.appcompat.app.AppCompatActivity // clase base de las pantallas
import androidx.core.view.ViewCompat // ayuda para trabajar con vistas
import androidx.core.view.WindowInsetsCompat // medidas de las barras del sistema
import com.google.firebase.auth.FirebaseAuth // FirebaseAuth: la puerta de entrada a la autenticación de Firebase
import com.google.firebase.auth.FirebaseAuthUserCollisionException // error de Firebase: ese correo ya tiene cuenta
import android.widget.RadioButton // RadioButton: cada opción del grupo de género

class RegistroActivity : AppCompatActivity() { // pantalla de registro
    override fun onCreate(savedInstanceState: Bundle?) { // se ejecuta al crear la pantalla
        super.onCreate(savedInstanceState) // código base de Android
        enableEdgeToEdge() // pantalla completa
        setContentView(R.layout.activity_registro) // dibuja activity_registro.xml
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets -> // escucha los márgenes de las barras
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars()) // mide las barras
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom) // deja ese espacio libre
            insets // devuelve las medidas ya usadas
        }
    }

    fun crearCuenta(view: View) { // la llama android:onClick="crearCuenta" del botón Crear cuenta
        val edtNombre = findViewById<EditText>(R.id.edtNombre) // busca el campo del nombre
        val edtCorreo = findViewById<EditText>(R.id.edtCorreoRegistro) // busca el campo del correo
        val edtClave = findViewById<EditText>(R.id.edtClaveRegistro) // busca el campo de la contraseña
        val edtRepetir = findViewById<EditText>(R.id.edtRepetirClave) // busca el campo de repetir contraseña
        val rgGenero = findViewById<RadioGroup>(R.id.rgGeneroLiterario) // busca el grupo de géneros
        val chkTerminos = findViewById<CheckBox>(R.id.chkTerminos) // busca la casilla de términos
        val btnCrear = findViewById<Button>(R.id.btnCrearCuenta) // busca el botón Crear cuenta

        val nombre = edtNombre.text.toString().trim() // lee el nombre sin espacios de los bordes
        val correo = edtCorreo.text.toString().trim() // lee el correo sin espacios de los bordes
        val clave = edtClave.text.toString() // lee la contraseña tal cual
        val repetir = edtRepetir.text.toString() // lee la repetición tal cual

        if (nombre.isEmpty()) { // si el nombre está vacío
            edtNombre.error = getString(R.string.err_nombre_vacio) // muestra el error en el campo
            edtNombre.requestFocus() // lleva el cursor al campo
            return // sale de la función: no sigue
        }

        if (correo.isEmpty()) { // si el correo está vacío
            edtCorreo.error = getString(R.string.err_correo_vacio) // muestra el error en el campo
            edtCorreo.requestFocus() // lleva el cursor al campo
            return // sale de la función
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(correo).matches()) { // si el texto NO tiene forma de correo
            edtCorreo.error = getString(R.string.err_correo_invalido) // muestra el error en el campo
            edtCorreo.requestFocus() // lleva el cursor al campo
            return // sale de la función
        }

        if (clave.length < 6) { // Firebase exige mínimo 6 caracteres
            edtClave.error = getString(R.string.err_clave_corta) // muestra el error en el campo
            edtClave.requestFocus() // lleva el cursor al campo
            return // sale de la función
        }

        if (repetir != clave) { // si la repetición no es igual a la contraseña
            edtRepetir.error = getString(R.string.err_claves_distintas) // muestra el error en el campo
            edtRepetir.requestFocus() // lleva el cursor al campo
            return // sale de la función
        }

        if (rgGenero.checkedRadioButtonId == -1) { // -1 significa que no hay ninguna opción elegida
            Toast.makeText(this, R.string.err_genero_no_elegido, Toast.LENGTH_SHORT).show() // avisa con un mensaje
            return // sale de la función
        }

        if (!chkTerminos.isChecked) { // si la casilla no está marcada
            Toast.makeText(this, R.string.err_terminos, Toast.LENGTH_SHORT).show() // avisa con un mensaje
            return // sale de la función
        }

        // Todo es válido: ahora se crea la cuenta en Firebase.
        btnCrear.isEnabled = false // desactiva el botón para que no se toque dos veces mientras espera
        val auth = FirebaseAuth.getInstance() // obtiene el objeto de autenticación de Firebase

        auth.createUserWithEmailAndPassword(correo, clave) // pide a Firebase crear la cuenta (corre en segundo plano)
            .addOnCompleteListener(this) { tarea -> // se ejecuta cuando Firebase responde; "tarea" trae el resultado
                btnCrear.isEnabled = true // vuelve a activar el botón

                if (tarea.isSuccessful) { // si la cuenta se creó bien
                    auth.signOut() // Firebase deja la sesión abierta al registrar; la cerramos para que entre por el Login
                    val opcionGenero = findViewById<RadioButton>(rgGenero.checkedRadioButtonId) // busca la opción de género marcada (ya se validó que hay una)
                    val textoGenero = opcionGenero.text.toString() // lee el texto de esa opción, por ejemplo "Femenino"
                    Toast.makeText(this, getString(R.string.msg_registro_ok, nombre, textoGenero), Toast.LENGTH_LONG).show() // Toast con el nombre y el género elegido
                    finish() // cierra el Registro y vuelve al Login
                } else { // si Firebase devolvió un error
                    if (tarea.exception is FirebaseAuthUserCollisionException) { // si el error es "ese correo ya existe"
                        edtCorreo.error = getString(R.string.err_correo_duplicado) // muestra el error en el campo del correo
                        edtCorreo.requestFocus() // lleva el cursor al campo
                    } else { // cualquier otro error (sin internet, etc.)
                        Toast.makeText(this, R.string.err_registro_generico, Toast.LENGTH_LONG).show() // mensaje general
                    }
                }
            }
    }

    fun irAlLogin(view: View) { // la llama android:onClick="irAlLogin" del texto "Ingresa"
        finish() // cierra el Registro y vuelve al Login
    }
}