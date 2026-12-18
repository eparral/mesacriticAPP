package cl.mesacritica.app

import android.content.Context
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.*
import java.text.NumberFormat
import java.util.Locale

data class Visita(
    val id: String, val restaurante: String, val comentario: String, val visitas: Long,
    val categoria: String, val direccion: String,
    val precio: Long?, val fecha: String, val estrellas: Int?, val favorito: Boolean
) {
    val foto get() = when (categoria) {
        "Sushi" -> R.drawable.sushi
        "Pizza", "Italiana" -> R.drawable.pizza
        "Cafetería" -> R.drawable.cafe
        "Vegetariana", "Peruana" -> R.drawable.plato
        else -> R.drawable.mesa
    }

    fun nota(c: Context) = estrellas?.let { "★".repeat(it) + "☆".repeat(5 - it) }
        ?: c.getString(R.string.sin_nota)

    fun costo(c: Context) = precio?.let {
        NumberFormat.getCurrencyInstance(Locale("es", "CL")).format(it)
    } ?: c.getString(R.string.sin_precio)

    fun contador(c: Context) = c.resources.getQuantityString(
        R.plurals.visitas_contador,
        visitas.coerceIn(0L, Int.MAX_VALUE.toLong()).toInt(),
        visitas
    )
}

fun miPerfil() = FirebaseAuth.getInstance().currentUser?.let {
    FirebaseFirestore.getInstance().collection("usuarios").document(it.uid)
}

fun misVisitas() = miPerfil()?.collection("visitas")

fun DocumentSnapshot.visita(): Visita? {
    val nombre = getString("restaurante") ?: return null
    return Visita(id, nombre, getString("comentario").orEmpty(), getLong("visitas") ?: 0L,
        getString("categoria").orEmpty(), getString("direccion").orEmpty(),
        getLong("precio"), getString("fecha").orEmpty(),
        getLong("estrellas")?.toInt()?.takeIf { it in 1..5 }, getBoolean("favorito") == true)
}

fun Pantalla.cambiarFavorito(visita: Visita) {
    misVisitas()?.document(visita.id)?.update("favorito", !visita.favorito)
        ?.addOnFailureListener(this) { aviso(R.string.fallo) }
}
