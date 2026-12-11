package cl.mesacritica.app

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import com.google.firebase.auth.FirebaseAuth

import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions

class RegistroActivity : Acceso(R.layout.activity_registro) {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        campo(R.id.edtClave).doAfterTextChanged {
            val nivel = when {
                clave.length >= 12 && clave.any(Char::isDigit) && clave.any(Char::isLetter) -> 3
                clave.length >= 8 -> 2
                else -> 1
            }
            findViewById<ProgressBar>(R.id.nivel).progress = nivel
            findViewById<TextView>(R.id.seguridad).setText(
                listOf(R.string.debil, R.string.media, R.string.alta)[nivel - 1])
        }
    }

    fun crearCuenta(view: View) {
        val nombre = texto(R.id.edtNombre)
        if (!validar(R.id.edtNombre, nombre.isNotBlank(), R.string.falta_nombre) ||
            !validarCorreo() || !validarClave() ||
            !validar(R.id.edtConfirmarClave, clave == campo(R.id.edtConfirmarClave).text.toString(),
                R.string.distintas)) return
        val opcion = findViewById<RadioGroup>(R.id.rgPreferencia).checkedRadioButtonId
        if (opcion == -1) return aviso(R.string.elige)
        if (!findViewById<CheckBox>(R.id.chkTerminos).isChecked) return aviso(R.string.acepta)
        val perfil = mapOf("nombre" to nombre, "preferencia" to findViewById<RadioButton>(opcion).text.toString())
        ocupado(true)
        auth.createUserWithEmailAndPassword(correo, clave).addOnCompleteListener { tarea ->
            if (tarea.isSuccessful) {
                val uid = tarea.result.user!!.uid
                FirebaseFirestore.getInstance().collection("usuarios").document(uid)
                    .set(perfil, SetOptions.merge()).addOnFailureListener {
                        Toast.makeText(applicationContext, R.string.error_perfil, Toast.LENGTH_LONG).show()
                    }
                if (!isDestroyed && !isFinishing) abrirLista()
            } else if (!isDestroyed) {
                ocupado(false)
                if (tarea.exception is FirebaseAuthUserCollisionException)
                    campo(R.id.edtCorreo).error = getString(R.string.duplicado)
                else aviso(R.string.error_cuenta)
            }
        }
    }
}
