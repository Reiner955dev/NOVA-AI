package com.orbitai.app;

import android.Manifest;
import android.app.Activity;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.media.AudioFormat;
import android.media.AudioRecord;
import android.media.MediaRecorder;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.camera.core.CameraSelector;
import androidx.camera.core.Preview;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.camera.view.PreviewView;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import com.google.common.util.concurrent.ListenableFuture;
import java.util.ArrayList;
import java.util.concurrent.ExecutionException;

/**
 * Primera base nativa de Orbit LIVE Studio.
 * CameraX muestra vídeo local real y AudioRecord mide la entrada del micrófono.
 * La captura de audio aún no se mezcla ni se envía a una transmisión.
 */
public class LiveStudioActivity extends Activity {
 private static final int CAMERA_REQUEST=8102, MIC_REQUEST=8103;
 private PreviewView previewView;
 private TextView cameraStatus,micStatus,sceneCount;
 private ProgressBar micMeter;
 private LinearLayout sceneList;
 private final ArrayList<String> scenes=new ArrayList<>();
 private CameraSelector cameraSelector=CameraSelector.DEFAULT_BACK_CAMERA;
 private ProcessCameraProvider cameraProvider;
 private boolean cameraRunning=false,micRunning=false;
 private volatile boolean meterThreadRunning=false;
 private AudioRecord audioRecord;
 private Thread meterThread;
 private Button cameraButton,micButton;

 @Override public void onCreate(Bundle state){
  super.onCreate(state);
  getWindow().setStatusBarColor(Color.rgb(13,16,23));
  getWindow().setNavigationBarColor(Color.rgb(13,16,23));
  scenes.add("Escena principal");scenes.add("Cámara");
  buildInterface();
  if(ContextCompat.checkSelfPermission(this,Manifest.permission.CAMERA)==PackageManager.PERMISSION_GRANTED)startCamera();
  else ActivityCompat.requestPermissions(this,new String[]{Manifest.permission.CAMERA},CAMERA_REQUEST);
 }

 private int dp(float value){return (int)(value*getResources().getDisplayMetrics().density+0.5f);}
 private TextView text(String value,int size,int color){
  TextView v=new TextView(this);v.setText(value);v.setTextSize(size);v.setTextColor(color);return v;
 }
 private LinearLayout column(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);return l;}
 private LinearLayout row(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.HORIZONTAL);l.setGravity(Gravity.CENTER_VERTICAL);return l;}
 private Button button(String label){Button b=new Button(this);b.setText(label);b.setAllCaps(false);return b;}
 private void buildInterface(){
  boolean wide=getResources().getConfiguration().screenWidthDp>=700;
  LinearLayout root=column();root.setBackgroundColor(Color.rgb(13,16,23));
  LinearLayout top=row();top.setPadding(dp(14),dp(5),dp(14),dp(5));top.setBackgroundColor(Color.rgb(22,27,38));
  TextView brand=text("ORBIT  LIVE STUDIO",18,Color.WHITE);brand.setTypeface(null,1);
  top.addView(brand,new LinearLayout.LayoutParams(0,dp(48),1));
  Button close=button("Volver");close.setOnClickListener(v->finish());top.addView(close);root.addView(top);

  LinearLayout workspace=wide?row():column();workspace.setPadding(dp(7),dp(7),dp(7),dp(7));
  LinearLayout scenesPanel=column();scenesPanel.setPadding(dp(8),dp(7),dp(8),dp(7));scenesPanel.setBackgroundColor(Color.rgb(22,27,38));
  scenesPanel.addView(text("ESCENAS",12,Color.LTGRAY));
  sceneCount=text("2 escenas",10,Color.GRAY);scenesPanel.addView(sceneCount);
  sceneList=wide?column():row();scenesPanel.addView(sceneList,new LinearLayout.LayoutParams(-1,0,1));
  Button addScene=button("+ Escena");addScene.setOnClickListener(v->{String name="Escena "+(scenes.size()+1);scenes.add(name);renderScenes();});scenesPanel.addView(addScene);
  if(wide)workspace.addView(scenesPanel,new LinearLayout.LayoutParams(dp(145),-1));
  else workspace.addView(scenesPanel,new LinearLayout.LayoutParams(-1,dp(112)));

  LinearLayout center=column();center.setPadding(dp(7),dp(5),dp(7),dp(5));
  center.addView(text("VISTA PREVIA · CÁMARA LOCAL",12,Color.LTGRAY));
  previewView=new PreviewView(this);previewView.setImplementationMode(PreviewView.ImplementationMode.COMPATIBLE);previewView.setBackgroundColor(Color.BLACK);
  LinearLayout.LayoutParams cameraParams=new LinearLayout.LayoutParams(-1,0,1);cameraParams.setMargins(0,dp(6),0,dp(6));center.addView(previewView,cameraParams);
  cameraStatus=text("Preparando cámara…",11,Color.rgb(255,190,80));center.addView(cameraStatus);
  LinearLayout cameraActions=row();
  cameraButton=button("Detener cámara");cameraButton.setOnClickListener(v->toggleCamera());
  Button flip=button("Cambiar cámara");flip.setOnClickListener(v->{cameraSelector=cameraSelector==CameraSelector.DEFAULT_BACK_CAMERA?CameraSelector.DEFAULT_FRONT_CAMERA:CameraSelector.DEFAULT_BACK_CAMERA;startCamera();});
  cameraActions.addView(cameraButton,new LinearLayout.LayoutParams(0,dp(48),1));cameraActions.addView(flip,new LinearLayout.LayoutParams(0,dp(48),1));center.addView(cameraActions);
  workspace.addView(center,new LinearLayout.LayoutParams(wide?0:-1,wide?-1:0,1));

  LinearLayout tools=column();tools.setPadding(dp(9),dp(9),dp(9),dp(9));tools.setBackgroundColor(Color.rgb(22,27,38));
  tools.addView(text("FUENTES",12,Color.LTGRAY));tools.addView(text("Cámara del dispositivo · vista previa",12,Color.WHITE));
  tools.addView(text("MEZCLADOR · ENTRADA LOCAL",12,Color.LTGRAY));
  micStatus=text("Micrófono detenido",11,Color.LTGRAY);tools.addView(micStatus);
  micMeter=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);micMeter.setMax(100);micMeter.setProgress(0);tools.addView(micMeter,new LinearLayout.LayoutParams(-1,dp(10)));
  micButton=button("Iniciar monitor de micrófono");micButton.setOnClickListener(v->toggleMic());tools.addView(micButton);
  tools.addView(text("EMISIÓN",12,Color.LTGRAY));
  TextView streamState=text("Sin conexión · RTMP aún no integrado",11,Color.rgb(255,190,80));tools.addView(streamState);
  tools.addView(text("La vista previa y el medidor son locales; todavía no se transmite audio ni vídeo.",10,Color.GRAY));
  if(wide)workspace.addView(tools,new LinearLayout.LayoutParams(dp(205),-1));
  else workspace.addView(tools,new LinearLayout.LayoutParams(-1,dp(190)));
  root.addView(workspace,new LinearLayout.LayoutParams(-1,0,1));
  TextView footer=text(wide?"MODO ESCRITORIO · MOTOR NATIVO ANDROID":"MODO MÓVIL · MOTOR NATIVO ANDROID",10,Color.GRAY);footer.setGravity(Gravity.CENTER);footer.setPadding(0,dp(5),0,dp(5));root.addView(footer);
  setContentView(root);renderScenes();
 }
 private void renderScenes(){
  if(sceneList==null)return;sceneList.removeAllViews();sceneCount.setText(scenes.size()+" escenas");
  for(int i=0;i<scenes.size();i++){
   final int index=i;TextView item=text((i==0?"▣  ":"□  ")+scenes.get(i),12,Color.WHITE);
   item.setPadding(dp(7),dp(8),dp(7),dp(8));item.setOnClickListener(v->Toast.makeText(this,"Seleccionada: "+scenes.get(index),Toast.LENGTH_SHORT).show());
   sceneList.addView(item,new LinearLayout.LayoutParams(sceneList.getOrientation()==LinearLayout.HORIZONTAL?-2:-1,sceneList.getOrientation()==LinearLayout.HORIZONTAL?-1:-2));
  }
 }
 private void toggleCamera(){
  if(cameraRunning){if(cameraProvider!=null)cameraProvider.unbindAll();cameraRunning=false;previewView.setVisibility(View.INVISIBLE);cameraButton.setText("Iniciar cámara");cameraStatus.setText("Cámara detenida");}
  else{previewView.setVisibility(View.VISIBLE);startCamera();}
 }
 private void startCamera(){
  if(ContextCompat.checkSelfPermission(this,Manifest.permission.CAMERA)!=PackageManager.PERMISSION_GRANTED){
   ActivityCompat.requestPermissions(this,new String[]{Manifest.permission.CAMERA},CAMERA_REQUEST);return;
  }
  cameraStatus.setText("Conectando cámara…");
  ListenableFuture<ProcessCameraProvider> future=ProcessCameraProvider.getInstance(this);
  future.addListener(()->{
   try{
    cameraProvider=future.get();Preview preview=new Preview.Builder().build();preview.setSurfaceProvider(previewView.getSurfaceProvider());
    cameraProvider.unbindAll();cameraProvider.bindToLifecycle(this,cameraSelector,preview);
    cameraRunning=true;cameraButton.setText("Detener cámara");cameraStatus.setText("Cámara activa · vista previa local");
   }catch(ExecutionException|InterruptedException|IllegalArgumentException|SecurityException e){
    cameraRunning=false;cameraStatus.setText("Cámara no disponible: "+e.getClass().getSimpleName());
    Toast.makeText(this,"No se pudo iniciar la cámara. Comprueba permisos y disponibilidad.",Toast.LENGTH_LONG).show();
   }
  },ContextCompat.getMainExecutor(this));
 }
 private void toggleMic(){
  if(micRunning){stopMicMeter();return;}
  if(ContextCompat.checkSelfPermission(this,Manifest.permission.RECORD_AUDIO)!=PackageManager.PERMISSION_GRANTED){
   ActivityCompat.requestPermissions(this,new String[]{Manifest.permission.RECORD_AUDIO},MIC_REQUEST);return;
  }
  startMicMeter();
 }
 private void startMicMeter(){
  int rate=16000,buffer=AudioRecord.getMinBufferSize(rate,AudioFormat.CHANNEL_IN_MONO,AudioFormat.ENCODING_PCM_16BIT);
  if(buffer<=0){micStatus.setText("Entrada de micrófono no compatible");return;}
  try{
   audioRecord=new AudioRecord(MediaRecorder.AudioSource.MIC,rate,AudioFormat.CHANNEL_IN_MONO,AudioFormat.ENCODING_PCM_16BIT,Math.max(buffer*2,rate/2));
   if(audioRecord.getState()!=AudioRecord.STATE_INITIALIZED){audioRecord.release();audioRecord=null;micStatus.setText("No se pudo abrir el micrófono");return;}
   audioRecord.startRecording();micRunning=true;meterThreadRunning=true;micButton.setText("Detener monitor");micStatus.setText("Micrófono activo · medición local");
   meterThread=new Thread(()->{
    short[] samples=new short[1024];
    while(meterThreadRunning&&audioRecord!=null){
     int read;
     try{read=audioRecord.read(samples,0,samples.length);}catch(Exception e){break;}
     if(read>0){
      double sum=0;for(int i=0;i<read;i++){double value=samples[i]/32768.0;sum+=value*value;}
      double rms=Math.sqrt(sum/read);int level=(int)Math.max(0,Math.min(100,20*Math.log10(Math.max(rms,0.00001))+100));
      runOnUiThread(()->{if(micMeter!=null&&micRunning)micMeter.setProgress(level);});
     }
    }
   },"OrbitMicMeter");meterThread.start();
  }catch(SecurityException|IllegalArgumentException e){micStatus.setText("No se pudo acceder al micrófono");stopMicMeter();}
 }
 private void stopMicMeter(){
  meterThreadRunning=false;micRunning=false;
  if(audioRecord!=null){try{audioRecord.stop();}catch(Exception ignored){}try{audioRecord.release();}catch(Exception ignored){}audioRecord=null;}
  if(micMeter!=null)micMeter.setProgress(0);if(micButton!=null)micButton.setText("Iniciar monitor de micrófono");
  if(micStatus!=null)micStatus.setText("Micrófono detenido");
 }
 @Override public void onRequestPermissionsResult(int requestCode,@NonNull String[] permissions,@NonNull int[] results){
  super.onRequestPermissionsResult(requestCode,permissions,results);
  if(results.length>0&&results[0]==PackageManager.PERMISSION_GRANTED){
   if(requestCode==CAMERA_REQUEST)startCamera();else if(requestCode==MIC_REQUEST)startMicMeter();
  }else if(requestCode==CAMERA_REQUEST)cameraStatus.setText("Permiso de cámara denegado");
  else if(requestCode==MIC_REQUEST)micStatus.setText("Permiso de micrófono denegado");
 }
 @Override protected void onDestroy(){
  stopMicMeter();if(cameraProvider!=null)cameraProvider.unbindAll();super.onDestroy();
 }
}
