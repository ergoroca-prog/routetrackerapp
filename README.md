# 🚴 RouteTracker App - Android

Aplicación Android para registrar y planificar rutas de bicicleta y trekking.

## ✨ Características

- 🗺️ **Seguimiento GPS en tiempo real**: Registra tus rutas con precisión
- 📊 **Estadísticas detalladas**: Distancia, tiempo, elevación, velocidad
- 🗺️ **Planificación de rutas**: Selecciona punto A y B, calcula distancia y elevación
- 📷 **Fotos en ruta**: Añade fotos geolocalizadas a tus aventuras
- 💾 **Almacenamiento local**: Todas tus rutas guardadas en tu dispositivo
- 🚴🥾 **Dos modos**: Bicicleta y Trekking con cálculos específicos

## 🛠️ Tecnologías Utilizadas

- **Lenguaje**: Kotlin
- **UI**: Jetpack Compose + Material Design 3
- **Arquitectura**: MVVM + Clean Architecture
- **Base de datos**: Room (SQLite)
- **Inyección de dependencias**: Hilt
- **Mapas**: OSMDroid (OpenStreetMap - gratuito, sin API key)
- **Ubicación**: Google Play Services Location
- **Cámara**: CameraX
- **Corrutinas**: kotlinx-coroutines

## 📁 Estructura del Proyecto

```
RouteTrackerApp/
├── app/
│   ├── src/main/java/com/routetracker/
│   │   ├── data/
│   │   │   ├── model/          # Entidades Room (Route, RoutePoint, RoutePhoto)
│   │   │   ├── dao/            # Data Access Objects
│   │   │   ├── repository/     # Repositorios
│   │   │   └── RouteTrackerDatabase.kt
│   │   ├── domain/
│   │   │   └── usecase/        # Casos de uso (GetAllRoutes, CalculateRoute, etc.)
│   │   ├── presentation/
│   │   │   ├── ui/
│   │   │   │   ├── MainActivity.kt
│   │   │   │   └── screens/    # Pantallas Compose
│   │   │   └── viewmodel/      # ViewModels
│   │   ├── di/                 # Módulos Hilt
│   │   └── utils/              # Helpers y servicios
│   └── src/main/res/           # Recursos Android
├── build.gradle.kts            # Configuración raíz
├── settings.gradle.kts         # Configuración del proyecto
└── gradle.properties           # Propiedades de Gradle
```

## 🚀 Cómo Ejecutar

1. **Requisitos**:
   - Android Studio Giraffe o superior
   - Android SDK 34 (API Level)
   - JDK 17

2. **Configuración**:
   ```bash
   # Clonar o copiar el proyecto
   cd RouteTrackerApp
   
   # Editar local.properties con tu ruta del SDK
   echo "sdk.dir=/ruta/a/tu/android/sdk" > local.properties
   ```

3. **Construir y ejecutar**:
   - Abrir en Android Studio
   - Sync Gradle
   - Seleccionar emulador o dispositivo físico
   - Click en "Run" ▶️

## 🔑 Permisos Requeridos

La app solicita los siguientes permisos:

```xml
<uses-permission android:name="android.permission.ACCESS_FINE_LOCATION" />
<uses-permission android:name="android.permission.ACCESS_BACKGROUND_LOCATION" />
<uses-permission android:name="android.permission.CAMERA" />
<uses-permission android:name="android.permission.FOREGROUND_SERVICE" />
<uses-permission android:name="android.permission.FOREGROUND_SERVICE_LOCATION" />
```

## 📱 Pantallas Principales

### 🏠 Inicio
- Acceso rápido a las tres funciones principales
- Resumen de estadísticas personales

### 🚴 Seguimiento en Vivo
- Mapa OSMDroid con tu posición actual
- Panel de métricas en tiempo real
- Controles: Pausar/Reanudar/Finalizar
- Botón para añadir fotos

### 🗺️ Planificar Ruta
- Selector de tipo de actividad (Bici/Trekking)
- Campos para punto A y punto B
- Cálculo automático de: distancia, duración, elevación, dificultad
- Formulario para guardar la ruta planificada

### 📋 Mis Rutas
- Lista de rutas con búsqueda y filtros
- Vista previa de estadísticas y fotos
- Acceso a detalles de cada ruta

## 🧮 Cálculos de Ruta

### Distancia (Fórmula de Haversine)
```kotlin
fun calculateDistance(lat1, lon1, lat2, lon2): Double {
    val r = 6371.0 // Radio terrestre en km
    // ... fórmula haversine
}
```

### Duración Estimada
- **Bicicleta**: 15 km/h promedio
- **Trekking**: 4 km/h promedio

### Nivel de Dificultad
```
Score = (distancia_km × factor_distancia) + (elevación_m × factor_elevación)

Bicicleta: factor_distancia=0.3, factor_elevación=0.01
Trekking: factor_distancia=0.5, factor_elevación=0.02

Score < 15 → Fácil 🟢
Score < 40 → Media 🟡  
Score >= 40 → Difícil 🔴
```

## 💡 Mejoras Futuras

- [ ] Integración con Open Elevation API para datos reales de elevación
- [ ] Exportación de rutas a GPX/KML
- [ ] Sincronización con Strava/Garmin Connect
- [ ] Modo offline con mapas descargables
- [ ] Compartir rutas con la comunidad
- [ ] Notificaciones de clima para la ruta planificada
- [ ] Modo entrenamiento con objetivos de distancia/tiempo

## 🤝 Contribuir

1. Fork el proyecto
2. Crea una rama para tu feature (`git checkout -b feature/AmazingFeature`)
3. Commit tus cambios (`git commit -m 'Add: AmazingFeature'`)
4. Push a la rama (`git push origin feature/AmazingFeature`)
5. Abre un Pull Request

## 📄 Licencia

Distribuido bajo la licencia MIT. Ver `LICENSE` para más información.

---

> 💡 **Consejo Pro**: Para pruebas de GPS en emulador, usa las "Extended Controls" de Android Studio → Location → Define una ruta personalizada.

¡Disfruta registrando tus aventuras! 🎉🚴‍♂️🥾
