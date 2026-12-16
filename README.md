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


## Inicio de sesión de Orbit AI

La interfaz ahora exige autenticación antes de mostrar el chat. El módulo `android/app/src/main/assets/www/auth.js` integra Firebase Authentication:
- Google mediante proveedor OAuth.
- Teléfono mediante SMS y código OTP de seis dígitos con reCAPTCHA.
- Correo electrónico y contraseña, con creación de cuenta e inicio de sesión.

### Activación necesaria (una sola vez por proyecto)

1. Crea un proyecto en Firebase Console.
2. En Authentication → Sign-in method, habilita Google, Phone y Email/Password.
3. En Authentication → Settings → Authorized domains, añade el dominio web donde publiques Orbit. Para la aplicación Android WebView que usa WebViewAssetLoader, autoriza también `appassets.androidplatform.net` si Firebase lo solicita.
4. Copia la configuración web pública del proyecto en `android/app/src/main/assets/www/auth-config.js`. Sustituye los valores `REEMPLAZAR_...`; no pongas claves privadas de servidor en este archivo.
5. En Authentication → Phone, revisa las regiones SMS permitidas y configura números de prueba para desarrollo.
6. Publica por HTTPS y prueba cada proveedor. Google OAuth en Android WebView puede requerir integración nativa de Google Sign-In; el flujo web con ventana emergente no está garantizado dentro de todos los WebView.

**Estado importante:** hasta configurar Firebase y autorizar los dominios, la app muestra la pantalla de acceso y bloquea el chat. No se acepta una sesión falsa ni se simula el envío de SMS. El correo usa contraseña; la recuperación de contraseña y el selector visual de todos los prefijos telefónicos aún requieren una siguiente iteración. Las credenciales de Firebase del cliente identifican el proyecto, pero las reglas de seguridad y las restricciones del proyecto deben configurarse en Firebase Console.
