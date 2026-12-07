package com.example.appAsistencias.Presentador

import com.example.appAsistencias.Datos.dataFilaAviso
import com.example.appAsistencias.Modelo.clsInicioModelo
import com.example.appAsistencias.Modelo.clsSesionModelo
import com.example.appAsistencias.Vista.InicioActivity
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class clsInicioPresentador(private val view: InicioActivity) {
    private val modelo = clsInicioModelo()
    private val sesion = clsSesionModelo(view)
    private val espanol = Locale.forLanguageTag("es-MX")

    fun mostrarFechaYMes() {
        val hoy = LocalDate.now()
        val fecha = hoy.format(DateTimeFormatter.ofPattern("d 'de' MMMM 'de' yyyy", espanol))
        val mes = hoy.format(DateTimeFormatter.ofPattern("MMMM yyyy", espanol))
            .replaceFirstChar { it.uppercase() }
        view.mostrarFecha(fecha, "Entradas/Salidas · $mes", "Retardos · $mes")
    }

    // Decide qué hacer con la opción que se eligió en el menú de los 3 puntos
    fun elegirOpcionMenu(opcion: String) {
        if (opcion == "Cerrar sesión") {
            sesion.cerrar()
            view.abrirLogin()
        } else {
            view.abrirReportes()
        }
    }

    fun cargarAvisos() {
        CoroutineScope(Dispatchers.Main).launch {
            try {
                val respuesta = withContext(Dispatchers.IO) {
                    modelo.obtenerAvisos()
                }
                val filas = respuesta.avisos.map { aviso ->
                    dataFilaAviso(aviso.titulo, fechaAviso(aviso.fecha))
                }
                view.mostrarAvisos(filas)
            } catch (e: Exception) {
                view.mostrarAvisos(emptyList())
            }
        }
    }

    fun cargarInicio(idTrabajador: Int) {
        CoroutineScope(Dispatchers.Main).launch {
            try {
                val respuesta = withContext(Dispatchers.IO) {
                    modelo.obtenerInicio(idTrabajador)
                }
                if (!respuesta.exito) {
                    view.mostrarError(respuesta.mensaje)
                    return@launch
                }
                view.mostrarBienvenida("Bienvenido(a), " + respuesta.usuario.nombrecompleto)

                // Mismos pendientes que se ven en Justificar (solo los de los últimos 15 días)
                val pendientes = withContext(Dispatchers.IO) {
                    modelo.obtenerPendientes(idTrabajador)
                }
                val cantidad = pendientes.total
                if (cantidad == 0) {
                    view.ocultarAviso()
                } else if (cantidad == 1) {
                    view.mostrarAviso("1 incidencia pendiente\npor justificar")
                } else {
                    view.mostrarAviso("$cantidad incidencias pendientes\npor justificar")
                }

                // Si la última checada guardada no es de hoy (fin de semana o aún sin checar),
                // no se debe mostrar como si fuera la de hoy.
                val hoy = LocalDate.now().toString()
                val hayChecadaHoy = respuesta.ultimaschecadas.any { it.fecha == hoy }

                if (hayChecadaHoy) {
                    for (checada in respuesta.ultimaschecadas) {
                        val hora = checada.registro.take(5) + " h"
                        if (checada.tiporegistro == "entrada") {
                            view.mostrarEntrada(hora, checada.estatus, checada.estatus == "Puntual")
                        } else {
                            view.mostrarSalida(hora)
                        }
                    }
                } else {
                    val esFinDeSemana = LocalDate.now().dayOfWeek == DayOfWeek.SATURDAY ||
                        LocalDate.now().dayOfWeek == DayOfWeek.SUNDAY
                    view.mostrarSinChecadaHoy(
                        if (esFinDeSemana) "Fin de semana" else "Aún no registras tu entrada"
                    )
                }
            } catch (e: Exception) {
                view.mostrarError("Error de conexion:${e.localizedMessage ?: "Error desconocido"}")
            }
        }
    }

    private fun fechaAviso(fecha: String): String {
        if (fecha.isBlank()) return ""
        val dia = LocalDate.parse(fecha.take(10))
        return dia.format(DateTimeFormatter.ofPattern("d 'de' MMMM", espanol))
    }
}
