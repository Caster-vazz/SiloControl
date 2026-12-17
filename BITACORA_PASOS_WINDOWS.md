# Bitácora de pasos · SiloControl (Parcial 4) · Versión Windows

Mismos pasos que `BITACORA_PASOS.md`, con los comandos adaptados a **Windows 10/11 y PowerShell**. Los resultados esperados son los que se verificaron en la ejecución original (en Linux); los comandos de esta versión son la adaptación equivalente.

> Usa **PowerShell**, no CMD. En Android Studio, la pestaña **Terminal** abre PowerShell por defecto.

## 1. Preparar el entorno

| Herramienta | Qué necesitas |
|---|---|
| Java | JDK 17 o superior. El que trae Android Studio sirve (carpeta `jbr`) |
| Maven | 3.9 o superior |
| Android Studio | Con un emulador API 33 (x86_64) |
| Git | Git for Windows |

**1.1 Java**

```powershell
java -version
```

Si no aparece, instala un JDK (por ejemplo Temurin 21) o define `JAVA_HOME` apuntando al `jbr` de Android Studio.

**1.2 Maven.** Elige una de las dos formas.

- **Con un gestor de paquetes:** `choco install maven` o `scoop install maven`.
- **A mano** (sirve en computadores de laboratorio sin permisos de administrador):
  1. Descarga el **Binary zip archive** desde `maven.apache.org/download.cgi`.
  2. Descomprímelo en `C:\Tools\apache-maven-3.9.x`.
  3. Abre «Variables de entorno», edita `Path` en **Variables de usuario** y agrega `C:\Tools\apache-maven-3.9.x\bin`.
  4. Comprueba que exista `JAVA_HOME`.
  5. **Cierra y abre de nuevo** la terminal.

```powershell
mvn -v
```

Debe mostrar la versión de Maven y la de Java.

**1.3 Ubicación del proyecto.** Descomprime el zip en una ruta corta y sin sincronización, por ejemplo `C:\Proyectos\SiloControl`. Evita el Escritorio o carpetas de OneDrive: pueden dar errores de escritura.

## 2. Abrir el proyecto y sincronizar

1. En Android Studio: **File > Open** y elige la carpeta que tiene `app\`, `backend\` y `settings.gradle.kts` juntos. Acepta **Trust Project**.
2. Si aparece un aviso del SDK, presiona **OK**.
3. Ejecuta las pruebas desde la terminal, en la carpeta del proyecto:

```powershell
.\gradlew.bat testDebugUnitTest
```

**Resultado esperado:** `BUILD SUCCESSFUL`. En Windows se usa `gradlew.bat`: `chmod` no existe ni se necesita.

## 3. Microservicios

Usa **una pestaña de terminal por servicio** (botón **+** en la terminal de Android Studio).

```powershell
cd C:\Proyectos\SiloControl\backend\usuarios-service
mvn spring-boot:run
```

```powershell
cd C:\Proyectos\SiloControl\backend\inventario-service
mvn spring-boot:run
```

**Resultado esperado:** `Started UsuariosApplication` (puerto 8081) y `Started InventarioApplication` (puerto 8082). Después de eso la terminal queda quieta, y es lo correcto. La primera vez descarga librerías y tarda más.

La primera vez que arranque cada servicio, **Windows Defender Firewall** preguntará si permite Java: acepta **Redes privadas**.

**Probarlos sin la app** (en una tercera terminal). En PowerShell, `curl` es otro comando; usa `Invoke-RestMethod`:

```powershell
$resp = Invoke-RestMethod -Method Post -Uri http://localhost:8081/api/auth/login -ContentType "application/json" -Body '{"email":"supervisor@silos.cl","password":"Supervisor1"}'
$token = $resp.token
$resp.rol

Invoke-RestMethod -Uri http://localhost:8082/api/silos -Headers @{ Authorization = "Bearer $token" }
```

**Resultado esperado:** `$resp.rol` muestra `SUPERVISOR` y la segunda llamada lista los **9 silos**. Si cierras la terminal, `$token` se pierde y debes repetir las dos primeras líneas.

Para apagar un servicio: **Ctrl + C** en su terminal. Para borrar sus datos y empezar de cero, apágalo y elimina la carpeta `data` dentro de su directorio.

## 4. Probar la app en el emulador

1. En el **Device Manager** crea un **Pixel** con imagen **API 33 (x86_64)** y enciéndelo.
2. Con los dos servicios corriendo, presiona **Run** (▶).
3. Escribe a mano `supervisor@silos.cl` / `Supervisor1` (los chips solo eligen el perfil) y entra.

El emulador llega a tu computador con la dirección `10.0.2.2`, así que no hay que configurar nada.

| Prueba | Resultado esperado |
|---|---|
| Resumen | 5 normales, 3 en advertencia y 1 crítico |
| Detalle de un silo | Gráfico animado y tarjeta de clima con la temperatura |
| Registrar un consumo de 2000 kg en S1-1 | Pasa de 22,2 % a 12,2 %, queda crítico y llega la notificación |
| Crear `TEST-1` | Aparece en la lista |
| Editar su capacidad | El porcentaje se recalcula |
| Capacidad menor al nivel actual | La app la rechaza con un mensaje |
| Eliminar `TEST-1` | Pide confirmación y desaparece |
| Perfil operario | No tiene Editar ni Eliminar |
| Cámara | Adjunta la foto al movimiento |

**Comprobar en el servidor:**

```powershell
# El movimiento registrado (último de la lista del silo 1)
Invoke-RestMethod -Uri "http://localhost:8082/api/movimientos?siloId=1" -Headers @{ Authorization = "Bearer $token" } | Select-Object -Last 1

# Cuántos silos TEST-1 hay (debe ser 1 tras crearlo y 0 tras eliminarlo)
@(Invoke-RestMethod -Uri http://localhost:8082/api/silos -Headers @{ Authorization = "Bearer $token" } | Where-Object { $_.codigo -eq 'TEST-1' }).Count
```

**Comprobar la API externa del clima:**

```powershell
Invoke-RestMethod "https://api.open-meteo.com/v1/forecast?latitude=-35.43&longitude=-71.66&current=temperature_2m,relative_humidity_2m,precipitation,wind_speed_10m"
```

**Celular físico en lugar de emulador:**

1. Conecta el celular y el computador a la **misma red Wi-Fi**.
2. Averigua la IP del computador con `ipconfig` (línea «Dirección IPv4»).
3. En `gradle.properties` agrega `apiHost=192.168.X.X` con esa IP y sincroniza.
4. Permite los puertos 8081 y 8082 en el firewall (redes privadas).

## 5. Pruebas unitarias y cobertura

Haz clic derecho sobre **`cl.agro.silos (test)`** y elige **Run 'Tests in 'cl.agro.silos'' with Coverage**.

**Resultado esperado:** **128 pruebas, 0 fallos**, con ViewModels cerca del 99 %, `SiloRepository` en 89 %, `domain` en 100 % y `network` (sin `RetrofitClient`) en 100 %. El total del proyecto sale más bajo (cerca del 35 %) porque incluye pantallas Compose, código generado por Room y código que depende de Android.

## 6. APK firmado

```powershell
.\gradlew.bat assembleRelease
```

El archivo queda en `app\build\outputs\apk\release\app-release.apk`. Para verificar la firma, primero averigua la versión de las build-tools:

```powershell
Get-ChildItem "$env:LOCALAPPDATA\Android\Sdk\build-tools"
```

Luego ejecuta `apksigner`, reemplazando `36.0.0` por la versión que aparezca:

```powershell
& "$env:LOCALAPPDATA\Android\Sdk\build-tools\36.0.0\apksigner.bat" verify --print-certs -v app\build\outputs\apk\release\app-release.apk
```

**Resultado esperado:** `Verifies`, `Verified using v2 scheme ... true`, `CN=SiloControl, OU=DSY1105, O=Duoc UC` y un SHA-256 que empieza con `d1f1bd05`, el mismo de `keystore\silocontrol.jks`.

> `keytool -printcert -jarfile` dirá «no es un jar firmado». Es normal: solo lee la firma v1 y este APK usa v2.

## 7. Subir a GitHub

1. Instala **Git for Windows** y configura tu identidad:

```powershell
git --version
git config --global user.name "Nombre Apellido"
git config --global user.email "correo-de-tu-cuenta-github@ejemplo.cl"
```

2. En github.com crea un repositorio **público y vacío** (sin README, `.gitignore` ni licencia).
3. Inicializa y conecta la carpeta:

```powershell
cd C:\Proyectos\SiloControl
git init -b main
git remote add origin https://github.com/TU-USUARIO/SiloControl.git
git status --short
```

No deben aparecer `local.properties`, `build\`, `.gradle\`, `.idea\`, `backend\*\target` ni `backend\*\data`. Si aparece alguno, no lo agregues.

4. Commits agrupados por contenido:

```powershell
git add .gitignore README.md gradle gradlew gradlew.bat settings.gradle.kts build.gradle.kts gradle.properties
git commit -m "chore: estructura base del proyecto Gradle y README"

git add backend
git commit -m "feat(backend): agrega usuarios-service e inventario-service con Spring Boot, JPA y H2"

git add app ':!app/src/test'
git commit -m "feat(app): app Android con Compose, Room, Retrofit y arquitectura MVVM"

git add app/src/test
git commit -m "test: pruebas unitarias de repositorio, ViewModels, red y validaciones con MockK"

git add keystore keystore.properties
git commit -m "build: configura la firma del APK release con keystore del curso"

git add docs
git commit -m "docs: arquitectura, guia de APK firmado y plan de defensa"
```

5. Conserva el permiso de ejecución de `gradlew` para quienes usen Linux o Mac, y envía:

```powershell
git update-index --chmod=+x gradlew
git commit -m "build: marca gradlew como ejecutable"
git push -u origin main
```

La primera vez, **Git Credential Manager** abre una ventana del navegador para que inicies sesión en GitHub. No necesitas crear un token a mano.

## 8. Problemas frecuentes en Windows

| Problema | Causa | Solución |
|---|---|---|
| `mvn` no se reconoce como comando | Maven no está en el `Path`, o la terminal es anterior al cambio | Revisar la variable `Path` y **abrir una terminal nueva** |
| `JAVA_HOME is not defined correctly` | Falta `JAVA_HOME` | Definirla con la carpeta del JDK (por ejemplo la `jbr` de Android Studio) |
| `Port 8081 was already in use` | Otro programa o un servicio anterior usa el puerto | `netstat -ano \| findstr :8081`, luego `taskkill /PID <número> /F` |
| El celular no llega a los servicios | Firewall o red distinta | Permitir Java en redes privadas y usar la misma red Wi-Fi |
| El emulador no arranca o va muy lento | Virtualización desactivada | Activarla en el BIOS y habilitar Windows Hypervisor Platform |
| `curl` da errores raros | En PowerShell `curl` es un alias | Usar `Invoke-RestMethod` o `curl.exe` |
| Errores de escritura al abrir el proyecto | Carpeta en el Escritorio o en OneDrive | Mover el proyecto a `C:\Proyectos\SiloControl` |
| Clima: «Sin conexión con el servidor» | Emulador API 24 (Android 7), que no reconoce el HTTPS actual | Usar un emulador API 33 |
| `git push` rechaza la contraseña | GitHub ya no la acepta | Iniciar sesión por el navegador con Git Credential Manager o usar `gh auth login` |

## 9. Pendiente

- [ ] Subir el proyecto a GitHub con commits de cada integrante.
- [ ] Armar el tablero de Trello con tareas repartidas.
- [ ] Completar el `README.md`: nombres, URL del repositorio, URL de Trello y las capturas del APK firmado y de la llave `.jks`.
- [ ] Confirmar con el docente si el trabajo es en parejas o de a tres, y si quiere repositorios separados para la app y los microservicios.
- [ ] Subir el código al AVA grupal y activar el AVA individual.
- [ ] No modificar el repositorio después de la fecha límite (da 1.0 automático).
