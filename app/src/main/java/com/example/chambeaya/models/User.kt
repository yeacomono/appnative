package com.example.chambeaya.models

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class User(
    val uid: String = "",
    val email: String = "",
    val name: String = "",
    val phone: String = "",
    val role: UserRole = UserRole.CLIENT,
    val profileImageUrl: String = "",
    val createdAt: Long = System.currentTimeMillis()
) : Parcelable {
    fun getRoleInSpanish(): String = when(role) {
        UserRole.CLIENT -> "Cliente"
        UserRole.TECHNICIAN -> "Técnico"
    }
}

enum class UserRole {
    CLIENT,
    TECHNICIAN;
    
    fun toSpanish(): String = when(this) {
        CLIENT -> "Cliente"
        TECHNICIAN -> "Técnico"
    }
}
