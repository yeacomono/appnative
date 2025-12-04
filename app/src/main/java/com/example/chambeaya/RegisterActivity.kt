package com.example.chambeaya

import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.chambeaya.databinding.ActivityRegisterBinding
import com.example.chambeaya.models.TechnicianSpecialty
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding
    private lateinit var firebaseAuth: FirebaseAuth
    private lateinit var firestore: FirebaseFirestore
    private var selectedSpecialty: TechnicianSpecialty = TechnicianSpecialty.ELECTRICIAN

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        firebaseAuth = FirebaseAuth.getInstance()
        firestore = FirebaseFirestore.getInstance()

        setupSpecialtySpinner()
        setupRoleRadioButtons()

        binding.btnRegister.setOnClickListener {
            registerUser()
        }
    }

    private fun setupSpecialtySpinner() {
        val specialties = TechnicianSpecialty.values().map { it.displayName }
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, specialties)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerSpecialty.adapter = adapter
    }

    private fun setupRoleRadioButtons() {
        binding.rgRole.setOnCheckedChangeListener { _, checkedId ->
            val isTechnician = checkedId == R.id.rb_technician
            binding.tvSpecialtyLabel.visibility = if (isTechnician) View.VISIBLE else View.GONE
            binding.spinnerSpecialty.visibility = if (isTechnician) View.VISIBLE else View.GONE
        }
    }

    private fun registerUser() {
        val name = binding.etName.text.toString().trim()
        val email = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString().trim()
        val phone = binding.etPhone.text.toString().trim()
        val isTechnician = binding.rbTechnician.isChecked
        val role = if (isTechnician) "tecnico" else "cliente"
        val termsAccepted = binding.cbTerms.isChecked

        if (name.isEmpty() || email.isEmpty() || password.isEmpty() || phone.isEmpty()) {
            Toast.makeText(this, "Por favor, completa todos los campos", Toast.LENGTH_SHORT).show()
            return
        }

        if (password.length < 6) {
            Toast.makeText(this, "La contraseña debe tener al menos 6 caracteres", Toast.LENGTH_SHORT).show()
            return
        }

        if (!termsAccepted) {
            Toast.makeText(this, "Debes aceptar los términos y condiciones", Toast.LENGTH_SHORT).show()
            return
        }

        // Si es técnico, obtener especialidad seleccionada
        if (isTechnician) {
            val selectedPosition = binding.spinnerSpecialty.selectedItemPosition
            selectedSpecialty = TechnicianSpecialty.values()[selectedPosition]
        }

        // Crear usuario en Firebase Auth
        firebaseAuth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val userId = firebaseAuth.currentUser!!.uid
                    // Guardar datos adicionales en Firestore
                    saveUserToFirestore(userId, name, email, phone, role, isTechnician)
                } else {
                    Toast.makeText(this, "Error en el registro: ${task.exception?.message}", Toast.LENGTH_LONG).show()
                }
            }
    }

    private fun saveUserToFirestore(
        userId: String,
        name: String,
        email: String,
        phone: String,
        role: String,
        isTechnician: Boolean
    ) {
        val user = hashMapOf(
            "name" to name,
            "email" to email,
            "phone" to phone,
            "role" to role,
            "photoUrl" to "",
            "rating" to 0.0,
            "location" to null
        )

        // Si es técnico, agregar especialidad
        if (isTechnician) {
            user["specialty"] = selectedSpecialty.name
            user["isAvailable"] = true
            user["reviewCount"] = 0
            user["completedJobs"] = 0
        }

        firestore.collection("users").document(userId)
            .set(user)
            .addOnSuccessListener {
                Toast.makeText(this, "Registro exitoso", Toast.LENGTH_SHORT).show()
                finish()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Error al guardar datos: ${e.message}", Toast.LENGTH_LONG).show()
            }
    }
}
