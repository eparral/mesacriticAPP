package cl.mesacritica.app

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import com.google.firebase.auth.FirebaseAuth

import android.util.Patterns
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException

abstract class Acceso(layout: Int) : Pantalla(layout) {
    val auth get() = FirebaseAuth.getInstance()
    val correo get() = texto(R.id.edtCorreo)
    val clave get() = campo(R.id.edtClave).text.toString()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        campo(R.id.edtCorreo).doAfterTextChanged { validarCorreo() }
        campo(R.id.edtClave).doAfterTextChanged { validarClave() }
    }

    fun validarCorreo() = validar(R.id.edtCorreo, Patterns.EMAIL_ADDRESS.matcher(correo).matches(), R.string.err_mail)
    fun validarClave() = validar(R.id.edtClave, clave.length >= 6, R.string.err_clave)

    fun validar(id: Int, valido: Boolean, mensaje: Int): Boolean {
        campo(id).error = if (valido) null else getString(mensaje)
        return valido
    }

    fun ocupado(valor: Boolean) {
        findViewById<View>(R.id.carga).isVisible = valor
        listOf(R.id.ingresar, R.id.recuperar, R.id.irRegistro, R.id.crearCuenta).forEach {
            findViewById<View>(it)?.isEnabled = !valor
        }
    }

    fun abrirLista() {
        startActivity(Intent(this, ListaActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK))
    }
}

class LoginActivity : Acceso(R.layout.activity_login) {
    override fun onStart() {
        super.onStart()
        if (auth.currentUser != null) abrirLista()
    }

    fun ingresar(view: View) {
        if (!validarCorreo() || !validarClave()) return
        ocupado(true)
        auth.signInWithEmailAndPassword(correo, clave).addOnCompleteListener { tarea ->
            if (isDestroyed || isFinishing) return@addOnCompleteListener
            ocupado(false)
            if (tarea.isSuccessful) abrirLista()
            else aviso(when (tarea.exception) {
                is FirebaseNetworkException -> R.string.red
                is FirebaseTooManyRequestsException -> R.string.limite
                else -> R.string.err_login
            })
        }
    }

    fun recuperar(view: View) {
        if (!validarCorreo()) return
        ocupado(true)
        auth.sendPasswordResetEmail(correo).addOnCompleteListener {
            if (!isDestroyed) {
                ocupado(false)
                aviso(if (it.isSuccessful) R.string.revisa else R.string.red)
            }
        }
    }

    fun irRegistro(view: View) = startActivity(Intent(this, RegistroActivity::class.java))
}
