package com.example.chambeaya.fragments

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.app.ActivityCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.example.chambeaya.R
import com.example.chambeaya.models.User
import com.example.chambeaya.repositories.FirebaseRepository
import kotlinx.coroutines.launch

/**
 * SEMANA 5: Fragment, Context
 * SEMANA 9: Hardware, GPS para obtener ubicación (usando LocationManager nativo)
 * SEMANA 13: Firebase Storage para subir imágenes
 * SEMANA 14: Realtime Database para actualizar datos
 */
class PerfilFragment : Fragment() {

    private val TAG = "PerfilFragment"
    private lateinit var ivProfile: ImageView
    private lateinit var tvName: TextView
    private lateinit var tvEmail: TextView
    private lateinit var tvRole: TextView
    private lateinit var tvLocation: TextView
    private lateinit var btnUploadPhoto: Button
    private lateinit var btnGetLocation: Button

    private val repository = FirebaseRepository()
    private var selectedImageUri: Uri? = null

    // SEMANA 9: LocationManager nativo de Android para obtener GPS
    private lateinit var locationManager: LocationManager
    
    // Launcher para seleccionar imagen
    private val pickImageLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            result.data?.data?.let { uri ->
                selectedImageUri = uri
                // Mostrar imagen seleccionada
                Glide.with(this)
                    .load(uri)
                    .into(ivProfile)
                
                // SEMANA 13: Subir imagen a Firebase Storage
                uploadProfileImage(uri)
            }
        }
    }
    
    // SEMANA 9: Launcher para solicitar permisos de ubicación
    private val requestLocationPermission = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        if (permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true) {
            Log.d(TAG, "Permisos de ubicación concedidos")
            getCurrentLocation()
        } else {
            Log.w(TAG, "Permisos de ubicación denegados")
            Toast.makeText(requireContext(), "Permisos de ubicación denegados", Toast.LENGTH_SHORT).show()
        }
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(TAG, "onCreate: Fragment creado")

        // SEMANA 9: Inicializar LocationManager nativo
        locationManager = requireContext().getSystemService(Context.LOCATION_SERVICE) as LocationManager
    }
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        Log.d(TAG, "onCreateView: Inflando layout")
        return inflater.inflate(R.layout.fragment_perfil, container, false)
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        Log.d(TAG, "onViewCreated: Vista creada")
        
        initViews(view)
        setupListeners()
        loadUserData()
    }
    
    override fun onResume() {
        super.onResume()
        Log.d(TAG, "onResume: Fragment en primer plano")
    }
    
    private fun initViews(view: View) {
        ivProfile = view.findViewById(R.id.iv_profile)
        tvName = view.findViewById(R.id.tv_name)
        tvEmail = view.findViewById(R.id.tv_email)
        tvRole = view.findViewById(R.id.tv_role)
        tvLocation = view.findViewById(R.id.tv_location)
        btnUploadPhoto = view.findViewById(R.id.btn_upload_photo)
        btnGetLocation = view.findViewById(R.id.btn_get_location)
    }
    
    private fun setupListeners() {
        // SEMANA 13: Botón para subir foto
        btnUploadPhoto.setOnClickListener {
            Log.d(TAG, "Clic en subir foto")
            openImagePicker()
        }
        
        // SEMANA 9: Botón para obtener ubicación GPS
        btnGetLocation.setOnClickListener {
            Log.d(TAG, "Clic en obtener ubicación")
            checkLocationPermissionAndGet()
        }
    }
    
    /**
     * SEMANA 14: Cargar datos del usuario desde Realtime Database
     */
    private fun loadUserData() {
        val userId = repository.getCurrentUserId()
        if (userId == null) {
            Log.w(TAG, "Usuario no autenticado")
            return
        }
        
        lifecycleScope.launch {
            val result = repository.getUserData(userId)
            
            result.onSuccess { user ->
                displayUserData(user)
                Log.d(TAG, "Datos del usuario cargados: ${user.name}")
            }
            
            result.onFailure { exception ->
                Log.e(TAG, "Error al cargar datos", exception)
                // SEMANA 5: Uso de Context en Fragment
                Toast.makeText(requireContext(), "Error al cargar datos", Toast.LENGTH_SHORT).show()
            }
        }
    }
    
    /**
     * Mostrar datos del usuario en la UI en español
     */
    private fun displayUserData(user: User) {
        tvName.text = user.name
        tvEmail.text = user.email
        tvRole.text = "Rol: ${user.getRoleInSpanish()}"  // Mostrar en español
        
        // Cargar imagen de perfil con Glide en forma circular
        if (user.profileImageUrl.isNotEmpty()) {
            Glide.with(this)
                .load(user.profileImageUrl)
                .placeholder(R.drawable.ic_launcher_foreground)
                .circleCrop()
                .into(ivProfile)
        }
    }
    
    /**
     * SEMANA 13: Abrir selector de imágenes
     */
    private fun openImagePicker() {
        val intent = Intent(Intent.ACTION_PICK)
        intent.type = "image/*"
        pickImageLauncher.launch(intent)
    }
    
    /**
     * SEMANA 13: Subir imagen a Firebase Cloud Storage
     */
    private fun uploadProfileImage(uri: Uri) {
        val userId = repository.getCurrentUserId() ?: return
        
        lifecycleScope.launch {
            Toast.makeText(requireContext(), "Subiendo imagen...", Toast.LENGTH_SHORT).show()
            
            val result = repository.uploadProfileImage(uri, userId)
            
            result.onSuccess { downloadUrl ->
                Log.d(TAG, "Imagen subida exitosamente: $downloadUrl")
                Toast.makeText(requireContext(), "Foto de perfil actualizada", Toast.LENGTH_SHORT).show()
            }
            
            result.onFailure { exception ->
                Log.e(TAG, "Error al subir imagen", exception)
                Toast.makeText(requireContext(), "Error al subir imagen", Toast.LENGTH_SHORT).show()
            }
        }
    }
    
    /**
     * SEMANA 9: Verificar permisos de ubicación y obtener GPS
     */
    private fun checkLocationPermissionAndGet() {
        // SEMANA 5: Uso de Context en Fragment
        val context: Context = requireContext()
        
        if (ActivityCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) 
            == PackageManager.PERMISSION_GRANTED ||
            ActivityCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) 
            == PackageManager.PERMISSION_GRANTED) {
            
            // Ya tenemos permisos, obtener ubicación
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
     * SEMANA 9: Obtener ubicación GPS actual del dispositivo usando LocationManager nativo
     */
    private fun getCurrentLocation() {
        // SEMANA 5: Context
        val context = requireContext()

        if (ActivityCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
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
                val latitude = location.latitude
                val longitude = location.longitude

                tvLocation.text = "Ubicación:\nLat: $latitude\nLon: $longitude"

                Log.d(TAG, "Ubicación obtenida: ($latitude, $longitude)")

                Toast.makeText(
                    context,
                    "Ubicación obtenida exitosamente",
                    Toast.LENGTH_SHORT
                ).show()
            } else {
                Log.w(TAG, "Ubicación nula")
                Toast.makeText(context, "No se pudo obtener ubicación. Activa el GPS", Toast.LENGTH_LONG).show()
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error al obtener ubicación", e)
            Toast.makeText(context, "Error al obtener ubicación: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }
}
