package com.orbitai.app;
import android.Manifest;
import android.app.Activity;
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
import androidx.webkit.WebViewClientCompat;
import java.util.ArrayList;
import java.util.Locale;
import org.json.JSONObject;

public class MainActivity extends Activity implements TextToSpeech.OnInitListener {
 private static final int AUDIO_PERMISSION=7401;
 private WebView webView; private WebViewAssetLoader assetLoader;
 private TextToSpeech tts; private SpeechRecognizer recognizer; private boolean ttsReady=false;
 public final class OrbitBridge {
  @JavascriptInterface public String generate(String prompt,String model){return OrbitEngine.generate(prompt,model);}
  @JavascriptInterface public String version(){return OrbitEngine.version();}
  @JavascriptInterface public void speak(String text){runOnUiThread(()->{if(ttsReady)tts.speak(text==null?"":text,TextToSpeech.QUEUE_FLUSH,null,"orbit-tts");else voiceEvent("onError","La voz todavía se prepara.");});}
  @JavascriptInterface public void stopSpeaking(){runOnUiThread(()->{if(tts!=null)tts.stop();});}
  @JavascriptInterface public void startListening(){runOnUiThread(()->beginListening());}
  @JavascriptInterface public void stopListening(){runOnUiThread(()->{if(recognizer!=null)recognizer.stopListening();});}
 }
 private final class LocalContentClient extends WebViewClientCompat {
  @Override public WebResourceResponse shouldInterceptRequest(WebView v,WebResourceRequest r){return assetLoader.shouldInterceptRequest(r.getUrl());}
  @Override @SuppressWarnings("deprecation") public WebResourceResponse shouldInterceptRequest(WebView v,String u){return assetLoader.shouldInterceptRequest(Uri.parse(u));}
 }
 @Override public void onCreate(Bundle b){super.onCreate(b);
  getWindow().setStatusBarColor(Color.rgb(11,13,18));getWindow().setNavigationBarColor(Color.rgb(11,13,18));
  assetLoader=new WebViewAssetLoader.Builder().addPathHandler("/assets/",new WebViewAssetLoader.AssetsPathHandler(this)).build();
  webView=new WebView(this);webView.setBackgroundColor(Color.rgb(11,13,18));WebSettings s=webView.getSettings();
  s.setJavaScriptEnabled(true);s.setDomStorageEnabled(true);s.setDatabaseEnabled(true);s.setLoadsImagesAutomatically(true);
  s.setAllowFileAccess(false);s.setAllowContentAccess(false);s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
  webView.addJavascriptInterface(new OrbitBridge(),"OrbitEngine");webView.setWebViewClient(new LocalContentClient());webView.setWebChromeClient(new WebChromeClient());
  setContentView(webView);tts=new TextToSpeech(this,this);webView.loadUrl("https://appassets.androidplatform.net/assets/www/index.html");
 }
 @Override public void onInit(int status){if(status==TextToSpeech.SUCCESS){ttsReady=true;tts.setLanguage(new Locale("es","ES"));}}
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