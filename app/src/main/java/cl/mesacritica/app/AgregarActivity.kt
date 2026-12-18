package cl.mesacritica.app

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import com.google.firebase.auth.FirebaseAuth

import android.app.DatePickerDialog
import com.google.android.gms.tasks.Task
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.text.SimpleDateFormat
import java.util.*

class AgregarActivity : Pantalla(R.layout.activity_agregar) {
    private val id by lazy { intent.getStringExtra("id") }
    private val categorias get() = findViewById<Spinner>(R.id.spinnerCategoria)
    private val nota get() = findViewById<RatingBar>(R.id.estrellas)
    private val fechaVista get() = findViewById<Button>(R.id.fecha)
    private val formato = SimpleDateFormat("dd/MM/yyyy", Locale.US)
    private val guardarBoton get() = findViewById<Button>(R.id.guardar)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val opciones = listOf(getString(R.string.todas)) + resources.getStringArray(R.array.categorias)
        categorias.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, opciones)
        fechaVista.text = savedInstanceState?.getString("fecha") ?: formato.format(Date())
        id?.let { clave ->
            findViewById<TextView>(R.id.titulo).setText(R.string.editar_resena)
            if (savedInstanceState?.getBoolean("cargada") == true) return
            guardarBoton.isEnabled = false
            misVisitas()?.document(clave)?.get()?.addOnCompleteListener { tarea ->
                val dato = if (tarea.isSuccessful) tarea.result.visita() else null
                if (dato == null) {
                    aviso(R.string.fallo)
                    finish()
                } else {
                    campo(R.id.edtRestaurante).setText(dato.restaurante)
                    campo(R.id.comentarioNuevo).setText(dato.comentario)
                    campo(R.id.direccion).setText(dato.direccion)
                    campo(R.id.precio).setText(dato.precio?.let {
                        String.format(Locale.ROOT, "%d", it)
                    }.orEmpty())
                    categorias.setSelection(opciones.indexOf(dato.categoria).coerceAtLeast(0))
                    nota.rating = dato.estrellas?.toFloat() ?: 0f
                    fechaVista.text = dato.fecha.ifBlank { getString(R.string.fecha) }
                    guardarBoton.isEnabled = true
                }
            }
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putString("fecha", fechaVista.text.toString())
        outState.putBoolean("cargada", guardarBoton.isEnabled)
        super.onSaveInstanceState(outState)
    }

    fun fecha(view: View) {
        val dia = Calendar.getInstance()
        formato.parse(fechaVista.text.toString(), java.text.ParsePosition(0))?.let { dia.time = it }
        DatePickerDialog(this, { _, anio, mes, numero ->
            dia.set(anio, mes, numero)
            fechaVista.text = formato.format(dia.time)
        }, dia.get(Calendar.YEAR), dia.get(Calendar.MONTH), dia.get(Calendar.DAY_OF_MONTH)).apply {
            datePicker.maxDate = System.currentTimeMillis()
        }.show()
    }

    fun buscar(view: View) {
        val nombre = texto(R.id.edtRestaurante)
        val filtro = categorias.selectedItem.toString()
        val todas = categorias.selectedItemPosition == 0
        val salida = findViewById<TextView>(R.id.resultados)
        salida.isVisible = true
        salida.setText(R.string.cargando)
        misVisitas()?.get()?.addOnCompleteListener { tarea ->
            salida.text = if (!tarea.isSuccessful) getString(R.string.fallo)
            else tarea.result.documents.mapNotNull { it.visita() }
                .filter { it.restaurante.contains(nombre, true) && (todas || it.categoria == filtro) }
                .joinToString("\n") { "${it.restaurante} · ${it.comentario}" }
                .ifBlank { getString(R.string.vacio) }
        }
    }

    fun guardar(view: View) {
        for (campoId in listOf(R.id.edtRestaurante, R.id.direccion, R.id.comentarioNuevo)) {
            if (texto(campoId).isBlank()) {
                campo(campoId).error = getString(R.string.falta)
                campo(campoId).requestFocus()
                return
            }
        }
        if (categorias.selectedItemPosition == 0) return aviso(R.string.categoria)
        if (nota.rating < 1) return aviso(R.string.falta_estrellas)
        val precio = texto(R.id.precio).toIntOrNull()
        if (precio == null || precio <= 0) {
            campo(R.id.precio).error = getString(R.string.precio_invalido)
            campo(R.id.precio).requestFocus()
            return
        }
        if (fechaVista.text == getString(R.string.fecha)) return aviso(R.string.fecha)
        val datos = mapOf<String, Any>(
            "restaurante" to texto(R.id.edtRestaurante), "categoria" to categorias.selectedItem.toString(),
            "direccion" to texto(R.id.direccion), "comentario" to texto(R.id.comentarioNuevo),
            "estrellas" to nota.rating.toInt(), "precio" to precio, "fecha" to fechaVista.text.toString())
        if (id == null) escribir(datos)
        else MaterialAlertDialogBuilder(this).setMessage(R.string.confirmar_edicion)
            .setPositiveButton(R.string.guardar) { _, _ -> escribir(datos) }
            .setNegativeButton(R.string.cancelar, null).show()
    }

    private fun escribir(datos: Map<String, Any>) {
        val visitas = misVisitas() ?: return finish()
        guardarBoton.isEnabled = false
        guardarBoton.setText(R.string.guardando)
        val tarea: Task<*> = id?.let { visitas.document(it).update(datos) }
            ?: visitas.add(datos + ("visitas" to 0L))
        tarea.addOnCompleteListener {
            if (isFinishing || isDestroyed) return@addOnCompleteListener
            if (it.isSuccessful) {
                aviso(R.string.es3_resena_guardada)
                finish()
            } else {
                Toast.makeText(this, getString(R.string.es3_error_guardado,
                    it.exception?.localizedMessage ?: getString(R.string.fallo)),
                    Toast.LENGTH_LONG).show()
                guardarBoton.isEnabled = true
                guardarBoton.setText(R.string.guardar)
            }
        }
    }
}
