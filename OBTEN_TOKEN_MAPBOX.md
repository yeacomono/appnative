# 🗺️ Cómo Obtener tu Token de Mapbox (2 minutos)

## Paso a Paso Rápido

### 1️⃣ Crear Cuenta (30 segundos)
1. Abre: https://account.mapbox.com/auth/signup/
2. Regístrate con tu email
3. ✅ **NO requiere tarjeta de crédito**
4. ✅ **Gratis: 50,000 cargas de mapa/mes**

### 2️⃣ Copiar tu Token (30 segundos)
1. Después de registrarte, verás tu **Default public token**
2. Comienza con `pk.` (ejemplo: `pk.eyJ1Ijoi...`)
3. Cópialo completo

### 3️⃣ Configurar el Proyecto (1 minuto)

#### A. Edita `gradle.properties` (línea 29):
```properties
# Reemplaza esta línea:
MAPBOX_DOWNLOADS_TOKEN=sk.eyJ1IjoiZXhhbXBsZSIsImEiOiJjbGV4YW1wbGV4YW1wbGV4YW1wbGV4YW1wbGUifQ.example_token_replace_with_yours

# Con tu token (el que empieza con pk.):
MAPBOX_DOWNLOADS_TOKEN=pk.TU_TOKEN_AQUI_QUE_COPIASTE
```

#### B. Edita `app/src/main/AndroidManifest.xml` (línea 73):
```xml
<!-- Reemplaza esto: -->
<meta-data
    android:name="MAPBOX_ACCESS_TOKEN"
    android:value="YOUR_MAPBOX_ACCESS_TOKEN_HERE" />

<!-- Con esto (usa el MISMO token): -->
<meta-data
    android:name="MAPBOX_ACCESS_TOKEN"
    android:value="pk.TU_TOKEN_AQUI_QUE_COPIASTE" />
```

### 4️⃣ Compilar
```bash
./gradlew clean assembleDebug
```

¡Listo! 🎉

---

## ¿Por qué Mapbox pide token?

Mapbox requiere autenticación para descargar sus dependencias desde Maven, pero:
- ✅ Es completamente gratis
- ✅ No requiere tarjeta de crédito
- ✅ El mismo token funciona para todo
- ✅ Más generoso que Google Maps (50k vs 28k cargas/mes)

## Alternativa si no quieres crear cuenta ahora

Ver: OPCION_OSMDROID.md para usar un mapa que no requiere registro
