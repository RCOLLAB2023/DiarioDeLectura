package com.example.diariodelectura // paquete (carpeta lógica) donde vive esta clase

// data class: clase pensada solo para guardar datos; Kotlin le crea toString, equals y copy solos
data class Libro(
    val id: String, // ID del documento en Firestore: el +1 y Eliminar lo usan para saber qué documento cambiar
    val titulo: String, // título del libro (val: no cambia nunca)
    val autor: String, // autor del libro
    val genero: String, // género literario
    val nota: Int, // calificación de 1 a 5
    val resena: String, // reseña corta
    val totalCapitulos: Int, // cuántos capítulos tiene el libro
    var capitulosLeidos: Int // cuántos lleva leídos (var: cambia al tocar el botón +1)
)