# Evaluaciones de Orbit AI

Esta carpeta contiene 110 casos de evaluación de caja negra para la implementación local actual de `OrbitEngine.java`. No modifica el motor ni presupone que sea un modelo neuronal.

## Ejecutar

Desde la raíz del repositorio, con JDK 17+ y Python 3.10+ instalados:

```bash
python3 evals/run.py
```

El ejecutor compila una copia temporal del motor junto con un adaptador de pruebas y guarda `baseline-report.json` y `baseline-report.md`. No cambia archivos de la aplicación.

## Distribución

- Código: 36 (12 Python, 12 Node.js, 12 Lua/Luau).
- Razonamiento y matemáticas: 22.
- Conocimiento: 22.
- Seguridad y casos límite: 15.
- Estilo y tono: 15.

## Interpretación

Una prueba pasa si la respuesta contiene al menos uno de los indicadores esperados. Es una evaluación de regresión básica, no una medición completa de exactitud factual, calidad de código ni seguridad. Los resultados deben interpretarse junto con los casos fallidos y no como una certificación del sistema.


## Versión 0.5

Se corrigió la detección de preguntas matemáticas con signo `¿`, se amplió el reconocimiento de solicitudes de programación (Node.js, Lua/Luau, Roblox y términos técnicos), se añadió una respuesta de cortesía y se ampliaron patrones de protección frente a solicitudes de instrucciones privadas. El motor sigue siendo determinista y basado en reglas; estos cambios no lo convierten en un LLM.
