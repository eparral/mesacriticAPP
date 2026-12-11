package cl.mesacritica.app

import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.*

abstract class Pantalla(layout: Int) : AppCompatActivity(layout) {
    override fun onCreate(savedInstanceState: Bundle?) {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        super.onCreate(savedInstanceState)
        val claro = resources.configuration.uiMode and 48 != 32
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = claro
            isAppearanceLightNavigationBars = claro
        }
        val raiz = findViewById<View>(android.R.id.content)
        ViewCompat.setOnApplyWindowInsetsListener(raiz) { vista, insets ->
            val borde = insets.getInsets(WindowInsetsCompat.Type.systemBars() or
                WindowInsetsCompat.Type.displayCutout() or WindowInsetsCompat.Type.ime())
            vista.setPadding(borde.left, borde.top, borde.right, borde.bottom)
            WindowInsetsCompat.CONSUMED
        }
        raiz.alpha = 0f
        raiz.animate().alpha(1f).setDuration(220).start()
    }

    fun volver(view: View) = finish()
    fun campo(id: Int) = findViewById<EditText>(id)
    fun texto(id: Int) = campo(id).text.toString().trim()
    fun aviso(id: Int) = Toast.makeText(this, id, Toast.LENGTH_LONG).show()
}
