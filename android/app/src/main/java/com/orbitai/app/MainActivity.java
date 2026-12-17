package com.orbitai.app;
import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.os.Bundle;
import android.speech.RecognitionListener;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.speech.tts.TextToSpeech;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.net.Uri;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import androidx.webkit.WebViewAssetLoader;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import android.util.Base64;
import java.nio.charset.StandardCharsets;
import java.security.KeyStore;
import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import androidx.core.view.WindowCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import android.view.WindowManager;
import androidx.webkit.WebViewClientCompat;
import java.util.ArrayList;
import java.util.Locale;
import java.net.HttpURLConnection;
import java.net.URL;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import org.json.JSONArray;
import org.json.JSONObject;

public class MainActivity extends Activity implements TextToSpeech.OnInitListener {
 private static final int AUDIO_PERMISSION=7401;
 private static final String AUTH_KEY_ALIAS="orbit_auth_store_key_v1";
 private WebView webView; private WebViewAssetLoader assetLoader;
 private TextToSpeech tts; private SpeechRecognizer recognizer; private boolean ttsReady=false;
 public final class OrbitBridge {
  private String generateSafely(String prompt,String model,String context){try{return OrbitEngine.generate(prompt,model,context);}catch(Exception e){return "No se pudo generar una respuesta. Inténtalo de nuevo.";}}
  @JavascriptInterface public String generate(String prompt,String model,String context){return generateSafely(prompt,model,context);}
  @JavascriptInterface public String generate(String prompt,String model){return generateSafely(prompt,model,"");}
  @JavascriptInterface public String version(){return OrbitEngine.version();}
  // Almacenamiento nativo persistente para las cuentas locales.
  // Solo se exponen claves de autenticación; nunca se guarda la contraseña en texto plano.
  private boolean isAuthStorageKey(String key){
   return "orbit_local_accounts_v1".equals(key)||"orbit_local_session_v1".equals(key);
  }
  @JavascriptInterface public String readAuthStorage(String key){
   if(!isAuthStorageKey(key))return null;
   try{
    android.content.SharedPreferences prefs=getSharedPreferences("orbit_auth_store",MODE_PRIVATE);
    String stored=prefs.getString(key,null);
    if(stored==null)return null;
    if(stored.startsWith("enc:v1:")){String plain=decryptAuthValue(stored);validateAuthJson(key,plain);return plain;}
    validateAuthJson(key,stored);
    String migrated=encryptAuthValue(stored);
    if(!prefs.edit().putString(key,migrated).commit())return null;
    return stored;
   }catch(Exception e){return null;}
  }
  @JavascriptInterface public boolean writeAuthStorage(String key,String value){
   if(!isAuthStorageKey(key)||value==null||value.length()>262144)return false;
   try{
    validateAuthJson(key,value);
    String encrypted=encryptAuthValue(value);
    return getSharedPreferences("orbit_auth_store",MODE_PRIVATE).edit().putString(key,encrypted).commit();
   }catch(Exception e){return false;}
  }
  @JavascriptInterface public boolean removeAuthStorage(String key){
   if(!isAuthStorageKey(key))return false;
   return getSharedPreferences("orbit_auth_store",MODE_PRIVATE).edit().remove(key).commit();
  }

  @JavascriptInterface public void searchWeb(String rawQuery){
   String query=rawQuery==null?"":rawQuery.trim();
   if(query.isEmpty()||query.length()>300){runOnUiThread(()->new AlertDialog.Builder(MainActivity.this).setMessage("La búsqueda está vacía o es demasiado larga.").setPositiveButton("Aceptar",null).show());return;}
   try{String encoded=java.net.URLEncoder.encode(query,"UTF-8");openExternalUrl("https://www.google.com/search?q="+encoded);}
   catch(Exception e){showWebError();}
  }
  @JavascriptInterface public void openWebsite(String rawUrl){
   try{
    Uri uri=Uri.parse(rawUrl==null?"":rawUrl.trim());
    String scheme=uri.getScheme();
    if(uri.getHost()==null||!("https".equalsIgnoreCase(scheme)||"http".equalsIgnoreCase(scheme))||uri.getUserInfo()!=null)throw new IllegalArgumentException("URL no permitida");
    openExternalUrl(uri.toString());
   }catch(Exception e){showWebError();}
  }
  @JavascriptInterface public String getVoices(){try{org.json.JSONArray out=new org.json.JSONArray();if(tts!=null&&tts.getVoices()!=null)for(android.speech.tts.Voice v:tts.getVoices()){org.json.JSONObject item=new org.json.JSONObject();item.put("name",v.getName());item.put("lang",v.getLocale().toLanguageTag());item.put("network",v.isNetworkConnectionRequired());item.put("quality",v.getQuality());out.put(item);}return out.toString();}catch(Exception e){return "[]";}}
  @JavascriptInterface public void setVoice(String name){runOnUiThread(()->{if(tts!=null&&name!=null&&tts.getVoices()!=null)for(android.speech.tts.Voice v:tts.getVoices())if(name.equals(v.getName())){tts.setVoice(v);break;}});}
  @JavascriptInterface public void setSpeechRate(float rate){runOnUiThread(()->{if(tts!=null)tts.setSpeechRate(Math.max(0.75f,Math.min(1.35f,rate)));});}
  @JavascriptInterface public void setSpeechPitch(float pitch){runOnUiThread(()->{if(tts!=null)tts.setPitch(Math.max(0.8f,Math.min(1.2f,pitch)));});}
  @JavascriptInterface public void speak(String text){runOnUiThread(()->{if(ttsReady){String clean=text==null?"":text.replaceAll("(?m)^\\s*[-+*]\\s+","").replaceAll("[*_~#]","").replaceAll("[•▪●◦]"," ").replaceAll("\\s+([,.;:!?])","$1").replaceAll("\\s+"," ").trim();if(!clean.isEmpty())tts.speak(clean,TextToSpeech.QUEUE_FLUSH,null,"orbit-tts");}else voiceEvent("onError","La voz todavía se prepara.");});}
  @JavascriptInterface public void stopSpeaking(){runOnUiThread(()->{if(tts!=null)tts.stop();});}
  @JavascriptInterface public void startListening(){runOnUiThread(()->beginListening());}
  @JavascriptInterface public void stopListening(){runOnUiThread(()->{if(recognizer!=null)recognizer.stopListening();});}
 }
 private final class LocalContentClient extends WebViewClientCompat {
  private boolean routeNavigation(Uri uri,boolean mainFrame){
   String scheme=uri.getScheme(),host=uri.getHost(),path=uri.getPath();
   boolean local="https".equalsIgnoreCase(scheme)&&"appassets.androidplatform.net".equalsIgnoreCase(host)&&path!=null&&path.startsWith("/assets/");
   if(local)return false;
   if(mainFrame&&host!=null&&("https".equalsIgnoreCase(scheme)||"http".equalsIgnoreCase(scheme)))openExternalUrl(uri.toString());
   return true;
  }
  @Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){return routeNavigation(r.getUrl(),r.isForMainFrame());}
  @Override @SuppressWarnings("deprecation") public boolean shouldOverrideUrlLoading(WebView v,String u){return routeNavigation(Uri.parse(u),true);}
  @Override public WebResourceResponse shouldInterceptRequest(WebView v,WebResourceRequest r){return assetLoader.shouldInterceptRequest(r.getUrl());}
  @Override @SuppressWarnings("deprecation") public WebResourceResponse shouldInterceptRequest(WebView v,String u){return assetLoader.shouldInterceptRequest(Uri.parse(u));}
 }
 @Override public void onCreate(Bundle b){super.onCreate(b);
  // Edge-to-edge controlado: los insets reales se aplican una sola vez al WebView.
  WindowCompat.setDecorFitsSystemWindows(getWindow(),false);
  getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
  getWindow().getDecorView().setSystemUiVisibility(0);
  getWindow().setStatusBarColor(Color.rgb(33,33,33));
  getWindow().setNavigationBarColor(Color.rgb(33,33,33));
  if(android.os.Build.VERSION.SDK_INT>=29){
   getWindow().setStatusBarContrastEnforced(false);
   getWindow().setNavigationBarContrastEnforced(false);
  }
  assetLoader=new WebViewAssetLoader.Builder().addPathHandler("/assets/",new WebViewAssetLoader.AssetsPathHandler(this)).build();
  webView=new WebView(this);webView.setBackgroundColor(Color.rgb(33,33,33));WebSettings s=webView.getSettings();
  s.setJavaScriptEnabled(true);s.setDomStorageEnabled(true);s.setDatabaseEnabled(true);s.setLoadsImagesAutomatically(true);
  s.setAllowFileAccess(false);s.setAllowContentAccess(false);s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
  webView.addJavascriptInterface(new OrbitBridge(),"OrbitEngine");webView.setWebViewClient(new LocalContentClient());webView.setWebChromeClient(new WebChromeClient());
  setContentView(webView);
  // Mantiene visibles Atrás, Inicio y Aplicaciones recientes.
  WindowInsetsControllerCompat barsController=WindowCompat.getInsetsController(getWindow(),getWindow().getDecorView());
  barsController.setAppearanceLightStatusBars(false);
  barsController.setAppearanceLightNavigationBars(false);
  barsController.show(WindowInsetsCompat.Type.systemBars());
  // Reserva una sola vez status bar, navegación, recortes y teclado.
  ViewCompat.setOnApplyWindowInsetsListener(webView,(view,insets)->{
   int types=WindowInsetsCompat.Type.systemBars()|WindowInsetsCompat.Type.displayCutout();
   androidx.core.graphics.Insets bars=insets.getInsets(types);
   androidx.core.graphics.Insets ime=insets.getInsets(WindowInsetsCompat.Type.ime());
   view.setPadding(bars.left,bars.top,bars.right,Math.max(bars.bottom,ime.bottom));
   return insets;
  });
  ViewCompat.requestApplyInsets(webView);
  tts=new TextToSpeech(this,this);webView.loadUrl("https://appassets.androidplatform.net/assets/www/index.html");
  // Las actualizaciones se consultan desde el módulo web compartido (version.json), sin duplicar avisos nativos.
 }

 private void validateAuthJson(String key,String value)throws Exception{
  if("orbit_local_accounts_v1".equals(key))new JSONArray(value);else new JSONObject(value);
 }
 private SecretKey getOrCreateAuthKey()throws Exception{
  KeyStore store=KeyStore.getInstance("AndroidKeyStore");store.load(null);
  if(store.containsAlias(AUTH_KEY_ALIAS))return (SecretKey)store.getKey(AUTH_KEY_ALIAS,null);
  KeyGenerator generator=KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES,"AndroidKeyStore");
  generator.init(new KeyGenParameterSpec.Builder(AUTH_KEY_ALIAS,KeyProperties.PURPOSE_ENCRYPT|KeyProperties.PURPOSE_DECRYPT)
   .setBlockModes(KeyProperties.BLOCK_MODE_GCM).setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
   .setKeySize(256).setRandomizedEncryptionRequired(true).build());
  return generator.generateKey();
 }
 private String encryptAuthValue(String value)throws Exception{
  Cipher cipher=Cipher.getInstance("AES/GCM/NoPadding");cipher.init(Cipher.ENCRYPT_MODE,getOrCreateAuthKey());
  byte[] iv=cipher.getIV(),body=cipher.doFinal(value.getBytes(StandardCharsets.UTF_8));
  byte[] packed=new byte[iv.length+body.length];System.arraycopy(iv,0,packed,0,iv.length);System.arraycopy(body,0,packed,iv.length,body.length);
  return "enc:v1:"+Base64.encodeToString(packed,Base64.NO_WRAP);
 }
 private String decryptAuthValue(String stored)throws Exception{
  byte[] packed=Base64.decode(stored.substring("enc:v1:".length()),Base64.NO_WRAP);
  if(packed.length<29)throw new IllegalArgumentException("Datos cifrados incompletos");
  byte[] iv=new byte[12],body=new byte[packed.length-12];System.arraycopy(packed,0,iv,0,12);System.arraycopy(packed,12,body,0,body.length);
  Cipher cipher=Cipher.getInstance("AES/GCM/NoPadding");cipher.init(Cipher.DECRYPT_MODE,getOrCreateAuthKey(),new GCMParameterSpec(128,iv));
  return new String(cipher.doFinal(body),StandardCharsets.UTF_8);
 }
 private void openExternalUrl(String url){
  runOnUiThread(()->{
   try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(url)));}
   catch(Exception e){showWebError();}
  });
 }
 private void showWebError(){
  runOnUiThread(()->new AlertDialog.Builder(MainActivity.this)
   .setMessage("No se pudo abrir el navegador. Comprueba que tengas un navegador instalado y conexión a Internet.")
   .setPositiveButton("Aceptar",null).show());
 }
 private void checkForUpdates(){
  new Thread(()->{
   HttpURLConnection connection=null;
   try{
    URL url=new URL("https://api.github.com/repos/Reiner955dev/NOVA-AI/releases/latest");
    connection=(HttpURLConnection)url.openConnection();connection.setRequestMethod("GET");
    connection.setConnectTimeout(8000);connection.setReadTimeout(8000);
    connection.setRequestProperty("Accept","application/vnd.github+json");
    connection.setRequestProperty("User-Agent","Orbit-AI-Android");
    if(connection.getResponseCode()!=200)return;
    BufferedReader reader=new BufferedReader(new InputStreamReader(connection.getInputStream()));
    StringBuilder body=new StringBuilder();String line;while((line=reader.readLine())!=null)body.append(line);reader.close();
    JSONObject release=new JSONObject(body.toString());
    String latest=release.optString("tag_name","").replaceFirst("^[vV]","");
    String current=getPackageVersion();
    JSONArray assets=release.optJSONArray("assets");String apkUrl=null;long assetUpdated=0;
    if(assets!=null)for(int i=0;i<assets.length();i++){
     JSONObject asset=assets.getJSONObject(i);String name=asset.optString("name","");
     if(name.equalsIgnoreCase("Orbit-AI-v1.0.8.apk")||name.toLowerCase(Locale.ROOT).endsWith(".apk")){
      apkUrl=asset.optString("browser_download_url",null);
      try{assetUpdated=java.time.Instant.parse(asset.optString("updated_at","")).toEpochMilli();}catch(Exception ignored){}
      if(name.equalsIgnoreCase("Orbit-AI-v1.0.8.apk"))break;
     }
    }
    if(apkUrl==null||latest.isEmpty())return;
    boolean newerVersion=compareVersions(latest,current)>0;
    boolean replacedSameVersion=compareVersions(latest,current)==0 && assetUpdated>BuildConfig.BUILD_TIME;
    if(!newerVersion&&!replacedSameVersion)return;
    final String releaseVersion=latest,downloadUrl=apkUrl;
    final String message=newerVersion
      ?"Hay una nueva versión disponible ("+releaseVersion+"). Tu versión actual es "+current+". ¿Quieres descargarla ahora?"
      :"Se publicó una actualización de Orbit AI "+releaseVersion+" que reemplaza los archivos anteriores. ¿Quieres descargar la versión corregida?";
    runOnUiThread(()->new AlertDialog.Builder(MainActivity.this)
      .setTitle("Actualización de Orbit AI")
      .setMessage(message)
      .setNegativeButton("Más tarde",(dialog,which)->dialog.dismiss())
      .setPositiveButton("Actualizar",(dialog,which)->{
       try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(downloadUrl)));}
       catch(Exception e){new AlertDialog.Builder(MainActivity.this).setMessage("No se pudo abrir la descarga.").setPositiveButton("Aceptar",null).show();}
      }).setCancelable(true).show());
   }catch(Exception ignored){
    // El chequeo es opcional: si no hay conexión, Orbit sigue funcionando localmente.
   }finally{if(connection!=null)connection.disconnect();}
  }).start();
 }
 private String getPackageVersion(){
  try{return getPackageManager().getPackageInfo(getPackageName(),0).versionName;}catch(Exception e){return "1.0.0";}
 }
 private int compareVersions(String a,String b){
  String[] left=a.split("\\."),right=b.split("\\.");
  for(int i=0;i<Math.max(left.length,right.length);i++){
   int x=i<left.length?parseVersionPart(left[i]):0;
   int y=i<right.length?parseVersionPart(right[i]):0;
   if(x!=y)return Integer.compare(x,y);
  }
  return 0;
 }
 private int parseVersionPart(String value){
  String digits=value.replaceAll("[^0-9].*$","");
  try{return digits.isEmpty()?0:Integer.parseInt(digits);}catch(Exception e){return 0;}
 }

 @Override public void onInit(int status){if(status==TextToSpeech.SUCCESS){ttsReady=true;tts.setLanguage(new Locale("es","ES"));tts.setSpeechRate(1.0f);tts.setPitch(1.0f);}}
 private void beginListening(){
  if(!SpeechRecognizer.isRecognitionAvailable(this)){voiceEvent("onError","El reconocimiento de voz no está disponible.");return;}
  if(checkSelfPermission(Manifest.permission.RECORD_AUDIO)!=PackageManager.PERMISSION_GRANTED){requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO},AUDIO_PERMISSION);return;}
  startRecognizer();
 }
 private void startRecognizer(){
  if(recognizer!=null)recognizer.destroy();recognizer=SpeechRecognizer.createSpeechRecognizer(this);
  recognizer.setRecognitionListener(new RecognitionListener(){
   public void onReadyForSpeech(Bundle b){voiceEvent("onStart","");} public void onBeginningOfSpeech(){}
   public void onRmsChanged(float v){} public void onBufferReceived(byte[] b){} public void onEndOfSpeech(){voiceEvent("onEnd","");}
   public void onError(int e){voiceEvent("onError","No se pudo reconocer la voz. Inténtalo otra vez.");}
   public void onResults(Bundle b){ArrayList<String> a=b.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);if(a!=null&&!a.isEmpty())voiceEvent("onResult",a.get(0));}
   public void onPartialResults(Bundle b){} public void onEvent(int e,Bundle b){}
  });
  Intent i=new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);i.putExtra(RecognizerIntent.EXTRA_LANGUAGE,"es");recognizer.startListening(i);
 }
 private void voiceEvent(String method,String value){if(webView==null)return;String q=JSONObject.quote(value==null?"":value);runOnUiThread(()->webView.evaluateJavascript("window.OrbitVoice&&window.OrbitVoice."+method+"("+q+")",null));}
 @Override public void onRequestPermissionsResult(int c,String[] p,int[] g){super.onRequestPermissionsResult(c,p,g);if(c==AUDIO_PERMISSION){if(g.length>0&&g[0]==PackageManager.PERMISSION_GRANTED)startRecognizer();else voiceEvent("onError","Permiso de micrófono denegado.");}}
 @Override public void onBackPressed(){if(webView!=null&&webView.canGoBack())webView.goBack();else super.onBackPressed();}
 @Override protected void onDestroy(){if(recognizer!=null)recognizer.destroy();if(tts!=null){tts.stop();tts.shutdown();}if(webView!=null)webView.destroy();super.onDestroy();}
}