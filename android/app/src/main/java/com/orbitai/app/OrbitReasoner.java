package com.orbitai.app;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Núcleo simbólico: conocimiento explícito, reglas condicionales y planificación. */
public final class OrbitReasoner {
    private OrbitReasoner() {}

    /** Responde solo cuando existe una regla/caso conocido; null significa "sin coincidencia". */
    public static String respond(String original, String normalized) {
        String n = normalized == null ? "" : normalized;
        String p = original == null ? "" : original.trim();
        String d = definitionFor(n);
        if (d != null) return d;
        String logic = conditionalReasoning(p);
        if (logic != null) return logic;
        if (containsAny(n, "crea un plan", "haz un plan", "planifica", "pasos para crear",
                "como crear", "como construir", "quiero desarrollar", "organiza el proyecto"))
            return makePlan(p, n);
        if (containsAny(n, "diferencia entre", "compara", "comparacion entre"))
            return compareConcepts(n);
        return null;
    }

    private static String definitionFor(String n) {
        if (containsAny(n, "que es la ia simbolica", "que es inteligencia artificial simbolica"))
            return "**IA simbólica**\n\nEnfoque de IA que representa conocimiento mediante símbolos, conceptos y reglas explícitas. Puede aplicar lógica y buscar soluciones, pero depende de la información y las reglas programadas.";
        if (containsAny(n, "que es un algoritmo", "define algoritmo"))
            return "**Algoritmo**\n\nSecuencia finita y ordenada de pasos para resolver un problema. Define entradas, operaciones, condiciones de parada y resultado esperado.";
        if (containsAny(n, "que es una variable", "define variable"))
            return "**Variable**\n\nNombre asociado a un valor que un programa puede consultar y, según el lenguaje, modificar. Ejemplo: puntos = 10.";
        if (containsAny(n, "que es una funcion", "define funcion"))
            return "**Función**\n\nUnidad reutilizable de código que realiza una tarea. Puede recibir parámetros y devolver un resultado. Facilita probar y mantener un programa.";
        if (containsAny(n, "que es un bucle", "que es un ciclo", "define bucle"))
            return "**Bucle**\n\nEstructura que repite instrucciones mientras se cumpla una condición o durante un número definido de iteraciones. Necesita una condición de salida.";
        if (containsAny(n, "que es una api", "define api"))
            return "**API**\n\nInterfaz que define cómo un programa solicita funciones o datos a otro sistema. Especifica operaciones, entradas, salidas y reglas de comunicación.";
        if (containsAny(n, "que es un grafo", "define grafo"))
            return "**Grafo**\n\nEstructura formada por nodos y conexiones llamadas aristas. Representa relaciones, rutas, dependencias y redes de conocimiento.";
        if (containsAny(n, "que es la memoria ram", "que es ram"))
            return "**Memoria RAM**\n\nMemoria de trabajo temporal usada por los programas durante su ejecución. Normalmente no conserva su contenido al apagar el dispositivo.";
        return null;
    }

    private static String conditionalReasoning(String p) {
        Matcher m = Pattern.compile("(?i)^\\s*si\\s+(.+?)\\s+entonces\\s+(.+?)[.!?]?\\s*$").matcher(p);
        if (!m.matches()) return null;
        String condition = m.group(1).trim(), consequence = m.group(2).trim();
        if (condition.isEmpty() || consequence.isEmpty()) return null;
        return "**Regla condicional identificada**\n\n- **Condición:** " + condition
                + "\n- **Consecuencia:** " + consequence
                + "\n\nLa consecuencia se aplica si la condición es verdadera. La regla no demuestra que la condición se cumpla; hacen falta datos para comprobarlo.";
    }

    private static String makePlan(String p, String n) {
        String domain = containsAny(n, "app", "aplicacion", "android", "web") ? "aplicación"
                : containsAny(n, "juego", "roblox") ? "juego" : "proyecto";
        String target = p.length() > 180 ? p.substring(0, 180) + "…" : p;
        return "**Plan de trabajo para tu " + domain + "**\n\n**Objetivo:** " + target
                + "\n\n1. **Definir:** concreta el resultado esperado y el alcance.\n"
                + "2. **Dividir:** separa el trabajo en módulos con responsabilidades claras.\n"
                + "3. **Ordenar:** implementa primero las dependencias y después las funciones.\n"
                + "4. **Validar:** crea pruebas para casos normales y errores.\n"
                + "5. **Integrar:** conecta los módulos, comprueba compatibilidad y documenta la ejecución.\n\n"
                + "**Criterio de avance:** no marques una fase como terminada hasta que sus pruebas pasen.";
    }

    private static String compareConcepts(String n) {
        String[] parts = n.split("diferencia entre|comparacion entre|compara", 2);
        if (parts.length < 2) return null;
        String[] sides = parts[1].split("\\s+y\\s+", 2);
        if (sides.length != 2) return null;
        String a = sides[0].replaceAll("[?.!,]", "").trim();
        String b = sides[1].replaceAll("[?.!,]", "").trim();
        if (a.isEmpty() || b.isEmpty()) return null;
        if ((a.contains("ram") && b.contains("rom")) || (a.contains("rom") && b.contains("ram")))
            return "**RAM frente a ROM**\n\n- **RAM:** memoria temporal de trabajo, normalmente volátil.\n- **ROM:** memoria no volátil que conserva instrucciones o datos.\n\nLa diferencia principal es su función y persistencia.";
        if ((a.contains("web") && b.contains("app")) || (a.contains("app") && b.contains("web")))
            return "**Aplicación web frente a aplicación móvil**\n\n- **Web:** suele usarse desde un navegador y distribuirse mediante un sitio.\n- **Móvil:** se instala en el dispositivo y puede integrar funciones nativas.\n\nHay soluciones híbridas.";
        if ((a.contains("java") && b.contains("javascript")) || (a.contains("javascript") && b.contains("java")))
            return "**Java frente a JavaScript**\n\nSon lenguajes distintos. Java suele compilarse a bytecode para la JVM; JavaScript se ejecuta habitualmente en navegadores y también en entornos como Node.js.";
        return "**Comparación: " + a + " y " + b + "**\n\nPara compararlos hacen falta criterios comunes: propósito, entradas, resultados, ventajas, límites y casos de uso. No tengo datos fiables sobre ambos conceptos en mi catálogo, así que no voy a inventar sus diferencias.";
    }

    private static boolean containsAny(String text, String... values) {
        for (String value : values) if (text.contains(value)) return true;
        return false;
    }
}
