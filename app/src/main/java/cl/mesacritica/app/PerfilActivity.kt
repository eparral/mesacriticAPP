package cl.mesacritica.app

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import com.google.firebase.auth.FirebaseAuth

import com.google.firebase.firestore.SetOptions
import java.text.NumberFormat

class PerfilActivity : Pantalla(R.layout.activity_perfil) {
    private val formulario get() = findViewById<View>(R.id.formulario)
    private val preferencias get() = findViewById<RadioGroup>(R.id.rgPreferencia)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val correo = FirebaseAuth.getInstance().currentUser?.email ?: return finish()
        findViewById<TextView>(R.id.email).text = correo
        mostrarNombre(correo.substringBefore('@'))
        miPerfil()?.get()?.addOnSuccessListener {
            val nombre = it.getString("nombre").orEmpty()
            if (nombre.isNotBlank()) mostrarNombre(nombre)
            if (savedInstanceState == null && !formulario.isVisible) {
                campo(R.id.edtNombre).setText(nombre)
                preferencias.check(if (it.getString("preferencia") == getString(R.string.servicio))
                    R.id.rbServicio else R.id.rbComida)
            }
        }?.addOnFailureListener { aviso(R.string.fallo) }
        formulario.isVisible = savedInstanceState?.getBoolean("editar") == true
        misVisitas()?.get()?.addOnSuccessListener { resultado ->
            val datos = resultado.documents.mapNotNull { it.visita() }
            val cantidad = datos.distinctBy { it.restaurante.trim().lowercase() }.size
            val promedio = datos.mapNotNull { it.estrellas }.average()
            val favorita = datos.groupingBy { it.categoria }.eachCount().maxByOrNull { it.value }?.key
            val formatoEntero = NumberFormat.getIntegerInstance()
            findViewById<TextView>(R.id.total).text = formatoEntero.format(cantidad)
            findViewById<TextView>(R.id.total_visitas).text = formatoEntero.format(datos.sumOf { it.visitas })
            findViewById<TextView>(R.id.media_notas).text = if (promedio.isNaN())
                getString(R.string.sin_nota) else "%.1f / 5".format(promedio)
            findViewById<TextView>(R.id.mas_frecuente).text = favorita ?: getString(R.string.sin_dato)
        }?.addOnFailureListener { aviso(R.string.fallo) }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putBoolean("editar", formulario.isVisible)
        super.onSaveInstanceState(outState)
    }

    private fun mostrarNombre(nombre: String) {
        findViewById<TextView>(R.id.nombrePerfil).text = nombre
        findViewById<TextView>(R.id.avatar).text = nombre.split(' ').filter { it.isNotEmpty() }
            .take(2).joinToString("") { it.take(1) }.uppercase()
    }

    fun editarPerfil(view: View) {
        formulario.isVisible = !formulario.isVisible
    }

    fun guardarPerfil(view: View) {
        val nombre = texto(R.id.edtNombre)
        if (nombre.isEmpty()) return aviso(R.string.falta_nombre)
        val opcion = preferencias.checkedRadioButtonId
        if (opcion == -1) return aviso(R.string.elige)
        val preferencia = findViewById<RadioButton>(opcion).text.toString()
        view.isEnabled = false
        miPerfil()?.set(mapOf("nombre" to nombre, "preferencia" to preferencia), SetOptions.merge())
            ?.addOnCompleteListener {
                view.isEnabled = true
                if (it.isSuccessful) {
                    mostrarNombre(nombre)
                    formulario.isVisible = false
                    aviso(R.string.guardado)
                } else aviso(R.string.fallo)
            }
    }

    fun salir(view: View) {
        FirebaseAuth.getInstance().signOut()
        startActivity(Intent(this, LoginActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK))
    }
}
