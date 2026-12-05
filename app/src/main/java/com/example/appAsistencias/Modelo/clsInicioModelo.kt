package com.example.appAsistencias.Modelo

import com.example.appAsistencias.Datos.AvisosResponse
import com.example.appAsistencias.Datos.dataInicio
import com.example.appAsistencias.Datos.dataPendienteRespuesta
import com.example.appAsistencias.network.RetrofitCliente

class clsInicioModelo {
    suspend fun obtenerInicio(idTrabajador: Int): dataInicio {
        return RetrofitCliente.apiService.obtenerInicio(idTrabajador)
    }

    suspend fun obtenerPendientes(idTrabajador: Int): dataPendienteRespuesta {
        return RetrofitCliente.apiService.obtenerPendientes(idTrabajador)
    }

    suspend fun obtenerAvisos(): AvisosResponse {
        return RetrofitCliente.apiService.obtenerAvisos()
    }
}
