package cl.mesacritica.app

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import com.google.firebase.auth.FirebaseAuth

import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.chip.*
import com.google.firebase.firestore.*

class ListaActivity : Pantalla(R.layout.activity_lista) {
    private var escucha: ListenerRegistration? = null
    private var cicloLectura = 0
    private var perfil: ListenerRegistration? = null
    private var datos = emptyList<Visita>()
    private var categoria: String? = null
    private var favoritos = false
    private var fallo = false
    private val adaptador = VisitaAdapter({ visita ->
        misVisitas()?.document(visita.id)?.update("visitas", FieldValue.increment(1L))
            ?.addOnFailureListener(this) { aviso(R.string.fallo) }
    }, { cambiarFavorito(it) }) {
        startActivity(Intent(this, DetalleActivity::class.java).putExtra("id", it.id))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        findViewById<RecyclerView>(R.id.recyclerVisitas).apply {
            layoutManager = LinearLayoutManager(this@ListaActivity)
            adapter = adaptador
        }
        campo(R.id.consulta).doAfterTextChanged { filtrar() }
        val grupo = findViewById<ChipGroup>(R.id.filtros)
        val opciones = listOf(getString(R.string.todas)) + resources.getStringArray(R.array.categorias)
        opciones.forEachIndexed { indice, nombre ->
            val chip = Chip(this).apply {
                id = View.generateViewId()
                text = nombre
                isCheckable = true
                setOnClickListener {
                    categoria = nombre.takeIf { indice > 0 }
                    filtrar()
                }
            }
            grupo.addView(chip)
            if (indice == 0) grupo.check(chip.id)
        }
        findViewById<BottomNavigationView>(R.id.barra).setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.asistente -> {
                    startActivity(Intent(this, IAActivity::class.java))
                    false
                }
                R.id.perfil -> {
                    startActivity(Intent(this, PerfilActivity::class.java))
                    false
                }
                else -> {
                    favoritos = item.itemId == R.id.favoritos
                    filtrar()
                    true
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        val usuario = FirebaseAuth.getInstance().currentUser ?: return finish()
        perfil = miPerfil()?.addSnapshotListener { doc, _ ->
            val nombre = doc?.getString("nombre") ?: usuario.email.orEmpty().substringBefore('@')
            findViewById<TextView>(R.id.saludo).text = getString(R.string.hola, nombre.substringBefore(' '))
        }
    }

    override fun onResume() {
        super.onResume()
        val consulta = misVisitas()?.orderBy("restaurante") ?: return finish()
        val ciclo = ++cicloLectura
        consulta.get().addOnCompleteListener { tarea ->
            if (ciclo != cicloLectura || isFinishing || isDestroyed) return@addOnCompleteListener
            mostrarResultados(if (tarea.isSuccessful) tarea.result else null,
                !tarea.isSuccessful)
            // Mantiene los cambios de visitas y favoritos visibles en tiempo real.
            escucha = consulta.addSnapshotListener { resultado, error ->
                if (ciclo == cicloLectura && !isFinishing && !isDestroyed) {
                    mostrarResultados(resultado, error != null)
                }
            }
        }
    }

    private fun mostrarResultados(resultado: QuerySnapshot?, error: Boolean) {
        fallo = error
        datos = resultado?.documents.orEmpty().mapNotNull { it.visita() }
            .sortedBy { it.restaurante.lowercase() }
        filtrar()
    }

    private fun filtrar() {
        val consulta = texto(R.id.consulta)
        val filas = datos.filter {
            (!favoritos || it.favorito) && (categoria == null || categoria == it.categoria)
                && it.restaurante.contains(consulta, ignoreCase = true)
        }
        findViewById<TextView>(R.id.encabezado).setText(
            if (favoritos) R.string.favoritos else R.string.titulo_inicio)
        findViewById<TextView>(R.id.estadoLista).apply {
            isVisible = filas.isEmpty()
            setText(when {
                fallo -> R.string.fallo
                favoritos && datos.none { it.favorito } -> R.string.sin_fav
                datos.isEmpty() -> R.string.primer
                else -> R.string.vacio
            })
        }
        adaptador.submitList(filas)
    }

    override fun onPause() {
        cicloLectura++
        escucha?.remove()
        escucha = null
        super.onPause()
    }

    override fun onStop() {
        perfil?.remove()
        super.onStop()
    }

    fun agregar(view: View) = startActivity(Intent(this, AgregarActivity::class.java))
}
