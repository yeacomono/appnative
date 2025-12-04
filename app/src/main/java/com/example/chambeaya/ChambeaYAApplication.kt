package com.example.chambeaya

import android.app.Application
import android.util.Log
import com.google.firebase.FirebaseApp
import com.google.firebase.database.FirebaseDatabase

/**
 * Application class para inicializar Firebase correctamente
 */
class ChambeaYAApplication : Application() {
    
    override fun onCreate() {
        super.onCreate()
        
        try {
            // Inicializar Firebase
            FirebaseApp.initializeApp(this)
            Log.d("ChambeaYAApp", "Firebase inicializado correctamente")
        } catch (e: Exception) {
            Log.e("ChambeaYAApp", "Error al inicializar Firebase", e)
        }
    }
}
