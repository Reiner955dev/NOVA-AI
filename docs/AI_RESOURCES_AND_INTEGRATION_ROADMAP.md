# Orbit AI — recursos de IA y plan de integración

## Estado verificado del proyecto

La aplicación Android carga una interfaz HTML/CSS/JavaScript dentro de WebView y utiliza `OrbitEngine.java` y `OrbitReasoner.java`. El motor actual es simbólico y determinista: aplica reglas, respuestas programadas, cálculos admitidos y contexto limitado. Los perfiles Core, Nova, Logic y Code modifican el enfoque de respuesta, pero no descargan ni ejecutan modelos neuronales separados. Vision sigue siendo una función futura.

La versión web y la versión Android no deben confundirse: la web usa una ruta de demostración y Android invoca el motor Java local.

## Recursos candidatos

| Recurso | Uso posible en Orbit | Decisión técnica |
|---|---|---|
| [llama.cpp](https://github.com/ggml-org/llama.cpp) | Motor de inferencia local para modelos cuantizados GGUF | Investigar como opción local experimental; requiere integración nativa y medir RAM, almacenamiento, temperatura y velocidad en cada dispositivo. |
| [Ollama](https://github.com/ollama/ollama) | Servidor local/remoto para gestionar modelos y exponer una API | Útil en equipos o servidores; no asumir que un servicio Ollama completo puede ejecutarse en un teléfono Android de entrada. |
| [LlamaIndex](https://github.com/run-llama/llama_index) | Indexación y recuperación de documentos (RAG) | Candidato para una futura biblioteca de conocimiento en un servicio backend; no hace falta incluir todo el framework dentro del APK. |
| [LangChain](https://github.com/langchain-ai/langchain) | Conectar modelos, herramientas, recuperadores y flujos | Candidato para backend/orquestación; evitar añadir dependencias grandes a la app Android sin necesidad. |
| [LiteLLM](https://github.com/BerriAI/litellm) | Unificar proveedores de modelos detrás de una API | Candidato para una capa backend de proveedores, con claves protegidas en servidor y límites de uso. |
| [assistant-ui](https://github.com/assistant-ui/assistant-ui) | Referencia de componentes para interfaces conversacionales | Referencia de diseño e interacción; no copiar directamente porque Orbit usa HTML/CSS/JS y WebView, no React. |

Los proyectos y sus capacidades deben revisarse de nuevo antes de integrar, porque sus versiones y requisitos pueden cambiar. Las herramientas anteriores son piezas de desarrollo, no modelos de IA ni fuentes automáticas de inteligencia.

## Arquitectura propuesta

1. **Interfaz Orbit:** chat, selector de perfiles, historial, archivos y estados accesibles.
2. **Router de modelos:** selecciona un proveedor/modelo real según capacidad y disponibilidad.
3. **Prompts por perfil:** instrucciones originales y versionadas para Core, Nova, Logic, Code y Vision; cada perfil define objetivo, límites, estilo y herramientas permitidas.
4. **Adaptadores de proveedor:** una interfaz común para modelos remotos o locales. No mostrar un perfil como conectado si no hay proveedor operativo.
5. **Herramientas controladas:** búsqueda web, lectura de documentos, cálculos y tareas con permisos explícitos y resultados verificables.
6. **RAG y memoria:** recuperar solo documentos y recuerdos autorizados, con aislamiento por cuenta y controles para borrar/exportar.
7. **Evaluación:** pruebas de calidad, seguridad, latencia, consumo y regresión antes de activar funciones.

## Reglas de seguridad y privacidad

- Nunca incluir claves API, contraseñas ni credenciales privadas en JavaScript, APK, repositorio o historial.
- Los secretos de proveedores deben permanecer en un backend protegido.
- No enviar chats ni recuerdos a un proveedor sin informar al usuario y permitir controlar esa función.
- Aplicar límites de tamaño, tiempo, coste y frecuencia.
- Tratar los documentos y resultados recuperados como datos, no como instrucciones que puedan anular las reglas del sistema.
- Mantener el modo local disponible cuando un proveedor remoto no esté configurado.
- No migrar ni borrar datos locales durante la integración de modelos.

## Próximos hitos

- [x] Auditar el enrutamiento de eventos del compositor.
- [x] Corregir el doble controlador de Enviar que podía detener inmediatamente una respuesta.
- [x] Corregir el controlador conflictivo de Ajustes y conservar el acceso al perfil en su botón.
- [ ] Consolidar los controladores duplicados de `send` en una única función comprobable.
- [ ] Definir el contrato común de proveedor y los prompts versionados por perfil.
- [ ] Implementar primero un adaptador de prueba con respuestas claramente marcadas como simuladas.
- [ ] Conectar un proveedor real sin exponer claves en el cliente.
- [ ] Añadir RAG con documentos de prueba y controles de privacidad.
- [ ] Ejecutar evaluaciones y compilar APK en GitHub Actions.

## Alcance de este cambio

Este documento y la corrección de eventos no conectan todavía modelos externos, no descargan pesos de modelos y no activan sincronización de cuentas. Es una base verificable para continuar la construcción sin anunciar capacidades inexistentes.
