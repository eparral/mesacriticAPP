package cl.mesacritica.app
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
class ListaActivity : AppCompatActivity() {
    private val datos = listOf(
        Visita("Mesa del Valle", "Comida casera", 2),
        Visita("Sushi Central", "Buena atención", 1),
        Visita("Pizza del Barrio", "Masa artesanal", 3),
        Visita("Café Jardín", "Ambiente tranquilo", 4),
        Visita("Rincón Marino", "Pescados frescos", 1)
    )
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_lista)
        if (FirebaseAuth.getInstance().currentUser == null) {
            startActivity(Intent(this, LoginActivity::class.java)); finish(); return
        }
        val lista = findViewById<RecyclerView>(R.id.recyclerVisitas)
        lista.layoutManager = LinearLayoutManager(this)
        lista.adapter = VisitaAdapter(datos) { visita ->
            val intent = Intent(this, DetalleActivity::class.java)
            intent.putExtra("restaurante", visita.restaurante)
            intent.putExtra("comentario", visita.comentario)
            intent.putExtra("visitas", visita.visitas)
            startActivity(intent)
        }
    }
    fun agregar(view: View) { startActivity(Intent(this, AgregarActivity::class.java)) }
    fun abrirIA(view: View) { startActivity(Intent(this, IAActivity::class.java)) }
    fun salir(view: View) {
        FirebaseAuth.getInstance().signOut()
        startActivity(Intent(this, LoginActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK))
        finish()
    }
}
