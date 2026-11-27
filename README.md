# App Circuito de control

App Android **interna** (no va a Play Store). Se instala a mano desde el [release de GitHub](https://github.com/Bluerising88/circuito-control-app/releases).

Versión actual: **0.1.8** (`version.properties`).

## Qué hace

1. **Login** (usuario/clave) → guarda el token. Habla con **https://portal.monitor.com.py** (fijo; no se elige servidor en pantalla).
2. Según el **rol** del usuario (creado en el portal → Circuito → Configuración de la app):
   - **CHECKLIST**: lista pendientes → formulario → guarda check-list.
   - **MANTENIMIENTO**: pendientes → órdenes abiertas → registra trabajo.

No incluye aprobar / listo para viaje (eso queda en el portal).

## Descargar e instalar (sideload)

1. Abrí el [último release](https://github.com/Bluerising88/circuito-control-app/releases/latest).
2. Descargá `circuito-control-app.apk` (o `circuito-control-app-<versionCode>.apk`).
3. En el teléfono: permitir **Instalar apps desconocidas** para el navegador / administrador de archivos.
4. Abrí el APK e instalá.

Paquete debug: `py.com.monitor.circuito.dev` (se puede instalar junto a una futura release sin `.dev`).

## Compilar en esta PC

Requisitos: JDK 17+, Android SDK en `%LOCALAPPDATA%\Android\Sdk`.

```powershell
cd app-circuito-control
copy local.properties.example local.properties
# Editar sdk.dir y, si hace falta, circuito.apiDev

.\gradlew.bat :androidApp:assembleDebug
```

APK: `androidApp\build\outputs\apk\debug\androidApp-debug.apk`

```powershell
adb install -r androidApp\build\outputs\apk\debug\androidApp-debug.apk
```

## Backend

En producción la app usa el portal. El servidor necesita `APP_CIRCUITO_APP_JWT_SECRET` (≥32 caracteres, distinto del JWT del portal y del chofer) y el SQL `circuito_control_app_usuarios` corrido.

### Desarrollo local (opcional)

En `local.properties`:

```text
circuito.apiDev=http://10.0.2.2:8081
```

Sin esa línea, debug y release apuntan a producción. No uses la app del chofer ni su `local.properties`.

## API

Base: `/api/circuito-app/v1` — ver [docs/circuito-control-app/contrato-api.md](../docs/circuito-control-app/contrato-api.md).

## Versionado y releases

- `version.properties`: `versionCode` / `versionName`.
- Tag Git: `v<versionName>` (p. ej. `v0.1.0`).
- Release en GitHub con el APK **firmado** adjunto (app interna; no hay tienda).
- Firma: `circuito.firma` en `~/.gradle/gradle.properties` apunta a un `.properties` fuera del repo (`storeFile`, `storePassword`, `keyAlias`, `keyPassword`). Sin eso, `assembleRelease` corta.
- Historial: [CHANGELOG.md](CHANGELOG.md).

## Relación con el monorepo

El código vive en `grupomatiz/app-circuito-control/`. El repo dedicado [Bluerising88/circuito-control-app](https://github.com/Bluerising88/circuito-control-app) publica el APK para descarga.
