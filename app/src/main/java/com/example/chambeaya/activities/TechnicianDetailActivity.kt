package com.example.chambeaya.activities

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.preference.PreferenceManager
import com.bumptech.glide.Glide
import com.example.chambeaya.R
import com.example.chambeaya.models.Technician
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker

/**
 * SEMANA 2: Activity y ciclo de vida
 * SEMANA 4: Intent - Recibir datos del técnico
 * SEMANA 13: OSMDroid - Mostrar ubicación del técnico (OpenStreetMap)
 */
class TechnicianDetailActivity : AppCompatActivity() {

    private val TAG = "TechnicianDetailActivity"
    private lateinit var technician: Technician
    private var mapView: MapView? = null
    
    private lateinit var ivProfile: ImageView
    private lateinit var tvName: TextView
    private lateinit var tvSpecialty: TextView
    private lateinit var tvRating: TextView
    private lateinit var tvPrice: TextView
    private lateinit var tvDescription: TextView
    private lateinit var tvExperience: TextView
    private lateinit var btnRequestService: Button
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // SEMANA 13: Configurar OSMDroid antes de setContentView
        Configuration.getInstance().load(this, PreferenceManager.getDefaultSharedPreferences(this))

        setContentView(R.layout.activity_technician_detail)

        // SEMANA 2: Ciclo de vida
        Log.d(TAG, "onCreate: Activity creada")

        // SEMANA 4: Recibir técnico del Intent
        technician = intent.getParcelableExtra("TECHNICIAN") ?: run {
            Toast.makeText(this, "Error al cargar técnico", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        initViews()
        displayTechnicianData()
        setupMap()
        setupListeners()
    }
    
    override fun onStart() {
        super.onStart()
        Log.d(TAG, "onStart: Activity visible")
    }
    
    private fun initViews() {
        ivProfile = findViewById(R.id.iv_profile)
        tvName = findViewById(R.id.tv_name)
        tvSpecialty = findViewById(R.id.tv_specialty)
        tvRating = findViewById(R.id.tv_rating)
        tvPrice = findViewById(R.id.tv_price)
        tvDescription = findViewById(R.id.tv_description)
        tvExperience = findViewById(R.id.tv_experience)
        btnRequestService = findViewById(R.id.btn_request_service)
    }
    
    private fun displayTechnicianData() {
        tvName.text = technician.name
        tvSpecialty.text = technician.specialty.displayName
        tvRating.text = "★ ${technician.rating} (${technician.reviewCount} reseñas)"
        tvPrice.text = "💵 Precio: A Consultar"
        tvDescription.text = technician.description.ifEmpty { "Sin descripción disponible" }
        tvExperience.text = "${technician.yearsExperience} años de experiencia"
        
        // Cargar imagen con Glide
        if (technician.profileImageUrl.isNotEmpty()) {
            Glide.with(this)
                .load(technician.profileImageUrl)
                .placeholder(R.drawable.ic_launcher_foreground)
                .into(ivProfile)
        }
        
        Log.d(TAG, "Datos del técnico mostrados: ${technician.name}")
    }
    
    /**
     * SEMANA 13: Configurar OSMDroid (OpenStreetMap)
     */
    private fun setupMap() {
        mapView = findViewById(R.id.mapView)

        mapView?.apply {
            // Configurar el mapa
            setTileSource(TileSourceFactory.MAPNIK)
            setMultiTouchControls(true)
            setBuiltInZoomControls(true)

            // Crear punto de ubicación del técnico
            val technicianLocation = GeoPoint(technician.latitude, technician.longitude)

            // Centrar el mapa en la ubicación
            controller.setZoom(15.0)
            controller.setCenter(technicianLocation)

            // Agregar marcador
            val marker = Marker(this)
            marker.position = technicianLocation
            marker.title = technician.name
            marker.snippet = technician.specialty.displayName
            marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)

            overlays.add(marker)

            Log.d(TAG, "Mapa OSMDroid configurado con ubicación: (${technician.latitude}, ${technician.longitude})")
        }
    }

    override fun onResume() {
        super.onResume()
        mapView?.onResume()
    }

    override fun onPause() {
        super.onPause()
        mapView?.onPause()
    }
    
    private fun setupListeners() {
        // SEMANA 4: Intent explícito para solicitar servicio
        btnRequestService.setOnClickListener {
            Log.d(TAG, "Clic en Solicitar Servicio")
            
            val intent = Intent(this, RequestServiceActivity::class.java)
            intent.putExtra("TECHNICIAN", technician)
            startActivity(intent)
        }
    }
}
