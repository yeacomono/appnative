package com.example.chambeaya.activities

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.lifecycle.lifecycleScope
import com.example.chambeaya.R
import com.example.chambeaya.models.ServiceRequest
import com.example.chambeaya.models.Technician
import com.example.chambeaya.models.RequestStatus
import com.example.chambeaya.repositories.FirebaseRepository
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch

/**
 * SEMANA 2: Activity y ciclo de vida
 * SEMANA 3: ConstraintLayout, EditText, Button
 * SEMANA 4: Intent y recibir datos
 * SEMANA 5: Toast y SnackBar
 * SEMANA 9: GPS para obtener ubicación del cliente (usando LocationManager nativo)
 * SEMANA 12: Guardar solicitud en Firebase
 */
class RequestServiceActivity : AppCompatActivity() {

    private val TAG = "RequestServiceActivity"
    private lateinit var technician: Technician
    private val repository = FirebaseRepository()

    private lateinit var tvTechnicianInfo: TextView
    private lateinit var etDescription: EditText
    private lateinit var tvLocation: TextView
    private lateinit var btnGetLocation: Button
    private lateinit var btnSendRequest: Button

    // SEMANA 9: Cliente de ubicación GPS nativo de Android
    private lateinit var locationManager: LocationManager
    private var currentLatitude: Double = 0.0
    private var currentLongitude: Double = 0.0
    
    // SEMANA 9: Launcher para solicitar permisos
    private val requestLocationPermission = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        if (permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true) {
            Log.d(TAG, "Permisos concedidos")
            getCurrentLocation()
        } else {
            Log.w(TAG, "Permisos denegados")
            // SEMANA 5: Toast
            Toast.makeText(this, "Se requieren permisos de ubicación", Toast.LENGTH_LONG).show()
        }
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_request_service)
        
        Log.d(TAG, "onCreate: Activity creada")
        
        // SEMANA 4: Recibir técnico del Intent
        technician = intent.getParcelableExtra("TECHNICIAN") ?: run {
            Toast.makeText(this, "Error al cargar técnico", Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        
        // SEMANA 9: Inicializar LocationManager nativo
        locationManager = getSystemService(Context.LOCATION_SERVICE) as LocationManager

        initViews()
        displayTechnicianInfo()
        setupListeners()
    }
    
    override fun onStart() {
        super.onStart()
        Log.d(TAG, "onStart: Activity visible")
    }
    
    override fun onResume() {
        super.onResume()
        Log.d(TAG, "onResume: Activity en primer plano")
    }
    
    private fun initViews() {
        tvTechnicianInfo = findViewById(R.id.tv_technician_info)
        etDescription = findViewById(R.id.et_description)
        tvLocation = findViewById(R.id.tv_location)
        btnGetLocation = findViewById(R.id.btn_get_location)
        btnSendRequest = findViewById(R.id.btn_send_request)
    }
    
    private fun displayTechnicianInfo() {
        tvTechnicianInfo.text = "Solicitando servicio a:\n${technician.name}\n${technician.specialty.displayName}"
    }
    
    private fun setupListeners() {
        // SEMANA 9: Botón para obtener ubicación GPS
        btnGetLocation.setOnClickListener {
            Log.d(TAG, "Clic en obtener ubicación")
            checkPermissionsAndGetLocation()
        }
        
        // SEMANA 4: Botón para enviar solicitud
        btnSendRequest.setOnClickListener {
            Log.d(TAG, "Clic en enviar solicitud")
            sendServiceRequest()
        }
    }
    
    /**
     * SEMANA 9: Verificar permisos y obtener ubicación
     */
    private fun checkPermissionsAndGetLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) 
            == PackageManager.PERMISSION_GRANTED) {
            // Ya tenemos permisos
            getCurrentLocation()
        } else {
            // Solicitar permisos
            Log.d(TAG, "Solicitando permisos de ubicación")
            requestLocationPermission.launch(arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ))
        }
    }
    
    /**
     * SEMANA 9: Obtener ubicación GPS actual usando LocationManager nativo
     */
    private fun getCurrentLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
            != PackageManager.PERMISSION_GRANTED) {
            return
        }

        try {
            // Intentar obtener ubicación del proveedor GPS
            var location: Location? = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER)

            // Si GPS no está disponible, usar red
            if (location == null) {
                location = locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
            }

            if (location != null) {
                currentLatitude = location.latitude
                currentLongitude = location.longitude

                tvLocation.text = "Ubicación obtenida:\nLat: $currentLatitude\nLon: $currentLongitude"

                Log.d(TAG, "Ubicación obtenida: ($currentLatitude, $currentLongitude)")

                // SEMANA 5: Toast
                Toast.makeText(this, "Ubicación obtenida", Toast.LENGTH_SHORT).show()
            } else {
                Log.w(TAG, "Ubicación nula")
                Toast.makeText(this, "No se pudo obtener ubicación. Activa el GPS", Toast.LENGTH_LONG).show()
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error al obtener ubicación", e)
            Toast.makeText(this, "Error al obtener ubicación: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }
    
    /**
     * SEMANA 12: Enviar solicitud a Firebase Realtime Database
     */
    private fun sendServiceRequest() {
        val description = etDescription.text.toString().trim()
        
        if (description.isEmpty()) {
            etDescription.error = "Describe el servicio que necesitas"
            etDescription.requestFocus()
            return
        }
        
        if (currentLatitude == 0.0 && currentLongitude == 0.0) {
            // SEMANA 5: SnackBar
            Snackbar.make(
                findViewById(android.R.id.content),
                "Primero obtén tu ubicación",
                Snackbar.LENGTH_LONG
            ).show()
            return
        }
        
        val currentUserId = repository.getCurrentUserId()
        if (currentUserId == null) {
            Toast.makeText(this, "Usuario no autenticado", Toast.LENGTH_SHORT).show()
            return
        }
        
        // Obtener nombre del cliente
        lifecycleScope.launch {
            val clientName = repository.getUserData(currentUserId).getOrNull()?.name ?: "Cliente"
            
            // Crear solicitud
            val request = ServiceRequest(
                clientUid = currentUserId,
                clientName = clientName,
                technicianUid = technician.uid,
                technicianName = technician.name,
                specialty = technician.specialty,
                description = description,
                status = RequestStatus.PENDING,
                latitude = currentLatitude,
                longitude = currentLongitude,
                address = "Dirección pendiente",
                estimatedPrice = 0.0  // Precio será cotizado por el técnico
            )
            
            sendServiceRequest(request)
        }
    }
    
    private fun sendServiceRequest(request: ServiceRequest) {
        
        btnSendRequest.isEnabled = false
        btnSendRequest.text = "Enviando..."
        
        // SEMANA 12-14: Guardar en Firebase Realtime Database
        lifecycleScope.launch {
            val result = repository.createServiceRequest(request)
            
            result.onSuccess { requestId ->
                Log.d(TAG, "Solicitud creada: $requestId")
                
                // SEMANA 5: Toast de éxito
                Toast.makeText(
                    this@RequestServiceActivity,
                    "✅ Solicitud enviada exitosamente",
                    Toast.LENGTH_LONG
                ).show()
                
                finish()
            }
            
            result.onFailure { exception ->
                Log.e(TAG, "Error al crear solicitud", exception)
                
                btnSendRequest.isEnabled = true
                btnSendRequest.text = "Enviar Solicitud"
                
                Toast.makeText(
                    this@RequestServiceActivity,
                    "❌ Error: ${exception.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }
}
