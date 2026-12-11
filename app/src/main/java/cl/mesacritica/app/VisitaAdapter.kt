package cl.mesacritica.app

import android.view.*
import android.widget.*
import androidx.recyclerview.widget.*
import androidx.recyclerview.widget.ListAdapter

class VisitaAdapter(
    private val incrementar: (Visita) -> Unit,
    private val favorito: (Visita) -> Unit,
    private val abrir: (Visita) -> Unit
) : ListAdapter<Visita, VisitaAdapter.Fila>(object : DiffUtil.ItemCallback<Visita>() {
    override fun areItemsTheSame(a: Visita, b: Visita) = a.id == b.id
    override fun areContentsTheSame(a: Visita, b: Visita) = a == b
}) {
    class Fila(view: View) : RecyclerView.ViewHolder(view) {
        val nombre = view.findViewById<TextView>(R.id.txtNombreFila)
        val comentario = view.findViewById<TextView>(R.id.txtComentarioFila)
        val visitas = view.findViewById<TextView>(R.id.txtVisitasFila)
        val tipo = view.findViewById<TextView>(R.id.tipoFila)
        val nota = view.findViewById<TextView>(R.id.notaFila)
        val imagen = view.findViewById<ImageView>(R.id.foto)
        val marcar = view.findViewById<ImageButton>(R.id.marcar)
        val sumar = view.findViewById<View>(R.id.btnSumar)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        Fila(LayoutInflater.from(parent.context).inflate(R.layout.item_visita, parent, false))

    override fun onBindViewHolder(holder: Fila, position: Int) = with(holder) {
        val visita = getItem(position)
        val contexto = itemView.context
        nombre.text = visita.restaurante
        tipo.text = visita.categoria
        comentario.text = visita.comentario
        visitas.text = visita.contador(contexto)
        nota.text = contexto.getString(R.string.ritmo, visita.nota(contexto), visita.costo(contexto))
        imagen.setImageResource(visita.foto)
        marcar.setColorFilter(contexto.getColor(if (visita.favorito) R.color.acento else R.color.secundario))
        marcar.contentDescription = contexto.getString(if (visita.favorito) R.string.quitar else R.string.favorito)
        marcar.setOnClickListener { favorito(visita) }
        sumar.setOnClickListener { incrementar(visita) }
        itemView.setOnClickListener { abrir(visita) }
    }
}
