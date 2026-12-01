package com.example.appAsistencias.Datos

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AgendarCitaRequest(
    @SerialName("idTrabajador") val idTrabajador: Int = 0,
    @SerialName("tipo") val tipo: String = "",
    @SerialName("fechaIncidencia") val fechaIncidencia: String = "",
    @SerialName("fechaCita") val fechaCita: String = "",
    @SerialName("horaCita") val horaCita: String = ""
)
