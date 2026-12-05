
package com.example.appAsistencias.Vista

import android.content.ActivityNotFoundException
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import com.example.appAsistencias.Datos.dataContacto
import com.example.appAsistencias.Datos.ContactosResponse
import com.example.appAsistencias.Presentador.clsContactosPresentador

import com.example.appAsistencias.R

class ContactosActivity : AppCompatActivity() {

    private val verde = Color.rgb(20, 118, 62)
    private val oscuro = Color.rgb(35, 43, 51)
    private val gris = Color.rgb(110, 116, 125)

    private lateinit var scroll: ScrollView
    private lateinit var lista: LinearLayout
    private lateinit var presentador: clsContactosPresentador


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = Color.WHITE
        window.decorView.systemUiVisibility =
            View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR

        // Cargar el diseño desde XML
        setContentView(R.layout.activity_contactos)

        // Conectar los elementos del XML
        scroll = findViewById(R.id.scrollContactos)
        lista = findViewById(R.id.listaContactos)

        // El título cambia según la categoría que se abrió desde el inicio
        findViewById<TextView>(R.id.txtTituloContactos).text = when (categoriaElegida()) {
            "administracion" -> "Administración"
            "directivo" -> "Directivos"
            else -> "Contactos"
        }

        // Botón para regresar
        findViewById<TextView>(R.id.btnRegresarContactos)
            .setOnClickListener {
                finish()
            }

        // Cargar los contactos desde el presentador
        mensaje("Cargando contactos...")

        presentador = clsContactosPresentador(this)
        presentador.cargarContactos()
    }


    fun mostrarContactos(datos: ContactosResponse) {
        if (isFinishing || isDestroyed) return

        lista.removeAllViews()

        // Solo se muestra la categoría que se abrió desde el inicio
        when (categoriaElegida()) {
            "administracion" -> {
                grupo("ADMINISTRACIÓN", "administracion", datos.administracion)
                if (datos.administracion.isEmpty()) mensaje("No hay contactos disponibles.")
            }
            "directivo" -> {
                grupo("DIRECTIVOS", "directivo", datos.directivos)
                if (datos.directivos.isEmpty()) mensaje("No hay contactos disponibles.")
            }
            else -> {
                grupo("CONTACTOS", "contacto", datos.contactos)
                if (datos.contactos.isEmpty()) mensaje("No hay contactos disponibles.")
            }
        }
    }

    private fun categoriaElegida(): String {
        return intent.getStringExtra("CATEGORIA")?.lowercase() ?: "contacto"
    }

    fun mostrarError(mensaje: String) {
        if (!isFinishing && !isDestroyed) {
            lista.removeAllViews()
            mensaje(mensaje)
        }
    }

    private fun grupo(
        titulo: String,
        categoria: String,
        contactos: List<dataContacto>
    ) {
        if (contactos.isEmpty()) return

        val tituloGrupo = TextView(this).apply {
            text = titulo
            textSize = 13f
            setTypeface(null, Typeface.BOLD)
            setTextColor(gris)
            setPadding(0, dp(20), 0, dp(14))
        }

        lista.addView(tituloGrupo)

        contactos.forEach { contacto ->

            val fila = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(0, dp(10), 0, dp(12))
            }

            val informacion = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
            }

            informacion.addView(TextView(this).apply {
                text = contacto.nombre
                    ?.takeIf { it.isNotBlank() }
                    ?: "Sin nombre"

                textSize = 16f
                setTypeface(null, Typeface.BOLD)
                setTextColor(oscuro)
            })

            informacion.addView(TextView(this).apply {
                text = contacto.cargo ?: ""
                textSize = 14f
                setTextColor(gris)
                setPadding(0, dp(3), 0, 0)
            })

            fila.addView(
                informacion,
                LinearLayout.LayoutParams(
                    0,
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    1f
                )
            )

            val telefono = contacto.telefono?.trim().orEmpty()
            val correo = contacto.correo?.trim().orEmpty()

            fila.addView(
                accion(
                    "☎",
                    "Llamar a $telefono",
                    telefono.isNotBlank()
                ) {
                    abrir(
                        Intent(
                            Intent.ACTION_DIAL,
                            Uri.parse("tel:${Uri.encode(telefono)}")
                        )
                    )
                }
            )

            fila.addView(
                accion(
                    "✉",
                    "Enviar correo a $correo",
                    correo.isNotBlank()
                ) {
                    abrir(
                        Intent(
                            Intent.ACTION_SENDTO,
                            Uri.parse("mailto:${Uri.encode(correo)}")
                        )
                    )
                }
            )

            lista.addView(fila)

            lista.addView(View(this).apply {
                setBackgroundColor(Color.rgb(238, 239, 240))

                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    dp(1)
                )
            })
        }
    }

    private fun accion(
        simbolo: String,
        descripcion: String,
        habilitada: Boolean,
        alPulsar: () -> Unit
    ): TextView {
        return TextView(this).apply {
            text = simbolo
            textSize = 24f

            setTextColor(
                if (habilitada) verde else Color.LTGRAY
            )

            gravity = Gravity.CENTER
            contentDescription = descripcion
            isEnabled = habilitada

            setOnClickListener {
                alPulsar()
            }

            layoutParams = LinearLayout.LayoutParams(
                dp(40),
                dp(45)
            )
        }
    }

    private fun mensaje(texto: String) {
        lista.addView(TextView(this).apply {
            text = texto
            textSize = 16f
            setTextColor(gris)
            setPadding(0, dp(20), 0, 0)
        })
    }

    private fun abrir(intent: Intent) {
        try {
            startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(
                this,
                "No hay una aplicación disponible",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun dp(numero: Int): Int {
        return (numero * resources.displayMetrics.density).toInt()
    }
}
