# Configuración de Mapbox (Gratuita)

Este proyecto usa Mapbox Maps SDK en lugar de Google Maps. Mapbox ofrece un tier gratuito generoso.

## Paso 1: Crear Cuenta en Mapbox

1. Ve a [https://account.mapbox.com/auth/signup/](https://account.mapbox.com/auth/signup/)
2. Crea una cuenta gratuita
3. El plan gratuito incluye:
   - 50,000 cargas de mapa por mes
   - Sin necesidad de tarjeta de crédito

## Paso 2: Obtener tu Token

1. Una vez que inicies sesión, ve a [https://account.mapbox.com/access-tokens/](https://account.mapbox.com/access-tokens/)
2. Verás tu **Default public token** - este es el token que necesitas
3. Copia este token (comienza con `pk.`)

## Paso 3: Configurar el Proyecto

### 3.1 Actualizar gradle.properties

Abre el archivo `gradle.properties` en la raíz del proyecto y reemplaza el token placeholder:

```properties
# Reemplaza esto:
MAPBOX_DOWNLOADS_TOKEN=sk.eyJ1IjoiZXhhbXBsZSIsImEiOiJjbGV4YW1wbGV4YW1wbGV4YW1wbGV4YW1wbGUifQ.example_token_replace_with_yours

# Con tu token (usa el mismo token público):
MAPBOX_DOWNLOADS_TOKEN=pk.tu_token_aqui
```

**Nota:** Para el MAPBOX_DOWNLOADS_TOKEN, usa el mismo token público (que comienza con `pk.`)

### 3.2 Actualizar AndroidManifest.xml

Abre `app/src/main/AndroidManifest.xml` y reemplaza el token:

```xml
<!-- Busca esta línea: -->
<meta-data
    android:name="MAPBOX_ACCESS_TOKEN"
    android:value="YOUR_MAPBOX_ACCESS_TOKEN_HERE" />

<!-- Reemplázala con: -->
<meta-data
    android:name="MAPBOX_ACCESS_TOKEN"
    android:value="pk.tu_token_aqui" />
```

## Paso 4: Compilar el Proyecto

Después de configurar los tokens, ejecuta:

```bash
./gradlew clean assembleDebug
```

## Características de Mapbox Gratuito

✅ **Incluido en el plan gratuito:**
- 50,000 cargas de mapa por mes
- Mapas vectoriales y raster
- Geocodificación (búsqueda de direcciones)
- Navegación básica
- Estilos de mapa personalizables
- Sin marca de agua (a diferencia de Google Maps sin API key)

## Alternativa: Modo de Desarrollo

Si solo quieres compilar el proyecto para desarrollo sin configurar Mapbox, puedes usar cualquier valor como placeholder. El mapa no funcionará, pero el resto de la app sí:

```properties
MAPBOX_DOWNLOADS_TOKEN=pk.placeholder.token.for.development.only
```

```xml
<meta-data
    android:name="MAPBOX_ACCESS_TOKEN"
    android:value="pk.placeholder.token.for.development.only" />
```

## Diferencias con Google Maps

### Ventajas de Mapbox:
- ✅ Plan gratuito más generoso (50k vs 28k de Google)
- ✅ No requiere tarjeta de crédito
- ✅ Mayor personalización de estilos
- ✅ Mejor rendimiento en dispositivos de gama baja

### Cambios en el Código:
- Se reemplazó `SupportMapFragment` por `MapView`
- Se reemplazó `FusedLocationProviderClient` por `LocationManager` nativo de Android
- Ya no se requieren dependencias de Google Play Services

## Recursos Adicionales

- [Documentación de Mapbox Android SDK](https://docs.mapbox.com/android/maps/guides/)
- [Ejemplos de código](https://github.com/mapbox/mapbox-maps-android)
- [Gestión de tokens](https://docs.mapbox.com/help/getting-started/access-tokens/)

## Soporte

Si tienes problemas con la configuración, revisa:
1. Que el token comience con `pk.` (no `sk.`)
2. Que hayas copiado el token completo sin espacios
3. Que el archivo gradle.properties esté en la raíz del proyecto
4. Que hayas sincronizado Gradle después de los cambios
