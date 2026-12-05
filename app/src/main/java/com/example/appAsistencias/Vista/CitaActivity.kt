package com.example.appAsistencias.Vista

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.appAsistencias.Presentador.clsCitaPresentador
import com.example.appAsistencias.R
import java.util.Calendar

class CitaActivity : AppCompatActivity() {

    private lateinit var presenter: clsCitaPresentador
    private lateinit var spinnerIncidencia: Spinner
    private lateinit var spinnerHora: Spinner
    private lateinit var txtTituloDocumentos: TextView
    private lateinit var txtDoc1: TextView
    private lateinit var txtDoc2: TextView
    private lateinit var txtDoc3: TextView
    private lateinit var txtDoc4: TextView
    private lateinit var txtFechaCita: TextView
    private lateinit var btnElegirFecha: Button
    private lateinit var btnAgendarCita: Button

    private var idTrabajador = 0
    private var fechaCita = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_cita)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // 1. Enlazar componentes del XML
        spinnerIncidencia = findViewById(R.id.spinnerIncidencia)
        txtTituloDocumentos = findViewById(R.id.txtTituloDocumentos)
        txtDoc1 = findViewById(R.id.txtDoc1)
        txtDoc2 = findViewById(R.id.txtDoc2)
        txtDoc3 = findViewById(R.id.txtDoc3)
        txtDoc4 = findViewById(R.id.txtDoc4)
        txtFechaCita = findViewById(R.id.txtFechaCita)
        btnElegirFecha = findViewById(R.id.btnElegirFecha)
        spinnerHora = findViewById(R.id.spinnerHora)
        btnAgendarCita = findViewById(R.id.btnAgendarCita)

        // 2. Obtener el ID del trabajador enviado al iniciar esta Activity
        idTrabajador = intent.getIntExtra("ID_TRABAJADOR", 0)

        // 3. Inicializar el presentador y cargar los pendientes
        presenter = clsCitaPresentador(this)
        configurarListeners()
        presenter.cargarPendientes(idTrabajador)
    }

    private fun configurarListeners() {
        spinnerIncidencia.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                presenter.seleccionarIncidencia(position)
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
        btnElegirFecha.setOnClickListener { elegirFecha() }
        btnAgendarCita.setOnClickListener {
            presenter.agendarCita(
                idTrabajador, spinnerIncidencia.selectedItemPosition,
                fechaCita, spinnerHora.selectedItem?.toString() ?: ""
            )
        }
    }

    private fun elegirFecha() {
        val hoy = Calendar.getInstance()
        val dialogo = DatePickerDialog(this, { _, anio, mes, dia ->
            fechaCita = String.format("%04d-%02d-%02d", anio, mes + 1, dia)
            txtFechaCita.text = String.format("%02d/%02d/%04d", dia, mes + 1, anio)
        }, hoy.get(Calendar.YEAR), hoy.get(Calendar.MONTH), hoy.get(Calendar.DAY_OF_MONTH))
        dialogo.datePicker.minDate = System.currentTimeMillis() - 1000
        dialogo.show()
    }

    // Llamado por clsCitaPresentador con las incidencias pendientes
    fun mostrarIncidencias(textos: List<String>) {
        spinnerIncidencia.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, textos)
    }

    // Llamado por clsCitaPresentador con las horas de atención
    fun mostrarHoras(textos: List<String>) {
        spinnerHora.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, textos)
    }

    // Llamado por clsCitaPresentador con los documentos requeridos
    fun mostrarDocumentos(tipo: String, doc1: String, doc2: String, doc3: String, doc4: String) {
        txtTituloDocumentos.text = "DOCUMENTOS PARA JUSTIFICAR UN ${tipo.uppercase()}"
        txtDoc1.text = doc1
        txtDoc2.text = doc2
        txtDoc3.text = doc3
        txtDoc4.text = doc4
        txtDoc4.visibility = if (doc4.isEmpty()) View.GONE else View.VISIBLE
    }

    fun citaAgendada(mensaje: String) {
        Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show()
        finish()
    }

    fun mostrarError(mensaje: String) {
        Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show()
    }
}
