# Plan de Desarrollo ChambeaYA

## Descripción del Proyecto
ChambeaYA es una aplicación móvil que conecta clientes con técnicos especializados para servicios a domicilio.

## Cronograma de Implementación

### Semana 2: Base del Proyecto
- ✓ Crear proyecto
- ✓ MainActivity con ciclo de vida
- ✓ LoginActivity
- ✓ Modelos de datos

### Semana 3: Formularios
- RegisterActivity con ConstraintLayout
- Controles: EditText, Button, CheckBox, RadioButton

### Semana 4: Navegación
- Intent explícitos
- ListView de técnicos
- Manejo de eventos clic

### Semana 5: Fragments
- Arquitectura con Fragments
- Toast y SnackBar

### Semana 6: RecyclerView
- RecyclerView con CardView
- Material Design

### Semana 9: GPS y Hardware
- Ubicación GPS
- Sonidos y notificaciones

### Semana 10: Background Services
- Servicios en segundo plano
- WorkManager

### Semana 11: Menú
- Options Menu

### Semana 12: Firebase Auth
- Autenticación
- Gestión de usuarios

### Semana 13: Maps + Storage
- Google Maps
- Cloud Storage (imágenes)

### Semana 14: Firestore
- Base de datos en tiempo real
- Sincronización de datos

## Colecciones Firestore

```
users/
  {userId}/
    - name: String
    - email: String
    - role: String (cliente/tecnico)
    - phone: String
    - photoUrl: String
    - rating: Double
    - location: GeoPoint
    
service_requests/
  {requestId}/
    - clientId: String
    - technicianId: String?
    - category: String
    - description: String
    - location: GeoPoint
    - address: String
    - status: String (pending/accepted/completed/cancelled)
    - createdAt: Timestamp
    - completedAt: Timestamp?
    
reviews/
  {reviewId}/
    - requestId: String
    - technicianId: String
    - clientId: String
    - rating: Int
    - comment: String
    - createdAt: Timestamp
```
