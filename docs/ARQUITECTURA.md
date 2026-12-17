# Arquitectura de SiloControl

## Capas (MVVM + Repository)

```
ui/ (Compose)            Pantallas sin lógica: pintan estado y emiten eventos
  └─ ViewModel           Estado (StateFlow) + validación vía Validators
       └─ domain/        Validators, AuthService  (Kotlin puro, sin Android ni Compose)
       └─ data/          SiloRepository ── SiloDao ── Room (silos.db)
            └─ notifications/Notifier   (recurso nativo: notificaciones)
device/                  CameraHelper, permisos (recurso nativo: cámara)
```

Flujo de datos: `Room → DAO (Flow) → Repository → ViewModel (StateFlow) → Composable`.
Flujo de eventos: `Composable → ViewModel → Repository → Room` (la UI se actualiza sola porque observa el `Flow`).

## Estructura de carpetas

| Carpeta | Contenido |
|---|---|
| `data/` | Entidades Room, DAO, base de datos, repositorio, sesión local |
| `domain/` | Reglas de validación y autenticación simulada |
| `notifications/` | Canal y notificaciones de alerta |
| `device/` | Acceso a cámara y solicitud de permisos |
| `ui/components/` | Componentes reutilizables (campo validado, barra de nivel, gráfico, foto) |
| `ui/login, silos, movement, alerts, summary/` | Una carpeta por pantalla: `Screen` + `ViewModel` |
| `ui/theme/` | Paleta, tipografía y colores por estado |

## Reglas de negocio

- Estado del silo según porcentaje: **Crítico** < 15 %, **Advertencia** < 30 %, **Normal** ≥ 30 %.
- No se puede cargar sobre la capacidad ni descontar más de lo que hay.
- Se genera **una alerta** (y notificación) solo cuando un silo *pasa* a crítico, no mientras sigue en crítico.
- Los códigos de silo son únicos (sin distinguir mayúsculas).

## Trazabilidad con la rúbrica (Evaluación Parcial 2)

| Indicador | Dónde se evidencia |
|---|---|
| **IE 2.1.1** Interfaz coherente y navegación | `ui/SiloApp.kt` (NavHost, barra inferior por perfil, transiciones), `ui/theme/` |
| **IE 2.1.2** Formularios con validación visual | `ui/components/Components.kt` → `AppTextField` (ícono, borde rojo, ícono de error/válido, mensaje). Formularios: **Login**, **Registrar movimiento**, **Nuevo silo** |
| **IE 2.2.1** Validación centralizada y desacoplada | `domain/Validators.kt` (Kotlin puro) invocado desde los ViewModel; la UI solo recibe `String?` de error. Probado en `ValidatorsTest` |
| **IE 2.2.2** Animaciones funcionales | Barra de nivel y color de estado animados (`LevelBar`, `StatusChip`), gráfico que se dibuja (`LevelChart`), mensajes de error que aparecen/desaparecen, transiciones entre pantallas, contadores animados, alertas que cambian de color al leerse, `animateItem()` en listas |
| **IE 2.3.1** Modularidad y persistencia local | Paquetes por capa; MVVM; Room (`data/`) + sesión en `SessionStore` |
| **IE 2.3.2** GitHub + Trello | Ver `docs/TRELLO_Y_GIT.md` |
| **IE 2.4.1** Dos recursos nativos | Notificaciones (`notifications/Notifier.kt`, permiso en `device/Permissions.kt`) y cámara (`device/CameraHelper.kt`, `ui/movement/MovementScreen.kt`) |

## Decisiones de seguridad

- Permiso de notificaciones pedido en tiempo de ejecución, tras iniciar sesión; si se rechaza la app sigue funcionando y la pantalla de Alertas ofrece activarlas.
- La cámara usa un `FileProvider` no exportado limitado a `files/photos/`; no se declara el permiso `CAMERA`.
- Credenciales y datos son ficticios (alcance del MVP). En la entrega final la autenticación debe reemplazarse por la API.

## Pruebas

- **Unitarias (`./gradlew test`)**: `SiloStatusTest` (umbrales), `ValidatorsTest` (todas las reglas de formularios), `AuthServiceTest`.
- **Instrumentadas (`connectedAndroidTest`)**: `SiloRepositoryTest` (movimientos, alertas, alta de silos, foto) sobre Room en memoria.
- **Manuales**: ver tabla en `docs/TRELLO_Y_GIT.md`, sección "Casos de prueba manual".

## Parcial 4: integración con microservicios

```
Pantalla → ViewModel → SiloRepository ─┬─ InventarioApiService (Retrofit, JWT) → inventario-service :8082
                                       ├─ SiloDao (Room: caché local, fuente de lectura de la UI)
                                       └─ Notifier
AuthService → AuthApiService (Retrofit) → usuarios-service :8081
WeatherRepository → WeatherApiService (Retrofit, sin JWT) → api.open-meteo.com
```

- **Lectura:** la interfaz siempre observa Room. `SiloRepository.refresh()` descarga granjas, silos y movimientos y los guarda (`@Upsert`); los movimientos existentes se conservan para no perder la foto local.
- **Escritura (CRUD):** crear, editar, eliminar y registrar movimientos pasan primero por el microservicio; solo si responde bien se actualiza Room.
- **Errores:** `safeCall` traduce fallas de red y códigos HTTP a un `Result` con el mensaje del servidor.
- **Seguridad:** JWT en cada llamada a los microservicios; la API externa usa un cliente aparte sin token; el logging de red es `BASIC` y redacta `Authorization`.
- **Pruebas:** `TransactionRunner` y la inyección de `SiloDao`, `InventarioApiService` y `Notifier` permiten probar el repositorio sin Android (MockK).

## Trazabilidad con la rúbrica del Parcial 4

| Indicador | Evidencia |
|---|---|
| IE 3.1.1 App completa | Todas las pantallas y formularios, incluido editar y eliminar silos |
| IE 3.1.2 Microservicios | `backend/usuarios-service` y `backend/inventario-service` (Spring Boot, JPA, H2, endpoints REST) |
| IE 3.1.3 Integración y CRUD | `SiloRepository` + `InventarioApiService`: crear, leer, actualizar y eliminar silos; registrar movimientos |
| IE 3.1.4 API externa | `WeatherApiService` / `WeatherRepository` (Open-Meteo) → tarjeta de clima en el detalle del silo |
| IE 3.2.1 Pruebas unitarias | `app/src/test`: repositorio, ViewModels, red, autenticación y validaciones (JUnit + MockK) |
| IE 3.3.1 APK firmado | `keystore/silocontrol.jks`, `keystore.properties`, `signingConfigs` y `docs/APK_FIRMADO.md` |
| IE 3.3.2 GitHub y Trello | `docs/TRELLO_Y_GIT.md` |

