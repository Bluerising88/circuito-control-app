# Changelog

## [0.1.8] — 2026-11-27

- Opciones OK / Regular / Malo con color apagado e iluminación al elegir.
- Cámara al lado de cada ítem; límite de 5 fotos en todo el check-list.
- Aviso «Límite de fotos alcanzado» (3 s) si se intenta pasar del tope.

## [0.1.7] — 2026-11-23

- Check-list ordenado A–Z por etiqueta.
- Buscador de ítem (sin distinguir mayúsculas ni tildes).

## [0.1.6] — 2026-11-19

- Check-list solo de los asignados al usuario desde el portal.
- Hasta 5 fotos por check-list (cámara o galería).

## [0.1.5] — 2026-11-19

- UI más pulida: tipografía, tarjetas, barra con íconos, login con marca, chips de estado y formularios agrupados (deja de verse “alpha”).

## [0.1.4] — 2026-11-19

- Mantenimiento: con varias órdenes, primero se elige cuál registrar (como en la web) y recién ahí van observación y costo.
- Tras registrar una orden, si quedan más se sigue en la lista del móvil.

## [0.1.3] — 2026-11-19

- APK de release firmado (el 0.1.2 iba sin firma y Android lo rechazaba al instalar).

## [0.1.2] — 2026-11-19

- Contraste del login y campos de texto (legibles en claro y oscuro).
- Ojo para mostrar u ocultar la contraseña.
- Botón Ingresar con texto blanco sobre teal.

## [0.1.1] — 2026-11-19

- Sin campo «Servidor» en el login: la app apunta a `https://portal.monitor.com.py`.
- Desarrollo local opcional solo con `circuito.apiDev` en `local.properties`.

## [0.1.0] — 2026-11-19

Primera versión usable (app interna, sin tiendas).

- Login con usuario/clave; token guardado en el dispositivo.
- Rol **CHECKLIST**: pendientes → formulario de ítems → envío.
- Rol **MANTENIMIENTO**: pendientes → órdenes → registrar trabajo.
- Paquete debug: `py.com.monitor.circuito.dev`.
