# Configuración de Firebase para ChambeaYA

## 📋 Paso 1: Registrar App en Firebase Console

1. Ve a [Firebase Console](https://console.firebase.google.com/)
2. Haz clic en "Agregar proyecto" o selecciona un proyecto existente
3. Haz clic en el ícono de Android para agregar una app Android

### Datos de Registro:

**Nombre del paquete de Android:**
```
com.example.chambeaya
```

**Sobrenombre de la app (opcional):**
```
ChambeaYA
```

**Certificado de firma SHA-1 (opcional por ahora):**
- Puedes dejarlo en blanco por ahora
- Lo necesitarás después para Google Sign-In (si lo usas)

Para obtener el SHA-1 (opcional):
```powershell
cd C:\Users\msi\AndroidStudioProjects\ChambeaYA
.\gradlew signingReport
```

---

## 📥 Paso 2: Descargar google-services.json

1. Después de registrar la app, Firebase generará el archivo `google-services.json`
2. Haz clic en **"Descargar google-services.json"**
3. Copia el archivo descargado a la carpeta:
```
C:\Users\msi\AndroidStudioProjects\ChambeaYA\app\
```

**Estructura correcta:**
```
ChambeaYA/
├── app/
│   ├── google-services.json  ← AQUÍ
│   ├── build.gradle.kts
│   └── src/
├── gradle/
└── build.gradle.kts
```

---

## 🔧 Paso 3: Agregar el SDK de Firebase

### A) Editar build.gradle.kts (nivel de proyecto)

Archivo: `C:\Users\msi\AndroidStudioProjects\ChambeaYA\build.gradle.kts`

```kotlin
// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    id("com.android.application") version "8.2.0" apply false
    id("org.jetbrains.kotlin.android") version "1.9.20" apply false
    
    // Agregar plugin de Google Services
    id("com.google.gms.google-services") version "4.4.0" apply false
}
```

### B) Editar build.gradle.kts (nivel de app)

Archivo: `C:\Users\msi\AndroidStudioProjects\ChambeaYA\app\build.gradle.kts`

```kotlin
plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    
    // Agregar plugin de Google Services
    id("com.google.gms.google-services")
}

android {
    namespace = "com.example.chambeaya"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.example.chambeaya"
        minSdk = 24
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    
    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    // Android Core
    implementation("androidx.core:core-ktx:1.12.0")
    implementation("androidx.appcompat:appcompat:1.6.1")
    implementation("com.google.android.material:material:1.11.0")
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")
    
    // Fragment
    implementation("androidx.fragment:fragment-ktx:1.6.2")
    
    // RecyclerView
    implementation("androidx.recyclerview:recyclerview:1.3.2")
    
    // ViewModel y LiveData
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.7.0")
    implementation("androidx.lifecycle:lifecycle-livedata-ktx:2.7.0")
    
    // Coroutines
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-play-services:1.7.3")
    
    // ===== FIREBASE =====
    // BOM (Bill of Materials) - maneja las versiones automáticamente
    implementation(platform("com.google.firebase:firebase-bom:32.7.0"))
    
    // Firebase Authentication
    implementation("com.google.firebase:firebase-auth-ktx")
    
    // Cloud Firestore
    implementation("com.google.firebase:firebase-firestore-ktx")
    
    // Cloud Storage
    implementation("com.google.firebase:firebase-storage-ktx")
    
    // Firebase Analytics (opcional pero recomendado)
    implementation("com.google.firebase:firebase-analytics-ktx")
    
    // ===== GOOGLE PLAY SERVICES =====
    // Google Maps
    implementation("com.google.android.gms:play-services-maps:18.2.0")
    
    // Location Services (GPS)
    implementation("com.google.android.gms:play-services-location:21.1.0")
    
    // ===== IMÁGENES =====
    // Glide para cargar imágenes desde URLs
    implementation("com.github.bumptech.glide:glide:4.16.0")
    annotationProcessor("com.github.bumptech.glide:compiler:4.16.0")
    
    // WorkManager (para tareas en background)
    implementation("androidx.work:work-runtime-ktx:2.9.0")
    
    // Testing
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.ext:junit:1.1.5")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.5.1")
}
```

### C) Sync Gradle

Después de editar los archivos, haz clic en **"Sync Now"** en Android Studio o ejecuta:

```powershell
cd C:\Users\msi\AndroidStudioProjects\ChambeaYA
.\gradlew build
```

---

## 🔥 Paso 4: Configurar Firebase en la Consola

### A) Habilitar Authentication

1. En Firebase Console, ve a **"Build" → "Authentication"**
2. Haz clic en **"Get Started"**
3. Ve a la pestaña **"Sign-in method"**
4. Habilita **"Email/Password"**:
   - Activa "Email/Password"
   - NO actives "Email link (passwordless sign-in)" por ahora
   - Guarda

### B) Crear Cloud Firestore Database

1. Ve a **"Build" → "Firestore Database"**
2. Haz clic en **"Create database"**
3. Selecciona modo:
   - **Desarrollo**: Modo de prueba (permite lectura/escritura por 30 días)
   - Haz clic en "Next"
4. Selecciona ubicación:
   - Elige **"us-east1"** o la más cercana a tu región
   - Haz clic en "Enable"

### C) Configurar Reglas de Firestore (Temporal para desarrollo)

Ve a la pestaña **"Rules"** y pega estas reglas temporales:

```javascript
rules_version = '2';

service cloud.firestore {
  match /databases/{database}/documents {
    // Permitir lectura/escritura solo a usuarios autenticados
    match /{document=**} {
      allow read, write: if request.auth != null;
    }
  }
}
```

**⚠️ IMPORTANTE**: Estas reglas son para desarrollo. En producción, debes restringirlas.

### D) Habilitar Cloud Storage

1. Ve a **"Build" → "Storage"**
2. Haz clic en **"Get Started"**
3. Acepta las reglas de seguridad por defecto
4. Selecciona la misma ubicación que Firestore
5. Haz clic en "Done"

### E) Configurar Reglas de Storage (Temporal)

Ve a la pestaña **"Rules"** y pega:

```javascript
rules_version = '2';

service firebase.storage {
  match /b/{bucket}/o {
    // Permitir subir imágenes solo a usuarios autenticados
    match /profile_images/{userId}/{allPaths=**} {
      allow read: if true;
      allow write: if request.auth != null && request.auth.uid == userId;
    }
  }
}
```

---

## 📱 Paso 5: Verificar la Integración

### A) Crear archivo de prueba

Crea un archivo temporal para probar Firebase:

**Archivo**: `app/src/main/java/com/example/chambeaya/TestFirebase.kt`

```kotlin
package com.example.chambeaya

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.firestore
import com.google.firebase.storage.storage

object TestFirebase {
    private const val TAG = "TestFirebase"
    
    fun testConnection() {
        // Test Firebase Auth
        val auth = FirebaseAuth.getInstance()
        Log.d(TAG, "Firebase Auth initialized: ${auth != null}")
        
        // Test Firestore
        val firestore = Firebase.firestore
        Log.d(TAG, "Firestore initialized: ${firestore != null}")
        
        // Test Storage
        val storage = Firebase.storage
        Log.d(TAG, "Storage initialized: ${storage != null}")
        
        Log.d(TAG, "✅ Firebase está correctamente configurado!")
    }
}
```

### B) Llamar la prueba desde MainActivity

Agrega esto en el `onCreate()` de MainActivity (temporal):

```kotlin
override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    
    // TEST: Verificar Firebase
    TestFirebase.testConnection()
    
    // ... resto del código
}
```

### C) Ejecutar y verificar Logcat

1. Ejecuta la app en un emulador o dispositivo
2. Abre **Logcat** en Android Studio
3. Busca el tag **"TestFirebase"**
4. Deberías ver:
```
D/TestFirebase: Firebase Auth initialized: true
D/TestFirebase: Firestore initialized: true
D/TestFirebase: Storage initialized: true
D/TestFirebase: ✅ Firebase está correctamente configurado!
```

---

## 🗺️ Paso 6: Configurar Google Maps (Semana 13)

### A) Obtener API Key

1. Ve a [Google Cloud Console](https://console.cloud.google.com/)
2. Selecciona tu proyecto de Firebase (o crea uno nuevo)
3. Ve a **"APIs & Services" → "Credentials"**
4. Haz clic en **"Create Credentials" → "API Key"**
5. Copia la API Key generada
6. Haz clic en **"Restrict Key"**:
   - Nombre: "Android Key ChambeaYA"
   - Application restrictions: **"Android apps"**
   - Agrega restricción:
     - Package name: `com.example.chambeaya`
     - SHA-1 fingerprint: (obtener con `.\gradlew signingReport`)
   - API restrictions: **"Maps SDK for Android"**
   - Guarda

### B) Habilitar APIs necesarias

En Google Cloud Console, ve a **"APIs & Services" → "Library"** y habilita:
- ✅ **Maps SDK for Android**
- ✅ **Places API** (opcional, para búsqueda de direcciones)
- ✅ **Geocoding API** (opcional, para convertir coordenadas a direcciones)

### C) Agregar API Key en AndroidManifest.xml

**Archivo**: `app/src/main/AndroidManifest.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:tools="http://schemas.android.com/tools">

    <!-- Permisos -->
    <uses-permission android:name="android.permission.INTERNET" />
    <uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />
    <uses-permission android:name="android.permission.ACCESS_FINE_LOCATION" />
    <uses-permission android:name="android.permission.ACCESS_COARSE_LOCATION" />
    <uses-permission android:name="android.permission.POST_NOTIFICATIONS" />
    <uses-permission android:name="android.permission.VIBRATE" />
    <uses-permission android:name="android.permission.FOREGROUND_SERVICE" />
    <uses-permission android:name="android.permission.FOREGROUND_SERVICE_DATA_SYNC" />
    
    <!-- Permisos para Android 13+ -->
    <uses-permission android:name="android.permission.READ_MEDIA_IMAGES" />

    <application
        android:allowBackup="true"
        android:dataExtractionRules="@xml/data_extraction_rules"
        android:fullBackupContent="@xml/backup_rules"
        android:icon="@mipmap/ic_launcher"
        android:label="@string/app_name"
        android:roundIcon="@mipmap/ic_launcher_round"
        android:supportsRtl="true"
        android:theme="@style/Theme.ChambeaYA"
        tools:targetApi="31">
        
        <!-- Google Maps API Key -->
        <meta-data
            android:name="com.google.android.geo.API_KEY"
            android:value="TU_API_KEY_AQUI" />
        
        <!-- Activities -->
        <activity
            android:name=".MainActivity"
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
        
        <!-- Servicio en background -->
        <service
            android:name=".services.NotificationService"
            android:enabled="true"
            android:exported="false"
            android:foregroundServiceType="dataSync" />
        
    </application>

</manifest>
```

**⚠️ Reemplaza `TU_API_KEY_AQUI` con tu API Key real de Google Maps**

---

## ✅ Checklist de Verificación

Marca cada item cuando lo completes:

- [ ] Proyecto creado en Firebase Console
- [ ] App Android registrada con package name: `com.example.chambeaya`
- [ ] Archivo `google-services.json` descargado y colocado en `app/`
- [ ] Plugin de Google Services agregado en `build.gradle.kts` (nivel proyecto)
- [ ] Plugin aplicado en `build.gradle.kts` (nivel app)
- [ ] Dependencias de Firebase agregadas
- [ ] Gradle sincronizado correctamente (sin errores)
- [ ] Firebase Authentication habilitado (Email/Password)
- [ ] Cloud Firestore creado con reglas configuradas
- [ ] Cloud Storage habilitado con reglas configuradas
- [ ] Google Maps API Key obtenida
- [ ] Maps SDK for Android habilitado en Google Cloud
- [ ] API Key agregada en AndroidManifest.xml
- [ ] Permisos agregados en AndroidManifest.xml
- [ ] Activities declaradas en AndroidManifest.xml
- [ ] Test de conexión ejecutado correctamente

---

## 🐛 Solución de Problemas Comunes

### Error: "google-services.json is missing"

**Solución:**
- Verifica que el archivo esté en `app/google-services.json` (NO en `app/src/`)
- Verifica que el package name en el archivo coincida con `com.example.chambeaya`

### Error: "Failed to resolve: com.google.firebase:firebase-*"

**Solución:**
```powershell
# Limpiar cache de Gradle
cd C:\Users\msi\AndroidStudioProjects\ChambeaYA
.\gradlew clean
.\gradlew --refresh-dependencies
```

### Error: "Default FirebaseApp is not initialized"

**Solución:**
- Verifica que `google-services.json` esté en la ubicación correcta
- Verifica que el plugin `com.google.gms.google-services` esté aplicado
- Sync Gradle y reconstruye el proyecto

### Error: "API key not found. Check that <meta-data> tag is in AndroidManifest.xml"

**Solución:**
- Verifica que la API Key esté en AndroidManifest.xml dentro de `<application>`
- Verifica que no tenga espacios extra
- Reconstruye el proyecto

### Error de permisos en Firestore: "Missing or insufficient permissions"

**Solución:**
- Verifica que el usuario esté autenticado antes de hacer queries
- Revisa las reglas de Firestore en Firebase Console
- Para desarrollo, usa las reglas permisivas mostradas arriba

---

## 📚 Siguientes Pasos

Una vez completada la configuración:

1. **Semana 12**: Implementa el registro y login con Firebase Auth
2. **Semana 13**: Implementa Google Maps y Cloud Storage
3. **Semana 14**: Implementa Firestore con listeners en tiempo real

Revisa la **DOCUMENTACION_COMPLETA.md** para el código de implementación de cada semana.

---

## 🔗 Enlaces Útiles

- [Firebase Console](https://console.firebase.google.com/)
- [Google Cloud Console](https://console.cloud.google.com/)
- [Firebase Android Setup](https://firebase.google.com/docs/android/setup)
- [Firebase Authentication](https://firebase.google.com/docs/auth/android/start)
- [Cloud Firestore](https://firebase.google.com/docs/firestore/quickstart)
- [Cloud Storage](https://firebase.google.com/docs/storage/android/start)
- [Google Maps Android](https://developers.google.com/maps/documentation/android-sdk/start)

---

**¡Listo! Con esto tienes Firebase y Google Maps completamente configurados para ChambeaYA.** 🚀
