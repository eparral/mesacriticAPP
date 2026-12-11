package cl.mesacritica.app
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
class VisitaAdapter(private val datos: List<Visita>, private val incrementar: (Visita) -> Unit, private val abrir: (Visita) -> Unit) : RecyclerView.Adapter<VisitaAdapter.Fila>() {
    class Fila(view: View) : RecyclerView.ViewHolder(view) {
        val nombre = view.findViewById<TextView>(R.id.txtNombreFila)
        val comentario = view.findViewById<TextView>(R.id.txtComentarioFila)
        val visitas = view.findViewById<TextView>(R.id.txtVisitasFila)
        val sumar = view.findViewById<View>(R.id.btnSumar)
    }
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Fila =
        Fila(LayoutInflater.from(parent.context).inflate(R.layout.item_visita, parent, false))
    override fun getItemCount() = datos.size
    override fun onBindViewHolder(holder: Fila, position: Int) {
        val visita = datos[position]
        holder.nombre.text = visita.restaurante
        holder.comentario.text = listOf(visita.categoria, visita.comentario).filter { it.isNotBlank() }.joinToString(" · ")
        holder.visitas.text = "Visitas: ${visita.visitas}"
        holder.sumar.setOnClickListener {
            val i = holder.bindingAdapterPosition
            if (i != RecyclerView.NO_POSITION) incrementar(datos[i])
        }
        holder.itemView.setOnClickListener {
            val i = holder.bindingAdapterPosition
            if (i != RecyclerView.NO_POSITION) abrir(datos[i])
        }
    }
}
