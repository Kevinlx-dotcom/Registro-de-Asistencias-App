package com.example.appAsistencias.Vista

import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.appAsistencias.Datos.dataContacto
import com.example.appAsistencias.Presentador.clsContactosPresentador
import com.example.appAsistencias.R

class ContactosActivity : AppCompatActivity() {

    private lateinit var rvContactos: RecyclerView
    private lateinit var presentador: clsContactosPresentador

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = Color.WHITE
        window.decorView.systemUiVisibility =
            View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR

        setContentView(R.layout.activity_contactos)

        rvContactos = findViewById(R.id.rvContactos)
        rvContactos.layoutManager = LinearLayoutManager(this)

        findViewById<TextView>(R.id.txtTituloContactos).text = when (categoriaElegida()) {
            "administracion" -> "Administración"
            "directivo" -> "Directivos"
            else -> "Contactos"
        }

        configurarListeners()

        presentador = clsContactosPresentador(this)
        presentador.cargarContactos(categoriaElegida())
    }

    private fun configurarListeners() {
        findViewById<TextView>(R.id.btnRegresarContactos).setOnClickListener {
            finish()
        }
    }

    fun mostrarContactos(contactos: List<dataContacto>) {
        if (isFinishing || isDestroyed) return
        rvContactos.adapter = ContactoAdapter(contactos)
    }

    private fun categoriaElegida(): String {
        return intent.getStringExtra("CATEGORIA")?.lowercase() ?: "contacto"
    }

    fun mostrarError(mensaje: String) {
        if (!isFinishing && !isDestroyed) {
            rvContactos.adapter = ContactoAdapter(emptyList())
        }
    }
}
