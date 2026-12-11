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
        spinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, listOf("Todos", "Comida chilena", "Sushi", "Pizza", "Cafetería", "Otra"))
    }
    private fun nombre(): String? {
        val campo = findViewById<EditText>(R.id.edtRestaurante)
        val texto = campo.text.toString().trim()
        if (texto.isNotEmpty()) return texto
        campo.error = "Ingresa un restaurante"
        campo.requestFocus()
        return null
    }

    private fun categoria() = findViewById<Spinner>(R.id.spinnerCategoria).selectedItem.toString()

    fun buscar(view: View) {
        val texto = nombre() ?: return
        val filtro = categoria()
        val salida = findViewById<TextView>(R.id.resultados)
        val datos = misVisitas() ?: return finish()
        salida.text = "Buscando…"
        datos.get().addOnCompleteListener(this) { tarea ->
            salida.text = if (tarea.isSuccessful) {
                val filas = tarea.result.documents.mapNotNull { it.visita() }.filter {
                    it.restaurante.contains(texto, ignoreCase = true) &&
                        (filtro == "Todos" || filtro == it.categoria)
                }
                "$texto · $filtro\n" + filas.joinToString("\n") {
                    "${it.restaurante} · ${it.comentario}"
                }.ifEmpty { "Sin coincidencias" }
            } else "No se pudieron buscar las reseñas."
        }
    }

    fun guardar(view: View) {
        val restaurante = nombre() ?: return
        val campo = findViewById<EditText>(R.id.comentarioNuevo)
        val comentario = campo.text.toString().trim()
        if (comentario.isEmpty()) {
            campo.error = "Escribe tu reseña"
            campo.requestFocus()
            return
        }
        val datos = misVisitas() ?: return finish()
        view.isEnabled = false
        findViewById<TextView>(R.id.resultados).text = "Guardando…"
        datos.add(mapOf("restaurante" to restaurante, "comentario" to comentario,
            "categoria" to categoria().let { if (it == "Todos") "Otra" else it }, "visitas" to 1L))
            .addOnCompleteListener { tarea ->
                if (!isDestroyed && !isFinishing) {
                    view.isEnabled = true
                    if (tarea.isSuccessful) finish()
                    else findViewById<TextView>(R.id.resultados).text = "No se pudo guardar. Revisa los permisos."
                }
            }
    }

    fun volver(view: View) { finish() }
}
