package com.example.chambeaya.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.chambeaya.R
import com.example.chambeaya.models.ServiceRequest
import com.example.chambeaya.models.RequestStatus
import com.example.chambeaya.models.UserRole
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import java.text.SimpleDateFormat
import java.util.*

/**
 * SEMANA 6: Adapter para RecyclerView de solicitudes
 * Diseño moderno con botones de acción para técnicos
 */
class ServiceRequestAdapter(
    private val requests: List<ServiceRequest>,
    private val userRole: UserRole,
    private val onAccept: (ServiceRequest) -> Unit,
    private val onReject: (ServiceRequest) -> Unit
) : RecyclerView.Adapter<ServiceRequestAdapter.RequestViewHolder>() {

    class RequestViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvTitle: TextView = view.findViewById(R.id.tv_title)
        val tvName: TextView = view.findViewById(R.id.tv_name)
        val tvSpecialty: TextView = view.findViewById(R.id.tv_specialty)
        val tvDescription: TextView = view.findViewById(R.id.tv_description)
        val tvDate: TextView = view.findViewById(R.id.tv_date)
        val tvPrice: TextView = view.findViewById(R.id.tv_price)
        val tvStatus: TextView = view.findViewById(R.id.tv_status)
        val cardStatus: MaterialCardView = view.findViewById(R.id.card_status)
        val layoutActions: LinearLayout = view.findViewById(R.id.layout_actions)
        val btnAccept: MaterialButton = view.findViewById(R.id.btn_accept)
        val btnReject: MaterialButton = view.findViewById(R.id.btn_reject)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RequestViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_service_request, parent, false)
        return RequestViewHolder(view)
    }

    override fun onBindViewHolder(holder: RequestViewHolder, position: Int) {
        val request = requests[position]
        val context = holder.itemView.context

        // Obtener icono de especialidad
        val specialtyIcon = when(request.specialty.name) {
            "ELECTRICIAN" -> "🔌"
            "PLUMBER" -> "🔧"
            "CARPENTER" -> "🔨"
            "PAINTER" -> "🎨"
            "GARDENER" -> "🌱"
            "CLEANER" -> "🧹"
            else -> "🛠️"
        }

        // Configurar datos según el rol del usuario
        holder.apply {
            if (userRole == UserRole.CLIENT) {
                tvTitle.text = "Solicitud a ${request.technicianName}"
                tvName.text = "👤 Técnico: ${request.technicianName}"
            } else {
                tvTitle.text = "Solicitud de ${request.clientName}"
                tvName.text = "👤 Cliente: ${request.clientName}"
            }

            tvSpecialty.text = "$specialtyIcon ${request.specialty.displayName}"
            tvDescription.text = if (request.description.isNotEmpty()) 
                request.description 
            else 
                "Sin descripción adicional"

            // Formatear fecha
            val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
            tvDate.text = "📅 ${dateFormat.format(Date(request.createdAt))}"

            tvPrice.text = "S/. ${String.format("%.1f", request.estimatedPrice)}"

            // Configurar estado con color
            val statusText = when(request.status) {
                RequestStatus.PENDING -> "Pendiente"
                RequestStatus.ACCEPTED -> "Aceptada"
                RequestStatus.REJECTED -> "Rechazada"
                RequestStatus.IN_PROGRESS -> "En Progreso"
                RequestStatus.COMPLETED -> "Completada"
                RequestStatus.CANCELLED -> "Cancelada"
            }
            tvStatus.text = statusText

            val statusColor = when(request.status) {
                RequestStatus.PENDING -> R.color.warning
                RequestStatus.ACCEPTED -> R.color.info
                RequestStatus.IN_PROGRESS -> R.color.info
                RequestStatus.COMPLETED -> R.color.success
                RequestStatus.REJECTED, RequestStatus.CANCELLED -> R.color.error
            }
            tvStatus.setBackgroundColor(context.getColor(statusColor))

            // Mostrar botones de acción solo para técnicos y solicitudes pendientes
            if (userRole == UserRole.TECHNICIAN && request.status == RequestStatus.PENDING) {
                layoutActions.visibility = View.VISIBLE

                btnAccept.setOnClickListener {
                    onAccept(request)
                }

                btnReject.setOnClickListener {
                    onReject(request)
                }
            } else {
                layoutActions.visibility = View.GONE
            }
        }
    }

    override fun getItemCount(): Int = requests.size
}
