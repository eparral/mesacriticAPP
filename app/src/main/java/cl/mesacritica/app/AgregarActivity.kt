package cl.mesacritica.app
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
class AgregarActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_agregar)
        val spinner = findViewById<Spinner>(R.id.spinnerCategoria)
        spinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, listOf("Todos", "Comida chilena", "Sushi", "Pizza", "Cafetería"))
    }
    fun buscar(view: View) {
        val campo = findViewById<EditText>(R.id.edtRestaurante)
        val texto = campo.text.toString().trim()
        if (texto.isEmpty()) { campo.error = "Ingresa un restaurante"; campo.requestFocus(); return }
        val categoria = findViewById<Spinner>(R.id.spinnerCategoria).selectedItem.toString()
        Toast.makeText(this, "Buscar: $texto - $categoria", Toast.LENGTH_LONG).show()
    }
    fun volver(view: View) { finish() }
}
