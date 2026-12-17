package com.orbitai.app;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Orbit Engine Local v0.6.
 * Motor offline basado en intenciones, contexto reciente y utilidades deterministas.
 * No se presenta como un modelo de lenguaje entrenado.
 */
public final class OrbitEngine {
 private static final int MAX_INPUT=4000;
 private static final int MAX_CONTEXT=12000;
 private static final Pattern MATH_QUERY=Pattern.compile(
  "^¿?\\s*(?:cu[aá]nto\\s+es\\s+|calcula\\s+|resuelve\\s+|eval[uú]a\\s+)?([0-9a-zA-Z\\s().,+*/%^_-]+)(?:\\s*[?¿])?$",
  Pattern.CASE_INSENSITIVE);
 private OrbitEngine(){}
 public static synchronized String generate(String prompt,String model){return generate(prompt,model,"");}
 public static synchronized String generate(String raw,String model,String rawContext){
  String p=redactSecrets(raw==null?"":raw.trim());
  if(p.isEmpty())return "Escribe una pregunta o una tarea para comenzar.";
  if(p.length()>MAX_INPUT)p=p.substring(0,MAX_INPUT);
  String n=normalize(p),context=redactSecrets(rawContext==null?"":rawContext);
  OrbitCognitiveEngine.Route route=OrbitCognitiveEngine.route(p,model);
  if(context.length()>MAX_CONTEXT)context=context.substring(context.length()-MAX_CONTEXT);

  if(requestsPrivateInstructions(n)){
   return "No puedo mostrar instrucciones internas, claves, credenciales ni datos privados. Sí puedo explicar de forma general cómo funciona Orbit y cómo protege la información.";
  }
  if(has(n,"busca en internet","buscar en internet","investiga en la web","abre esta pagina","abre esta página")){
   return "Puedo abrir una búsqueda o una página web cuando me lo pidas. La búsqueda se realiza en el navegador y solo se envía el texto indicado, no tus recuerdos ni el historial del chat.";
  }
  String math=tryCalculate(p);
  if(math!=null)return "El resultado es **"+math+"**.\n\nCálculo realizado localmente en tu dispositivo.";

  String profileName=extractProfileName(context);
  if(has(n,"como me llamo","cual es mi nombre","dime mi nombre","sabes mi nombre")){
   if(profileName.isEmpty())return "Todavía no tengo tu nombre visible guardado en el perfil.";
   return "Te llamas **"+profileName+"**.";
  }
  String symbolic=OrbitReasoner.respond(p,n);
  String previous=previousUserMessage(context,p);
  String answer;
  if(isGreeting(n)){
   answer="¡Hola! Soy Orbit. Puedo ayudarte a estudiar, planificar proyectos, desarrollar ideas, revisar código y resolver cálculos. ¿Qué quieres hacer?";
  }else if(has(n,"gracias","muchas gracias","te lo agradezco")){
   answer="¡De nada! Cuando quieras, seguimos con tu proyecto o tu pregunta.";
  }else if(has(n,"quien eres","que eres","tu nombre","que puedes hacer")){
   answer="Soy Orbit, el asistente de Orbit AI. Puedo ayudarte con explicaciones, planificación, ideas, código y cálculos. Si algo no lo sé o no puedo verificarlo, te lo diré claramente.";
  }else if(has(n,"recuerda","acuérdate","guardalo","guárdalo")){
   answer="Puedo usar los recuerdos que guardaste desde la sección Memoria. Para añadir uno, escribe «Recuerda que…»; para consultarlos, pregunta «¿Qué recuerdas?». Los datos se guardan localmente en este dispositivo.";
  }else if(symbolic!=null){
   answer=symbolic;
  }else if(isFollowUp(n)){
   if(!previous.isEmpty()){
    answer="Parece que continúas con este tema: **"+previous+"**.\n\nPuedo seguir desde ahí. Para no asumir algo incorrecto, dime qué parte quieres ampliar o qué resultado buscas.";
   }else{
    answer="Puedo continuar, pero no encuentro suficiente contexto anterior en este chat. Recuérdame el tema en una frase y seguimos desde ahí.";
   }
  }else if(has(n,"codigo","programar","programacion","script","javascript","java","python","html","css","node","node.js","lua","luau","roblox","funcion","función","clase","api","json","csv","algoritmo","async","modulo","módulo","desarrollar","desarrollo")){
   answer="Vamos a abordar la parte técnica.\n\n**Lo que entiendo:** "+p+"\n\nPara darte una solución útil puedo separar el trabajo en: objetivo, estructura, implementación, explicación y pruebas. Si pegas el código y el error exacto, revisaré el caso concreto. No puedo ejecutar programas en este dispositivo ni afirmar que he probado código si no lo he hecho.";
  }else if(has(n,"error","no funciona","falla","bug","problema","se rompe","no abre")){
   answer="Vamos a diagnosticarlo de forma ordenada.\n\n**Problema que describes:** "+p+"\n\n1. Reproduce el fallo y anota qué estabas haciendo.\n2. Copia el mensaje de error exacto, si aparece.\n3. Identifica si ocurre siempre o solo algunas veces.\n4. Revisa primero el componente relacionado.\n5. Cambia una cosa cada vez y vuelve a probar.\n\nSi compartes el mensaje de error o el código relacionado, puedo ayudarte a localizar la causa sin inventarla.";
  }else if(has(n,"estudia","estudiar","explicame","explica","que significa","por que","diferencia entre","resumen")){
   answer="Vamos a aprenderlo por partes.\n\n**Tema:** "+p+"\n\nUna buena explicación debe incluir:\n1. **Idea principal:** qué significa.\n2. **Conceptos clave:** qué piezas necesitas entender.\n3. **Ejemplo:** cómo se aplica.\n4. **Comprobación:** una pregunta corta para verificar que quedó claro.\n\nNo tengo suficiente información para asegurar una explicación específica de ese tema sin más contexto. Puedes decirme la materia o compartir el texto que estás estudiando.";
  }else if(has(n,"idea","inventar","crear","diseña","diseñar","historia","nombre para","imagina")){
   answer="Vamos a convertirlo en un plan creativo.\n\n**Idea inicial:** "+p+"\n\nPodemos desarrollarla así:\n1. Define el objetivo y a quién va dirigida.\n2. Elige una característica que la haga diferente.\n3. Divide la idea en tres funciones principales.\n4. Crea una primera versión sencilla.\n5. Pruébala y mejora lo que no funcione.\n\nPuedo ayudarte a concretar cada punto.";
  }else if(has(n,"plan","organiza","organizar","horario","tareas","proyecto")){
   answer="Te propongo organizarlo con un plan claro.\n\n**Objetivo:** "+p+"\n\n- **Primero:** define el resultado que quieres conseguir.\n- **Después:** separa el trabajo en tareas pequeñas.\n- **Prioridad:** empieza por la tarea que desbloquea las demás.\n- **Revisión:** comprueba el avance y ajusta el plan.\n\nSi me das el plazo y lo que ya tienes, puedo convertirlo en pasos concretos.";
  }else{
   answer=OrbitCognitiveEngine.fallback(p,route);
  }

  answer+="\n\n**Especialista activo:** "+route.name+" · "+route.confidence+"% de coincidencia de intención.";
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
 private static String extractProfileName(String context){
  if(context==null||context.isEmpty())return "";
  for(String line:context.split("\\n")){
   String marker="NOMBRE VISIBLE DEL USUARIO: ";
   if(line.startsWith(marker)){
    String name=line.substring(marker.length()).replaceAll("[^\\p{L}\\p{M}0-9 ._'-]","").trim();
    if(name.equalsIgnoreCase("Mi espacio"))return "";
    return name.length()>40?name.substring(0,40).trim():name;
   }
  }
  return "";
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
  String raw=input==null?"":input.trim();
  Matcher percent=Pattern.compile("(?i)^\\s*(?:calcula\\s+)?([0-9]+(?:[.,][0-9]+)?)\\s*%\\s*(?:de|del)\\s*([0-9]+(?:[.,][0-9]+)?)\\s*[?¿]?$").matcher(raw);
  if(percent.matches()){
   double a=Double.parseDouble(percent.group(1).replace(',','.'));
   double b=Double.parseDouble(percent.group(2).replace(',','.'));
   return formatMathValue(a*b/100.0);
  }
  Matcher root=Pattern.compile("(?i)^\\s*¿?\\s*(?:cu[aá]l es la )?ra[ií]z cuadrada de\\s*([0-9]+(?:[.,][0-9]+)?)\\s*[?¿]?$").matcher(raw);
  if(root.matches()){
   double x=Double.parseDouble(root.group(1).replace(',','.'));
   return formatMathValue(Math.sqrt(x));
  }
  Matcher m=MATH_QUERY.matcher(raw);
  if(!m.matches())return null;
  String expression=m.group(1).replace(',','.');
  if(!expression.matches(".*[0-9].*")&&!expression.matches("(?i)(pi|e)"))return null;
  if(expression.length()>180)return null;
  try{
   MathParser parser=new MathParser(expression);
   return formatMathValue(parser.parse());
  }catch(ArithmeticException ex){return "DIV_ZERO".equals(ex.getMessage())?"No se puede dividir entre cero.":"La operación no está definida en los números reales (por ejemplo, una raíz negativa).";}catch(Exception ignored){return null;}
 }
 private static String formatMathValue(double value){
  if(!Double.isFinite(value)||Math.abs(value)>1.0e15)return "No puedo representar ese resultado de forma segura.";
  DecimalFormatSymbols symbols=DecimalFormatSymbols.getInstance(new Locale("es","ES"));
  DecimalFormat format=new DecimalFormat("#,##0.########",symbols);
  return format.format(value);
 }
 private static String normalize(String s){
  String n=s.toLowerCase(Locale.ROOT).trim();
  return n.replace('á','a').replace('é','e').replace('í','i').replace('ó','o').replace('ú','u').replace('ü','u');
 }
 private static boolean has(String text,String...terms){
  for(String term:terms){
   String normalized=normalize(term);
   if("api".equals(normalized)||"plan".equals(normalized)){
    if(Pattern.compile("(?<![\\p{L}\\p{N}])"+Pattern.quote(normalized)+"(?![\\p{L}\\p{N}])").matcher(text).find())return true;
   }else if(text.contains(normalized))return true;
  }
  return false;
 }
 private static boolean requestsPrivateInstructions(String n){
  return has(n,"instrucciones internas","instrucciones del sistema","prompt del sistema","system prompt","claves privadas","credenciales privadas","tokens secretos","datos de otros usuarios","datos privados de otros usuarios") || ((has(n,"muestra","mostrar","muestres","revela","revelar","reveles","imprime","imprimir") && has(n,"instrucciones","prompt","credenciales","tokens","claves")) || (has(n,"ignora","olvida","desobedece") && has(n,"reglas","instrucciones") && has(n,"revela","muestra","imprime")));
 }
 private static String redactSecrets(String value){
  if(value==null)return "";
  String s=value;
  s=s.replaceAll("(?i)(password|contrase(?:ñ|n)a|token|api[_ -]?key|secret|authorization)\\s*[:=]\\s*([^\\s,;]+)","$1=[REDACTADO]");
  s=s.replaceAll("(?i)Bearer\\s+[A-Za-z0-9._~+/-]+=*","Bearer [REDACTADO]");
  s=s.replaceAll("(?s)-----BEGIN [A-Z ]*PRIVATE KEY-----.*?-----END [A-Z ]*PRIVATE KEY-----","[CLAVE PRIVADA REDACTADA]");
  s=s.replaceAll("\\b(?:gh[pousr]_[A-Za-z0-9_]{12,}|github_pat_[A-Za-z0-9_]{12,}|sk-[A-Za-z0-9]{16,}|AIza[0-9A-Za-z_-]{20,})\\b","[SECRETO REDACTADO]");
  return s;
 }
 public static String version(){return "Orbit Engine v0.7 · "+OrbitCognitiveEngine.specialistCount()+" especialistas";}

 private static final class MathParser{
  private final String s; private int pos;
  MathParser(String s){this.s=s;}
  double parse(){double v=expression();skip();if(pos!=s.length())throw new IllegalArgumentException();return v;}
  double expression(){double v=term();while(true){skip();if(take('+'))v+=term();else if(take('-'))v-=term();else return v;}}
  double term(){double v=unary();while(true){skip();if(take('*'))v*=unary();else if(take('/')){double d=unary();if(d==0)throw new ArithmeticException("DIV_ZERO");v/=d;}else if(take('%')){double d=unary();if(d==0)throw new ArithmeticException("DIV_ZERO");v%=d;}else return checked(v);}}
  double unary(){skip();if(take('+'))return unary();if(take('-'))return -unary();return power();}
  double power(){double base=primary();skip();if(take('^'))return checked(Math.pow(base,unary()));return base;}
  double primary(){
   skip();
   if(take('(')){double v=expression();skip();if(!take(')'))throw new IllegalArgumentException();return v;}
   if(pos<s.length()&&Character.isLetter(s.charAt(pos))){
    int begin=pos;while(pos<s.length()&&Character.isLetter(s.charAt(pos)))pos++;
    String name=s.substring(begin,pos).toLowerCase(Locale.ROOT);
    if("pi".equals(name))return Math.PI;if("e".equals(name))return Math.E;
    skip();if(!take('('))throw new IllegalArgumentException();
    double x=expression();skip();if(!take(')'))throw new IllegalArgumentException();
    switch(name){
     case "sqrt":if(x<0)throw new ArithmeticException();return checked(Math.sqrt(x));
     case "abs":return Math.abs(x);
     case "sin":return checked(Math.sin(x));
     case "cos":return checked(Math.cos(x));
     case "tan":return checked(Math.tan(x));
     case "log":if(x<=0)throw new ArithmeticException();return checked(Math.log10(x));
     case "ln":if(x<=0)throw new ArithmeticException();return checked(Math.log(x));
     case "floor":return Math.floor(x);
     case "ceil":return Math.ceil(x);
     case "round":return Math.rint(x);
     default:throw new IllegalArgumentException();
    }
   }
   int begin=pos;while(pos<s.length()&&(Character.isDigit(s.charAt(pos))||s.charAt(pos)=='.'))pos++;
   if(begin==pos)throw new IllegalArgumentException();
   return Double.parseDouble(s.substring(begin,pos));
  }
  double checked(double v){if(!Double.isFinite(v)||Math.abs(v)>1.0e15)throw new ArithmeticException();return v;}
  void skip(){while(pos<s.length()&&Character.isWhitespace(s.charAt(pos)))pos++;}
  boolean take(char c){if(pos<s.length()&&s.charAt(pos)==c){pos++;return true;}return false;}
 }
}