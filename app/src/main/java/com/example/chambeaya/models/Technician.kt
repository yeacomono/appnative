package com.example.chambeaya.models

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Technician(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val specialty: TechnicianSpecialty = TechnicianSpecialty.ELECTRICIAN,
    val description: String = "",
    val rating: Double = 0.0,
    val reviewCount: Int = 0,
    val isAvailable: Boolean = true,
    val profileImageUrl: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val yearsExperience: Int = 0,
    // Sistema de verificación
    val isVerified: Boolean = false,
    val verificationDate: Long = 0L,
    // Estadísticas
    val completedJobs: Int = 0,
    val totalEarnings: Double = 0.0
) : Parcelable

enum class TechnicianSpecialty(val displayName: String) {
    ELECTRICIAN("Electricista"),
    PLUMBER("Gasfitero"),
    PC_TECHNICIAN("Técnico de PC"),
    CARPENTER("Carpintero"),
    PAINTER("Pintor"),
    LOCKSMITH("Cerrajero"),
    APPLIANCE_REPAIR("Reparación de Electrodomésticos")
}
