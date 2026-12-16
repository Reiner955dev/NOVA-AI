package com.orbitai.app;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Orbit Engine Local v0.3.
 * Motor offline basado en intenciones, contexto reciente y utilidades deterministas.
 * No se presenta como un modelo de lenguaje entrenado.
 */
public final class OrbitEngine {
 private static final int MAX_INPUT=4000;
 private static final int MAX_CONTEXT=12000;
 private static final Pattern MATH_QUERY=Pattern.compile(
  "^(?:cu[aá]nto\\s+es\\s+|calcula\\s+|resuelve\\s+)?([0-9\\s().,+*/-]+)(?:\\s*[?¿])?$",
  Pattern.CASE_INSENSITIVE);
 private OrbitEngine(){}
 public static synchronized String generate(String prompt,String model){return generate(prompt,model,"");}
 public static synchronized String generate(String raw,String model,String rawContext){
  String p=raw==null?"":raw.trim();
  if(p.isEmpty())return "Escribe una pregunta o una tarea para comenzar.";
  if(p.length()>MAX_INPUT)p=p.substring(0,MAX_INPUT);
  String n=normalize(p),context=rawContext==null?"":rawContext;
  if(context.length()>MAX_CONTEXT)context=context.substring(context.length()-MAX_CONTEXT);

  String math=tryCalculate(p);
  if(math!=null)return "El resultado es **"+math+"**.\n\nCálculo realizado localmente en tu dispositivo.";

  String previous=previousUserMessage(context,p);
  String answer;
  if(isGreeting(n)){
   answer="¡Hola! Soy Orbit, tu asistente local. Puedo ayudarte a estudiar, planificar proyectos, desarrollar ideas, revisar código y resolver cálculos. ¿Qué quieres hacer?";
  }else if(has(n,"quien eres","que eres","tu nombre","que puedes hacer")){
   answer="Soy Orbit Engine, el motor local de Orbit AI. Esta versión entiende varias intenciones, puede usar el contexto reciente y resolver operaciones matemáticas sencillas sin conexión. Importante: todavía no contiene un modelo de lenguaje grande entrenado.";
  }else if(has(n,"recuerda","acuérdate","guardalo","guárdalo")){
   answer="Puedo usar los recuerdos que guardaste desde la sección Memoria. Para añadir uno, escribe «Recuerda que…»; para consultarlos, pregunta «¿Qué recuerdas?». Los datos se guardan localmente en este dispositivo.";
  }else if(isFollowUp(n)){
   if(!previous.isEmpty()){
    answer="Parece que continúas con este tema: **"+previous+"**.\n\nPuedo seguir desde ahí. Para no asumir algo incorrecto, dime qué parte quieres ampliar o qué resultado buscas.";
   }else{
    answer="Puedo continuar, pero no encuentro suficiente contexto anterior en este chat. Recuérdame el tema en una frase y seguimos desde ahí.";
   }
  }else if(has(n,"error","no funciona","falla","bug","problema","se rompe","no abre")){
   answer="Vamos a diagnosticarlo de forma ordenada.\n\n**Problema que describes:** "+p+"\n\n1. Reproduce el fallo y anota qué estabas haciendo.\n2. Copia el mensaje de error exacto, si aparece.\n3. Identifica si ocurre siempre o solo algunas veces.\n4. Revisa primero el componente relacionado.\n5. Cambia una cosa cada vez y vuelve a probar.\n\nSi compartes el mensaje de error o el código relacionado, puedo ayudarte a localizar la causa sin inventarla.";
  }else if(has(n,"codigo","programar","script","javascript","java","python","html","css","programacion")){
   answer="Vamos a abordar la parte técnica.\n\n**Lo que entiendo:** "+p+"\n\nPara darte una solución útil puedo separar el trabajo en: objetivo, estructura, implementación, explicación y pruebas. Si pegas el código y el error exacto, revisaré el caso concreto. Este motor local todavía no ejecuta programas ni genera proyectos completos mediante un LLM.";
  }else if(has(n,"estudia","estudiar","explicame","explica","que significa","por que","diferencia entre","resumen")){
   answer="Vamos a aprenderlo por partes.\n\n**Tema:** "+p+"\n\nUna buena explicación debe incluir:\n1. **Idea principal:** qué significa.\n2. **Conceptos clave:** qué piezas necesitas entender.\n3. **Ejemplo:** cómo se aplica.\n4. **Comprobación:** una pregunta corta para verificar que quedó claro.\n\nNo tengo suficiente información para asegurar una explicación específica de ese tema sin más contexto. Puedes decirme la materia o compartir el texto que estás estudiando.";
  }else if(has(n,"idea","inventar","crear","diseña","diseñar","historia","nombre para","imagina")){
   answer="Vamos a convertirlo en un plan creativo.\n\n**Idea inicial:** "+p+"\n\nPodemos desarrollarla así:\n1. Define el objetivo y a quién va dirigida.\n2. Elige una característica que la haga diferente.\n3. Divide la idea en tres funciones principales.\n4. Crea una primera versión sencilla.\n5. Pruébala y mejora lo que no funcione.\n\nPuedo ayudarte a concretar cada punto.";
  }else if(has(n,"plan","organiza","organizar","horario","tareas","proyecto")){
   answer="Te propongo organizarlo con un plan claro.\n\n**Objetivo:** "+p+"\n\n- **Primero:** define el resultado que quieres conseguir.\n- **Después:** separa el trabajo en tareas pequeñas.\n- **Prioridad:** empieza por la tarea que desbloquea las demás.\n- **Revisión:** comprueba el avance y ajusta el plan.\n\nSi me das el plazo y lo que ya tienes, puedo convertirlo en pasos concretos.";
  }else{
   answer="Entiendo tu mensaje: **"+p+"**.\n\nQuiero evitar darte una respuesta inventada. Puedo ayudarte mejor si identificamos qué necesitas: una explicación, una solución paso a paso, una idea o una revisión de algo que ya tienes.\n\nEste motor funciona sin conexión y combina reglas, contexto y utilidades locales; no tiene acceso automático a Internet ni el conocimiento abierto de un LLM.";
  }

  if("logic".equals(model))answer+="\n\n**Modo Logic:** separa el objetivo, los datos disponibles y los pasos verificables.";
  else if("code".equals(model))answer+="\n\n**Modo Code:** prioriza estructura, claridad, explicación y pruebas.";
  else if("nova".equals(model))answer+="\n\n**Modo Nova:** explora enfoques alternativos sin perder de vista el objetivo.";
  return answer;
 }
 private static boolean isGreeting(String n){
  return n.matches("^(hola|buenas|buenos dias|buenas tardes|buenas noches|hey|que tal|saludos)[.! ]*$");
 }
 private static boolean isFollowUp(String n){
  return has(n,"y despues","y luego","continua","continuemos","sigue","amplia eso","explica eso","que sigue","y eso","hazlo","lo anterior","como te dije");
 }
 private static String previousUserMessage(String context,String current){
  if(context==null||context.isEmpty())return "";
  String[] lines=context.split("\\n");
  String found="";
  for(String line:lines){
   String s=line.trim();
   if(s.startsWith("Usuario: ")){
    String candidate=s.substring(9).trim();
    if(!candidate.equalsIgnoreCase(current.trim())&&!candidate.isEmpty())found=candidate;
   }
  }
  return found.length()>180?found.substring(0,180)+"…":found;
 }
 private static String tryCalculate(String input){
  Matcher m=MATH_QUERY.matcher(input.trim());
  if(!m.matches())return null;
  String expression=m.group(1).replace(',','.');
  if(!expression.matches(".*[0-9].*"))return null;
  try{
   MathParser parser=new MathParser(expression);
   double value=parser.parse();
   if(!Double.isFinite(value)||Math.abs(value)>1.0e15)return "No puedo representar ese resultado de forma segura.";
   DecimalFormatSymbols symbols=DecimalFormatSymbols.getInstance(new Locale("es","ES"));
   DecimalFormat format=new DecimalFormat("#,##0.########",symbols);
   return format.format(value);
  }catch(Exception ignored){return null;}
 }
 private static String normalize(String s){
  String n=s.toLowerCase(Locale.ROOT).trim();
  return n.replace('á','a').replace('é','e').replace('í','i').replace('ó','o').replace('ú','u').replace('ü','u');
 }
 private static boolean has(String text,String...terms){
  for(String term:terms)if(text.contains(normalize(term)))return true;
  return false;
 }
 public static String version(){return "Orbit Engine Local v0.3";}
 private static final class MathParser{
  private final String s;private int pos;
  MathParser(String s){this.s=s;}
  double parse(){double v=expression();skip();if(pos!=s.length())throw new IllegalArgumentException();return v;}
  double expression(){double v=term();while(true){skip();if(take('+'))v+=term();else if(take('-'))v-=term();else return v;}}
  double term(){double v=factor();while(true){skip();if(take('*'))v*=factor();else if(take('/')){double d=factor();if(d==0)throw new ArithmeticException();v/=d;}else return v;}}
  double factor(){
   skip();if(take('+'))return factor();if(take('-'))return -factor();
   if(take('(')){double v=expression();skip();if(!take(')'))throw new IllegalArgumentException();return v;}
   int start=pos;while(pos<s.length()&&(Character.isDigit(s.charAt(pos))||s.charAt(pos)=='.'))pos++;
   if(start==pos)throw new IllegalArgumentException();
   return Double.parseDouble(s.substring(start,pos));
  }
  void skip(){while(pos<s.length()&&Character.isWhitespace(s.charAt(pos)))pos++;}
  boolean take(char c){if(pos<s.length()&&s.charAt(pos)==c){pos++;return true;}return false;}
 }
}