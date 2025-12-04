package com.example.chambeaya.services

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import com.example.chambeaya.R
import com.example.chambeaya.repositories.FirebaseRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/**
 * SEMANA 10: Service en background para escuchar nuevas solicitudes en tiempo real
 * SEMANA 14: Uso de Firebase Realtime Database con listeners
 */
class NotificationService : Service() {
    
    private val TAG = "NotificationService"
    private val CHANNEL_ID = "chambeaya_notifications"
    private val NOTIFICATION_ID = 1
    
    private val repository = FirebaseRepository()
    private val serviceScope = CoroutineScope(Dispatchers.IO + Job())
    
    override fun onCreate() {
        super.onCreate()
        // SEMANA 10: Service creado
        Log.d(TAG, "onCreate: Service en background creado")
        
        createNotificationChannel()
        startForegroundService()
    }
    
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Log.d(TAG, "onStartCommand: Service iniciado")
        
        // SEMANA 10: Iniciar escucha de solicitudes en background
        listenForNewRequests()
        
        return START_STICKY
    }
    
    override fun onBind(intent: Intent?): IBinder? {
        return null
    }
    
    override fun onDestroy() {
        super.onDestroy()
        // SEMANA 10: Service destruido
        Log.d(TAG, "onDestroy: Service en background destruido")
        serviceScope.cancel()
    }
    
    /**
     * Crear canal de notificaciones (requerido para Android O+)
     */
    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Notificaciones de ChambeaYA",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Notificaciones de nuevas solicitudes"
            }
            
            val notificationManager = getSystemService(NotificationManager::class.java)
            notificationManager.createNotificationChannel(channel)
            
            Log.d(TAG, "Canal de notificación creado")
        }
    }
    
    /**
     * Iniciar servicio en primer plano con notificación
     */
    private fun startForegroundService() {
        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("ChambeaYA activo")
            .setContentText("Escuchando nuevas solicitudes...")
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
        
        startForeground(NOTIFICATION_ID, notification)
        Log.d(TAG, "Servicio en foreground iniciado")
    }
    
    /**
     * SEMANA 10-14: Escuchar nuevas solicitudes en tiempo real con hilos/coroutines
     */
    private fun listenForNewRequests() {
        val currentUserId = repository.getCurrentUserId()
        if (currentUserId == null) {
            Log.w(TAG, "Usuario no autenticado, deteniendo service")
            stopSelf()
            return
        }
        
        // SEMANA 10: Usar coroutine para operación en background
        serviceScope.launch {
            try {
                // SEMANA 14: Escuchar solicitudes del técnico en tiempo real
                repository.getTechnicianRequestsRealtime(currentUserId).collect { requests ->
                    val pendingRequests = requests.filter { it.status.name == "PENDING" }
                    
                    if (pendingRequests.isNotEmpty()) {
                        Log.d(TAG, "Nuevas solicitudes pendientes: ${pendingRequests.size}")
                        
                        // Mostrar notificación
                        showNewRequestNotification(pendingRequests.size)
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error al escuchar solicitudes", e)
            }
        }
    }
    
    /**
     * Mostrar notificación de nueva solicitud
     */
    private fun showNewRequestNotification(count: Int) {
        val notificationManager = getSystemService(NotificationManager::class.java)
        
        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Nueva solicitud")
            .setContentText("Tienes $count solicitud(es) pendiente(s)")
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()
        
        notificationManager.notify(NOTIFICATION_ID + 1, notification)
        Log.d(TAG, "Notificación de nueva solicitud mostrada")
    }
}
