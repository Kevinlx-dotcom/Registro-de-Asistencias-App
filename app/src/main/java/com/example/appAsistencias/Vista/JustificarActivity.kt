package com.example.appAsistencias.Vista

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.appAsistencias.Datos.dataFilaAsistencia
import com.example.appAsistencias.Presentador.clsJustificarPresentador
import com.example.appAsistencias.R

class JustificarActivity : AppCompatActivity() {

    private lateinit var presenter: clsJustificarPresentador
    private lateinit var txtTituloPendientes: TextView
    private lateinit var txtTipoFechaIncidencia: TextView
    private lateinit var txtHoraEntrada: TextView
    private lateinit var rvIncidencias: RecyclerView

    private var idTrabajador = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_justificar)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // 1. Enlazar componentes del XML
        txtTituloPendientes = findViewById(R.id.txtTituloPendientes)
        txtTipoFechaIncidencia = findViewById(R.id.txtTipoFechaIncidencia)
        txtHoraEntrada = findViewById(R.id.txtHoraEntrada)
        rvIncidencias = findViewById(R.id.rvIncidencias)

        // Listeners de la barra de navegación inferior
        findViewById<View>(R.id.navInicio).setOnClickListener {
            val intent = Intent(this, InicioActivity::class.java)
            intent.putExtra("ID_TRABAJADOR", idTrabajador)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            startActivity(intent)
            finish()
        }
        findViewById<View>(R.id.navAsistencia).setOnClickListener {
            val intent = Intent(this, AsistenciasActivity::class.java)
            intent.putExtra("ID_TRABAJADOR", idTrabajador)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            startActivity(intent)
            finish()
        }

        // El botón Agendar cita abre la pantalla para sacar la cita
        findViewById<Button>(R.id.btnAgendarCita).setOnClickListener {
            val intent = Intent(this, CitaActivity::class.java)
            intent.putExtra("ID_TRABAJADOR", idTrabajador)
            startActivity(intent)
        }

        // 2. Obtener el ID del trabajador enviado al iniciar esta Activity
        idTrabajador = intent.getIntExtra("ID_TRABAJADOR", 0)

        // 3. Inicializar el presentador (los pendientes se cargan en onResume)
        presenter = clsJustificarPresentador(this)
    }

    override fun onResume() {
        super.onResume()
        presenter.obtenerPendientes(idTrabajador)
    }

    // Llamado por clsJustificarPresentador con la incidencia pendiente
    fun mostrarPendiente(total: Int, tipoFecha: String, horaEntrada: String) {
        txtTituloPendientes.text = "PENDIENTES POR JUSTIFICAR ($total)"
        txtTipoFechaIncidencia.text = tipoFecha
        txtHoraEntrada.text = horaEntrada
    }

    fun mostrarPendienteVacio(total: Int) {
        txtTituloPendientes.text = "PENDIENTES POR JUSTIFICAR ($total)"
        txtTipoFechaIncidencia.text = "Sin pendientes"
        txtHoraEntrada.text = "No tienes incidencias por justificar"
    }

    // Llamado por clsJustificarPresentador con la lista de incidencias
    fun mostrarIncidencias(filas: List<dataFilaAsistencia>) {
        rvIncidencias.adapter = AsistenciaAdapter(filas, idTrabajador)
    }

    fun mostrarError(mensaje: String) {
        Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show()
    }
}
