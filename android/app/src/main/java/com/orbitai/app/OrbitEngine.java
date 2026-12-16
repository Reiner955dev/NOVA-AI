package com.orbitai.app;

import java.util.Locale;

/**
 * Orbit Engine Local v0.1.
 * Offline intent/context engine. This is a transparent starter engine,
 * not a trained large language model.
 */
public final class OrbitEngine {
    private static String lastTopic = "";
    private static int turnCount = 0;

    private OrbitEngine() {}

    public static synchronized String generate(String rawPrompt, String modelId) {
        String prompt = rawPrompt == null ? "" : rawPrompt.trim();
        if (prompt.isEmpty()) return "Escribe un mensaje para comenzar.";
        String normalized = prompt.toLowerCase(Locale.ROOT);
        turnCount++;

        String model = modelId == null ? "core" : modelId;
        String answer;

        if (containsAny(normalized, "hola", "buenas", "hey", "qué tal", "que tal")) {
            answer = "¡Hola! Soy Orbit Engine Local. Estoy funcionando dentro de este teléfono y puedo trabajar sin Render ni conexión a Internet. ¿Qué te gustaría resolver?";
        } else if (containsAny(normalized, "tu nombre", "quién eres", "quien eres", "qué eres", "que eres")) {
            answer = "Soy Orbit Engine, el motor local de Orbit AI. Esta versión incluye clasificación básica de intención y contexto de conversación. Todavía no soy un modelo de lenguaje entrenado.";
        } else if (containsAny(normalized, "paso a paso", "cómo hago", "como hago", "cómo puedo", "como puedo")) {
            lastTopic = prompt;
            answer = "Vamos a organizarlo paso a paso:\n\n1. **Objetivo:** define exactamente qué quieres conseguir.\n2. **Requisitos:** anota lo que necesitas y lo que ya tienes.\n3. **Plan:** divide el trabajo en tareas pequeñas.\n4. **Prueba:** comprueba cada parte antes de continuar.\n\nTema actual: " + prompt;
        } else if (containsAny(normalized, "código", "codigo", "programar", "script", "javascript", "java", "python")) {
            lastTopic = prompt;
            answer = "Modo Orbit Code activado. Para ayudarte con precisión, separaremos el problema en: objetivo, entorno, código, resultado esperado y error (si aparece).\n\nTu solicitud: " + prompt + "\n\nEsta versión local aún no genera ni ejecuta código con un LLM; estamos preparando esa capa.";
        } else if (containsAny(normalized, "idea", "inventar", "crear", "historia", "nombre para")) {
            lastTopic = prompt;
            answer = "Modo creativo de Orbit Nova:\n\n• Concepto: convierte tu petición en una idea central fácil de explicar.\n• Diferenciador: añade una función que la haga distinta.\n• Primera versión: construye solo lo esencial.\n• Mejora: prueba y ajusta según los resultados.\n\nIdea recibida: " + prompt;
        } else if (containsAny(normalized, "explica", "qué significa", "que significa", "por qué", "por que")) {
            lastTopic = prompt;
            answer = "Puedo ayudarte a estudiarlo. Primero identificamos el concepto principal, después aclaramos sus partes y finalmente hacemos un ejemplo.\n\nPregunta: " + prompt + "\n\nNota: el motor local v0.1 no consulta Internet ni contiene todavía un modelo de lenguaje amplio, así que puede necesitar más contexto.";
        } else if (containsAny(normalized, "continúa", "continua", "sigue", "y después", "y despues")) {
            answer = lastTopic.isEmpty()
                ? "Claro. Dime qué tema quieres continuar y lo organizamos."
                : "Continuemos con el tema anterior: " + lastTopic + "\n\nEl siguiente paso es concretar qué resultado esperas y revisar una parte a la vez.";
        } else {
            lastTopic = prompt;
            answer = "He recibido tu mensaje: " + prompt + "\n\nOrbit Engine Local v0.1 está activo. En esta fase puedo reconocer algunas intenciones y conservar el tema reciente durante la sesión. Para comprender y redactar respuestas nuevas con mayor profundidad, la siguiente fase integrará un modelo de lenguaje que funcione localmente.";
        }

        if ("logic".equals(model)) answer += "\n\n[Perfil: Orbit Logic]";
        else if ("code".equals(model)) answer += "\n\n[Perfil: Orbit Code]";
        else if ("nova".equals(model)) answer += "\n\n[Perfil: Orbit Nova]";
        return answer;
    }

    public static String version() {
        return "Orbit Engine Local v0.1";
    }

    private static boolean containsAny(String text, String... terms) {
        for (String term : terms) if (text.contains(term)) return true;
        return false;
    }
}
