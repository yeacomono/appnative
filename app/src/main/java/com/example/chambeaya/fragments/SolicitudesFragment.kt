package com.example.chambeaya.fragments

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.chambeaya.R
import com.example.chambeaya.adapters.ServiceRequestAdapter
import com.example.chambeaya.models.ServiceRequest
import com.example.chambeaya.models.RequestStatus
import com.example.chambeaya.models.UserRole
import com.example.chambeaya.repositories.FirebaseRepository
import kotlinx.coroutines.launch

/**
 * SEMANA 4: ListView actualizado a RecyclerView para mejor rendimiento
 * SEMANA 5: Fragment y ciclo de vida
 * SEMANA 6: RecyclerView con CardView
 * SEMANA 14: Datos en tiempo real desde Firebase
 */
class SolicitudesFragment : Fragment() {
    
    private val TAG = "SolicitudesFragment"
    private lateinit var rvRequests: RecyclerView
    private lateinit var tvEmpty: TextView
    private val repository = FirebaseRepository()
    private val requests = mutableListOf<ServiceRequest>()
    private lateinit var adapter: ServiceRequestAdapter
    private var currentUserRole: UserRole = UserRole.CLIENT
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(TAG, "onCreate: Fragment creado")
    }
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        Log.d(TAG, "onCreateView: Inflando layout")
        return inflater.inflate(R.layout.fragment_solicitudes, container, false)
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        Log.d(TAG, "onViewCreated: Vista creada")
        
        rvRequests = view.findViewById(R.id.rv_requests)
        tvEmpty = view.findViewById(R.id.tv_empty)
        
        loadUserRole()
        setupRecyclerView()
        loadRequestsRealtime()
    }
    
    private fun loadUserRole() {
        val userId = repository.getCurrentUserId() ?: return
        lifecycleScope.launch {
            repository.getUserData(userId).onSuccess { user ->
                currentUserRole = user.role
                adapter.notifyDataSetChanged()
            }
        }
    }
    
    override fun onResume() {
        super.onResume()
        Log.d(TAG, "onResume: Fragment en primer plano")
    }
    
    /**
     * SEMANA 6: Configurar RecyclerView con adapter personalizado
     */
    private fun setupRecyclerView() {
        adapter = ServiceRequestAdapter(
            requests,
            currentUserRole,
            onAccept = { request -> acceptRequest(request) },
            onReject = { request -> rejectRequest(request) }
        )
        
        rvRequests.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = this@SolicitudesFragment.adapter
        }
        
        Log.d(TAG, "RecyclerView configurado")
    }
    
    private fun acceptRequest(request: ServiceRequest) {
        lifecycleScope.launch {
            repository.updateRequestStatus(request.requestId, RequestStatus.ACCEPTED).onSuccess {
                Toast.makeText(requireContext(), "Solicitud aceptada", Toast.LENGTH_SHORT).show()
            }.onFailure {
                Toast.makeText(requireContext(), "Error al aceptar solicitud", Toast.LENGTH_SHORT).show()
            }
        }
    }
    
    private fun rejectRequest(request: ServiceRequest) {
        lifecycleScope.launch {
            repository.updateRequestStatus(request.requestId, RequestStatus.REJECTED).onSuccess {
                Toast.makeText(requireContext(), "Solicitud rechazada", Toast.LENGTH_SHORT).show()
            }.onFailure {
                Toast.makeText(requireContext(), "Error al rechazar solicitud", Toast.LENGTH_SHORT).show()
            }
        }
    }
    
    /**
     * SEMANA 14: Cargar solicitudes en TIEMPO REAL desde Firebase
     */
    private fun loadRequestsRealtime() {
        val currentUserId = repository.getCurrentUserId()
        if (currentUserId == null) {
            Log.w(TAG, "Usuario no autenticado")
            return
        }
        
        lifecycleScope.launch {
            try {
                // Cargar según el rol del usuario
                val flow = if (currentUserRole == UserRole.TECHNICIAN) {
                    repository.getTechnicianRequestsRealtime(currentUserId)
                } else {
                    repository.getClientRequestsRealtime(currentUserId)
                }
                
                flow.collect { requestList ->
                    requests.clear()
                    requests.addAll(requestList)
                    adapter.notifyDataSetChanged()
                    
                    // Mostrar/ocultar mensaje de vacío
                    if (requests.isEmpty()) {
                        rvRequests.visibility = View.GONE
                        tvEmpty.visibility = View.VISIBLE
                    } else {
                        rvRequests.visibility = View.VISIBLE
                        tvEmpty.visibility = View.GONE
                    }
                
                    Log.d(TAG, "Solicitudes actualizadas en tiempo real: ${requestList.size}")
                    
                    // SEMANA 5: Context en Fragment
                    Toast.makeText(
                        requireContext(),
                        "${requestList.size} solicitudes encontradas",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error al cargar solicitudes: ${e.message}")
                Toast.makeText(requireContext(), "Error al cargar solicitudes", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
