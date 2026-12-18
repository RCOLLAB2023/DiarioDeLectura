package com.example.diariodelectura // paquete (carpeta lógica) donde vive esta clase

import android.content.Context // Context: acceso a los servicios del teléfono
import android.net.ConnectivityManager // ConnectivityManager: administra el estado de la red
import android.net.NetworkCapabilities // NetworkCapabilities: describe qué puede hacer la red actual

// object: una sola copia compartida, se usa como Conexion.hayInternet(this) desde cualquier pantalla
object Conexion {
    // Devuelve true si el teléfono tiene una red con salida a internet, y false si no (por ejemplo, en modo avión)
    fun hayInternet(contexto: Context): Boolean {
        val administrador = contexto.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager // pide el administrador de red
        val red = administrador.activeNetwork ?: return false // red activa; si no hay ninguna, no hay internet
        val capacidades = administrador.getNetworkCapabilities(red) ?: return false // qué puede hacer esa red; si no se sabe, no hay internet
        return capacidades.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) // true si la red llega a internet
    }
}

