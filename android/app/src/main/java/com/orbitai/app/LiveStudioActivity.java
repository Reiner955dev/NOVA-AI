package com.orbitai.app;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.media.AudioFormat;
import android.media.AudioRecord;
import android.media.MediaRecorder;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.VideoView;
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
 * Orbit LIVE Studio: interfaz nativa adaptable con modos móvil y escritorio.
 * CameraX y AudioRecord se mantienen como herramientas locales. No se anuncia
 * una emisión RTMP mientras no exista un motor de transmisión integrado.
 */
public class LiveStudioActivity extends ComponentActivity {
 private static final int CAMERA_REQUEST=8102, MIC_REQUEST=8103, MEDIA_REQUEST=8104;
 private static final int BG=Color.rgb(8,12,21), CARD=Color.rgb(17,24,39), CARD_ALT=Color.rgb(22,31,49);
 private static final int TEXT=Color.rgb(241,245,249), MUTED=Color.rgb(148,163,184), CYAN=Color.rgb(34,211,238), PURPLE=Color.rgb(139,92,246);
 private PreviewView previewView;
 private FrameLayout previewContainer;
 private ImageView imageSource;
 private VideoView videoSource;
 private TextView sourceStatus,cameraStatus,micStatus,sceneCount,modeLabel;
 private ProgressBar micMeter;
 private LinearLayout sceneList;
 private final ArrayList<String> scenes=new ArrayList<>();
 private CameraSelector cameraSelector=CameraSelector.DEFAULT_BACK_CAMERA;
 private ProcessCameraProvider cameraProvider;
 private boolean cameraRunning=false,micRunning=false,desktopMode=false;
 private volatile boolean meterThreadRunning=false;
 private AudioRecord audioRecord;
 private Thread meterThread;
 private Button cameraButton,micButton,modeButton;
 private Uri selectedMediaUri;
 private boolean selectedMediaVideo=false;

 @Override public void onCreate(Bundle state){
  super.onCreate(state);
  getWindow().setStatusBarColor(BG);
  getWindow().setNavigationBarColor(BG);
  desktopMode=getResources().getConfiguration().screenWidthDp>=700;
  scenes.add("Escena principal");scenes.add("Cámara");
  buildInterface();
  if(ContextCompat.checkSelfPermission(this,Manifest.permission.CAMERA)==PackageManager.PERMISSION_GRANTED)startCamera();
  else ActivityCompat.requestPermissions(this,new String[]{Manifest.permission.CAMERA},CAMERA_REQUEST);
 }
 private int dp(float value){return (int)(value*getResources().getDisplayMetrics().density+0.5f);}
 private GradientDrawable shape(int color,int stroke){
  GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(16));
  if(stroke!=0)d.setStroke(dp(1),stroke);return d;
 }
 private TextView text(String value,int size,int color){
  TextView v=new TextView(this);v.setText(value);v.setTextSize(size);v.setTextColor(color);return v;
 }
 private LinearLayout column(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);return l;}
 private LinearLayout row(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.HORIZONTAL);l.setGravity(Gravity.CENTER_VERTICAL);return l;}
 private Button button(String label,boolean primary){
  Button b=new Button(this);b.setText(label);b.setAllCaps(false);b.setTextSize(12);b.setTypeface(null,Typeface.BOLD);
  b.setTextColor(primary?Color.rgb(5,18,29):TEXT);b.setMinHeight(dp(44));b.setPadding(dp(12),0,dp(12),0);
  b.setBackground(shape(primary?CYAN:CARD_ALT,primary?0:Color.rgb(48,64,88)));return b;
 }
 private TextView sectionTitle(String value){
  TextView t=text(value.toUpperCase(),11,CYAN);t.setTypeface(null,Typeface.BOLD);t.setLetterSpacing(.08f);return t;
 }
 private LinearLayout card(){
  LinearLayout l=column();l.setPadding(dp(14),dp(13),dp(14),dp(13));l.setBackground(shape(CARD,Color.rgb(35,48,69)));return l;
 }
 private void gap(LinearLayout parent,int height){View v=new View(this);parent.addView(v,new LinearLayout.LayoutParams(1,dp(height)));}
 private void buildInterface(){
  LinearLayout root=column();root.setBackgroundColor(BG);
  LinearLayout top=row();top.setPadding(dp(16),dp(9),dp(14),dp(9));top.setBackgroundColor(Color.rgb(12,18,30));
  ImageView logo=new ImageView(this);logo.setImageResource(com.orbitai.app.R.drawable.orbit_live_logo);
  top.addView(logo,new LinearLayout.LayoutParams(dp(42),dp(42)));
  LinearLayout brand=column();brand.setPadding(dp(10),0,0,0);
  TextView brandName=text("ORBIT LIVE",17,TEXT);brandName.setTypeface(null,Typeface.BOLD);
  TextView brandSub=text("STUDIO  ·  CONTROL ROOM",9,MUTED);brandSub.setLetterSpacing(.12f);
  brand.addView(brandName);brand.addView(brandSub);
  top.addView(brand,new LinearLayout.LayoutParams(0,-2,1));
  modeButton=button(desktopMode?"MODO MÓVIL":"MODO ESCRITORIO",false);
  modeButton.setOnClickListener(v->switchLayout());top.addView(modeButton);
  Button close=button("Salir",false);close.setOnClickListener(v->finish());
  LinearLayout.LayoutParams closeParams=new LinearLayout.LayoutParams(-2,dp(44));closeParams.setMargins(dp(7),0,0,0);top.addView(close,closeParams);
  root.addView(top,new LinearLayout.LayoutParams(-1,-2));

  if(desktopMode)buildDesktopWorkspace(root);else buildMobileWorkspace(root);
  TextView footer=text(desktopMode?"ORBIT LIVE STUDIO  •  INTERFAZ DE ESCRITORIO":"ORBIT LIVE STUDIO  •  INTERFAZ MÓVIL",9,MUTED);
  footer.setGravity(Gravity.CENTER);footer.setPadding(0,dp(8),0,dp(8));root.addView(footer);
  setContentView(root);
  if(selectedMediaUri!=null)applyMediaSource(selectedMediaUri,selectedMediaVideo);
  renderScenes();
 }
 private void buildDesktopWorkspace(LinearLayout root){
  HorizontalScrollView scroll=new HorizontalScrollView(this);scroll.setFillViewport(true);scroll.setHorizontalScrollBarEnabled(false);
  LinearLayout workspace=row();workspace.setPadding(dp(12),dp(12),dp(12),dp(12));workspace.setGravity(Gravity.TOP);
  workspace.addView(buildScenesPanel(true),new LinearLayout.LayoutParams(dp(190),-1));
  LinearLayout center=buildPreviewPanel();
  LinearLayout.LayoutParams centerParams=new LinearLayout.LayoutParams(dp(620),-1);centerParams.setMargins(dp(12),0,dp(12),0);
  workspace.addView(center,centerParams);
  workspace.addView(buildToolsPanel(),new LinearLayout.LayoutParams(dp(255),-1));
  scroll.addView(workspace,new HorizontalScrollView.LayoutParams(-2,-1));
  root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
 }
 private void buildMobileWorkspace(LinearLayout root){
  LinearLayout workspace=column();workspace.setPadding(dp(10),dp(9),dp(10),dp(8));
  workspace.addView(buildScenesPanel(false),new LinearLayout.LayoutParams(-1,dp(91)));
  LinearLayout center=buildPreviewPanel();
  LinearLayout.LayoutParams centerParams=new LinearLayout.LayoutParams(-1,0,1);centerParams.setMargins(0,dp(9),0,dp(9));
  workspace.addView(center,centerParams);
  workspace.addView(buildToolsPanel(),new LinearLayout.LayoutParams(-1,dp(194)));
  root.addView(workspace,new LinearLayout.LayoutParams(-1,0,1));
 }
 private LinearLayout buildScenesPanel(boolean desktop){
  LinearLayout panel=card();panel.addView(sectionTitle("Escenas"));
  sceneCount=text("2 escenas · escena activa",10,MUTED);sceneCount.setPadding(0,dp(4),0,dp(6));panel.addView(sceneCount);
  sceneList=desktop?column():row();panel.addView(sceneList,new LinearLayout.LayoutParams(-1,0,1));
  Button add=button("+ Nueva escena",false);add.setOnClickListener(v->{String name="Escena "+(scenes.size()+1);scenes.add(name);renderScenes();});
  panel.addView(add,new LinearLayout.LayoutParams(-1,dp(40)));return panel;
 }
 private LinearLayout buildPreviewPanel(){
  LinearLayout panel=card();
  LinearLayout heading=row();
  TextView title=sectionTitle("Vista previa");heading.addView(title,new LinearLayout.LayoutParams(0,-2,1));
  TextView live=text("●  PREVIEW LOCAL",10,CYAN);live.setTypeface(null,Typeface.BOLD);heading.addView(live);
  panel.addView(heading);
  TextView hint=text("Cámara del dispositivo · señal local",10,MUTED);hint.setPadding(0,dp(4),0,dp(7));panel.addView(hint);
  previewContainer=new FrameLayout(this);previewContainer.setBackground(shape(Color.BLACK,Color.rgb(45,61,83)));
  previewView=new PreviewView(this);previewView.setImplementationMode(PreviewView.ImplementationMode.COMPATIBLE);
  previewView.setBackgroundColor(Color.BLACK);previewContainer.addView(previewView,new FrameLayout.LayoutParams(-1,-1));
  imageSource=new ImageView(this);imageSource.setScaleType(ImageView.ScaleType.FIT_CENTER);imageSource.setVisibility(View.GONE);
  previewContainer.addView(imageSource,new FrameLayout.LayoutParams(-1,-1));
  videoSource=new VideoView(this);videoSource.setVisibility(View.GONE);
  previewContainer.addView(videoSource,new FrameLayout.LayoutParams(-1,-1));
  LinearLayout.LayoutParams previewParams=new LinearLayout.LayoutParams(-1,0,1);previewParams.setMargins(0,0,0,dp(8));
  panel.addView(previewContainer,previewParams);
  cameraStatus=text("Preparando cámara…",10,MUTED);panel.addView(cameraStatus);
  LinearLayout actions=row();cameraButton=button("Detener cámara",true);
  cameraButton.setOnClickListener(v->toggleCamera());
  Button flip=button("Cambiar cámara",false);flip.setOnClickListener(v->{
   cameraSelector=cameraSelector==CameraSelector.DEFAULT_BACK_CAMERA?CameraSelector.DEFAULT_FRONT_CAMERA:CameraSelector.DEFAULT_BACK_CAMERA;startCamera();
  });
  actions.addView(cameraButton,new LinearLayout.LayoutParams(0,dp(44),1));
  LinearLayout.LayoutParams flipParams=new LinearLayout.LayoutParams(0,dp(44),1);flipParams.setMargins(dp(7),0,0,0);actions.addView(flip,flipParams);
  panel.addView(actions);return panel;
 }
 private LinearLayout buildToolsPanel(){
  LinearLayout panel=card();panel.addView(sectionTitle("Fuentes"));
  TextView sourceTitle=text("Multimedia",12,TEXT);sourceTitle.setTypeface(null,Typeface.BOLD);sourceTitle.setPadding(0,dp(6),0,dp(4));panel.addView(sourceTitle);
  LinearLayout mediaActions=row();
  Button addMedia=button("Añadir archivo",true);addMedia.setOnClickListener(v->openMediaPicker());
  Button clearMedia=button("Quitar",false);clearMedia.setOnClickListener(v->clearMediaSource());
  mediaActions.addView(addMedia,new LinearLayout.LayoutParams(0,dp(40),1));
  LinearLayout.LayoutParams clearParams=new LinearLayout.LayoutParams(0,dp(40),1);clearParams.setMargins(dp(6),0,0,0);mediaActions.addView(clearMedia,clearParams);
  panel.addView(mediaActions);
  sourceStatus=text("Sin fuente multimedia",9,MUTED);sourceStatus.setPadding(0,dp(4),0,dp(9));panel.addView(sourceStatus);
  panel.addView(sectionTitle("Audio · entrada local"));
  micStatus=text("Micrófono detenido",10,MUTED);micStatus.setPadding(0,dp(5),0,dp(4));panel.addView(micStatus);
  micMeter=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);micMeter.setMax(100);micMeter.setProgress(0);
  panel.addView(micMeter,new LinearLayout.LayoutParams(-1,dp(8)));
  micButton=button("Iniciar monitor de micrófono",false);micButton.setOnClickListener(v->toggleMic());
  LinearLayout.LayoutParams micParams=new LinearLayout.LayoutParams(-1,dp(40));micParams.setMargins(0,dp(7),0,dp(11));panel.addView(micButton,micParams);
  panel.addView(sectionTitle("Emisión"));
  TextView stream=text("○  Sin conexión",12,Color.rgb(251,191,36));stream.setTypeface(null,Typeface.BOLD);stream.setPadding(0,dp(6),0,dp(3));panel.addView(stream);
  TextView note=text("RTMP y mezcla de audio/vídeo aún no están integrados. Esta vista previa no transmite.",9,MUTED);panel.addView(note);
  return panel;
 }
 private void switchLayout(){
  boolean wasCameraRunning=cameraRunning;
  if(cameraProvider!=null)cameraProvider.unbindAll();cameraRunning=false;
  stopMicMeter();
  desktopMode=!desktopMode;buildInterface();
  if(wasCameraRunning||ContextCompat.checkSelfPermission(this,Manifest.permission.CAMERA)==PackageManager.PERMISSION_GRANTED)startCamera();
  Toast.makeText(this,desktopMode?"Modo escritorio activado":"Modo móvil activado",Toast.LENGTH_SHORT).show();
 }
 private void renderScenes(){
  if(sceneList==null)return;sceneList.removeAllViews();sceneCount.setText(scenes.size()+" escenas · selecciona una");
  for(int i=0;i<scenes.size();i++){
   final int index=i;TextView item=text((i==0?"◆  ":"◇  ")+scenes.get(i),11,i==0?CYAN:TEXT);
   item.setPadding(dp(9),dp(8),dp(9),dp(8));item.setBackground(shape(i==0?Color.rgb(22,47,65):CARD_ALT,0));
   item.setOnClickListener(v->{for(int j=0;j<sceneList.getChildCount();j++){View child=sceneList.getChildAt(j);if(child instanceof TextView){child.setBackground(shape(j==index?Color.rgb(22,47,65):CARD_ALT,0));((TextView)child).setTextColor(j==index?CYAN:TEXT);}}Toast.makeText(this,"Escena seleccionada: "+scenes.get(index),Toast.LENGTH_SHORT).show();});
   LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(sceneList.getOrientation()==LinearLayout.HORIZONTAL?-2:-1,-2);p.setMargins(0,dp(2),dp(5),dp(2));sceneList.addView(item,p);
  }
 }
 private void openMediaPicker(){
  Intent intent=new Intent(Intent.ACTION_OPEN_DOCUMENT);intent.addCategory(Intent.CATEGORY_OPENABLE);intent.setType("*/*");
  intent.putExtra(Intent.EXTRA_MIME_TYPES,new String[]{"image/*","video/*"});
  intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION|Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
  try{startActivityForResult(intent,MEDIA_REQUEST);}catch(Exception e){Toast.makeText(this,"No se pudo abrir el selector de archivos.",Toast.LENGTH_LONG).show();}
 }
 private void applyMediaSource(Uri uri,boolean video){
  try{
   if(video){imageSource.setImageDrawable(null);imageSource.setVisibility(View.GONE);videoSource.setVisibility(View.VISIBLE);videoSource.setVideoURI(uri);videoSource.setOnPreparedListener(mp->{mp.setLooping(true);videoSource.start();});sourceStatus.setText("Vídeo cargado · reproducción local");}
   else{videoSource.stopPlayback();videoSource.setVisibility(View.GONE);imageSource.setImageURI(uri);imageSource.setVisibility(View.VISIBLE);sourceStatus.setText("Imagen cargada · superposición local");}
  }catch(Exception e){clearMediaSource();Toast.makeText(this,"No se pudo cargar ese archivo.",Toast.LENGTH_LONG).show();}
 }
 private void clearMediaSource(){
  selectedMediaUri=null;
  if(videoSource!=null){videoSource.stopPlayback();videoSource.setVisibility(View.GONE);}
  if(imageSource!=null){imageSource.setImageDrawable(null);imageSource.setVisibility(View.GONE);}
  if(sourceStatus!=null)sourceStatus.setText("Sin fuente multimedia");
 }
 @Override protected void onActivityResult(int requestCode,int resultCode,Intent data){
  super.onActivityResult(requestCode,resultCode,data);
  if(requestCode!=MEDIA_REQUEST||resultCode!=RESULT_OK||data==null||data.getData()==null)return;
  Uri uri=data.getData();
  try{
   if((data.getFlags()&Intent.FLAG_GRANT_READ_URI_PERMISSION)!=0)try{getContentResolver().takePersistableUriPermission(uri,Intent.FLAG_GRANT_READ_URI_PERMISSION);}catch(Exception ignored){}
   String type=getContentResolver().getType(uri);if(type==null)throw new IllegalArgumentException("Tipo desconocido");
   if(!type.startsWith("image/")&&!type.startsWith("video/"))throw new IllegalArgumentException("Formato no compatible");
   selectedMediaUri=uri;selectedMediaVideo=type.startsWith("video/");applyMediaSource(uri,selectedMediaVideo);
  }catch(Exception e){clearMediaSource();Toast.makeText(this,"No se pudo cargar ese archivo multimedia.",Toast.LENGTH_LONG).show();}
 }
 private void toggleCamera(){
  if(cameraRunning){if(cameraProvider!=null)cameraProvider.unbindAll();cameraRunning=false;previewView.setVisibility(View.INVISIBLE);cameraButton.setText("Iniciar cámara");cameraStatus.setText("Cámara detenida");}
  else{previewView.setVisibility(View.VISIBLE);startCamera();}
 }
 private void startCamera(){
  if(previewView==null)return;
  if(ContextCompat.checkSelfPermission(this,Manifest.permission.CAMERA)!=PackageManager.PERMISSION_GRANTED){ActivityCompat.requestPermissions(this,new String[]{Manifest.permission.CAMERA},CAMERA_REQUEST);return;}
  cameraStatus.setText("Conectando cámara…");
  ListenableFuture<ProcessCameraProvider> future=ProcessCameraProvider.getInstance(this);
  future.addListener(()->{
   try{
    cameraProvider=future.get();Preview preview=new Preview.Builder().build();preview.setSurfaceProvider(previewView.getSurfaceProvider());
    cameraProvider.unbindAll();cameraProvider.bindToLifecycle(this,cameraSelector,preview);
    cameraRunning=true;cameraButton.setText("Detener cámara");cameraStatus.setText("Cámara activa · vista previa local");
   }catch(ExecutionException|InterruptedException|IllegalArgumentException|SecurityException e){
    cameraRunning=false;cameraStatus.setText("Cámara no disponible");Toast.makeText(this,"No se pudo iniciar la cámara. Comprueba permisos y disponibilidad.",Toast.LENGTH_LONG).show();
   }
  },ContextCompat.getMainExecutor(this));
 }
 private void toggleMic(){
  if(micRunning){stopMicMeter();return;}
  if(ContextCompat.checkSelfPermission(this,Manifest.permission.RECORD_AUDIO)!=PackageManager.PERMISSION_GRANTED){ActivityCompat.requestPermissions(this,new String[]{Manifest.permission.RECORD_AUDIO},MIC_REQUEST);return;}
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
    while(meterThreadRunning){int read;try{read=recorder.read(samples,0,samples.length);}catch(Exception e){break;}
     if(read>0){double sum=0;for(int i=0;i<read;i++){double value=samples[i]/32768.0;sum+=value*value;}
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
  if(micStatus!=null)micStatus.setText("Micrófono detenido");meterThread=null;
 }
 @Override public void onRequestPermissionsResult(int requestCode,@NonNull String[] permissions,@NonNull int[] results){
  super.onRequestPermissionsResult(requestCode,permissions,results);
  if(results.length>0&&results[0]==PackageManager.PERMISSION_GRANTED){if(requestCode==CAMERA_REQUEST)startCamera();else if(requestCode==MIC_REQUEST)startMicMeter();}
  else if(requestCode==CAMERA_REQUEST&&cameraStatus!=null)cameraStatus.setText("Permiso de cámara denegado");
  else if(requestCode==MIC_REQUEST&&micStatus!=null)micStatus.setText("Permiso de micrófono denegado");
 }
 @Override protected void onDestroy(){
  stopMicMeter();clearMediaSource();if(cameraProvider!=null)cameraProvider.unbindAll();super.onDestroy();
 }
}
