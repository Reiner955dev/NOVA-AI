# Orbit AI

Interfaz web experimental para un asistente con modelos conceptuales, chat de demostración, memoria local y monitor de recursos del navegador.

## Ejecutar
- Node.js 18+
- `npm install`
- `npm start`

Abrir `http://localhost:10000`.

## Estado actual
Los modelos Orbit Core, Orbit Nova, Orbit Logic, Orbit Code y Orbit Vision son perfiles de demostración. No son modelos de IA entrenados ni están conectados a un proveedor de inferencia. Las respuestas actuales son simuladas.

La memoria se guarda en localStorage del navegador. El monitor muestra almacenamiento web y, cuando el navegador lo permite, el heap de JavaScript. Una página web no puede medir la RAM física total del dispositivo.

## Render
Servicio Node, comando de build `npm install`, comando de inicio `npm start`, health check `/health`.
