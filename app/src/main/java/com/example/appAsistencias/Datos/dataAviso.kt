package com.example.appAsistencias.Datos

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class dataAviso(
    @SerialName("titulo") val titulo: String = "",
    @SerialName("fecha_publicacion") val fecha: String = ""
)
