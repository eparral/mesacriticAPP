package cl.mesacritica.app
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
class DetalleActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detalle)
        findViewById<TextView>(R.id.txtRestaurante).text = intent.getStringExtra("restaurante").orEmpty()
        findViewById<TextView>(R.id.txtComentario).text = intent.getStringExtra("comentario").orEmpty()
        findViewById<TextView>(R.id.txtPuntaje).text = "Visitas: ${intent.getIntExtra("visitas", 0)}"
    }
    fun volver(view: View) { finish() }
}
