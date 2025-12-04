# Alternativa: OSMDroid (OpenStreetMap)

## Ventajas de OSMDroid
- ✅ **100% Gratuito** - Sin límites
- ✅ **Sin Registro** - No requiere cuenta ni tokens
- ✅ **Sin API Keys** - Funciona inmediatamente
- ✅ **Open Source** - Basado en OpenStreetMap
- ✅ **Offline Maps** - Soporte para mapas offline

## Desventajas
- ❌ UI menos pulida que Mapbox/Google Maps
- ❌ Menor rendimiento en animaciones
- ❌ Menos features avanzadas

## ¿Quieres que cambie a OSMDroid?

Si prefieres esta opción sin registro, dime y hago el cambio en 2 minutos.

El código será algo así:

```kotlin
// En lugar de Mapbox:
implementation("org.osmdroid:osmdroid-android:6.1.18")

// Y en el código:
val mapView = findViewById<org.osmdroid.views.MapView>(R.id.mapView)
mapView.setBuiltInZoomControls(true)
mapView.setMultiTouchControls(true)

val startPoint = GeoPoint(technician.latitude, technician.longitude)
mapView.controller.setZoom(15.0)
mapView.controller.setCenter(startPoint)
```

## Recomendación

Para producción, **Mapbox es mejor** porque:
- UI más profesional
- Mejor rendimiento
- Solo toma 2 minutos obtener el token gratuito

Pero OSMDroid funciona bien para desarrollo/testing.
