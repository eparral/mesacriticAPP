package cl.mesacritica.app
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
class RegistroActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_registro)
    }
    fun volver(view: View) { finish() }
    fun crearCuenta(view: View) {
        val nombre = findViewById<EditText>(R.id.edtNombre)
        val correo = findViewById<EditText>(R.id.edtCorreoRegistro)
        val clave = findViewById<EditText>(R.id.edtClaveRegistro)
        val confirmar = findViewById<EditText>(R.id.edtConfirmarClave)
        val opciones = findViewById<RadioGroup>(R.id.rgPreferencia)
        val email = correo.text.toString().trim()
        val password = clave.text.toString()
        if (nombre.text.toString().isBlank()) { nombre.error = "Ingresa tu nombre"; nombre.requestFocus(); return }
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) { correo.error = "Correo inválido"; correo.requestFocus(); return }
        if (password.length < 6) { clave.error = "Mínimo 6 caracteres"; clave.requestFocus(); return }
        if (password != confirmar.text.toString()) { confirmar.error = "Las claves no coinciden"; confirmar.requestFocus(); return }
        if (!findViewById<CheckBox>(R.id.chkTerminos).isChecked) { Toast.makeText(this, "Acepta los términos", Toast.LENGTH_SHORT).show(); return }
        val opcion = opciones.checkedRadioButtonId
        if (opcion == -1) { Toast.makeText(this, "Selecciona una preferencia", Toast.LENGTH_SHORT).show(); return }
        val preferencia = findViewById<RadioButton>(opcion).text.toString()
        val auth = FirebaseAuth.getInstance()
        view.isEnabled = false
        auth.createUserWithEmailAndPassword(email, password).addOnCompleteListener(this) { task ->
            view.isEnabled = true
            if (task.isSuccessful) {
                auth.signOut()
                Toast.makeText(this, "Cuenta creada: ${nombre.text} - $preferencia", Toast.LENGTH_LONG).show()
                finish()
            } else if (task.exception is com.google.firebase.auth.FirebaseAuthUserCollisionException) {
                correo.error = "Este correo ya tiene una cuenta"; correo.requestFocus()
            } else Toast.makeText(this, "No se pudo registrar. Revisa la conexión y los datos.", Toast.LENGTH_LONG).show()
        }
    }
}
