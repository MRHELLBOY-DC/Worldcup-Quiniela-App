  # Quiniela World Cup 2026 🏆  

  Aplicación Android para gestionar quinielas del Mundial FIFA 2026. Predice resultados, compite con amigos en grupos y sigue los partidos en tiempo real.

  ## Características
  
  - **Grupos** — Crea o únete a grupos con código de invitación y consulta el ranking de participantes
  - **Partidos** — Lista completa con filtros por estado, fase y fecha
  - **Predicciones** — Pronostica resultados antes de cada partido
  - **Estadios** — Mapa interactivo con todas las sedes del Mundial
  - **Home** — Tus puntos, predicciones acertadas y próximos partidos de un vistazo

  ## Stack

  - Kotlin + Jetpack Compose (Material 3)
  - MVVM + StateFlow + Hilt
  - Room (base de datos local)
  - Retrofit (API REST)
  - Google Maps Compose
  - DataStore Preferences

  ## Configuración

  1. Clona el repositorio
  2. Crea el archivo `local.properties` en la raíz del proyecto y agrega tu API key de Google Maps:

  MAPS_API_KEY=tu_api_key_aqui

  3. Abre el proyecto en Android Studio y ejecuta

  ## Requisitos

  - Android Studio Hedgehog o superior
  - minSdk 30
  - Cuenta en la API del backend (ver configuración en `Constants.kt`)
