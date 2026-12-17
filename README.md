# SiloControl — Sistema de Gestión de Silos Agrícolas

## Información del proyecto

- **Institución:** Duoc UC.
- **Sede:** Melipilla.
- **Asignatura:** Desarrollo de Aplicaciones Móviles.
- **Código:** DSY1105.

### Integrantes

- Rocío Palominos.
- Matías Maldonado.
- Matías Saravia.

## 1. Descripción del proyecto

SiloControl es una aplicación móvil desarrollada para facilitar la administración y monitorización de silos agrícolas, permitiendo gestionar el inventario almacenado, registrar movimientos de productos y consultar el estado de los silos.

El sistema integra una aplicación Android desarrollada en Kotlin, dos microservicios independientes desarrollados con Spring Boot y una API externa de información meteorológica.

## 2. Funcionalidades

- Inicio de sesión y autenticación mediante JWT.
- Control de acceso según el rol del usuario.
- Consulta de granjas y silos agrícolas.
- Creación, edición y eliminación de silos.
- Registro de movimientos de carga, descarga y consumo.
- Validación de stock disponible y capacidad máxima.
- Consulta del historial de movimientos.
- Captura de fotografías como evidencia.
- Generación de alertas por niveles críticos de almacenamiento.
- Notificaciones en el dispositivo móvil.
- Visualización de indicadores de inventario.
- Consulta de información meteorológica.
- Persistencia local de datos mediante Room.
- Consulta y visualización de cursos obtenidos desde el backend mediante Retrofit.

### Roles de usuario

| Funcionalidad | Operario | Supervisor | Jefatura |
|---|---|---|---|
| Consultar silos | Sí | Sí | Sí |
| Registrar movimientos | Sí | Sí | No |
| Crear, editar y eliminar silos | No | Sí | No |
| Consultar pantalla de alertas | No | Sí | No |
| Consultar resumen de inventario | No | Sí | Sí |
| Consultar cursos | Sí | Sí | Sí |

## 3. Tecnologías utilizadas

| Componente | Tecnologías |
|---|---|
| Aplicación móvil | Kotlin, Jetpack Compose, Material 3 |
| Arquitectura móvil | MVVM |
| Comunicación HTTP | Retrofit, OkHttp, Gson |
| Persistencia local | Room |
| Procesamiento asíncrono | Kotlin Coroutines |
| Backend | Java, Spring Boot |
| Persistencia backend | Spring Data JPA, H2 Database |
| Seguridad | JWT, BCrypt, control de acceso por roles |
| API externa | Open-Meteo |
| Pruebas unitarias | JUnit, MockK |
| Construcción del proyecto | Gradle, Maven |
| Control de versiones | Git, GitHub |
| Firma del APK | Keytool, APKSigner |

## 4. Arquitectura del sistema

La aplicación móvil implementa el patrón arquitectónico MVVM (Model-View-ViewModel), separando la interfaz de usuario, la gestión del estado y el acceso a los datos.

El backend se encuentra dividido en dos microservicios, cada uno con su propia base de datos H2.

### Microservicio de usuarios

- Puerto: 8081.
- Responsable de la autenticación de usuarios.
- Validación de credenciales.
- Emisión de tokens JWT.

### Microservicio de inventario

- Puerto: 8082.
- Gestión de granjas y silos.
- Registro de movimientos.
- Validación y actualización de stock.
- Gestión de información de cursos.

La comunicación entre la aplicación móvil y los microservicios se realiza mediante una API REST, utilizando Retrofit y solicitudes HTTP.

## 5. Endpoints utilizados

### 5.1. Microservicio de usuarios

URL base: `http://localhost:8081`

| Método HTTP | Endpoint | Descripción |
|---|---|---|
| POST | `/api/auth/login` | Autenticar usuario y obtener token JWT |

### 5.2. Microservicio de inventario

URL base: `http://localhost:8082`

| Método HTTP | Endpoint | Descripción |
|---|---|---|
| GET | `/api/granjas` | Obtener listado de granjas |
| GET | `/api/silos` | Obtener listado de silos |
| GET | `/api/silos/{id}` | Obtener información de un silo |
| POST | `/api/silos` | Crear un silo |
| PUT | `/api/silos/{id}` | Actualizar un silo |
| DELETE | `/api/silos/{id}` | Eliminar un silo |
| GET | `/api/movimientos?siloId={id}` | Consultar movimientos de un silo |
| POST | `/api/movimientos` | Registrar un movimiento |
| GET | `/api/cursos` | Obtener listado de cursos |

Las solicitudes protegidas incorporan el token JWT mediante el encabezado HTTP:

```http
Authorization: Bearer <token>
```

### 5.3. API externa — Open-Meteo

Open-Meteo es una API meteorológica que permite consultar las condiciones climáticas actuales según las coordenadas geográficas de cada granja, sin necesidad de utilizar una clave de API.

**URL base:** `https://api.open-meteo.com/`

**Método HTTP:** GET

**Endpoint:** `/v1/forecast`

#### Parámetros de consulta

| Parámetro | Tipo | Descripción |
|---|---|---|
| latitude | Double | Latitud de la granja |
| longitude | Double | Longitud de la granja |
| current | String | Variables meteorológicas solicitadas |

#### Variables meteorológicas utilizadas

| Variable | Descripción | Unidad |
|---|---|---|
| temperature_2m | Temperatura a 2 metros | °C |
| relative_humidity_2m | Humedad relativa | % |
| precipitation | Precipitación | mm |
| wind_speed_10m | Velocidad del viento a 10 metros | km/h |

La comunicación con la API externa se realiza mediante Retrofit, utilizando la interfaz `WeatherApiService.kt`.

El repositorio `WeatherRepository.kt` se encarga de procesar las respuestas, gestionar los errores y transformar los datos recibidos en un objeto de dominio `Weather`.

Esta integración es independiente de los microservicios propios y de la base de datos local Room.

Documentación oficial: https://open-meteo.com/en/docs

## 6. Seguridad

El sistema incorpora mecanismos de seguridad orientados a proteger el acceso a los recursos y mantener la integridad de los datos.

- Autenticación mediante tokens JWT.
- Protección de contraseñas mediante BCrypt.
- Autorización basada en roles.
- Incorporación automática del token JWT mediante un interceptor HTTP.
- Validación de datos de entrada.
- Validación de movimientos de inventario.
- Control de capacidad máxima y disponibilidad de stock.
- Gestión transaccional de operaciones de inventario.

## 7. Instrucciones de ejecución

### 7.1. Requisitos previos

- Git.
- Android Studio.
- Android SDK 36.1.
- JDK 21 para el entorno de construcción de Gradle.
- Apache Maven.
- Emulador Android o dispositivo físico compatible.

### 7.2. Clonar el repositorio

```bash
git clone https://github.com/chiouwur/SiloControl.git
cd SiloControl
```

### 7.3. Ejecutar el microservicio de usuarios

Abrir una terminal desde la raíz del proyecto y ejecutar:

```bash
cd backend/usuarios-service
mvn spring-boot:run
```

El servicio estará disponible en:

`http://localhost:8081`

### 7.4. Ejecutar el microservicio de inventario

Abrir una segunda terminal desde la raíz del proyecto y ejecutar:

```bash
cd backend/inventario-service
mvn spring-boot:run
```

El servicio estará disponible en:

`http://localhost:8082`

Ambos microservicios deben permanecer ejecutándose durante el uso de la aplicación.

### 7.5. Ejecutar la aplicación móvil

1. Abrir la carpeta raíz del proyecto en Android Studio.
2. Esperar la sincronización de Gradle.
3. Iniciar un dispositivo virtual desde Device Manager.
4. Verificar que ambos microservicios estén ejecutándose.
5. Seleccionar el dispositivo y presionar Run.

La aplicación utiliza la dirección `10.0.2.2` para acceder a los microservicios desde el emulador Android.

En caso de utilizar un dispositivo físico, se debe configurar la propiedad `apiHost` en el archivo `gradle.properties` con la dirección IP local del equipo que ejecuta los microservicios.

### 7.6. Usuarios de demostración

| Rol | Correo electrónico | Contraseña |
|---|---|---|
| Supervisor | supervisor@silos.cl | Supervisor1 |
| Operario | operario@silos.cl | Operario1 |
| Jefatura | jefatura@silos.cl | Jefatura1 |

Estas credenciales corresponden exclusivamente al entorno académico de demostración.

## 8. Pruebas unitarias

Se implementaron pruebas unitarias para verificar el comportamiento de diferentes componentes de la aplicación:

- Validación de credenciales.
- Validación de campos numéricos.
- Validación de creación y edición de silos.
- Validación de movimientos de inventario.
- Control de capacidad máxima.
- Control de stock disponible.
- Servicio de autenticación.
- Procesamiento de respuestas de red.
- Comportamiento de ViewModels.

Para ejecutar las pruebas desde Windows:

```powershell
.\gradlew.bat :app:testDebugUnitTest
```

El informe generado se encuentra en:

`app/build/reports/tests/testDebugUnitTest/index.html`

**Resultado obtenido:** ejecución exitosa de las pruebas unitarias.

### Evidencia de ejecución

![Pruebas unitarias](docs/evidencias/01_Pruebas_unitarias.png)

## 9. Generación y firma del APK

Se generó una llave privada mediante Keytool y se configuró la firma de la variante release de la aplicación mediante Gradle.

### 9.1. Generación del keystore

```bash
keytool -genkeypair -keystore keystore/silocontrol.jks -storetype JKS -alias silocontrol -keyalg RSA -keysize 2048 -validity 10000
```

### 9.2. Configuración de firma

La configuración de firma utiliza un archivo local denominado `keystore.properties`, que contiene la ubicación del keystore, el alias y las credenciales necesarias.

Por motivos de seguridad, este archivo y la llave privada se encuentran excluidos del repositorio público mediante `.gitignore`.

### 9.3. Generación del APK firmado

Una vez configurado el keystore, ejecutar:

```powershell
.\gradlew.bat :app:assembleRelease
```

El APK generado se encuentra en:

`app/build/outputs/apk/release/app-release.apk`

### Evidencia del APK generado

![APK firmado](docs/evidencias/02_APK_generado.png)

### 9.4. Verificación de la firma digital

La firma del APK fue verificada mediante la herramienta APKSigner.

| Parámetro | Resultado |
|---|---|
| Estado de verificación | Exitoso |
| Esquema de firma | APK Signature Scheme v2 |
| Algoritmo criptográfico | RSA |
| Tamaño de clave | 2048 bits |
| Número de firmantes | 1 |
| Nombre del certificado | SiloControl |
| Unidad organizacional | DSY1105 |
| Organización | Duoc UC |
| Localidad | Melipilla |
| País | Chile |

La herramienta APKSigner entregó el resultado `Verifies`, confirmando la validez de la firma digital.

### Evidencia de verificación

![Verificación de firma digital](docs/evidencias/03_Firma_verificada.png)

### Evidencia de la llave JKS generada

![Keystore generado](docs/evidencias/04_Keystore.png)

El APK firmado y la llave JKS se entregan por separado mediante el canal académico correspondiente.

## 10. Repositorio del proyecto

El código fuente de la aplicación móvil y los microservicios se encuentra disponible en el siguiente repositorio público:

https://github.com/chiouwur/SiloControl

---

**SiloControl — Duoc UC, 2026.**