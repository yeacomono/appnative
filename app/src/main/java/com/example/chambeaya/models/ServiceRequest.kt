package com.example.chambeaya.models

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class ServiceRequest(
    val requestId: String = "",
    val clientUid: String = "",
    val clientName: String = "",
    val technicianUid: String = "",
    val technicianName: String = "",
    val specialty: TechnicianSpecialty = TechnicianSpecialty.ELECTRICIAN,
    val description: String = "",
    val status: RequestStatus = RequestStatus.PENDING,
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val address: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val scheduledDate: Long = 0L,
    val estimatedPrice: Double = 0.0,
    // Sistema de cotización
    val quotedPrice: Double = 0.0,
    val quoteDescription: String = "",
    val quoteStatus: QuoteStatus = QuoteStatus.NO_QUOTE,
    val quotedAt: Long = 0L
) : Parcelable

enum class RequestStatus {
    PENDING,
    ACCEPTED,
    REJECTED,
    IN_PROGRESS,
    COMPLETED,
    CANCELLED;
    
    fun toSpanish(): String = when(this) {
        PENDING -> "Pendiente"
        ACCEPTED -> "Aceptada"
        REJECTED -> "Rechazada"
        IN_PROGRESS -> "En Progreso"
        COMPLETED -> "Completada"
        CANCELLED -> "Cancelada"
    }
}

enum class QuoteStatus {
    NO_QUOTE,           // Sin cotización
    PENDING_REVIEW,     // Técnico envió cotización, esperando respuesta
    ACCEPTED,           // Cliente aceptó cotización
    REJECTED;           // Cliente rechazó cotización
    
    fun toSpanish(): String = when(this) {
        NO_QUOTE -> "Sin cotizar"
        PENDING_REVIEW -> "Cotización pendiente"
        ACCEPTED -> "Cotización aceptada"
        REJECTED -> "Cotización rechazada"
    }
}
