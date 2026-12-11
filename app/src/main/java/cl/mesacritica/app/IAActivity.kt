package cl.mesacritica.app
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import androidx.lifecycle.lifecycleScope
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

class IAActivity : AppCompatActivity() {
    private val salida get() = findViewById<TextView>(R.id.txtRespuesta)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_ia)
    }

    fun volver(view: View) { finish() }

    fun preguntar(view: View) {
        val campo = findViewById<EditText>(R.id.edtPregunta)
        val pregunta = campo.text.toString().trim()
        if (pregunta.isEmpty()) {
            campo.error = "Escribe una consulta"
            campo.requestFocus()
            return
        }
        val datos = misVisitas() ?: return finish()
        view.isEnabled = false
        salida.setText(R.string.ia_leyendo)
        datos.get().addOnCompleteListener { tarea ->
            if (isFinishing || isDestroyed) return@addOnCompleteListener
            val lista = if (tarea.isSuccessful) tarea.result.documents.mapNotNull { it.visita() }
                else emptyList()
            if (lista.isEmpty()) {
                salida.setText(if (tarea.isSuccessful) R.string.ia_vacia else R.string.ia_error)
                view.isEnabled = true
            } else pedirRecomendacion(pregunta, lista, view)
        }
    }

    private fun pedirRecomendacion(pregunta: String, lista: List<Visita>, boton: View) {
        salida.setText(R.string.ia_pensando)
        lifecycleScope.launch {
            try {
                val datos = JSONArray()
                lista.forEachIndexed { i, v ->
                    datos.put(JSONObject().put("numero", i + 1).put("nombre", v.restaurante)
                        .put("categoria", v.categoria).put("comentario", v.comentario))
                }
                val modelo = Firebase.ai(backend = GenerativeBackend.googleAI())
                    .generativeModel(getString(R.string.ia_modelo))
                val prompt = getString(R.string.ia_instruccion, pregunta, datos.toString())
                val respuesta = modelo.generateContent(prompt).text.orEmpty().trim()
                salida.text = if (respuesta == "0") "No hay coincidencias entre tus reseñas."
                    else formatear(respuesta, lista)
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                salida.setText(R.string.ia_error)
            } finally {
                boton.isEnabled = true
            }
        }
    }

    private fun formatear(texto: String, lista: List<Visita>): String {
        return texto.lines().mapNotNull { linea ->
            val numero = linea.substringBefore('|').trim().toIntOrNull() ?: return@mapNotNull null
            val visita = lista.getOrNull(numero - 1) ?: return@mapNotNull null
            val motivo = linea.substringAfter('|', "").trim()
            if (motivo.isEmpty()) null else visita.restaurante to motivo
        }.distinctBy { it.first }.take(3).joinToString("\n\n") { (nombre, motivo) ->
            "$nombre\n$motivo"
        }.ifEmpty { getString(R.string.ia_error) }
    }
}
