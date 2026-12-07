package com.example.appAsistencias.Vista

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.example.appAsistencias.Datos.dataContacto
import com.example.appAsistencias.R

class ContactoAdapter(private val contactos: List<dataContacto>) :
    RecyclerView.Adapter<ContactoAdapter.ContactoViewHolder>() {

    class ContactoViewHolder(vista: View) : RecyclerView.ViewHolder(vista) {
        val txtNombre: TextView = vista.findViewById(R.id.txtNombreContacto)
        val txtCargo: TextView = vista.findViewById(R.id.txtCargoContacto)
        val txtLlamar: TextView = vista.findViewById(R.id.txtLlamarContacto)
        val txtCorreo: TextView = vista.findViewById(R.id.txtCorreoContacto)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ContactoViewHolder {
        val vista = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_contacto, parent, false)
        return ContactoViewHolder(vista)
    }

    override fun onBindViewHolder(holder: ContactoViewHolder, position: Int) {
        val contacto = contactos[position]
        val contexto = holder.itemView.context

        holder.txtNombre.text = contacto.nombre.ifBlank { "Sin nombre" }
        holder.txtCargo.text = contacto.cargo ?: ""

        val telefono = contacto.telefono?.trim().orEmpty()
        val correo = contacto.correo?.trim().orEmpty()

        // El color viene de los recursos de color del proyecto (colors.xml), no de código.
        holder.txtLlamar.setTextColor(
            contexto.getColor(if (telefono.isNotBlank()) R.color.green_primary else R.color.text_muted)
        )
        holder.txtLlamar.setOnClickListener {
            abrir(holder, Intent(Intent.ACTION_DIAL, Uri.parse("tel:${Uri.encode(telefono)}")), telefono.isNotBlank())
        }

        holder.txtCorreo.setTextColor(
            contexto.getColor(if (correo.isNotBlank()) R.color.green_primary else R.color.text_muted)
        )
        holder.txtCorreo.setOnClickListener {
            abrir(holder, Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:${Uri.encode(correo)}")), correo.isNotBlank())
        }
    }

    override fun getItemCount(): Int = contactos.size

    private fun abrir(holder: ContactoViewHolder, intent: Intent, habilitado: Boolean) {
        if (!habilitado) return
        try {
            holder.itemView.context.startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(holder.itemView.context, "No hay una aplicación disponible", Toast.LENGTH_SHORT).show()
        }
    }
}
