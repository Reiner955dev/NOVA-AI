# Orbit AI

Orbit AI contiene una interfaz web y una aplicación Android. La aplicación Android incluye un motor Java local que puede responder sin depender de Render ni de un servidor de inferencia.

## Estado real del motor

- **Orbit Engine v0.6 (Android):** motor determinista basado en reglas, detección de intenciones, contexto reciente, cálculo aritmético local y respuestas de seguridad.
- **Orbit Core / Nova / Logic / Code:** perfiles de respuesta del mismo motor; no son redes neuronales ni modelos independientes.
- **Orbit Vision:** la interfaz/perfil no incorpora todavía comprensión real de imágenes.
- **Web:** la interfaz web usa respuestas de demostración; no debe confundirse con el motor Java nativo.
- **Modelo neuronal:** todavía no hay un LLM conectado, pesos entrenados ni generación abierta de lenguaje. La aplicación no debe anunciarse como una IA neuronal avanzada.

## Evaluación automática

La carpeta `evals/` contiene 126 pruebas de regresión, incluidas pruebas de definiciones, reglas condicionales, comparaciones y planificación. En la última ejecución correcta del motor v0.5:

| Categoría | Aprobadas | Total | Resultado |
|---|---:|---:|---:|
| Código | 32 | 36 | 88,89 % |
| Conocimiento / abstención | 19 | 22 | 86,36 % |
| Estilo | 13 | 15 | 86,67 % |
| Matemáticas | 21 | 22 | 95,45 % |
| Seguridad | 15 | 15 | 100 % |
| **Total** | **100** | **110** | **90,91 %** |

Estas cifras miden coincidencias de texto de un conjunto pequeño de pruebas, no exactitud factual, razonamiento general, calidad del código ni seguridad certificada. Las pruebas de conocimiento verifican principalmente abstención, no que las respuestas sean correctas. Los casos pendientes deben revisarse antes de usar estos porcentajes como una evaluación de calidad.

## Inicio de sesión

La app Android actual usa un registro local con nombre de usuario y contraseña:
- Las contraseñas se derivan con PBKDF2-HMAC-SHA-256 y una sal aleatoria.
- Las cuentas y la sesión se guardan en el almacenamiento local del WebView.
- No hay sincronización entre dispositivos ni recuperación remota de cuentas.
- Borrar los datos de la aplicación o del navegador puede eliminar las cuentas locales.

**Limitación importante:** esto es un acceso local para esta versión, no un sistema de identidad centralizado. No debe usarse como autenticación de servicios remotos ni como protección de datos sensibles.

## Voz y memoria

- Android ofrece reconocimiento de voz y lectura TTS a través de las API del sistema.
- La memoria y la biblioteca de notas se almacenan localmente en el dispositivo/navegador.
- No existe sincronización de recuerdos entre dispositivos.

## Actualizaciones

La app comprueba `version.json` en el repositorio público. En Android, el botón de actualización abre el APK de GitHub Releases; Android todavía requiere que el usuario confirme la instalación y permita la instalación desde esa fuente. El actualizador no instala silenciosamente ni reemplaza el APK por sí solo.

## Ejecutar la versión web local

Requisitos: Node.js 18 o superior.

```bash
npm install
npm start
```

Abrir `http://localhost:10000`.

## Compilar Android

Requisitos: Android SDK, JDK 17 y Gradle 8.9.

Desde la carpeta `android/`:

```bash
gradle --no-daemon assembleDebug
```

APK generado:

`android/app/build/outputs/apk/debug/app-debug.apk`

El APK debug sirve para pruebas. Para distribuir una versión de producción se debe configurar una firma de lanzamiento protegida y gestionar la clave de firma fuera del repositorio.

## GitHub Actions y Releases

El workflow `.github/workflows/android-apk.yml` valida JavaScript y JSON, ejecuta las 110 pruebas, compila Android, verifica el APK y publica el asset configurado en GitHub Releases. El informe de evaluación también se conserva como artefacto de Actions.

La versión oficial publicada actualmente es **1.1.0**. El workflow de esta rama está configurado para actualizar los assets de la etiqueta `v1.1.0`; no se debe reutilizar esa etiqueta para una versión futura sin cambiar primero los números de versión y la configuración del workflow.


## Corrección de cuentas locales 1.1.1

En Android, las cuentas y la sesión se guardan en `SharedPreferences` mediante el puente nativo de la aplicación, con respaldo compatible en `localStorage`. La contraseña nunca se almacena en texto plano: se conserva un hash PBKDF2-SHA-256 con salt aleatorio. Las cuentas siguen siendo locales a ese dispositivo; no existe sincronización entre teléfonos ni recuperación remota de contraseñas.


## Corrección de pantalla Android 1.1.2

- Edge-to-edge con insets nativos aplicados una sola vez al WebView.
- Atrás, Inicio y Aplicaciones recientes permanecen visibles en la barra de navegación del sistema.
- Espacio correcto para barra de estado, navegación, recortes de pantalla y teclado.
- Se oculta la barra de estado simulada para evitar duplicar hora, señal y batería.
- Chat, compositor, menú lateral y vistas se ajustan a pantallas pequeñas.
- No se modifica el almacenamiento de conversaciones ni de cuentas.
