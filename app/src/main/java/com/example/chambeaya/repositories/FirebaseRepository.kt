package com.example.chambeaya.repositories

import android.net.Uri
import android.util.Log
import com.example.chambeaya.models.*
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

/**
 * SEMANA 12-14: Firebase Authentication, Realtime Database, Cloud Storage
 * Repository centralizado para todas las operaciones de Firebase
 */
class FirebaseRepository {
    
    private val auth = FirebaseAuth.getInstance()
    private val database = FirebaseDatabase.getInstance()
    private val storage = FirebaseStorage.getInstance()
    
    companion object {
        private const val TAG = "FirebaseRepository"
        private const val USERS_PATH = "users"
        private const val TECHNICIANS_PATH = "technicians"
        private const val REQUESTS_PATH = "service_requests"
    }
    
    // ==================== AUTHENTICATION ====================
    
    /**
     * SEMANA 12: Registro de usuario con Firebase Authentication
     */
    suspend fun registerUser(email: String, password: String, name: String, role: UserRole, phone: String = ""): Result<User> {
        return try {
            Log.d(TAG, "Iniciando registro de usuario: $email")
            
            val authResult = auth.createUserWithEmailAndPassword(email, password).await()
            val uid = authResult.user?.uid ?: throw Exception("UID nulo después de crear usuario")
            
            Log.d(TAG, "Usuario creado en Auth con UID: $uid")
            
            val user = User(
                uid = uid,
                email = email,
                name = name,
                phone = phone,
                role = role
            )
            
            // Guardar en Realtime Database
            try {
                database.getReference(USERS_PATH).child(uid).setValue(user).await()
                Log.d(TAG, "Usuario guardado en Realtime Database")
            } catch (dbError: Exception) {
                Log.e(TAG, "Error al guardar en Realtime Database, pero usuario creado en Auth", dbError)
                // Continuar aunque falle la DB - el usuario está creado en Auth
            }
            
            Log.d(TAG, "Usuario registrado exitosamente: $email con rol $role")
            Result.success(user)
        } catch (e: Exception) {
            Log.e(TAG, "Error al registrar usuario: ${e.message}", e)
            Result.failure(Exception("Error al crear cuenta: ${e.localizedMessage ?: e.message}"))
        }
    }
    
    /**
     * SEMANA 12: Login con Firebase Authentication
     */
    suspend fun loginUser(email: String, password: String): Result<User> {
        return try {
            Log.d(TAG, "Iniciando login: $email")
            
            val authResult = auth.signInWithEmailAndPassword(email, password).await()
            val uid = authResult.user?.uid ?: throw Exception("UID nulo después de login")
            
            Log.d(TAG, "Login exitoso en Auth con UID: $uid")
            
            // Intentar obtener datos del usuario desde Realtime Database
            try {
                val snapshot = database.getReference(USERS_PATH).child(uid).get().await()
                val user = snapshot.getValue(User::class.java)
                
                if (user != null) {
                    Log.d(TAG, "Datos de usuario obtenidos de Realtime Database")
                    return Result.success(user)
                } else {
                    Log.w(TAG, "Usuario no encontrado en Realtime Database, creando usuario básico")
                    // Si no existe en DB, crear usuario básico con datos de Auth
                    val basicUser = User(
                        uid = uid,
                        email = email,
                        name = email.substringBefore("@"),
                        role = UserRole.CLIENT
                    )
                    return Result.success(basicUser)
                }
            } catch (dbError: Exception) {
                Log.e(TAG, "Error al obtener datos de Realtime Database, usando datos básicos", dbError)
                // Si falla la DB, crear usuario básico
                val basicUser = User(
                    uid = uid,
                    email = email,
                    name = email.substringBefore("@"),
                    role = UserRole.CLIENT
                )
                return Result.success(basicUser)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error en login: ${e.message}", e)
            Result.failure(Exception("Error al iniciar sesión: ${e.localizedMessage ?: e.message}"))
        }
    }
    
    /**
     * SEMANA 11: Cerrar sesión (se usa desde Options Menu)
     */
    fun logoutUser() {
        auth.signOut()
        Log.d(TAG, "Usuario cerró sesión")
    }
    
    fun getCurrentUserId(): String? = auth.currentUser?.uid
    
    fun getCurrentUser() = auth.currentUser
    
    // ==================== TECHNICIANS ====================
    
    /**
     * SEMANA 14: Obtener lista de técnicos en TIEMPO REAL con Firebase Realtime Database
     */
    fun getTechniciansRealtime(): Flow<List<Technician>> = callbackFlow {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val technicians = mutableListOf<Technician>()
                for (child in snapshot.children) {
                    child.getValue(Technician::class.java)?.let { technicians.add(it) }
                }
                trySend(technicians)
                Log.d(TAG, "Técnicos actualizados en tiempo real: ${technicians.size}")
            }
            
            override fun onCancelled(error: DatabaseError) {
                Log.e(TAG, "Error al escuchar técnicos", error.toException())
                close(error.toException())
            }
        }
        
        val ref = database.getReference(TECHNICIANS_PATH)
        ref.addValueEventListener(listener)
        
        awaitClose { ref.removeEventListener(listener) }
    }
    
    /**
     * SEMANA 12: Crear perfil de técnico en Firebase
     */
    suspend fun createTechnicianProfile(technician: Technician): Result<Unit> {
        return try {
            database.getReference(TECHNICIANS_PATH)
                .child(technician.uid)
                .setValue(technician)
                .await()
            Log.d(TAG, "Perfil de técnico creado: ${technician.name}")
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Error al crear perfil de técnico", e)
            Result.failure(e)
        }
    }
    
    /**
     * SEMANA 14: Actualizar disponibilidad del técnico en tiempo real
     */
    suspend fun updateTechnicianAvailability(technicianUid: String, isAvailable: Boolean): Result<Unit> {
        return try {
            database.getReference(TECHNICIANS_PATH)
                .child(technicianUid)
                .child("available")
                .setValue(isAvailable)
                .await()
            Log.d(TAG, "Disponibilidad actualizada: $isAvailable")
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Error al actualizar disponibilidad", e)
            Result.failure(e)
        }
    }
    
    /**
     * Obtener técnico por UID
     */
    suspend fun getTechnicianByUid(uid: String): Result<Technician> {
        return try {
            val snapshot = database.getReference(TECHNICIANS_PATH).child(uid).get().await()
            val technician = snapshot.getValue(Technician::class.java) 
                ?: throw Exception("Técnico no encontrado")
            Result.success(technician)
        } catch (e: Exception) {
            Log.e(TAG, "Error al obtener técnico", e)
            Result.failure(e)
        }
    }
    
    // ==================== SERVICE REQUESTS ====================
    
    /**
     * SEMANA 12: Crear solicitud de servicio
     */
    suspend fun createServiceRequest(request: ServiceRequest): Result<String> {
        return try {
            val ref = database.getReference(REQUESTS_PATH).push()
            val requestId = ref.key ?: throw Exception("Error al generar ID")
            
            val requestWithId = request.copy(requestId = requestId)
            ref.setValue(requestWithId).await()
            
            Log.d(TAG, "Solicitud creada: $requestId")
            Result.success(requestId)
        } catch (e: Exception) {
            Log.e(TAG, "Error al crear solicitud", e)
            Result.failure(e)
        }
    }
    
    /**
     * SEMANA 14: Escuchar solicitudes del cliente en TIEMPO REAL
     */
    fun getClientRequestsRealtime(clientUid: String): Flow<List<ServiceRequest>> = callbackFlow {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val requests = mutableListOf<ServiceRequest>()
                for (child in snapshot.children) {
                    child.getValue(ServiceRequest::class.java)?.let {
                        if (it.clientUid == clientUid) requests.add(it)
                    }
                }
                trySend(requests)
                Log.d(TAG, "Solicitudes del cliente actualizadas: ${requests.size}")
            }
            
            override fun onCancelled(error: DatabaseError) {
                close(error.toException())
            }
        }
        
        database.getReference(REQUESTS_PATH).addValueEventListener(listener)
        awaitClose { database.getReference(REQUESTS_PATH).removeEventListener(listener) }
    }
    
    /**
     * SEMANA 14: Escuchar solicitudes del técnico en TIEMPO REAL
     */
    fun getTechnicianRequestsRealtime(technicianUid: String): Flow<List<ServiceRequest>> = callbackFlow {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val requests = mutableListOf<ServiceRequest>()
                for (child in snapshot.children) {
                    child.getValue(ServiceRequest::class.java)?.let {
                        if (it.technicianUid == technicianUid) requests.add(it)
                    }
                }
                trySend(requests)
                Log.d(TAG, "Solicitudes del técnico actualizadas: ${requests.size}")
            }
            
            override fun onCancelled(error: DatabaseError) {
                close(error.toException())
            }
        }
        
        database.getReference(REQUESTS_PATH).addValueEventListener(listener)
        awaitClose { database.getReference(REQUESTS_PATH).removeEventListener(listener) }
    }
    
    /**
     * SEMANA 14: Actualizar estado de solicitud en tiempo real
     */
    suspend fun updateRequestStatus(requestId: String, status: RequestStatus): Result<Unit> {
        return try {
            database.getReference(REQUESTS_PATH)
                .child(requestId)
                .child("status")
                .setValue(status.name)
                .await()
            Log.d(TAG, "Estado de solicitud actualizado: $status")
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Error al actualizar estado", e)
            Result.failure(e)
        }
    }
    
    // ==================== CLOUD STORAGE ====================
    
    /**
     * SEMANA 13: Subir imagen de perfil a Firebase Cloud Storage
     */
    suspend fun uploadProfileImage(uri: Uri, userUid: String): Result<String> {
        return try {
            val storageRef = storage.reference.child("profile_images/$userUid.jpg")
            storageRef.putFile(uri).await()
            val downloadUrl = storageRef.downloadUrl.await().toString()
            
            // Actualizar URL en Realtime Database
            database.getReference(USERS_PATH)
                .child(userUid)
                .child("profileImageUrl")
                .setValue(downloadUrl)
                .await()
            
            Log.d(TAG, "Imagen de perfil subida: $downloadUrl")
            Result.success(downloadUrl)
        } catch (e: Exception) {
            Log.e(TAG, "Error al subir imagen", e)
            Result.failure(e)
        }
    }
    
    /**
     * SEMANA 13: Subir imagen de técnico
     */
    suspend fun uploadTechnicianImage(uri: Uri, technicianUid: String): Result<String> {
        return try {
            val storageRef = storage.reference.child("technician_images/$technicianUid.jpg")
            storageRef.putFile(uri).await()
            val downloadUrl = storageRef.downloadUrl.await().toString()
            
            database.getReference(TECHNICIANS_PATH)
                .child(technicianUid)
                .child("profileImageUrl")
                .setValue(downloadUrl)
                .await()
            
            Log.d(TAG, "Imagen de técnico subida: $downloadUrl")
            Result.success(downloadUrl)
        } catch (e: Exception) {
            Log.e(TAG, "Error al subir imagen de técnico", e)
            Result.failure(e)
        }
    }
    
    /**
     * Obtener datos del usuario actual
     */
    suspend fun getUserData(uid: String): Result<User> {
        return try {
            val snapshot = database.getReference(USERS_PATH).child(uid).get().await()
            val user = snapshot.getValue(User::class.java)
                ?: throw Exception("Usuario no encontrado")
            Result.success(user)
        } catch (e: Exception) {
            Log.e(TAG, "Error al obtener usuario", e)
            Result.failure(e)
        }
    }

    // ==================== REVIEWS ====================

    /**
     * Crear una nueva reseña
     */
    suspend fun createReview(review: Review): Result<String> {
        return try {
            val reviewsRef = database.getReference("reviews")
            val newReviewRef = reviewsRef.push()
            val reviewId = newReviewRef.key ?: throw Exception("Error al generar ID")

            val reviewWithId = review.copy(reviewId = reviewId)
            newReviewRef.setValue(reviewWithId).await()

            // Actualizar rating del técnico
            updateTechnicianRating(review.technicianUid)

            Log.d(TAG, "Reseña creada: $reviewId")
            Result.success(reviewId)
        } catch (e: Exception) {
            Log.e(TAG, "Error al crear reseña", e)
            Result.failure(e)
        }
    }

    /**
     * Obtener reseñas de un técnico
     */
    suspend fun getTechnicianReviews(technicianUid: String): Result<List<Review>> {
        return try {
            val snapshot = database.getReference("reviews")
                .orderByChild("technicianUid")
                .equalTo(technicianUid)
                .get()
                .await()

            val reviews = mutableListOf<Review>()
            snapshot.children.forEach { child ->
                child.getValue(Review::class.java)?.let { reviews.add(it) }
            }

            // Ordenar por más recientes
            reviews.sortByDescending { it.createdAt }

            Result.success(reviews)
        } catch (e: Exception) {
            Log.e(TAG, "Error al obtener reseñas", e)
            Result.failure(e)
        }
    }

    /**
     * Actualizar el rating promedio de un técnico
     */
    private suspend fun updateTechnicianRating(technicianUid: String) {
        try {
            val reviewsResult = getTechnicianReviews(technicianUid)
            reviewsResult.onSuccess { reviews ->
                if (reviews.isNotEmpty()) {
                    val avgRating = reviews.map { it.rating }.average()
                    val reviewCount = reviews.size

                    database.getReference(TECHNICIANS_PATH).child(technicianUid)
                        .updateChildren(
                            mapOf(
                                "rating" to avgRating,
                                "reviewCount" to reviewCount
                            )
                        ).await()
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error al actualizar rating del técnico", e)
        }
    }

    /**
     * Subir foto de reseña a Storage
     */
    suspend fun uploadReviewPhoto(photoUri: Uri, userId: String, fileName: String): Result<String> {
        return try {
            val storageRef = storage.reference
                .child("reviews")
                .child(userId)
                .child(fileName)

            storageRef.putFile(photoUri).await()
            val downloadUrl = storageRef.downloadUrl.await()

            Result.success(downloadUrl.toString())
        } catch (e: Exception) {
            Log.e(TAG, "Error al subir foto de reseña", e)
            Result.failure(e)
        }
    }
}
