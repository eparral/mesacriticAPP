package cl.mesacritica.app
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
class LoginActivity : AppCompatActivity() {
    private val auth get() = FirebaseAuth.getInstance()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)
        if (auth.currentUser != null) abrirLista()
    }
    private fun abrirLista() {
        startActivity(Intent(this, ListaActivity::class.java))
        finish()
    }
    fun ingresar(view: View) {
        val correo = findViewById<EditText>(R.id.edtCorreo)
        val clave = findViewById<EditText>(R.id.edtClave)
        val email = correo.text.toString().trim()
        val password = clave.text.toString()
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            correo.error = "Ingresa un correo válido"; correo.requestFocus(); return
        }
        if (password.length < 6) {
            clave.error = "Mínimo 6 caracteres"; clave.requestFocus(); return
        }
        view.isEnabled = false
        auth.signInWithEmailAndPassword(email, password).addOnCompleteListener(this) { task ->
            view.isEnabled = true
            if (task.isSuccessful) {
                Toast.makeText(this, "Bienvenido", Toast.LENGTH_SHORT).show()
                abrirLista()
            } else Toast.makeText(this, "No se pudo ingresar. Revisa tus credenciales y conexión.", Toast.LENGTH_LONG).show()
        }
    }
    fun irRegistro(view: View) { startActivity(Intent(this, RegistroActivity::class.java)) }
}
