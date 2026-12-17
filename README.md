<div align="center">
  <img src="android/app/src/main/assets/www/logo.svg" width="112" height="112" alt="Logo oficial de Orbit AI">
  <h1>Orbit AI</h1>
  <p><strong>Tu espacio inteligente para conversar, aprender, crear y organizar ideas.</strong></p>
  <p>Aplicación Android + interfaz web · Motor cognitivo modular Java · Proyecto independiente</p>
</div>

---

## 1. ¿Qué es Orbit AI?

**Orbit AI** es una aplicación con interfaz de chat, herramientas de organización y un motor local desarrollado en Java para Android. El proyecto reúne una aplicación Android basada en WebView, una interfaz web y componentes nativos que permiten utilizar determinadas funciones sin depender de Render ni de un servidor de inferencia.

La intención del proyecto es construir una experiencia propia, modular y ampliable. La interfaz está diseñada para que el usuario pueda iniciar conversaciones, consultar chats recientes, elegir un perfil de respuesta, utilizar voz y administrar información guardada en el dispositivo.

> **Transparencia sobre la IA:** la versión actual incorpora un motor simbólico y determinista basado en reglas. No contiene todavía un modelo neuronal/LLM entrenado ni pesos de un modelo generativo. Los nombres Orbit Core, Orbit Nova, Orbit Logic y Orbit Code identifican perfiles del mismo motor; no son cuatro redes neuronales independientes.

## Motor cognitivo modular v0.7

Orbit incorpora un coordinador local que clasifica solicitudes y las deriva a 12 especialistas ligeros: matemáticas, programación, lógica, aprendizaje, planificación, creatividad, redacción, comparación, memoria/contexto, investigación, conversación y asistencia general. Estos especialistas son módulos deterministas de software, no 12 modelos neuronales independientes. El motor matemático admite operaciones aritméticas, potencias, módulo, constantes y funciones como `sqrt`, `abs`, `sin`, `cos`, `tan`, `log` y `ln`. El sistema informa de la especialidad seleccionada; ese porcentaje mide coincidencia de intención, no exactitud de la respuesta.

**Límite importante:** este avance mejora el razonamiento local estructurado, pero no convierte por sí solo Orbit en un LLM generativo. Para respuestas abiertas de nivel avanzado hará falta integrar un modelo neuronal real (local con sus pesos o un servicio de inferencia), además de evaluar privacidad, memoria y consumo del teléfono.

## 2. Identidad visual y logo

El símbolo oficial representa una órbita alrededor de un núcleo luminoso. Se utiliza en la pantalla de carga, el encabezado de la aplicación, el icono de Android y la documentación del proyecto.

- **Logo vectorial:** `android/app/src/main/assets/www/logo.svg`.
- **Copia para web:** `public/logo.svg`.
- **Icono Android:** `android/app/src/main/res/drawable/orbit_launcher.xml`.
- **Nombre de la aplicación:** Orbit AI.
- **Estilo de interfaz:** tema oscuro, contraste alto, acentos suaves y componentes adaptables.

Los archivos SVG permiten mantener el símbolo nítido en diferentes tamaños. El icono Android es un vector nativo para que el lanzador del teléfono no dependa de cargar una imagen desde Internet.

## 3. Funciones principales

### Chat y conversaciones

- Crear conversaciones nuevas.
- Consultar una lista de conversaciones recientes.
- Volver a abrir una conversación guardada.
- Mantener mensajes asociados a su conversación.
- Mostrar el perfil de respuesta seleccionado en el compositor.
- Presentar respuestas con una estructura sencilla y legible.

Los chats se guardan en el almacenamiento local del navegador/WebView. No existe sincronización de conversaciones entre dispositivos o una copia remota automática. Si se borran los datos de la aplicación, se desinstala la app o se limpia el almacenamiento del WebView, los chats locales pueden perderse.

### Perfiles del motor

La interfaz incluye perfiles con distintos enfoques:

| Perfil | Enfoque previsto | Estado real |
|---|---|---|
| Orbit Core | Conversación y asistencia general | Perfil del motor simbólico |
| Orbit Nova | Creatividad e ideas | Perfil del motor simbólico |
| Orbit Logic | Explicaciones y razonamiento ordenado | Perfil del motor simbólico |
| Orbit Code | Ayuda conceptual de programación | Perfil del motor simbólico |
| Orbit Vision | Funciones visuales | Reservado para una futura implementación |

Los perfiles cambian el enfoque de las respuestas y el enrutamiento disponible. No descargan ni ejecutan modelos de IA separados. Orbit Vision todavía no comprende imágenes.

### Motor local Android

En Android, la interfaz se comunica con el código Java nativo mediante un puente controlado de WebView. El núcleo está organizado para separar la interacción de la interfaz y la lógica local.

Entre sus capacidades actuales se encuentran:

- Detección de determinadas intenciones mediante reglas.
- Respuestas estructuradas para casos conocidos.
- Cálculos aritméticos locales en los casos admitidos.
- Reglas condicionales y relaciones lógicas sencillas.
- Base de conocimiento pequeña y explícita.
- Planificación de tareas y proyectos por etapas.
- Comparaciones cuando existe información suficiente.
- Contexto conversacional reciente dentro de los límites implementados.
- Respuestas de seguridad para determinados patrones.

El razonamiento es determinista: ante una entrada similar y el mismo estado, el motor aplica reglas programadas. No debe confundirse con comprensión humana, razonamiento general ilimitado ni generación neuronal abierta.

### Voz y lectura

En Android se integran funciones del sistema operativo:

- Reconocimiento de voz para dictar mensajes, sujeto a la disponibilidad del servicio de reconocimiento instalado.
- Lectura de respuestas mediante Text-to-Speech (TTS).
- Selección de voces disponibles en el dispositivo.
- Ajuste de velocidad y tono cuando la voz instalada lo permite.

La disponibilidad, el idioma y la calidad de las voces dependen de Android y de los paquetes de voz instalados. El reconocimiento de voz puede requerir conexión o servicios adicionales del sistema.

### Memoria y biblioteca

La aplicación dispone de áreas para recuerdos y notas:

- Guardar recuerdos explícitos.
- Consultar y eliminar elementos guardados.
- Guardar notas en la biblioteca.
- Mantener esos datos en el almacenamiento local.

La memoria no es una base de datos semántica avanzada ni una sincronización en la nube. No se debe asumir que el motor recupera automáticamente todos los datos históricos o que recuerda información entre dispositivos.

### Perfil y cuentas locales

La aplicación Android incluye registro e inicio de sesión con nombre de usuario y contraseña local.

- El nombre de usuario se normaliza y valida.
- Se exige una contraseña de al menos ocho caracteres.
- La contraseña no se almacena en texto plano.
- Se deriva un hash mediante PBKDF2-HMAC-SHA-256 con salt aleatorio e iteraciones configuradas en el código.
- Android guarda la información de la cuenta y la sesión mediante SharedPreferences privadas a la aplicación.
- Se mantiene compatibilidad/migración con datos anteriores de localStorage cuando están disponibles.

**Estas cuentas son locales al dispositivo.** No hay servidor de identidad, recuperación remota de contraseña, inicio de sesión sincronizado ni autenticación centralizada. No se deben utilizar para proteger servicios externos o información altamente sensible. La protección del hash no convierte el almacenamiento local en un sistema de autenticación empresarial.

### Ajustes y sistema

La aplicación contiene controles de voz y pantallas para consultar el almacenamiento web y, cuando el navegador lo expone, el heap de JavaScript.

La medición del heap no representa toda la RAM física del teléfono. Una página web normal no puede medir libremente todos los recursos del sistema Android.

## 4. Arquitectura del proyecto

La aplicación Android combina:

1. **Interfaz web local:** HTML, CSS y JavaScript empaquetados en los assets de Android.
2. **WebView:** muestra la interfaz y permite la comunicación con funciones nativas autorizadas.
3. **Puente Android:** expone operaciones concretas a JavaScript.
4. **Orbit Engine:** motor local Java que procesa las solicitudes admitidas.
5. **Almacenamiento:** datos de conversación y biblioteca en almacenamiento local web; cuentas/sesión Android en SharedPreferences.
6. **Servicios del sistema:** reconocimiento de voz y Text-to-Speech.

### Archivos y carpetas relevantes

| Ruta | Responsabilidad |
|---|---|
| `android/app/src/main/java/com/orbitai/app/MainActivity.java` | Actividad Android, WebView, insets y puente nativo |
| `android/app/src/main/assets/www/index.html` | Interfaz empaquetada para Android |
| `android/app/src/main/assets/www/styles.css` | Estilos y diseño adaptable Android |
| `android/app/src/main/assets/www/app.js` | Chat, navegación, memoria, biblioteca y controles |
| `android/app/src/main/assets/www/auth.js` | Registro, inicio de sesión y sesión local |
| `android/app/src/main/assets/www/logo.svg` | Logo vectorial de Orbit AI |
| `android/app/src/main/assets/www/version.json` | Versión y notas para Android |
| `public/` | Interfaz web y recursos web |
| `server.js` | Servidor Express para servir la versión web y sus rutas básicas |
| `evals/` | Casos y herramientas de evaluación del motor |
| `.github/workflows/android-apk.yml` | Validación, evaluación y compilación Android |

La aplicación Android carga sus recursos desde los assets locales mediante AndroidX WebKit WebViewAssetLoader. El motor local no necesita Render para responder dentro del APK.

## 5. Compatibilidad y diseño móvil

La interfaz se adapta a diferentes tamaños de pantalla y utiliza los insets nativos de Android para respetar las áreas reservadas por el sistema.

La versión 1.1.2 incluye ajustes para:

- Barra de estado superior del teléfono.
- Barra de navegación inferior, incluidos los controles Atrás, Inicio y Aplicaciones recientes.
- Teclado virtual y espacio del compositor.
- Recortes de pantalla y áreas seguras.
- Menú lateral y vistas desplazables.
- Pantallas móviles estrechas.

La visibilidad y el estilo de las barras del sistema pueden variar según el fabricante, la versión de Android y el modo de navegación configurado por el usuario.

## 6. Privacidad y almacenamiento

Orbit AI mantiene la información local en el dispositivo en esta versión. No se anuncia sincronización remota.

| Información | Ubicación / comportamiento |
|---|---|
| Cuentas y sesión Android | SharedPreferences privadas de la aplicación |
| Hash de contraseña | PBKDF2-HMAC-SHA-256 con salt aleatorio |
| Chats | Almacenamiento local WebView |
| Recuerdos y biblioteca | Almacenamiento local web |
| Preferencias de voz | Almacenamiento local de la interfaz |

### Recomendaciones importantes

- No borres el almacenamiento ni los datos de Orbit AI si deseas conservar chats o cuentas.
- Desinstalar la aplicación puede eliminar los datos locales.
- No compartas tu contraseña.
- No guardes secretos, claves privadas o información bancaria en recuerdos.
- La cuenta local no sirve para iniciar sesión en otros dispositivos.
- No hay recuperación de cuenta en un servidor remoto.

## 7. Evaluaciones y calidad

El directorio `evals/` contiene una batería de **126 casos de regresión** para comprobar comportamientos programados del motor. Incluye categorías como programación, matemáticas, conocimiento/abstención, estilo y seguridad.

El flujo automatizado:

1. Prepara Python y Java.
2. Compila el motor Java utilizado por el evaluador.
3. Ejecuta los casos de prueba.
4. Genera informes en formato Markdown y JSON.
5. Compila el APK de Android.
6. Verifica que el archivo APK exista y no esté vacío.
7. Calcula una suma SHA-256.
8. Publica el APK y el informe como artefactos de GitHub Actions.

Los resultados de estas pruebas son indicadores de regresión para los casos definidos. **No equivalen a una certificación independiente**, no demuestran exactitud factual general, no prueban todas las conversaciones posibles y no convierten el motor en una IA neuronal.

Para consultar el resultado de una compilación, abre la pestaña Actions del repositorio y revisa el informe de evaluación generado por esa ejecución.

## 8. Novedades de la versión 1.1.2

### Adaptación Android

- Se corrigió el tratamiento de las áreas reservadas del sistema.
- Se mantiene visible la navegación de Android.
- Se ajustó el espacio superior e inferior del WebView.
- Se contempló el teclado virtual y los recortes de pantalla.
- Se ocultó la barra de estado simulada de la página Android para evitar duplicar la información que ya muestra el teléfono.
- Se ajustó el diseño del chat, el menú lateral y el compositor para pantallas pequeñas.

### Identidad visual y documentación

- Se utiliza el símbolo vectorial oficial de Orbit AI en la interfaz.
- Se mantiene el icono vectorial nativo para Android.
- Se documentan arquitectura, funciones, privacidad, instalación, evaluación y limitaciones.

### Compilación

- Versión Android: **1.1.2**.
- Código de versión Android: **12**.
- Identificador de aplicación: `com.orbitai.app`.
- SDK mínimo configurado: Android API 23.
- Compilación automatizada: GitHub Actions.
- Tipo de APK del workflow: **debug**, destinado a pruebas.

## 9. Requisitos para ejecutar la versión web

- Node.js 18 o superior.
- npm.
- Navegador moderno.

Desde la raíz del repositorio:

```bash
npm install
npm start
```

Después abre:

```text
http://localhost:10000
```

La versión web utiliza respuestas de demostración en JavaScript. No debe confundirse con el motor Java integrado en el APK Android.

## 10. Requisitos para compilar Android

- JDK 17.
- Android SDK compatible con compileSdk 35.
- Gradle 8.9.
- Conexión a Internet para descargar dependencias durante la primera compilación.

Desde la carpeta `android/`:

```bash
gradle --no-daemon assembleDebug
```

El APK de depuración se genera en:

```text
android/app/build/outputs/apk/debug/app-debug.apk
```

El workflow de GitHub Actions también compila el APK y lo guarda como artefacto descargable en la ejecución correspondiente.

### Instalar un APK de prueba

1. Descarga el APK generado desde los artefactos de GitHub Actions.
2. Transfiérelo al teléfono Android si lo descargaste desde otro dispositivo.
3. Abre el archivo APK y revisa el diálogo de instalación de Android.
4. Autoriza la instalación desde esa fuente únicamente si Android lo solicita y confías en el archivo.
5. Mantén la aplicación y sus datos actuales si deseas conservar la información local.

Android puede mostrar advertencias al instalar APKs descargados fuera de Google Play. Comprueba que el archivo procede del repositorio oficial del proyecto.

## 11. Publicación y actualizaciones

El workflow `.github/workflows/android-apk.yml` automatiza las validaciones y la compilación cuando hay cambios en las rutas configuradas.

El actualizador de la aplicación consulta el archivo `version.json`. Si encuentra una versión nueva, presenta la opción de abrir la descarga. **No instala actualizaciones en silencio**: Android muestra su propio proceso y requiere confirmación del usuario.

La compilación de Actions y una publicación de GitHub Release son procesos distintos. Un APK puede estar disponible como artefacto de Actions aunque todavía no exista una Release con etiqueta para esa versión.

## 12. Limitaciones conocidas y trabajo futuro

La documentación busca describir el estado real del producto. En esta versión todavía no están implementados:

- Un LLM neuronal propio o un modelo generativo entrenado.
- Inferencia abierta comparable a los asistentes de IA en la nube.
- Comprensión real de imágenes para Orbit Vision.
- Sincronización de chats, recuerdos, biblioteca o cuentas entre dispositivos.
- Recuperación remota de contraseñas.
- Autenticación centralizada mediante un servidor.
- Ejecución segura de código generado en un sandbox.
- Navegación autónoma y verificación factual de fuentes web.
- Memoria semántica/RAG de largo plazo.
- Una firma de producción configurada para distribución pública.

Estas funciones pueden formar parte del desarrollo futuro, pero no deben anunciarse como disponibles hasta que estén implementadas y probadas.

## 13. Seguridad del proyecto

- No subas contraseñas, tokens, claves privadas, archivos de firma ni secretos al repositorio.
- Mantén las credenciales de publicación como secretos protegidos de GitHub Actions.
- Revisa los permisos del workflow antes de ampliarlos.
- No expongas métodos nativos innecesarios a JavaScript.
- Valida entradas que crucen el puente WebView/Android.
- Revisa dependencias y actualizaciones de AndroidX periódicamente.
- Usa una clave de firma de producción protegida y separada del repositorio antes de distribuir una versión final.

## 14. Historial de versiones

| Versión | Cambios principales |
|---|---|
| 1.0.0 | Primera publicación de Orbit AI |
| 1.0.1 | Correcciones iniciales de recursos visuales y rutas |
| 1.0.2 | Carga local de recursos mediante WebViewAssetLoader |
| 1.0.4 | Mejoras de voz, lectura, perfil y experiencia móvil |
| 1.1.0 | Mejoras del motor local y documentación de evaluación |
| 1.1.1 | Persistencia nativa de cuentas y sesión Android |
| 1.1.2 | Ajustes de barras del sistema, teclado y diseño adaptable |

Consulta las etiquetas y Releases del repositorio para comprobar qué versiones están publicadas oficialmente.

## 15. Repositorio y colaboración

Repositorio oficial: [github.com/Reiner955dev/NOVA-AI](https://github.com/Reiner955dev/NOVA-AI)

Para informar de un error, incluye:

- Versión de Orbit AI.
- Modelo o perfil seleccionado.
- Pasos para reproducir el problema.
- Resultado esperado y resultado observado.
- Versión de Android y modelo del dispositivo, si el problema ocurre en un teléfono.
- Registro de GitHub Actions, si el error es de compilación.

No adjuntes contraseñas, tokens ni información privada.

---

<div align="center">
  <strong>Orbit AI</strong><br>
  <sub>Un proyecto independiente en evolución. Construido paso a paso, con transparencia sobre sus capacidades actuales.</sub>
</div>
