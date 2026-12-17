package com.orbitai.app;

import android.Manifest;
import android.app.Activity;
import android.content.pm.PackageManager;
import android.content.Intent;
import android.net.Uri;
import android.graphics.Color;
import android.media.AudioFormat;
import android.media.AudioRecord;
import android.media.MediaRecorder;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.VideoView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.activity.ComponentActivity;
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
public class LiveStudioActivity extends ComponentActivity {
 private static final int CAMERA_REQUEST=8102, MIC_REQUEST=8103;
 private PreviewView previewView;
 private FrameLayout previewContainer;
 private ImageView imageSource;
 private VideoView videoSource;
 private TextView sourceStatus;
 private static final int MEDIA_REQUEST=8104;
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
  previewContainer=new FrameLayout(this);previewContainer.setBackgroundColor(Color.BLACK);
  previewView=new PreviewView(this);previewView.setImplementationMode(PreviewView.ImplementationMode.COMPATIBLE);previewView.setBackgroundColor(Color.BLACK);
  previewContainer.addView(previewView,new FrameLayout.LayoutParams(-1,-1));
  imageSource=new ImageView(this);imageSource.setScaleType(ImageView.ScaleType.FIT_CENTER);imageSource.setBackgroundColor(Color.TRANSPARENT);imageSource.setVisibility(View.GONE);
  previewContainer.addView(imageSource,new FrameLayout.LayoutParams(-1,-1));
  videoSource=new VideoView(this);videoSource.setVisibility(View.GONE);
  previewContainer.addView(videoSource,new FrameLayout.LayoutParams(-1,-1));
  LinearLayout.LayoutParams cameraParams=new LinearLayout.LayoutParams(-1,0,1);cameraParams.setMargins(0,dp(6),0,dp(6));center.addView(previewContainer,cameraParams);
  cameraStatus=text("Preparando cámara…",11,Color.rgb(255,190,80));center.addView(cameraStatus);
  LinearLayout cameraActions=row();
  cameraButton=button("Detener cámara");cameraButton.setOnClickListener(v->toggleCamera());
  Button flip=button("Cambiar cámara");flip.setOnClickListener(v->{cameraSelector=cameraSelector==CameraSelector.DEFAULT_BACK_CAMERA?CameraSelector.DEFAULT_FRONT_CAMERA:CameraSelector.DEFAULT_BACK_CAMERA;startCamera();});
  cameraActions.addView(cameraButton,new LinearLayout.LayoutParams(0,dp(48),1));cameraActions.addView(flip,new LinearLayout.LayoutParams(0,dp(48),1));center.addView(cameraActions);
  workspace.addView(center,new LinearLayout.LayoutParams(wide?0:-1,wide?-1:0,1));

  LinearLayout tools=column();tools.setPadding(dp(9),dp(9),dp(9),dp(9));tools.setBackgroundColor(Color.rgb(22,27,38));
  tools.addView(text("FUENTES",12,Color.LTGRAY));tools.addView(text("Cámara del dispositivo · vista previa",12,Color.WHITE));
  Button addMedia=button("Añadir imagen o vídeo");addMedia.setOnClickListener(v->openMediaPicker());tools.addView(addMedia);
  Button clearMedia=button("Quitar fuente multimedia");clearMedia.setOnClickListener(v->clearMediaSource());tools.addView(clearMedia);
  sourceStatus=text("Sin fuente multimedia añadida",10,Color.GRAY);tools.addView(sourceStatus);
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
 private void openMediaPicker(){
  Intent intent=new Intent(Intent.ACTION_OPEN_DOCUMENT);
  intent.addCategory(Intent.CATEGORY_OPENABLE);
  intent.setType("*/*");
  intent.putExtra(Intent.EXTRA_MIME_TYPES,new String[]{"image/*","video/*"});
  intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION|Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
  try{startActivityForResult(intent,MEDIA_REQUEST);}catch(Exception e){Toast.makeText(this,"No se pudo abrir el selector de archivos.",Toast.LENGTH_LONG).show();}
 }
 private void clearMediaSource(){
  if(videoSource!=null){videoSource.stopPlayback();videoSource.setVisibility(View.GONE);}
  if(imageSource!=null){imageSource.setImageDrawable(null);imageSource.setVisibility(View.GONE);}
  if(sourceStatus!=null)sourceStatus.setText("Sin fuente multimedia añadida");
 }
 @Override protected void onActivityResult(int requestCode,int resultCode,Intent data){
  super.onActivityResult(requestCode,resultCode,data);
  if(requestCode!=MEDIA_REQUEST||resultCode!=RESULT_OK||data==null||data.getData()==null)return;
  Uri uri=data.getData();
  try{
   if((data.getFlags()&Intent.FLAG_GRANT_READ_URI_PERMISSION)!=0){
    try{getContentResolver().takePersistableUriPermission(uri,Intent.FLAG_GRANT_READ_URI_PERMISSION);}catch(Exception ignored){}
   }
   String type=getContentResolver().getType(uri);
   if(type==null)throw new IllegalArgumentException("Tipo de archivo desconocido");
   if(type.startsWith("image/")){
    if(videoSource!=null){videoSource.stopPlayback();videoSource.setVisibility(View.GONE);}
    imageSource.setImageURI(uri);imageSource.setVisibility(View.VISIBLE);
    sourceStatus.setText("Imagen cargada · superposición local");
   }else if(type.startsWith("video/")){
    imageSource.setImageDrawable(null);imageSource.setVisibility(View.GONE);
    videoSource.setVisibility(View.VISIBLE);videoSource.setVideoURI(uri);
    videoSource.setOnPreparedListener(mp->{mp.setLooping(true);videoSource.start();});
    sourceStatus.setText("Vídeo cargado · reproducción local");
   }else throw new IllegalArgumentException("Formato no compatible");
  }catch(Exception e){clearMediaSource();Toast.makeText(this,"No se pudo cargar ese archivo multimedia.",Toast.LENGTH_LONG).show();}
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
   final AudioRecord recorder=audioRecord;
   meterThread=new Thread(()->{
    short[] samples=new short[1024];
    while(meterThreadRunning){
     int read;
     try{read=recorder.read(samples,0,samples.length);}catch(Exception e){break;}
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
  meterThread=null;
 }
 @Override public void onRequestPermissionsResult(int requestCode,@NonNull String[] permissions,@NonNull int[] results){
  super.onRequestPermissionsResult(requestCode,permissions,results);
  if(results.length>0&&results[0]==PackageManager.PERMISSION_GRANTED){
   if(requestCode==CAMERA_REQUEST)startCamera();else if(requestCode==MIC_REQUEST)startMicMeter();
  }else if(requestCode==CAMERA_REQUEST)cameraStatus.setText("Permiso de cámara denegado");
  else if(requestCode==MIC_REQUEST)micStatus.setText("Permiso de micrófono denegado");
 }
 @Override protected void onDestroy(){
  stopMicMeter();clearMediaSource();if(cameraProvider!=null)cameraProvider.unbindAll();super.onDestroy();
 }
}

// Rebuild marker: standalone Orbit LIVE Studio workflow verification fixed.
