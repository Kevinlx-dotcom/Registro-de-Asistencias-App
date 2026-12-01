package com.example.appAsistencias.Presentador

import com.example.appAsistencias.Datos.dataFilaAsistencia
import com.example.appAsistencias.Datos.dataPendiente
import com.example.appAsistencias.Modelo.clsJustificarModelo
import com.example.appAsistencias.Vista.JustificarActivity
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class clsJustificarPresentador(private val vista: JustificarActivity) {

    private val justificarModelo = clsJustificarModelo()
    private val espanol = Locale.forLanguageTag("es-MX")

    fun obtenerPendientes(idTrabajador: Int) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val respuesta = justificarModelo.obtenerPendientes(idTrabajador)
                withContext(Dispatchers.Main) {
                    if (respuesta.exito) {
                        val primero = respuesta.pendientes.firstOrNull()
                        val total = if (respuesta.total > 0) respuesta.total else respuesta.pendientes.size

                        if (primero != null) {
                            val tipoFormateado = primero.tipo.replaceFirstChar { it.uppercase() }
                            val fechaFormateada = formatearFecha(primero.fecha)
                            val horaFormateada = "Entrada ${primero.entrada?.take(5) ?: "--:--"} h"

                            vista.mostrarPendiente(
                                total,
                                "$tipoFormateado · $fechaFormateada",
                                horaFormateada
                            )
                            vista.mostrarIncidencias(armarFilas(respuesta.pendientes))
                        } else {
                            vista.mostrarPendienteVacio(total)
                            vista.mostrarIncidencias(emptyList())
                        }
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

    private fun armarFilas(pendientes: List<dataPendiente>): List<dataFilaAsistencia> {
        val filas = ArrayList<dataFilaAsistencia>()
        for (pendiente in pendientes) {
            val dia = LocalDate.parse(pendiente.fecha.take(10))
            val nombreDia = dia.dayOfWeek.getDisplayName(TextStyle.SHORT, espanol)
                .removeSuffix(".").replaceFirstChar { it.uppercase() }
            val mes = dia.month.getDisplayName(TextStyle.SHORT, espanol).removeSuffix(".")
            val entrada = if (pendiente.entrada == null) "Sin registro de entrada"
            else "Entrada " + pendiente.entrada.take(5) + " h"

            filas.add(
                dataFilaAsistencia(
                    nombreDia + " " + dia.dayOfMonth, mes,
                    entrada, "Sin justificar",
                    pendiente.tipo, false, false
                )
            )
        }
        return filas
    }

    private fun formatearFecha(fechaStr: String): String {
        return try {
            val date = LocalDate.parse(fechaStr.take(10))
            date.format(DateTimeFormatter.ofPattern("d 'de' MMMM", espanol))
        } catch (e: Exception) {
            fechaStr
        }
    }
}
