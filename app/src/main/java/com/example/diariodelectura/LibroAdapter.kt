package com.example.diariodelectura // paquete (carpeta lógica) donde vive esta clase

import android.view.LayoutInflater // LayoutInflater: convierte un XML de layout en una vista real
import android.view.View // View: tipo base de cualquier elemento de pantalla
import android.view.ViewGroup // ViewGroup: contenedor de vistas, aquí la lista que contiene las filas
import android.widget.Button // Button: botón
import android.widget.TextView // TextView: texto que solo se muestra
import android.widget.Toast // Toast: mensaje corto que aparece y se va solo
import androidx.recyclerview.widget.RecyclerView // RecyclerView: lista que reutiliza las filas al hacer scroll

// El adaptador recibe la lista de libros y una función opcional que se ejecuta al tocar una fila.
// ": (Libro) -> Unit = {}" significa: una función que recibe un Libro y no devuelve nada; por defecto no hace nada.
class LibroAdapter(
    private val libros: MutableList<Libro>, // la lista de libros que se va a mostrar
    private val alTocarFila: (Libro) -> Unit = {} // qué hacer cuando se toca una tarjeta
) : RecyclerView.Adapter<LibroAdapter.LibroViewHolder>() { // hereda de RecyclerView.Adapter y usa nuestro ViewHolder

    // ViewHolder: guarda las referencias a las vistas de UNA fila para no buscarlas con findViewById cada vez
    class LibroViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val txtTitulo: TextView = itemView.findViewById(R.id.txtTituloItem) // título del libro
        val txtAutor: TextView = itemView.findViewById(R.id.txtAutorItem) // autor del libro
        val txtGeneroNota: TextView = itemView.findViewById(R.id.txtGeneroNotaItem) // género y nota
        val txtProgreso: TextView = itemView.findViewById(R.id.txtProgresoItem) // capítulos leídos de total
        val btnSumar: Button = itemView.findViewById(R.id.btnSumarCapitulo) // botón +1
    }

    // Android la llama cuando necesita crear una fila nueva (solo unas pocas veces, luego las reutiliza)
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LibroViewHolder {
        val vista = LayoutInflater.from(parent.context) // prepara el inflador usando el contexto de la lista
            .inflate(R.layout.item_libro, parent, false) // convierte item_libro.xml en una vista (false: aún no la agrega)
        return LibroViewHolder(vista) // devuelve el ViewHolder con esa vista
    }

    // Android pregunta cuántas filas hay en total
    override fun getItemCount(): Int = libros.size // una fila por cada libro de la lista

    // Android la llama para llenar una fila con los datos del libro que está en esa posición
    override fun onBindViewHolder(holder: LibroViewHolder, position: Int) {
        val libro = libros[position] // toma el libro de esa posición
        val contexto = holder.itemView.context // contexto necesario para getString y Toast

        holder.txtTitulo.text = libro.titulo // pone el título
        holder.txtAutor.text = libro.autor // pone el autor
        holder.txtGeneroNota.text = contexto.getString(R.string.item_genero_nota, libro.genero, libro.nota) // "Ficción · Nota 5/5"
        holder.txtProgreso.text = contexto.getString(R.string.item_progreso, libro.capitulosLeidos, libro.totalCapitulos) // "Capítulos: 12 de 20"

        holder.btnSumar.setOnClickListener { // qué pasa al tocar el botón +1
            if (libro.capitulosLeidos < libro.totalCapitulos) { // si todavía le faltan capítulos
                libro.capitulosLeidos++ // suma un capítulo leído (por eso capitulosLeidos es var)
                val posicionActual = holder.adapterPosition // posición actual de esta fila en la lista
                if (posicionActual != RecyclerView.NO_POSITION) { // comprueba que la fila siga existiendo
                    notifyItemChanged(posicionActual) // vuelve a dibujar solo esta fila con el dato nuevo
                }
            } else { // si ya leyó todos
                Toast.makeText(contexto, R.string.msg_todos_capitulos, Toast.LENGTH_SHORT).show() // avisa con un mensaje
            }
        }

        holder.itemView.setOnClickListener { // qué pasa al tocar la tarjeta completa
            alTocarFila(libro) // ejecuta la función que nos pasaron, enviándole el libro tocado
        }
    }
}