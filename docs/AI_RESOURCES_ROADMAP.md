# Orbit AI — recursos de IA: investigación y plan de integración

Fecha de revisión: 2026-12-17

## Diagnóstico confirmado del repositorio

- `OrbitEngine.java` es un motor local simbólico/determinista. Contiene reglas, respuestas por patrones y una calculadora; no contiene pesos de un modelo neuronal.
- `OrbitReasoner.java` contiene reglas y definiciones explícitas; tampoco es un LLM.
- La app Android empaqueta HTML/CSS/JS en WebView y Java nativo.
- `package.json` solo declara Express para servir la web. La web no ejecuta el motor Java y su chat no equivale a inferencia neuronal.
- El proyecto ya tiene casos de evaluación, pero son pruebas de regresión para reglas; no miden la calidad de un LLM.

## Recursos que hacen falta

### 1. Modelo de lenguaje local (primera prueba)

Candidato inicial investigado: **Qwen2.5-0.5B-Instruct-GGUF**, repositorio oficial:
https://huggingface.co/Qwen/Qwen2.5-0.5B-Instruct-GGUF

Datos publicados por el repositorio:
- Licencia declarada: Apache-2.0.
- Modelo instruct de aproximadamente 0.49B parámetros.
- GGUF con cuantizaciones; Q4_K_M figura alrededor de 491 MB.
- Declara soporte multilingüe, incluido español.

No copiar el archivo GGUF dentro del repositorio Git ni dentro del APK: aumentaría mucho el tamaño de la descarga y complicaría las actualizaciones. La app debe descargarlo bajo demanda, con consentimiento, mostrar tamaño/progreso/espacio necesario, verificar SHA-256 cuando el proveedor publique checksum verificable y guardarlo en almacenamiento privado. Debe poder cancelarse y borrarse desde Ajustes.

Este modelo pequeño es solo un primer experimento de funcionamiento, no una promesa de calidad comparable con servicios grandes. Hay que medir latencia, RAM, temperatura y calidad en el teléfono real antes de activarlo por defecto.

### 2. Motor de inferencia Android

Candidato: **llama.cpp**, documentación Android oficial:
https://github.com/ggml-org/llama.cpp/blob/master/docs/android.md

La documentación describe el ejemplo Android, lectura de archivos GGUF y carga del modelo desde almacenamiento privado de la aplicación. Integrar una versión fijada (tag/commit), no descargar `master` sin fijar, y compilar el componente nativo para ABI compatibles.

Integración propuesta:
- Mantener `OrbitEngine` y `OrbitReasoner` como utilidades deterministas y fallback.
- Añadir una interfaz Java `LocalModelEngine` para cargar/descargar/inferir/cancelar.
- Adaptar el runtime nativo detrás de esa interfaz; no exponer JNI sin validación ni aceptar rutas arbitrarias.
- No bloquear el hilo principal; usar executor y streaming de tokens.
- Liberar memoria del modelo al salir o cuando Android lo necesite.

### 3. Conocimiento y memoria

- SQLite para datos estructurados, historial y preferencias por cuenta.
- FTS5 para búsqueda textual local; añadir embeddings solo si las pruebas muestran que FTS5 no basta.
- RAG: recuperar fragmentos de documentos locales y pasarlos como contexto citado; no afirmar que el modelo “aprendió” esos documentos.
- Importación explícita de archivos con controles de tamaño/tipo, vista previa y opción de eliminar.
- Separar estrictamente los datos por usuario cuando se implemente autenticación en la nube.

No descargar colecciones masivas de Wikipedia/datasets dentro del APK. Empezar con fuentes pequeñas, verificables, con licencia clara y actualizables por paquetes separados.

### 4. Herramientas del asistente

Diseñar herramientas con permisos explícitos:
- calculadora y conversor local;
- búsqueda web a través de un backend seguro;
- lectura de archivos que el usuario seleccione;
- notas, biblioteca y gestión de proyectos;
- voz con APIs de Android ya existentes.

Cada herramienta necesita esquema de entrada/salida, validación, límites, confirmación antes de acciones externas y pruebas. Nunca incluir claves de proveedores dentro de la APK.

### 5. Evaluación y seguridad

Ampliar `evals/` con pruebas para:
- español natural y seguimiento de instrucciones;
- matemáticas, código y razonamiento;
- respuestas con fuentes y abstención cuando no sabe;
- prompt injection en documentos recuperados;
- privacidad entre cuentas;
- uso de herramientas y confirmación de acciones;
- latencia, RAM y estabilidad en Android de gama de entrada.

No activar el modelo como motor principal hasta superar umbrales acordados y pasar pruebas en un dispositivo real.

## Orden de implementación

1. Compilar y probar el estado actual de Android.
2. Añadir la interfaz abstracta del runtime y una pantalla de administración de modelos.
3. Descargar el GGUF solo a petición del usuario; validar tamaño, integridad y espacio.
4. Integrar llama.cpp con versión fijada y ejecutar una prueba mínima en Android.
5. Medir el rendimiento del modelo pequeño; decidir si sirve como opción local ligera.
6. Añadir RAG con SQLite/FTS5 y documentos seleccionados.
7. Añadir herramientas una por una y ampliar evaluaciones.
8. Mantener el motor simbólico como fallback si no hay modelo o memoria disponible.

## Importante: lo que NO se ha descargado ni integrado aún

Esta investigación no descarga ni añade todavía el archivo GGUF de ~491 MB, ni compila llama.cpp, ni convierte el motor actual en un LLM. Son dependencias grandes y deben instalarse mediante un flujo controlado después de verificar espacio y compatibilidad del dispositivo. No se deben añadir binarios enormes a Git.

## Referencias

- Qwen2.5-0.5B-Instruct-GGUF (modelo oficial, ficha, cuantizaciones y licencia): https://huggingface.co/Qwen/Qwen2.5-0.5B-Instruct-GGUF
- llama.cpp Android (documentación oficial): https://github.com/ggml-org/llama.cpp/blob/master/docs/android.md
