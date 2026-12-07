package com.example.appAsistencias.Vista

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.appAsistencias.Datos.dataFilaAviso
import com.example.appAsistencias.R

class AvisoAdapter(private val filas: List<dataFilaAviso>) :
    RecyclerView.Adapter<AvisoAdapter.AvisoViewHolder>() {

    class AvisoViewHolder(vista: View) : RecyclerView.ViewHolder(vista) {
        val txtTitulo: TextView = vista.findViewById(R.id.txtAvisoTitulo)
        val txtFecha: TextView = vista.findViewById(R.id.txtAvisoFecha)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AvisoViewHolder {
        val vista = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_aviso, parent, false)
        return AvisoViewHolder(vista)
    }

    override fun onBindViewHolder(holder: AvisoViewHolder, position: Int) {
        val fila = filas[position]
        holder.txtTitulo.text = fila.titulo
        holder.txtFecha.text = fila.fecha
    }

    override fun getItemCount(): Int = filas.size
}
