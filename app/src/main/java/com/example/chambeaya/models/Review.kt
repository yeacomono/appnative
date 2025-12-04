package com.example.chambeaya.models

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/**
 * Modelo para reseñas/calificaciones de técnicos
 */
@Parcelize
data class Review(
    val reviewId: String = "",
    val technicianUid: String = "",
    val technicianName: String = "",
    val clientUid: String = "",
    val clientName: String = "",
    val clientProfileImageUrl: String = "",
    val serviceRequestId: String = "",
    val rating: Double = 0.0,         // 1.0 a 5.0
    val comment: String = "",
    val photoUrls: List<String> = emptyList(), // URLs de fotos del trabajo
    val createdAt: Long = System.currentTimeMillis(),
    // Aspectos específicos (opcional)
    val punctuality: Int = 0,         // 1-5
    val quality: Int = 0,             // 1-5
    val communication: Int = 0,       // 1-5
    val cleanliness: Int = 0,         // 1-5
    // Respuesta del técnico (opcional)
    val technicianResponse: String = "",
    val responseDate: Long = 0L
) : Parcelable
