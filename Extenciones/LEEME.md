# Firma, APK y llave de PagoFlex

```
Firma-APK-PagoFlex/
├── 1-APK/
│   └── PagoFlex-v1.0-release.apk     APK release firmado (se instala en el emulador o en un teléfono)
├── 2-Llave/
│   ├── pagoflex-release.jks          Llave (keystore) con la que se firma la app
│   └── keystore.properties           Contraseñas y alias que usa Gradle para firmar
├── 3-Firma/
│   ├── pagoflex-certificado.pem      Certificado público de la llave
│   ├── detalle-llave.txt             Salida de keytool -list -v (huellas SHA-1 / SHA-256)
│   └── verificacion-firma.txt        Comprobación: el APK está firmado con esta llave
├── generar-apk.bat                   Vuelve a generar el APK firmado (Windows)
└── LEEME.md
```

## Datos de la llave

| Dato | Valor |
|---|---|
| Archivo | `pagoflex-release.jks` (formato JKS) |
| Alias | `pagoflex` |
| Contraseña del keystore | `PagoFlex2026` |
| Contraseña de la llave | `PagoFlex2026` |
| Algoritmo | RSA 2048 bits, SHA384withRSA |
| Vigencia | 24-11-2026 al 11-04-2054 |
| SHA-256 | `AD:54:18:44:C3:F0:41:18:20:A6:CA:26:BB:20:D1:7C:FF:C3:BC:DC:9B:E9:2B:48:21:A4:8F:FE:14:BD:80:88` |

## Cómo se generó (para explicarlo en la defensa)

**1. Crear la llave** (Android Studio: `Build > Generate Signed App Bundle or APK > APK > Create new...`, o por consola):
```
keytool -genkeypair -v -keystore pagoflex-release.jks -storetype JKS -alias pagoflex ^
  -keyalg RSA -keysize 2048 -validity 10000 ^
  -dname "CN=PagoFlex, OU=DSY1105, O=Duoc UC, L=Santiago, ST=RM, C=CL"
```

**2. Configurar la firma en `app/build.gradle.kts`**: Gradle lee `keystore.properties` y firma el `release`:
```kotlin
signingConfigs {
    create("release") {
        storeFile = rootProject.file(firma.getProperty("storeFile", "pagoflex-release.jks"))
        storePassword = firma.getProperty("storePassword")
        keyAlias = firma.getProperty("keyAlias")
        keyPassword = firma.getProperty("keyPassword")
    }
}
buildTypes { release { signingConfig = signingConfigs.getByName("release") } }
```

**3. Generar el APK**: `Build > Generate Signed App Bundle or APK > APK > release`, o `gradlew assembleRelease`.

## Importante: para volver a generar el APK

Gradle busca `keystore.properties` y `pagoflex-release.jks` **en la raíz del proyecto** (junto a `settings.gradle.kts`). En tu repositorio solo están dentro de `Extención/Llave`, así que si alguien clona el repo y compila el release, **la firma falla** (no encuentra las contraseñas).

Solución: copia los dos archivos de `2-Llave/` a la raíz del proyecto, o usa `generar-apk.bat`, que lo hace solo:
1. Copia la carpeta `Firma-APK-PagoFlex` dentro de la carpeta del proyecto (al lado de `gradlew.bat`).
2. Doble clic en `generar-apk.bat`.
3. El APK nuevo queda en `1-APK/PagoFlex-v1.0-release.apk`.

## Cómo comprobar la firma

```
keytool -list -v -keystore 2-Llave\pagoflex-release.jks -alias pagoflex
apksigner verify --print-certs 1-APK\PagoFlex-v1.0-release.apk
```
`apksigner` está en `%LOCALAPPDATA%\Android\Sdk\build-tools\<versión>\`. El SHA-256 que muestran los dos comandos debe ser el mismo.

## Instalar el APK

- **Emulador:** arrastra el `.apk` a la ventana del emulador.
- **Teléfono:** cópialo al teléfono, ábrelo y acepta "instalar apps de origen desconocido".

Recuerda que la app necesita los microservicios encendidos. El APK usa la dirección que tenía `servidor.api` en tu `local.properties` al compilarse (`http://10.0.2.2` por defecto, que solo sirve en el emulador).
