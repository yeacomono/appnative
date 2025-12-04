package com.example.chambeaya.fragments

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.chambeaya.R
import com.example.chambeaya.activities.TechnicianDetailActivity
import com.example.chambeaya.adapters.TechnicianAdapter
import com.example.chambeaya.models.Technician
import com.example.chambeaya.repositories.FirebaseRepository
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch

/**
 * SEMANA 5: Fragment y ciclo de vida
 * SEMANA 6: RecyclerView con Material Design y CardView
 * SEMANA 14: Datos en tiempo real desde Firebase
 */
class HomeFragment : Fragment() {
    
    private val TAG = "HomeFragment"
    private lateinit var rvTechnicians: RecyclerView
    private lateinit var fabCreateRequest: FloatingActionButton
    private lateinit var technicianAdapter: TechnicianAdapter
    private val technicians = mutableListOf<Technician>()
    private val repository = FirebaseRepository()
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // SEMANA 5: Ciclo de vida del Fragment - onCreate
        Log.d(TAG, "onCreate: Fragment creado")
    }
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // SEMANA 5: Ciclo de vida - onCreateView
        Log.d(TAG, "onCreateView: Inflando layout del Fragment")
        return inflater.inflate(R.layout.fragment_home, container, false)
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        // SEMANA 5: Ciclo de vida - onViewCreated
        Log.d(TAG, "onViewCreated: Vista creada")
        
        initViews(view)
        setupRecyclerView()
        setupFab()
        loadTechniciansRealtime()
    }
    
    override fun onStart() {
        super.onStart()
        // SEMANA 5: Ciclo de vida - onStart
        Log.d(TAG, "onStart: Fragment visible")
    }
    
    override fun onResume() {
        super.onResume()
        // SEMANA 5: Ciclo de vida - onResume
        Log.d(TAG, "onResume: Fragment en primer plano")
    }
    
    override fun onPause() {
        super.onPause()
        // SEMANA 5: Ciclo de vida - onPause
        Log.d(TAG, "onPause: Fragment pausado")
    }
    
    override fun onStop() {
        super.onStop()
        // SEMANA 5: Ciclo de vida - onStop
        Log.d(TAG, "onStop: Fragment no visible")
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        // SEMANA 5: Ciclo de vida - onDestroyView
        Log.d(TAG, "onDestroyView: Vista destruida")
    }
    
    override fun onDestroy() {
        super.onDestroy()
        // SEMANA 5: Ciclo de vida - onDestroy
        Log.d(TAG, "onDestroy: Fragment destruido")
    }
    
    private fun initViews(view: View) {
        rvTechnicians = view.findViewById(R.id.rv_technicians)
        fabCreateRequest = view.findViewById(R.id.fab_create_request)
    }
    
    /**
     * SEMANA 6: Configurar RecyclerView con LinearLayoutManager
     */
    private fun setupRecyclerView() {
        technicianAdapter = TechnicianAdapter(technicians) { technician ->
            onTechnicianClick(technician)
        }
        
        rvTechnicians.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = technicianAdapter
        }
        
        Log.d(TAG, "RecyclerView configurado")
    }
    
    /**
     * SEMANA 5: Configurar FAB con SnackBar
     */
    private fun setupFab() {
        fabCreateRequest.setOnClickListener {
            // SEMANA 5: Mostrar SnackBar informativo
            Snackbar.make(
                requireView(),
                "Selecciona un técnico para solicitar servicio",
                Snackbar.LENGTH_LONG
            ).setAction("OK") {}.show()
            Log.d(TAG, "FAB clickeado")
        }
    }
    
    /**
     * SEMANA 14: Cargar técnicos en TIEMPO REAL desde Firebase Realtime Database
     */
    private fun loadTechniciansRealtime() {
        lifecycleScope.launch {
            try {
                repository.getTechniciansRealtime().collect { techList ->
                    technicians.clear()
                    technicians.addAll(techList)
                    technicianAdapter.notifyDataSetChanged()
                    
                    Log.d(TAG, "Técnicos actualizados en tiempo real: ${techList.size}")
                    
                    if (techList.isEmpty()) {
                        Toast.makeText(
                            requireContext(),
                            "No hay técnicos disponibles aún",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error al cargar técnicos: ${e.message}", e)
                Toast.makeText(
                    requireContext(),
                    "Error al cargar técnicos. Verifica tu conexión",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }
    
    /**
     * SEMANA 4: Intent explícito para abrir detalle del técnico
     */
    private fun onTechnicianClick(technician: Technician) {
        Log.d(TAG, "Técnico clickeado: ${technician.name}")
        
        // SEMANA 4: Intent explícito
        val intent = Intent(requireContext(), TechnicianDetailActivity::class.java)
        intent.putExtra("TECHNICIAN", technician)
        startActivity(intent)
    }
}
