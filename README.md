# App Circuito de control

App Android **interna** (no va a Play Store). Se instala a mano desde el [release de GitHub](https://github.com/Bluerising88/circuito-control-app/releases).

Versión actual: **0.1.0** (`version.properties`).

## Qué hace

1. **Login** (usuario/clave) → guarda el token.
2. Según el **rol** del usuario (creado en el portal → Circuito → Configuración de la app):
   - **CHECKLIST**: lista pendientes → formulario → guarda check-list.
   - **MANTENIMIENTO**: pendientes → órdenes abiertas → registra trabajo.
3. URL del servidor configurable en la pantalla de login.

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

## Probar contra el backend local

El backend en 8081 necesita el secreto JWT de esta app (distinto del chofer y del portal):

```text
--app.circuito-app.jwt.secret=<al-menos-32-caracteres-al-azar>
```

o variable de entorno `APP_CIRCUITO_APP_JWT_SECRET`. Sin él, el login responde que la app no está habilitada.

También: SQL `circuito_control_app_usuarios` ya corrido, y usuarios creados en el portal (rol Checklist y/o Mantenimiento).

### Emulador

Default debug: `http://10.0.2.2:8081` (la PC desde el emulador).

### Teléfono físico

```powershell
adb reverse tcp:8081 tcp:8081
```

En la app, servidor: `http://127.0.0.1:8081`  
(o la IP de la PC en la red Wi‑Fi, sin reverse).

No uses la app del chofer ni su `local.properties`: este proyecto es hermano (`app-circuito-control/`), paquete y JWT distintos.

## API

Base: `/api/circuito-app/v1` — ver [docs/circuito-control-app/contrato-api.md](../docs/circuito-control-app/contrato-api.md).

## Versionado y releases

- `version.properties`: `versionCode` / `versionName`.
- Tag Git: `v<versionName>` (p. ej. `v0.1.0`).
- Release en GitHub con el APK adjunto (app interna; no hay tienda).
- Historial: [CHANGELOG.md](CHANGELOG.md).

## Relación con el monorepo

El código vive en `grupomatiz/app-circuito-control/`. El repo dedicado [Bluerising88/circuito-control-app](https://github.com/Bluerising88/circuito-control-app) publica el APK para descarga.
