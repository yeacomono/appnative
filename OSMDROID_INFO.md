# 🗺️ OSMDroid - OpenStreetMap para Android

Este proyecto usa **OSMDroid** (OpenStreetMap para Android) en lugar de Google Maps o Mapbox.

## ✅ Ventajas

- **100% Gratuito** - Sin límites de uso
- **Sin Registro** - No requiere cuenta, API keys, ni tokens
- **Sin Tarjeta de Crédito** - Completamente gratis
- **Open Source** - Código abierto basado en OpenStreetMap
- **Offline Maps** - Soporte para mapas sin conexión
- **Ligero** - Menos dependencias que Google Play Services

## 📋 Características Implementadas

### En TechnicianDetailActivity
```kotlin
// Mapa con marcador de ubicación del técnico
- Zoom y controles multi-touch
- Marcador con nombre y especialidad
- Auto-centrado en la ubicación
```

### Configuración Automática
- ✅ Dependencias configuradas en `build.gradle.kts`
- ✅ Permisos configurados en `AndroidManifest.xml`
- ✅ Layouts actualizados
- ✅ LocationManager nativo (sin Google Play Services)

## 🎯 Uso en la App

El mapa se muestra automáticamente en:
- **Detalle del Técnico** - Muestra dónde está ubicado el técnico

### Controles del Mapa:
- 🔍 **Zoom**: Pellizco con 2 dedos o botones +/-
- 👆 **Pan**: Arrastra con un dedo
- 📍 **Marcador**: Toca para ver información

## 🔧 Configuración Técnica

### Dependencia (app/build.gradle.kts:58-59)
```kotlin
implementation("org.osmdroid:osmdroid-android:6.1.18")
implementation("androidx.preference:preference-ktx:1.2.1")
```

### Permisos (AndroidManifest.xml:13-15)
```xml
<!-- OSMDroid cache de tiles -->
<uses-permission android:name="android.permission.WRITE_EXTERNAL_STORAGE"
    android:maxSdkVersion="28" />
<uses-permission android:name="android.permission.READ_EXTERNAL_STORAGE"
    android:maxSdkVersion="32" />
```

**Nota:** Los permisos de storage solo se requieren en Android 9 y anteriores. En Android 10+ el cache se maneja internamente.

### Inicialización en Activity
```kotlin
override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)

    // Configurar OSMDroid antes de setContentView
    Configuration.getInstance().load(
        this,
        PreferenceManager.getDefaultSharedPreferences(this)
    )

    setContentView(R.layout.activity_technician_detail)
    // ... resto del código
}
```

### Ciclo de Vida del Mapa
```kotlin
override fun onResume() {
    super.onResume()
    mapView?.onResume() // Reanudar renderizado de tiles
}

override fun onPause() {
    super.onPause()
    mapView?.onPause() // Pausar para ahorrar recursos
}
```

## 🌐 Fuente de Datos

OSMDroid usa datos de **OpenStreetMap (OSM)**, un proyecto colaborativo mundial:
- Mapas mantenidos por millones de contribuidores
- Actualizaciones constantes
- Datos de calidad comparable a Google Maps
- Estilo "MAPNIK" por defecto (similar a Google Maps)

## 🚀 Rendimiento

- **Caché Local**: Los tiles descargados se guardan localmente
- **Rápido**: Tiles se cargan desde cache después de la primera visita
- **Eficiente**: Menor consumo de batería que Google Maps
- **Sin Conexión**: Funciona con tiles en cache sin internet

## 📱 Compatibilidad

- ✅ Android 7.0 (API 24) y superior
- ✅ Compatible con todos los dispositivos
- ✅ No requiere Google Play Services
- ✅ Funciona en dispositivos sin servicios de Google

## 🎨 Personalización Disponible

OSMDroid ofrece múltiples estilos de mapa:
```kotlin
// Cambiar estilo de mapa
mapView.setTileSource(TileSourceFactory.MAPNIK)        // Por defecto
mapView.setTileSource(TileSourceFactory.WIKIMEDIA)     // Wikipedia
mapView.setTileSource(TileSourceFactory.PUBLIC_TRANSPORT) // Transporte
```

## 📚 Documentación Adicional

- **OSMDroid Wiki**: https://github.com/osmdroid/osmdroid/wiki
- **OpenStreetMap**: https://www.openstreetmap.org/
- **Ejemplos**: https://github.com/osmdroid/osmdroid/tree/master/OpenStreetMapViewer

## 🆚 Comparación con Otras Soluciones

| Característica | OSMDroid | Google Maps | Mapbox |
|---------------|----------|-------------|---------|
| Costo | Gratis ∞ | 28k/mes gratis | 50k/mes gratis |
| Registro | ❌ No | ✅ Sí | ✅ Sí |
| Tarjeta | ❌ No | ✅ Sí | ❌ No |
| Offline | ✅ Sí | ❌ No | ✅ Sí |
| Dependencias | Ligero | Play Services | Maven auth |
| Open Source | ✅ Sí | ❌ No | Parcial |

## ⚠️ Limitaciones

- ❌ UI menos pulida que Google Maps/Mapbox
- ❌ Sin navegación turn-by-turn nativa
- ❌ Geocodificación requiere servicios adicionales
- ❌ Sin traffic en tiempo real

Para este proyecto educativo, OSMDroid es perfecto porque:
- ✅ Funciona inmediatamente sin configuración
- ✅ No tiene costos ocultos
- ✅ Enseña los fundamentos de mapas
- ✅ Suficiente para mostrar ubicaciones

## 🔄 ¿Migrar a Otro Servicio?

Si en el futuro quieres cambiar a Google Maps o Mapbox:
1. Los archivos a modificar están documentados
2. La lógica de negocio está separada
3. Solo necesitas cambiar la capa de presentación

Pero para desarrollo y aprendizaje, **OSMDroid es la mejor opción**.
