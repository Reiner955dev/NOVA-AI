package com.orbitai.app;
import java.util.Locale;
/** Orbit Engine Local v0.2: motor heurístico offline con contexto y memoria explícita. No es un LLM entrenado. */
public final class OrbitEngine {
 private static String lastTopic="";
 private static int turnCount=0;
 private OrbitEngine(){}
 public static synchronized String generate(String prompt,String model){return generate(prompt,model,"");}
 public static synchronized String generate(String raw,String model,String context){
  String p=raw==null?"":raw.trim();if(p.isEmpty())return "Escribe un mensaje para comenzar.";
  String n=p.toLowerCase(Locale.ROOT),c=context==null?"":context;turnCount++;
  String a;
  if(has(n,"hola","buenas","hey","qué tal","que tal"))a="¡Hola! Soy Orbit Engine Local v0.2. ¿Qué te gustaría resolver hoy? Puedo ayudarte a organizar una idea, entender un tema o revisar un problema paso a paso.";
  else if(has(n,"quién eres","quien eres","qué eres","que eres","tu nombre"))a="Soy Orbit Engine, el motor local de Orbit AI. Esta versión combina reconocimiento de intenciones, continuidad de conversación y recuerdos explícitos guardados en tu dispositivo. Aún no utiliza un modelo de lenguaje grande entrenado.";
  else if(has(n,"paso a paso","cómo hago","como hago","cómo puedo","como puedo","ayúdame","ayudame")){lastTopic=p;a="Vamos a resolverlo de forma ordenada:\n\n1. **Objetivo:** define el resultado que buscas.\n2. **Situación:** identifica qué tienes y qué falta.\n3. **Plan:** divide el trabajo en tareas pequeñas.\n4. **Ejecución:** completa una tarea cada vez.\n5. **Verificación:** prueba el resultado y corrige lo necesario.\n\n**Tu solicitud:** "+p+"\n\nDime qué parte ya tienes y adaptaré los siguientes pasos.";}
  else if(has(n,"error","no funciona","falla","bug","problema")){lastTopic=p;a="Vamos a diagnosticarlo sin adivinar.\n\n**Problema:** "+p+"\n\n1. Reproduce el error.\n2. Anota el mensaje exacto y cuándo aparece.\n3. Revisa el código o paso relacionado.\n4. Cambia una cosa y vuelve a probar.\n\nComparte el mensaje de error o el fragmento relacionado para analizarlo con precisión.";}
  else if(has(n,"código","codigo","programar","script","javascript","java","python")){lastTopic=p;a="Vamos a tratarlo como un problema de programación.\n\n**Solicitud:** "+p+"\n\nPuedo ayudarte a estructurar la solución y revisar errores. Para una respuesta concreta hay que considerar el lenguaje, el entorno y el resultado esperado. Este motor local aún no ejecuta código ni genera respuestas mediante un LLM.";}
  else if(has(n,"idea","inventar","crear","historia","nombre para")){lastTopic=p;a="Vamos a desarrollar esa idea.\n\n**Concepto inicial:** "+p+"\n\n**Cómo fortalecerla:**\n1. Define a quién va dirigida.\n2. Elige el problema que resuelve.\n3. Añade algo que la diferencie.\n4. Construye una primera versión pequeña.\n5. Pruébala y mejora según los resultados.";}
  else if(has(n,"explica","qué significa","que significa","por qué","por que")){lastTopic=p;a="Vamos a explicarlo por partes.\n\n**Pregunta:** "+p+"\n\nPrimero identificamos la idea principal, después aclaramos sus conceptos y finalmente usamos un ejemplo. Si requiere datos recientes o especializados, este motor sin conexión puede no tener información suficiente.";}
  else if(has(n,"continúa","continua","sigue","y después","y despues"))a=lastTopic.isEmpty()?"Claro. ¿Qué tema quieres que continuemos?":"Seguimos con el tema anterior: "+lastTopic+"\n\nEl siguiente paso es revisar qué parte ya completaste y avanzar desde ahí.";
  else {lastTopic=p;a="Entiendo que preguntas: «"+p+"».\n\nPara ayudarte mejor, dime si buscas una explicación, una solución práctica o ideas. No quiero inventar datos que no tengo.\n\nOrbit Engine Local v0.2 funciona sin conexión mediante reglas y contexto; todavía no incorpora un LLM capaz de responder libremente a cualquier tema.";}
  if(!c.trim().isEmpty()&&has(n,"lo anterior","eso","aquello","como te dije","como dije","recuerdas"))a+="\n\nEstoy usando los recuerdos explícitos y los mensajes recientes de este chat como contexto.";
  if("logic".equals(model))a+="\n\n**Enfoque:** separar hechos, supuestos y pasos.";
  else if("code".equals(model))a+="\n\n**Enfoque:** estructura, implementación y pruebas.";
  else if("nova".equals(model))a+="\n\n**Enfoque:** alternativas y creatividad.";
  return a;
 }
 public static String version(){return "Orbit Engine Local v0.2";}
 private static boolean has(String s,String...terms){for(String t:terms)if(s.contains(t))return true;return false;}
}