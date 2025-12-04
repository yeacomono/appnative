package com.example.chambeaya.activities

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.chambeaya.databinding.ActivitySubmitReviewBinding
import com.example.chambeaya.models.Review
import com.example.chambeaya.models.ServiceRequest
import com.example.chambeaya.repositories.FirebaseRepository
import kotlinx.coroutines.launch

/**
 * Activity para que los clientes dejen reseñas con calificación y fotos
 */
class SubmitReviewActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySubmitReviewBinding
    private val repository = FirebaseRepository()
    private lateinit var serviceRequest: ServiceRequest
    private val selectedPhotos = mutableListOf<Uri>()

    // Launcher para seleccionar fotos
    private val pickImagesLauncher = registerForActivityResult(
        ActivityResultContracts.GetMultipleContents()
    ) { uris ->
        if (uris.isNotEmpty()) {
            selectedPhotos.addAll(uris)
            updatePhotosCount()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySubmitReviewBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Obtener ServiceRequest del intent
        serviceRequest = intent.getParcelableExtra("SERVICE_REQUEST") ?: run {
            Toast.makeText(this, "Error al cargar datos", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        setupUI()
        setupListeners()
    }

    private fun setupUI() {
        binding.tvTechnicianInfo.text = "Técnico: ${serviceRequest.technicianName}\nServicio: ${serviceRequest.specialty.displayName}"
        binding.tvRatingValue.text = "5.0"
    }

    private fun setupListeners() {
        // Listener para cambios en el RatingBar
        binding.ratingBar.setOnRatingBarChangeListener { _, rating, _ ->
            binding.tvRatingValue.text = String.format("%.1f", rating)
        }

        // Botón para agregar fotos
        binding.btnAddPhotos.setOnClickListener {
            if (selectedPhotos.size < 5) {
                pickImagesLauncher.launch("image/*")
            } else {
                Toast.makeText(this, "Máximo 5 fotos", Toast.LENGTH_SHORT).show()
            }
        }

        // Botón para enviar reseña
        binding.btnSubmit.setOnClickListener {
            submitReview()
        }
    }

    private fun updatePhotosCount() {
        binding.btnAddPhotos.text = "📷 Fotos (${selectedPhotos.size}/5)"
    }

    private fun submitReview() {
        val rating = binding.ratingBar.rating.toDouble()
        val comment = binding.etComment.text.toString().trim()

        if (rating == 0.0) {
            Toast.makeText(this, "Por favor selecciona una calificación", Toast.LENGTH_SHORT).show()
            return
        }

        if (comment.isEmpty()) {
            Toast.makeText(this, "Por favor escribe un comentario", Toast.LENGTH_SHORT).show()
            return
        }

        binding.btnSubmit.isEnabled = false
        binding.btnSubmit.text = "Enviando..."

        lifecycleScope.launch {
            try {
                // Subir fotos primero si hay
                val photoUrls = if (selectedPhotos.isNotEmpty()) {
                    uploadPhotos()
                } else {
                    emptyList()
                }

                // Crear objeto Review
                val clientData = repository.getUserData(repository.getCurrentUserId()!!).getOrNull()
                val review = Review(
                    reviewId = "", // Firebase generará el ID
                    technicianUid = serviceRequest.technicianUid,
                    technicianName = serviceRequest.technicianName,
                    clientUid = serviceRequest.clientUid,
                    clientName = serviceRequest.clientName,
                    clientProfileImageUrl = clientData?.profileImageUrl ?: "",
                    serviceRequestId = serviceRequest.requestId,
                    rating = rating,
                    comment = comment,
                    photoUrls = photoUrls,
                    createdAt = System.currentTimeMillis()
                )

                // Guardar reseña
                val result = repository.createReview(review)

                result.onSuccess {
                    Toast.makeText(this@SubmitReviewActivity, "✅ Reseña enviada exitosamente", Toast.LENGTH_LONG).show()
                    finish()
                }

                result.onFailure { exception ->
                    Toast.makeText(this@SubmitReviewActivity, "Error: ${exception.message}", Toast.LENGTH_LONG).show()
                    binding.btnSubmit.isEnabled = true
                    binding.btnSubmit.text = "Enviar Reseña"
                }
            } catch (e: Exception) {
                Toast.makeText(this@SubmitReviewActivity, "Error: ${e.message}", Toast.LENGTH_LONG).show()
                binding.btnSubmit.isEnabled = true
                binding.btnSubmit.text = "Enviar Reseña"
            }
        }
    }

    private suspend fun uploadPhotos(): List<String> {
        val uploadedUrls = mutableListOf<String>()
        val userId = repository.getCurrentUserId() ?: return emptyList()

        for ((index, photoUri) in selectedPhotos.withIndex()) {
            try {
                val fileName = "review_${System.currentTimeMillis()}_$index.jpg"
                val result = repository.uploadReviewPhoto(photoUri, userId, fileName)
                result.onSuccess { url ->
                    uploadedUrls.add(url)
                }
            } catch (e: Exception) {
                // Continuar con las demás fotos si una falla
                continue
            }
        }

        return uploadedUrls
    }
}
