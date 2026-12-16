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


## Android offline app

The Android APK bundles the web interface under `android/app/src/main/assets/www` and opens it from local app storage. It does not load the Render website and the Android manifest does not request Internet access.

### Orbit Engine Local v0.1

The native Java engine is in `android/app/src/main/java/com/orbitai/app/OrbitEngine.java`. The WebView calls it through the `OrbitEngine` JavaScript bridge. This first milestone provides lightweight intent handling and short-lived topic context entirely on-device.

**Important:** v0.1 is an offline starter engine, not a trained LLM. It does not yet have neural-network weights or open-ended language generation. A later milestone must integrate a compatible small on-device language model and package or download its model weights separately. The app can run without Render or an Internet connection.

### APK builds and Releases

GitHub Actions builds the Android APK. A push to `main` that changes `android/**` runs a build and uploads an Actions artifact. Pushing a version tag such as `v1.0.0` builds the APK and publishes it as an asset in GitHub Releases.
