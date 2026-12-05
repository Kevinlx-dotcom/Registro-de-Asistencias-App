package com.example.appAsistencias.Presentador

import com.example.appAsistencias.Datos.AgendarCitaRequest
import com.example.appAsistencias.Datos.dataDocumento
import com.example.appAsistencias.Datos.dataPendiente
import com.example.appAsistencias.Modelo.clsCitaModelo
import com.example.appAsistencias.Vista.CitaActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class clsCitaPresentador(private val vista: CitaActivity) {

    private val citaModelo = clsCitaModelo()
    private var pendientes: List<dataPendiente> = emptyList()

    fun cargarPendientes(idTrabajador: Int) {
        vista.mostrarHoras(armarHoras())
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val respuesta = citaModelo.obtenerPendientes(idTrabajador)
                withContext(Dispatchers.Main) {
                    if (respuesta.exito) {
                        pendientes = respuesta.pendientes
                        val textos = ArrayList<String>()
                        for (pendiente in pendientes) {
                            textos.add(pendiente.tipo + " · " + pendiente.fecha.take(10))
                        }
                        vista.mostrarIncidencias(textos)
                    } else {
                        vista.mostrarError(respuesta.mensaje)
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
                withContext(Dispatchers.Main) {
                    vista.mostrarError("No se pudieron cargar los pendientes")
                }
            }
        }
    }

    // Horas de atención: de 09:00 a 14:00, cada 30 minutos
    private fun armarHoras(): List<String> {
        val horas = ArrayList<String>()
        var minutos = 9 * 60
        while (minutos <= 14 * 60) {
            horas.add(String.format("%02d:%02d", minutos / 60, minutos % 60))
            minutos += 30
        }
        return horas
    }

    // Se llama al cambiar la incidencia elegida en el Spinner
    fun seleccionarIncidencia(posicion: Int) {
        val pendiente = pendientes.getOrNull(posicion)
        if (pendiente != null) {
            obtenerDocumentos(pendiente.tipo)
        }
    }

    private fun obtenerDocumentos(tipo: String) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val respuesta = citaModelo.obtenerDocumentosJustificar(tipo)
                withContext(Dispatchers.Main) {
                    if (respuesta.exito) {
                        val lista = respuesta.documentos
                        val doc1 = textoDocumento(lista.getOrNull(0))
                        val doc2 = textoDocumento(lista.getOrNull(1))
                        val doc3 = textoDocumento(lista.getOrNull(2))
                        val doc4 = textoDocumento(lista.getOrNull(3))
                        vista.mostrarDocumentos(tipo, doc1, doc2, doc3, doc4)
                    } else {
                        vista.mostrarError(respuesta.mensaje)
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
                withContext(Dispatchers.Main) {
                    vista.mostrarError("No se pudieron cargar los documentos")
                }
            }
        }
    }

    // Nombre (obligatorio u opcional) y descripción del documento
    private fun textoDocumento(documento: dataDocumento?): String {
        if (documento == null) {
            return ""
        }
        val tipo = if (documento.obligatorio) "obligatorio" else "opcional"
        return "${documento.nombre} ($tipo)\n${documento.descripcion ?: ""}"
    }

    fun agendarCita(idTrabajador: Int, posicion: Int, fechaCita: String, horaCita: String) {
        val pendiente = pendientes.getOrNull(posicion)
        if (pendiente == null) {
            vista.mostrarError("No hay incidencia para justificar")
            return
        }
        if (fechaCita.isEmpty() || horaCita.isEmpty()) {
            vista.mostrarError("Elige la fecha y la hora")
            return
        }

        val request = AgendarCitaRequest(
            idTrabajador, pendiente.tipo, pendiente.fecha.take(10), fechaCita, horaCita
        )
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val respuesta = citaModelo.agendarCita(request)
                withContext(Dispatchers.Main) {
                    if (respuesta.exito) {
                        vista.citaAgendada(respuesta.mensaje)
                    } else {
                        vista.mostrarError(respuesta.mensaje)
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
                withContext(Dispatchers.Main) {
                    vista.mostrarError("No se pudo agendar la cita")
                }
            }
        }
    }
}
