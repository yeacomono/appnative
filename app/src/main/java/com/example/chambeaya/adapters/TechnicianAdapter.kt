package com.example.chambeaya.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.chambeaya.R
import com.example.chambeaya.models.Technician

/**
 * SEMANA 6: Adapter para RecyclerView con ViewHolder pattern
 * SEMANA 6: Material Design con CardView
 */
class TechnicianAdapter(
    private val technicians: List<Technician>,
    private val onItemClick: (Technician) -> Unit
) : RecyclerView.Adapter<TechnicianAdapter.TechnicianViewHolder>() {
    
    /**
     * SEMANA 6: ViewHolder para optimizar rendimiento del RecyclerView
     */
    class TechnicianViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val ivPhoto: ImageView = view.findViewById(R.id.iv_photo)
        val tvName: TextView = view.findViewById(R.id.tv_name)
        val tvSpecialty: TextView = view.findViewById(R.id.tv_specialty)
        val tvRating: TextView = view.findViewById(R.id.tv_rating)
        val tvPrice: TextView = view.findViewById(R.id.tv_price)
        val tvAvailability: TextView = view.findViewById(R.id.tv_availability)
        val btnContact: Button = view.findViewById(R.id.btn_contact)
    }
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TechnicianViewHolder {
        // SEMANA 6: Inflar layout con CardView
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_technician, parent, false)
        return TechnicianViewHolder(view)
    }
    
    override fun onBindViewHolder(holder: TechnicianViewHolder, position: Int) {
        val technician = technicians[position]
        val context = holder.itemView.context
        
        // Obtener icono de especialidad
        val specialtyIcon = when(technician.specialty.name) {
            "ELECTRICIAN" -> "🔌"
            "PLUMBER" -> "🔧"
            "CARPENTER" -> "🔨"
            "PAINTER" -> "🎨"
            "GARDENER" -> "🌱"
            "CLEANER" -> "🧹"
            else -> "🛠️"
        }
        
        // Vincular datos con las vistas en español
        holder.apply {
            tvName.text = technician.name
            tvSpecialty.text = "$specialtyIcon ${technician.specialty.displayName}"
            tvRating.text = "⭐ ${String.format("%.1f", technician.rating)} (${technician.reviewCount} reseñas)"
            tvPrice.text = "💵 Precio: A Consultar"
            
            // Estado de disponibilidad con colores modernos
            if (technician.isAvailable) {
                tvAvailability.text = "Disponible"
                tvAvailability.setBackgroundColor(context.getColor(com.example.chambeaya.R.color.available))
            } else {
                tvAvailability.text = "No disponible"
                tvAvailability.setBackgroundColor(context.getColor(com.example.chambeaya.R.color.unavailable))
            }
            
            // Cargar imagen con Glide y forma circular
            Glide.with(context)
                .load(technician.profileImageUrl.ifEmpty { null })
                .placeholder(R.drawable.ic_launcher_foreground)
                .error(R.drawable.ic_launcher_foreground)
                .circleCrop()
                .into(ivPhoto)
            
            // SEMANA 4: Evento clic en el item completo
            itemView.setOnClickListener {
                onItemClick(technician)
            }
            
            // SEMANA 4: Evento clic en botón contactar
            btnContact.setOnClickListener {
                onItemClick(technician)
            }
        }
    }
    
    override fun getItemCount(): Int = technicians.size
}
