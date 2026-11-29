# Registro de Tumores de Mama — Aplicación Android Nativa (Kotlin + Jetpack Compose)

Aplicación Android nativa (Material 3, minSdk 26, targetSdk 35) para la gestión clínica de pacientes con cáncer de mama y estimación de riesgo de recidiva a 10 años, conectada al backend existente en PHP + MySQL/MariaDB (`tumor`).

## 1. Configuración de la URL Base
Editar `android/app/build.gradle.kts` en el bloque `buildTypes`:

```kotlin
buildTypes {
    debug {
        buildConfigField("String", "BASE_URL", "\"https://tu-servidor-pruebas.local/tumor/\"")
    }
    release {
        buildConfigField("String", "BASE_URL", "\"https://tu-dominio-clinico.org/tumor/\"")
    }
}
```
> En `release`, el tráfico HTTP sin cifrar está bloqueado mediante `res/xml/network_security_config.xml` (`cleartextTrafficPermitted="false"`).

## 2. Ejecución en Android Studio
1. Abrir la carpeta `android/` con **Android Studio Ladybug / Meerkat** o superior.
2. Esperar la sincronización de Gradle (JDK 17 requerido).
3. Ejecutar pruebas unitarias del motor de riesgo:
   ```bash
   ./gradlew testDebugUnitTest
   ```
4. Instalar en emulador o dispositivo físico:
   ```bash
   ./gradlew installDebug
   ```

## 3. Generación del APK Firmado (`assembleRelease`)

### Paso A: Crear el Keystore de firma
```bash
keytool -genkeypair -v \
  -keystore release-keystore.jks \
  -keyalg RSA -keysize 2048 -validity 10000 \
  -alias registro_tumores_key
```

### Paso B: Configurar `signingConfigs` en `app/build.gradle.kts` (usando variables de entorno o `keystore.properties` fuera de Git)
```kotlin
signingConfigs {
    create("release") {
        storeFile = file(System.getenv("KEYSTORE_PATH") ?: "release-keystore.jks")
        storePassword = System.getenv("KEYSTORE_PASSWORD")
        keyAlias = System.getenv("KEY_ALIAS") ?: "registro_tumores_key"
        keyPassword = System.getenv("KEY_PASSWORD")
    }
}
```
Y asignar `signingConfig = signingConfigs.getByName("release")` dentro de `buildTypes.release`.

### Paso C: Compilar el APK optimizado con R8/ProGuard
```bash
./gradlew clean assembleRelease
```
El APK firmado quedará en:
`app/build/outputs/apk/release/app-release.apk`
