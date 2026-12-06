package com.example.diariodelectura // paquete (carpeta lógica) donde vive este objeto

// object: un solo objeto compartido por toda la app; aquí viven los libros de ejemplo
object LibrosRepository {

    // mutableListOf: lista que se puede modificar; la lista y el adaptador compartirán estos mismos datos
    val libros: MutableList<Libro> = mutableListOf(
        Libro(
            titulo = "Cien años de soledad",
            autor = "Gabriel García Márquez",
            genero = "Ficción",
            nota = 5,
            resena = "La saga de los Buendía en Macondo. Un clásico que mezcla lo real con lo mágico.",
            totalCapitulos = 20,
            capitulosLeidos = 12
        ),
        Libro(
            titulo = "La casa de los espíritus",
            autor = "Isabel Allende",
            genero = "Ficción",
            nota = 5,
            resena = "Tres generaciones de mujeres en una familia chilena marcada por la historia del país.",
            totalCapitulos = 14,
            capitulosLeidos = 14
        ),
        Libro(
            titulo = "Rayuela",
            autor = "Julio Cortázar",
            genero = "Ficción",
            nota = 4,
            resena = "Una novela que se puede leer en más de un orden. Exige paciencia, pero vale la pena.",
            totalCapitulos = 155,
            capitulosLeidos = 40
        ),
        Libro(
            titulo = "El Hobbit",
            autor = "J. R. R. Tolkien",
            genero = "Fantasía",
            nota = 5,
            resena = "El viaje de Bilbo con los enanos hacia la Montaña Solitaria. Aventura pura.",
            totalCapitulos = 19,
            capitulosLeidos = 7
        ),
        Libro(
            titulo = "Drácula",
            autor = "Bram Stoker",
            genero = "Otro",
            nota = 4,
            resena = "Novela de terror gótico contada con cartas y diarios. Atmósfera inquietante.",
            totalCapitulos = 27,
            capitulosLeidos = 0
        ),
        Libro(
            titulo = "Matar a un ruiseñor",
            autor = "Harper Lee",
            genero = "Ficción",
            nota = 5,
            resena = "La infancia de Scout y el juicio que cambia a su pueblo. Justicia y empatía.",
            totalCapitulos = 31,
            capitulosLeidos = 31
        )
    )
}