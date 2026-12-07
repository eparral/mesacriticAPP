package cl.mesacritica.app
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
class IAActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_ia)
    }
    fun preguntar(view: View) {
        val campo = findViewById<EditText>(R.id.edtPregunta)
        val pregunta = campo.text.toString().trim()
        if (pregunta.isEmpty()) { campo.error = "Escribe una consulta"; campo.requestFocus(); return }
        findViewById<TextView>(R.id.txtRespuesta).text = "Respuesta de ejemplo para: $pregunta. Considera la atención, el precio y la calidad de la comida."
    }
    fun volver(view: View) { finish() }
}
