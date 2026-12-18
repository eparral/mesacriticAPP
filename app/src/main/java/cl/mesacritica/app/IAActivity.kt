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
import com.google.firebase.firestore.Source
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
            campo.error = getString(R.string.es3_consulta_vacia)
            campo.requestFocus()
            return
        }
        leerResenas(pregunta, view)
    }

    private fun leerResenas(pregunta: String, view: View) {
        val datos = misVisitas() ?: return finish()
        view.isEnabled = false
        salida.setText(R.string.ia_leyendo)
        // SERVER evita que una consulta sin internet use una lista desactualizada.
        datos.get(Source.SERVER).addOnCompleteListener { tarea ->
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
                val datos = lista.mapIndexed { i, v ->
                    JSONObject().put("numero", i + 1)
                        .put("nombre", ocultarContactos(v.restaurante))
                        .put("categoria", ocultarContactos(v.categoria))
                        .put("comentario", ocultarContactos(v.comentario))
                        .put("visitas", v.visitas).toString()
                }.joinToString("\n")
                val modelo = Firebase.ai(backend = GenerativeBackend.googleAI())
                    .generativeModel(getString(R.string.ia_modelo))
                val prompt = getString(R.string.ia_instruccion, ocultarContactos(pregunta), datos)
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

    // Evita enviar correos, teléfonos y RUT con formato habitual en texto libre.
    private fun ocultarContactos(texto: String): String {
        return texto
            .replace(Regex("""[\w.+%-]+@[\w.-]+\.[A-Za-z]{2,}"""), "[dato omitido]")
            .replace(Regex("""\b\d{1,2}\.\d{3}\.\d{3}-[\dKk]\b|\b\d{7,8}-[\dKk]\b"""), "[dato omitido]")
            .replace(Regex("""(?<!\d)(?:\+?56[ -]?)?9(?:[ -]?\d){8}(?!\d)"""), "[dato omitido]")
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
