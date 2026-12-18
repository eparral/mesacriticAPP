package cl.mesacritica.app

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import com.google.firebase.auth.FirebaseAuth

import android.net.Uri
import androidx.core.net.toUri
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.firebase.firestore.ListenerRegistration

class DetalleActivity : Pantalla(R.layout.activity_detalle) {
    private var actual: Visita? = null
    private var eliminando = false
    private var escucha: ListenerRegistration? = null

    override fun onStart() {
        super.onStart()
        val id = intent.getStringExtra("id") ?: return finish()
        val documento = misVisitas()?.document(id) ?: return finish()
        escucha = documento.addSnapshotListener { snapshot, error ->
            val dato = snapshot?.visita()
            if (dato == null) {
                if (eliminando) return@addSnapshotListener
                if (error != null) aviso(R.string.fallo)
                finish()
            } else mostrar(dato)
        }
    }

    private fun mostrar(dato: Visita) {
        actual = dato
        findViewById<ImageView>(R.id.foto).setImageResource(dato.foto)
        findViewById<TextView>(R.id.txtRestaurante).text = dato.restaurante
        findViewById<TextView>(R.id.categoria).text = dato.categoria
        findViewById<TextView>(R.id.nota).text = dato.nota(this)
        findViewById<TextView>(R.id.datos).text = getString(R.string.detalle_datos,
            dato.contador(this), dato.costo(this), getString(R.string.fecha),
            dato.fecha.ifBlank { getString(R.string.sin_fecha) })
        findViewById<TextView>(R.id.txtComentario).text = dato.comentario
        findViewById<TextView>(R.id.direccionDetalle).text =
            dato.direccion.ifBlank { getString(R.string.sin_direccion) }
        findViewById<View>(R.id.mapas).isEnabled = dato.direccion.isNotBlank()
        findViewById<Button>(R.id.favorito).setText(if (dato.favorito) R.string.quitar else R.string.favorito)
    }

    override fun onStop() {
        escucha?.remove()
        super.onStop()
    }

    fun mapas(view: View) {
        val destino = Uri.encode(actual?.direccion ?: return)
        val url = "https://www.google.com/maps/search/?api=1&query=$destino".toUri()
        try {
            startActivity(Intent(Intent.ACTION_VIEW, url))
        } catch (_: android.content.ActivityNotFoundException) {
            aviso(R.string.sin_mapa)
        }
    }

    fun favorito(view: View) { actual?.let { cambiarFavorito(it) } }

    fun editar(view: View) {
        startActivity(Intent(this, AgregarActivity::class.java).putExtra("id", actual?.id ?: return))
    }

    fun eliminar(view: View) {
        val documento = misVisitas()?.document(actual?.id ?: return) ?: return
        MaterialAlertDialogBuilder(this).setMessage(R.string.confirmar_borrar)
            .setPositiveButton(R.string.eliminar) { _, _ ->
                eliminando = true
                view.isEnabled = false
                documento.delete().addOnCompleteListener { tarea ->
                    if (isFinishing || isDestroyed) return@addOnCompleteListener
                    if (tarea.isSuccessful) {
                        aviso(R.string.es3_resena_eliminada)
                        finish()
                    } else {
                        eliminando = false
                        view.isEnabled = true
                        aviso(R.string.fallo)
                    }
                }
            }.setNegativeButton(R.string.cancelar, null).show()
    }
}
