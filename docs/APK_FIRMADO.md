# Cómo se generó el APK firmado

## 1. Crear la llave (una sola vez)

```bash
keytool -genkeypair -keystore keystore/silocontrol.jks -storetype JKS -alias silocontrol \
  -keyalg RSA -keysize 2048 -validity 10000 \
  -dname "CN=SiloControl, OU=DSY1105, O=Duoc UC, L=Melipilla, ST=Region Metropolitana, C=CL"
```

Alternativa en Android Studio: *Build > Generate Signed Bundle / APK > APK > Create new...*

## 2. Configurar la firma

`keystore.properties` (raíz del proyecto) guarda la ruta, el alias y las contraseñas:

```properties
storeFile=keystore/silocontrol.jks
storePassword=...
keyAlias=silocontrol
keyPassword=...
```

`app/build.gradle.kts` lee ese archivo y define `signingConfigs.release`, que se asigna al `buildType` release.

## 3. Generar el APK

```bash
./gradlew assembleRelease
```

Resultado: `app/build/outputs/apk/release/app-release.apk` (queda firmado automáticamente).

## 4. Verificar la firma

```bash
keytool -printcert -jarfile app/build/outputs/apk/release/app-release.apk
# o, con las build-tools de Android:
apksigner verify --print-certs app/build/outputs/apk/release/app-release.apk
```

Debe mostrar `CN=SiloControl` y la huella SHA-256 de la llave.

## 5. Instalarlo

`adb install app/build/outputs/apk/release/app-release.apk` (con los microservicios accesibles desde el celular, ver README).

> Llave solo para el curso: su contraseña está en el repositorio. Para publicar una app real se genera otra llave y se guarda fuera del repositorio.
