package com.orbitai.app;

import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Coordinador local de especialistas de Orbit.
 * Son módulos de software deterministas, no modelos neuronales independientes.
 */
public final class OrbitCognitiveEngine {
    private OrbitCognitiveEngine() {}

    public static final class Route {
        public final String id;
        public final String name;
        public final int confidence;
        private Route(String id, String name, int confidence) {
            this.id = id; this.name = name; this.confidence = confidence;
        }
    }

    private static final class Expert {
        final String id, name;
        final String[] cues;
        Expert(String id, String name, String... cues) {
            this.id = id; this.name = name; this.cues = cues;
        }
    }

    // Doce especialistas reales y ligeros; se pueden ampliar sin duplicar el núcleo.
    private static final Expert[] EXPERTS = {
        new Expert("math", "Matemáticas", "calcula", "cuanto es", "resuelve", "sqrt", "raiz cuadrada", "porcentaje", "ecuacion", "integral"),
        new Expert("code", "Programación", "codigo", "programar", "python", "javascript", "java", "html", "css", "api", "script", "depurar", "bug"),
        new Expert("logic", "Lógica y razonamiento", "si entonces", "demuestra", "razona", "logica", "hipotesis", "premisa", "conclusion"),
        new Expert("study", "Aprendizaje", "explica", "estudiar", "aprende", "resumen", "significa", "definicion", "ejemplo"),
        new Expert("plan", "Planificación", "planifica", "organiza", "plan de", "proyecto", "pasos para", "prioridades", "horario"),
        new Expert("creative", "Creatividad", "idea", "historia", "imagina", "inventa", "crea un personaje", "guion", "concepto"),
        new Expert("writing", "Redacción", "redacta", "escribe", "corrige", "mejora este texto", "correo", "ensayo", "publicacion"),
        new Expert("compare", "Análisis comparativo", "compara", "diferencia entre", "ventajas y desventajas", "frente a"),
        new Expert("memory", "Contexto y memoria", "recuerda", "que recuerdas", "lo anterior", "continua", "continúa", "como te dije"),
        new Expert("research", "Investigación", "investiga", "fuentes", "evidencia", "actualidad", "verifica", "busca informacion"),
        new Expert("conversation", "Conversación", "hola", "buenas", "gracias", "quien eres", "que puedes hacer"),
        new Expert("general", "Asistencia general")
    };

    public static int specialistCount() { return EXPERTS.length; }

    public static Route route(String prompt, String model) {
        String text = normalize(prompt);
        Expert best = EXPERTS[EXPERTS.length - 1];
        int bestScore = 0;
        int secondScore = 0;
        for (Expert expert : EXPERTS) {
            int score = 0;
            for (String cue : expert.cues) {
                String key = normalize(cue);
                if (!key.isEmpty() && containsCue(text, key)) score += key.contains(" ") ? 3 : 2;
            }
            if (expert.id.equals(model)) score += 1;
            if (score > bestScore) {
                secondScore = bestScore; bestScore = score; best = expert;
            } else if (score > secondScore) {
                secondScore = score;
            }
        }
        int confidence = bestScore == 0 ? 20 : Math.min(98, 55 + (bestScore - secondScore) * 9 + bestScore * 3);
        return new Route(best.id, best.name, confidence);
    }

    public static String fallback(String prompt, Route route) {
        String p = prompt == null ? "" : prompt.trim();
        switch (route.id) {
            case "code":
                return "He activado el especialista de **programación**.\n\nPuedo ayudarte a diseñar la solución, revisar errores y preparar pruebas. Para no inventar código que no encaje, comparte el lenguaje, el fragmento relevante y el resultado esperado.\n\n**Tarea detectada:** " + p;
            case "study":
                return "He activado el especialista de **aprendizaje**.\n\nPuedo explicarlo desde lo básico, desarrollar un ejemplo y comprobar la comprensión. Dime la materia o comparte el contenido exacto que quieres estudiar.\n\n**Tema:** " + p;
            case "plan":
                return "He activado el especialista de **planificación**.\n\n1. Define el resultado verificable.\n2. Divide el trabajo en entregables pequeños.\n3. Ordena las tareas por dependencias.\n4. Prueba cada parte antes de integrarla.\n5. Revisa riesgos y ajusta el plan.\n\n**Objetivo detectado:** " + p;
            case "creative":
                return "He activado el especialista de **creatividad**.\n\nPrimero fijemos la idea central; después desarrollamos alternativas, elegimos la más coherente y construimos una primera versión.\n\n**Punto de partida:** " + p;
            case "writing":
                return "He activado el especialista de **redacción**.\n\nPuedo preparar, corregir o reorganizar el texto. Comparte el borrador o indica el propósito y el público al que va dirigido.\n\n**Encargo:** " + p;
            case "compare":
                return "He activado el especialista de **análisis comparativo**.\n\nPara comparar correctamente separaré criterios, ventajas, limitaciones y casos de uso. Indica las dos opciones y qué criterio importa más.";
            case "logic":
                return "He activado el especialista de **lógica**.\n\nSepararé premisas, datos comprobados, inferencias y conclusión. Una conclusión solo será tan fiable como las premisas que la sostienen.\n\n**Problema:** " + p;
            case "research":
                return "He activado el especialista de **investigación**.\n\nPuedo organizar una investigación y evaluar fuentes, pero no afirmaré que consulté información actual si no se ha ejecutado una búsqueda.\n\n**Consulta:** " + p;
            default:
                return "Entiendo tu mensaje: **" + p + "**.\n\nNo tengo suficiente información verificada para responder con seguridad. Puedo ayudarte a aclarar el objetivo, separar los datos disponibles y elegir un siguiente paso verificable. Si necesitas información actual, hace falta consultar fuentes externas.";
        }
    }

    private static boolean containsCue(String text, String cue) {
        if (cue.contains(" ")) return text.contains(cue);
        return Pattern.compile("(?<![\\p{L}\\p{N}])" + Pattern.quote(cue) + "(?![\\p{L}\\p{N}])").matcher(text).find();
    }
    private static String normalize(String value) {
        String s = value == null ? "" : value.toLowerCase(Locale.ROOT);
        return s.replace('á','a').replace('é','e').replace('í','i')
                .replace('ó','o').replace('ú','u').replace('ü','u');
    }
}
