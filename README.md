# PagoFlex
 
App Android (Kotlin + Jetpack Compose) para el caso **PagoFlex** de DSY1105 – Desarrollo de Aplicaciones Móviles.
Reúne en un solo lugar los compromisos de pago de una persona (arriendo, crédito, cuota de club, aporte a fundación),
le muestra los vencimientos, le permite pagar (pago simulado), le entrega comprobantes, historial, indicadores económicos
y le deja recomendar organizaciones. Un ejecutivo (rol Administrador) tiene un panel para administrar personas y cobros.
 
## Integrantes
 
| Integrante | GitHub | Rol en el equipo |
|---|---|---|
| Gonzalo Gallardo | [GonzaloGallardo](https://github.com/Stiven63) | Desarrollador Frontend (UI/UX) |
| Isam Mejias | [H34RTHC0D1NG](https://github.com/H34RTC0D1NG) | Desarrollador Backend |
 
Tablero Trello: [Caso Pago Flex App - Trello](https://trello.com/b/G03wMvG7/app-pago-flex-caso-semestral).
 
## Arquitectura
 
La app no tiene una base de datos de servidor: los datos viven en los microservicios (Spring Boot, MySQL). La app
se comunica solo con el **API Gateway (puerto 8090)**, que enruta cada petición al microservicio correspondiente
usando Eureka.
 
```
UI (Compose)  ->  PagoFlexViewModel (StateFlow)  ->  Repositorio  ->  RetrofitService  ->  API Gateway :8090  ->  Eureka  ->  Microservicios
                                                        │
                                                        └──>  BaseDatos (SQLite local: pagoflex.db)   [caché y modo sin conexión]
```
 
- **Con conexión:** la app consulta al servidor y guarda una copia local.
- **Sin conexión:** la app usa la copia local (SQLite). El inicio de sesión funciona con el PIN guardado en el último ingreso.
- Recuperar el PIN, registrarse, pagar, reportar o recomendar **requiere conexión** con el servidor.
 
### Microservicios que usa la app
 
| Servicio | Puerto | Ruta en el Gateway | Qué hace |
|---|---|---|---|
| Usuarios | 8081 | `/Api/Usuario/**` | Login, registro, perfil, roles, recuperación de PIN |
| Compromisos | 8082 | `/Api/Compromiso/**` | Compromisos, pagos y comprobantes |
| Reportes | 8083 | `/Api/Reporte/**` | Reclamos de clientes y su resolución |
| Referidos | 8084 | `/Api/Recomendaciones/**` | Recomendaciones de organizaciones |
 
Los indicadores económicos (UF, dólar, etc.) se obtienen directamente de `https://mindicador.cl/`.
 
### Estructura del código
 
```
app/src/main/java/com/movil/pagoflex/
├── data/
│   ├── BaseDatos.kt       SQLite (SQLiteOpenHelper), tablas usuarios, compromisos, comprobantes, reportes, recomendaciones
│   ├── Repositorio.kt     une servidor y base local; login, registro, pagos, reportes, sincronización
│   ├── Reglas.kt          reglas de negocio (por ejemplo, si un cobro se puede pagar)
│   └── Validador.kt       RUT, nombre, correo, comuna, teléfono, PIN y hash del PIN
├── model/Modelos.kt       modelos de dominio, enums (Rol, EstadoCompromiso, MedioPago, ...), Fecha, estados de pantalla
├── network/
│   ├── RetrofitService.kt Retrofit contra el Gateway (puerto 8090) y mindicador.cl
│   └── Dtos.kt            DTOs del servidor y mapeo a modelos
├── nativo/Nativo.kt       vibración y compartir texto
├── viewmodel/             PagoFlexViewModel (cliente) y AdminViewModel (administrador)
└── ui/
    ├── components/        componentes reutilizables
    ├── screens/pagoflex/  pantallas de cliente (ingreso, registro, recuperar PIN, inicio, pagos, perfil, ...)
    ├── screens/admin/     pantallas de administración (personas, cobros, reportes)
    └── theme/             colores, tipografía, tema claro/oscuro
```
 
## Roles
 
| Rol | Qué puede hacer |
|---|---|
| **Cliente** | Ver sus compromisos, pagar, reportar un cobro, ver comprobantes e historial, recomendar organizaciones, editar su perfil. |
| **Administrador** | Todo lo del cliente, más el panel de administración: personas, cobros y reportes. |
| **Cobrador** | Panel de cobros y resolución de reportes de clientes. No gestiona personas. |
| **Auditor** | Puede ver el panel en modo lectura, sin cambiar cobros ni personas. |
 
Los permisos se controlan en `Modelos.kt` (`puedeVerPanel`, `puedeGestionarPersonas`, `puedeGestionarCobros`, `puedeResolverReportes`).
 
## Funcionalidades
 
- **Ingreso con RUT y PIN de 4 números.** Tras 3 intentos fallidos la app se bloquea 30 segundos.
- **Registro** de nuevas cuentas (valida RUT con dígito verificador, correo, comuna, teléfono y PIN).
- **Recuperar PIN:** se verifica el RUT y el correo registrados en el servidor, y luego se define un PIN nuevo.
- **Mi mes:** resumen de los compromisos del mes y próximos vencimientos.
- **Mis compromisos y detalle:** estado, cuotas, recargos según el tipo de cobro (arriendo, crédito, club, fundación).
- **Pagar** con tarjeta de débito, tarjeta de crédito o transferencia (simulado). Genera un comprobante.
- **Comprobantes** con número, fecha, hora y medio de pago.
- **Reportar un problema** sobre un cobro (ya pagué, no reconozco el cobro, monto incorrecto, otro). El compromiso pasa a "En revisión".
- **Historial y logros.**
- **Indicadores económicos** desde mindicador.cl.
- **Recomendar** organizaciones (máximo de recomendaciones por cliente, con seguimiento de estado).
- **Mi perfil:** editar datos y cambiar el PIN; se puede eliminar la cuenta.
- **Ajustes de accesibilidad:** texto grande, alto contraste y ocultar montos.
- **Panel de administración:** agregar, activar/desactivar y cambiar el rol de personas; crear cobros; resolver reportes (rechazar, anular o marcar como pagado).
 
### Recursos nativos
 
- **Vibración** al completar o fallar una operación.
- **Compartir** texto (por ejemplo, un comprobante).
 
## Cuentas de prueba
 
Al abrir la app por primera vez se crea la base local con estos datos (PIN **1234** en todas):
 
| Rol | RUT | PIN |
|---|---|---|
| Cliente | 15.834.207-3 | 1234 |
| Administrador | 11.111.111-1 | 1234 |
 
Los botones "Cliente" y "Administrador" de la pantalla de ingreso completan esos RUT.
Para crear otra cuenta, usa **Crear cuenta** (requiere que el servidor esté encendido).
 
## Configuración
 
El archivo `local.properties` (no se sube al repositorio) define la dirección del servidor:
 
```properties
sdk.dir=C\:\\Users\\<usuario>\\AppData\\Local\\Android\\Sdk
 
# Túnel de VS Code. Deja {puerto} tal cual: la app lo reemplaza por 8090.
servidor.tunel=https://<id-del-tunel>-{puerto}.<region>.devtunnels.ms/
```
 
- Si `servidor.tunel` está vacío, la app usa `servidor.api` (por defecto `http://10.0.2.2`, o sea, el computador desde el emulador) con el puerto 8090.
- Para compartir el servidor desde otro computador, solo debe estar público el **puerto 8090** en VS Code.
  Eureka (8761) no debe exponerse.
 
## Cómo ejecutar
 
### 1. Servidor (microservicios)
 
Encender en este orden, cada uno con `mvn spring-boot:run`:
 
1. **Eureka** (`http://localhost:8761`, usuario `eureka`).
2. **Usuarios**, **Compromisos**, **Reportes** y **Referidos**. Necesitan MySQL encendido en `localhost:3306`.
3. **Gateway** (`http://localhost:8090`).
 
Verifica que el servidor responda, por ejemplo: `https://<tu-tunel>-8090.../Api/Usuario/Listar`.
 
### 2. App
 
1. Abrir la carpeta en Android Studio y esperar el *Gradle Sync*.
2. Ejecutar en un emulador o teléfono con Android 7.0 (API 24) o superior.
3. Pruebas unitarias: `./gradlew testDebugUnitTest`.
 
Si Gradle avisa que no encuentra la versión de KSP, cambia `ksp` en `gradle/libs.versions.toml` por la que sugiera Android Studio.
 
### Generar el APK firmado
 
El APK firmado está en `Extención/APK/app-release.apk`. Para generarlo de nuevo, usa **Build > Generate Signed App Bundle / APK** con el almacén de la carpeta `Extención/Llave/`.
Las contraseñas del almacén no están en este README: se guardan en `Extención/Llave/keystore.properties`.
 
## Seguridad
 
- El PIN no se guarda en texto plano. El servidor lo guarda con BCrypt.
- La copia local guarda un hash SHA-256 del PIN combinado con el RUT.
- El bloqueo de 3 intentos es solo de la app; el servidor todavía no limita intentos.
 
### Limitaciones conocidas
 
- No hay autenticación con token (JWT): el servidor no sabe quién hace cada petición.
- El hash local del PIN (SHA-256) es rápido de atacar si alguien obtiene la base del teléfono.
- El PIN tiene 4 dígitos: es fácil de adivinar sin un límite de intentos en el servidor.
- Las notificaciones de vencimiento y la cámara para la foto de perfil **no están implementadas** en esta versión.
- Pagar, reportar y recomendar necesitan conexión con el servidor.
 
## Pruebas
 
- Pruebas unitarias en `app/src/test/`: validaciones (RUT, PIN, correo, comuna, teléfono), reglas de negocio,
  modelos y permisos por rol, mapeo de DTOs, scripts SQL de la base local, y los ViewModels de cliente y administrador.
- Hay 80 pruebas en total.
