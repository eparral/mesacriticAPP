package cl.mesacritica.app
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.ListenerRegistration

class ListaActivity : AppCompatActivity() {
    private var escucha: ListenerRegistration? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_lista)
        findViewById<RecyclerView>(R.id.recyclerVisitas).layoutManager = LinearLayoutManager(this)
    }

    override fun onStart() {
        super.onStart()
        val coleccion = misVisitas() ?: return salir(findViewById(R.id.btnSalir))
        val lista = findViewById<RecyclerView>(R.id.recyclerVisitas)
        val estado = findViewById<TextView>(R.id.estadoLista)
        escucha = coleccion.addSnapshotListener { resultado, error ->
            val datos = resultado?.documents.orEmpty().mapNotNull { it.visita() }
                .sortedBy { it.restaurante.lowercase() }
            estado.text = when {
                error != null -> "No se pudieron leer las reseñas. Revisa Firestore y sus permisos."
                datos.isEmpty() -> "Agrega tu primera reseña para empezar."
                else -> ""
            }
            estado.visibility = if (datos.isEmpty()) View.VISIBLE else View.GONE
            lista.adapter = VisitaAdapter(datos, { visita ->
                coleccion.document(visita.id).update("visitas", FieldValue.increment(1L))
                    .addOnFailureListener(this) {
                        Toast.makeText(this, "No se pudo sumar la visita", Toast.LENGTH_LONG).show()
                    }
            }) { visita ->
                startActivity(Intent(this, DetalleActivity::class.java)
                    .putExtra("restaurante", visita.restaurante)
                    .putExtra("comentario", visita.comentario)
                    .putExtra("visitas", visita.visitas.toInt()))
            }
        }
    }

    override fun onStop() {
        escucha?.remove()
        escucha = null
        super.onStop()
    }

    fun agregar(view: View) { startActivity(Intent(this, AgregarActivity::class.java)) }
    fun abrirIA(view: View) { startActivity(Intent(this, IAActivity::class.java)) }
    fun salir(view: View) {
        FirebaseAuth.getInstance().signOut()
        startActivity(Intent(this, LoginActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK))
        finish()
    }
}
