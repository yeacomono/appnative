package com.example.chambeaya

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.Menu
import android.view.MenuItem
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import com.example.chambeaya.activities.LoginActivity
import com.example.chambeaya.fragments.HomeFragment
import com.example.chambeaya.fragments.PerfilFragment
import com.example.chambeaya.fragments.SolicitudesFragment
import com.example.chambeaya.repositories.FirebaseRepository
import com.google.android.material.bottomnavigation.BottomNavigationView

/**
 * SEMANA 2: Activity y ciclo de vida completo
 * SEMANA 5: Fragment, BottomNavigationView
 * SEMANA 11: Options Menu
 */
class MainActivity : AppCompatActivity() {

    private val TAG = "MainActivity"
    private lateinit var bottomNavigation: BottomNavigationView
    private val repository = FirebaseRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Verificar si hay usuario logueado
        if (repository.getCurrentUser() == null) {
            Log.w(TAG, "No hay usuario logueado, redirigiendo a Login")
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
            finish()
            return
        }
        
        setContentView(R.layout.activity_main)
        
        // SEMANA 2: Ciclo de vida - onCreate
        Log.d(TAG, "onCreate: Activity creada")
        
        // SEMANA 11: Configurar Toolbar
        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        
        bottomNavigation = findViewById(R.id.bottom_navigation)
        
        // SEMANA 5: Cargar HomeFragment por defecto
        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, HomeFragment())
                .commit()
        }
        
        setupBottomNavigation()
    }

    override fun onStart() {
        super.onStart()
        // SEMANA 2: Ciclo de vida - onStart
        Log.d(TAG, "onStart: Activity visible")
    }

    override fun onResume() {
        super.onResume()
        // SEMANA 2: Ciclo de vida - onResume
        Log.d(TAG, "onResume: Activity en primer plano, usuario puede interactuar")
    }

    override fun onPause() {
        super.onPause()
        // SEMANA 2: Ciclo de vida - onPause
        Log.d(TAG, "onPause: Activity parcialmente visible")
    }

    override fun onStop() {
        super.onStop()
        // SEMANA 2: Ciclo de vida - onStop
        Log.d(TAG, "onStop: Activity no visible")
    }

    override fun onDestroy() {
        super.onDestroy()
        // SEMANA 2: Ciclo de vida - onDestroy
        Log.d(TAG, "onDestroy: Activity destruida")
    }

    override fun onRestart() {
        super.onRestart()
        // SEMANA 2: Ciclo de vida - onRestart
        Log.d(TAG, "onRestart: Activity reiniciada desde onStop")
    }

    /**
     * SEMANA 11: Crear Options Menu
     */
    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.options_menu, menu)
        Log.d(TAG, "Options Menu creado")
        return true
    }

    /**
     * SEMANA 11: Manejar clics en Options Menu
     */
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.menu_settings -> {
                Log.d(TAG, "Clic en Configuración")
                Toast.makeText(this, "Configuración (por implementar)", Toast.LENGTH_SHORT).show()
                true
            }
            R.id.menu_logout -> {
                Log.d(TAG, "Clic en Cerrar Sesión")
                performLogout()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    /**
     * SEMANA 5: Configurar navegación con BottomNavigationView
     */
    private fun setupBottomNavigation() {
        bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    Log.d(TAG, "Navegando a HomeFragment")
                    supportFragmentManager.beginTransaction()
                        .replace(R.id.fragment_container, HomeFragment())
                        .commit()
                    true
                }
                R.id.nav_requests -> {
                    Log.d(TAG, "Navegando a SolicitudesFragment")
                    supportFragmentManager.beginTransaction()
                        .replace(R.id.fragment_container, SolicitudesFragment())
                        .commit()
                    true
                }
                R.id.nav_profile -> {
                    Log.d(TAG, "Navegando a PerfilFragment")
                    supportFragmentManager.beginTransaction()
                        .replace(R.id.fragment_container, PerfilFragment())
                        .commit()
                    true
                }
                else -> false
            }
        }
    }
    
    /**
     * SEMANA 11-12: Cerrar sesión y volver al Login
     */
    private fun performLogout() {
        repository.logoutUser()
        Toast.makeText(this, "Sesión cerrada", Toast.LENGTH_SHORT).show()
        
        // SEMANA 4: Intent explícito para volver al Login
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}