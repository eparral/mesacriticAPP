package cl.mesacritica.app

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.DocumentSnapshot

data class Visita(
    val restaurante: String, val comentario: String, val visitas: Long,
    val categoria: String, val id: String
)

fun misVisitas() = FirebaseAuth.getInstance().currentUser?.let {
    FirebaseFirestore.getInstance().collection("usuarios").document(it.uid).collection("visitas")
}

fun DocumentSnapshot.visita(): Visita? {
    val nombre = getString("restaurante") ?: return null
    return Visita(nombre, getString("comentario").orEmpty(), getLong("visitas") ?: 0L,
        getString("categoria").orEmpty(), id)
}
