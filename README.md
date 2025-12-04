# ChambeaYA - App Android en Kotlin

Una aplicación móvil que conecta clientes con técnicos especializados para servicios a domicilio.

## 🚀 Inicio Rápido

### Prerequisitos
- Android Studio Hedgehog (2023.1.1) o superior
- JDK 17
- Cuenta de Firebase (gratuita)
- ✅ **No requiere API keys de mapas** (usa OSMDroid)

### Configuración Inicial

1. **Clonar o abrir el proyecto en Android Studio**

2. **Configurar Firebase** (Semana 12)
   - Ve a [Firebase Console](https://console.firebase.google.com/)
   - Crea un nuevo proyecto "ChambeaYA"
   - Agrega una app Android con el package name: `com.example.chambeaya`
   - Descarga `google-services.json` y colócalo en `app/`
   - Habilita Authentication (Email/Password)
   - Crea base de datos Firestore
   - Habilita Cloud Storage
   - **Ver instrucciones detalladas en:** [FIREBASE_SETUP.md](FIREBASE_SETUP.md)

3. **Mapas** (Semana 13) ⭐ LISTO
   - Este proyecto usa **OSMDroid** (OpenStreetMap)
   - ✅ **100% gratuito** - Sin límites
   - ✅ **Sin registro** - No requiere API keys ni tokens
   - ✅ **Funciona inmediatamente** - Sin configuración adicional
   - **Ver información completa en:** [OSMDROID_INFO.md](OSMDROID_INFO.md)

4. **Sync Gradle y ejecutar**
   - El proyecto está listo para compilar sin configuración adicional

## 📁 Estructura del Proyecto

```
app/src/main/java/com/example/chambeaya/
├── activities/          # Activities (Login, Register, Map, etc.)
├── fragments/           # Fragments (Home, Profile, Requests)
├── adapters/            # RecyclerView Adapters
├── models/              # Modelos de datos
├── services/            # Servicios en background
├── repositories/        # Acceso a Firebase
└── MainActivity.kt      # Activity principal

app/src/main/res/
├── layout/              # Archivos XML de layouts
├── menu/                # Menús (options menu, bottom nav)
├── values/              # Colors, strings, themes
└── drawable/            # Imágenes e iconos
```

## 📅 Plan de Implementación por Semanas

Revisa el archivo `DOCUMENTACION_COMPLETA.md` para ver el plan detallado de cada semana.

### Orden de Implementación Recomendado

1. **Semana 2**: Base del proyecto y modelos ✅ (Ya creados)
2. **Semana 3**: Copiar layouts de ejemplo de `LAYOUTS_EJEMPLO/` a `res/layout/`
3. **Semana 4**: Descomentar código de navegación en Activities
4. **Semana 5**: Descomentar código de Fragments
5. **Semana 6**: Descomentar código de RecyclerView y Adapters
6. **Semanas 9-14**: Seguir instrucciones en comentarios TODO de cada archivo

## 🗂️ Archivos Creados

### Modelos (Semana 2)
- ✅ `models/User.kt` - Modelo de usuario
- ✅ `models/Technician.kt` - Modelo de técnico
- ✅ `models/ServiceRequest.kt` - Modelo de solicitud

### Activities (Semanas 2-4)
- ✅ `MainActivity.kt` - Activity principal con navegación por Fragments
- ✅ `activities/LoginActivity.kt` - Pantalla de login
- ✅ `activities/RegisterActivity.kt` - Pantalla de registro
- ✅ `activities/RequestServiceActivity.kt` - Crear solicitud (con GPS)
- ✅ `activities/MapActivity.kt` - Mostrar mapa de Google

### Fragments (Semana 5)
- ✅ `fragments/HomeFragment.kt` - Lista de técnicos con RecyclerView

### Adapters (Semana 6)
- ✅ `adapters/TechnicianAdapter.kt` - Adapter para RecyclerView

### Servicios (Semanas 9-10)
- ✅ `services/LocationHelper.kt` - Obtener ubicación GPS
- ✅ `services/NotificationService.kt` - Servicio en background

### Repositories (Semanas 12-14)
- ✅ `repositories/FirebaseRepository.kt` - Operaciones con Firebase

### Layouts de Ejemplo
- ✅ `LAYOUTS_EJEMPLO/activity_main.xml`
- ✅ `LAYOUTS_EJEMPLO/activity_login.xml`
- ✅ `LAYOUTS_EJEMPLO/activity_register.xml`
- ✅ `LAYOUTS_EJEMPLO/fragment_home.xml`
- ✅ `LAYOUTS_EJEMPLO/item_technician.xml`
- ✅ `LAYOUTS_EJEMPLO/menu_main.xml`
- ✅ `LAYOUTS_EJEMPLO/bottom_nav_menu.xml`

## 🔧 Cómo Usar los Archivos Creados

### Paso 1: Copiar Layouts (Semana 3)

Copia los archivos de `LAYOUTS_EJEMPLO/` a las carpetas correspondientes:

```
LAYOUTS_EJEMPLO/activity_main.xml       → app/src/main/res/layout/
LAYOUTS_EJEMPLO/activity_login.xml      → app/src/main/res/layout/
LAYOUTS_EJEMPLO/activity_register.xml   → app/src/main/res/layout/
LAYOUTS_EJEMPLO/fragment_home.xml       → app/src/main/res/layout/
LAYOUTS_EJEMPLO/item_technician.xml     → app/src/main/res/layout/
LAYOUTS_EJEMPLO/menu_main.xml           → app/src/main/res/menu/
LAYOUTS_EJEMPLO/bottom_nav_menu.xml     → app/src/main/res/menu/
```

### Paso 2: Descomentar Código

Busca los comentarios `TODO Semana X: Descomentar` en cada archivo y ve descomentando según la semana que estés implementando.

**Ejemplo en LoginActivity.kt:**
```kotlin
// TODO Semana 3: Descomentar cuando se cree el layout
// setContentView(R.layout.activity_login)

// Cuando llegues a la Semana 3, descomenta:
setContentView(R.layout.activity_login)
```

### Paso 3: Configurar AndroidManifest.xml

Agrega las Activities y permisos necesarios:

```xml
<manifest>
    <!-- Permisos -->
    <uses-permission android:name="android.permission.INTERNET" />
    <uses-permission android:name="android.permission.ACCESS_FINE_LOCATION" />
    <uses-permission android:name="android.permission.ACCESS_COARSE_LOCATION" />
    
    <application>
        <!-- Activities -->
        <activity android:name=".MainActivity"
            android:exported="true">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>
        
        <activity android:name=".activities.LoginActivity" />
        <activity android:name=".activities.RegisterActivity" />
        <activity android:name=".activities.RequestServiceActivity" />
        <activity android:name=".activities.MapActivity" />
        
        <!-- Servicio en background (Semana 10) -->
        <service android:name=".services.NotificationService"
            android:foregroundServiceType="dataSync" />
    </application>
</manifest>
```

**Nota:** OSMDroid no requiere meta-data ni API keys en el manifest.

### Paso 4: Agregar Dependencias (build.gradle.kts)

Agrega las dependencias según la semana:

```kotlin
dependencies {
    // Core (Semana 2)
    implementation("androidx.core:core-ktx:1.12.0")
    implementation("androidx.appcompat:appcompat:1.6.1")
    implementation("com.google.android.material:material:1.11.0")
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")
    
    // RecyclerView (Semana 6)
    implementation("androidx.recyclerview:recyclerview:1.3.2")
    
    // Coroutines (Semana 10)
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")
    
    // Firebase (Semana 12)
    implementation(platform("com.google.firebase:firebase-bom:32.7.0"))
    implementation("com.google.firebase:firebase-auth-ktx")
    implementation("com.google.firebase:firebase-firestore-ktx")
    implementation("com.google.firebase:firebase-storage-ktx")

    // OSMDroid Maps (Semana 13) - OpenStreetMap, 100% gratis
    implementation("org.osmdroid:osmdroid-android:6.1.18")
    implementation("androidx.preference:preference-ktx:1.2.1")

    // Glide para imágenes (Semana 13)
    implementation("com.github.bumptech.glide:glide:4.16.0")
}
```

## 📱 Testing

### Datos de Prueba

Para probar el login en Semanas 4-5 (antes de Firebase):
- Email: `test@test.com`
- Contraseña: `123456`

### Técnicos de Prueba

El código ya incluye 3 técnicos de prueba en `HomeFragment.kt`:
1. Juan Pérez - Electricista - ⭐4.5
2. María García - Gasfitero - ⭐4.8
3. Carlos López - Técnico de PC - ⭐4.3

## 🐛 Solución de Problemas

### Error: "Unresolved reference: R"
- Sync Gradle
- Clean Project → Rebuild Project
- Verifica que los layouts estén en `res/layout/`

### Error: "FirebaseApp not initialized"
- Verifica que `google-services.json` esté en `app/`
- Sync Gradle
- Verifica que el plugin esté en build.gradle.kts:
  ```kotlin
  plugins {
      id("com.google.gms.google-services")
  }
  ```

### Error: "Permission denied" (GPS)
- Verifica permisos en AndroidManifest.xml
- Solicita permisos en runtime
- El app usa LocationManager nativo (no requiere Google Play Services)

### Error: "El mapa no se muestra"
- OSMDroid no requiere API keys
- Verifica que tienes conexión a internet la primera vez
- Los tiles se cachean automáticamente para uso offline
- **Ver:** [OSMDROID_INFO.md](OSMDROID_INFO.md) para más información

### Compilación exitosa
- ✅ El proyecto compila sin necesidad de tokens o API keys
- ✅ Solo necesitas configurar Firebase para autenticación
- ✅ Los mapas funcionan inmediatamente

## 📚 Recursos Adicionales

- **Documentación Completa**: Ver `DOCUMENTACION_COMPLETA.md`
- **Plan Semanal**: Ver `PLAN_CHAMBEAYA.md`
- **Android Developers**: https://developer.android.com/
- **Firebase**: https://firebase.google.com/docs/android/setup
- **Material Design**: https://m3.material.io/

## 🤝 Contribuciones

Este es un proyecto educativo. Si encuentras errores o tienes sugerencias:
1. Revisa la documentación completa
2. Verifica que seguiste todos los pasos de configuración
3. Consulta con tu profesor

## 📄 Licencia

Proyecto educativo para el curso de Desarrollo de Aplicaciones Móviles.

---

**¡Buena suerte con tu proyecto ChambeaYA! 🚀**

Recuerda seguir el plan semana por semana y no saltar pasos. Cada semana construye sobre la anterior.
