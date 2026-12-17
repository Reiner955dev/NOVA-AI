package com.orbitai.app;

import android.Manifest;
import android.app.Activity;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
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
 * La vista de cámara usa CameraX real; todavía no inicia una emisión RTMP.
 */
public class LiveStudioActivity extends Activity {
 private static final int CAMERA_REQUEST=8102;
 private PreviewView previewView;
 private TextView status;
 private LinearLayout sceneList;
 private final ArrayList<String> scenes=new ArrayList<>();
 private CameraSelector cameraSelector=CameraSelector.DEFAULT_BACK_CAMERA;
 private boolean cameraRunning=false;

 @Override public void onCreate(Bundle state){
  super.onCreate(state);
  getWindow().setStatusBarColor(Color.rgb(13,16,23));
  getWindow().setNavigationBarColor(Color.rgb(13,16,23));
  scenes.add("Escena principal");
  scenes.add("Cámara");
  buildInterface();
  if(ContextCompat.checkSelfPermission(this,Manifest.permission.CAMERA)==PackageManager.PERMISSION_GRANTED) startCamera();
  else ActivityCompat.requestPermissions(this,new String[]{Manifest.permission.CAMERA},CAMERA_REQUEST);
 }

 private int dp(float value){return (int)(value*getResources().getDisplayMetrics().density+0.5f);}
 private TextView text(String value,int size,int color){
  TextView v=new TextView(this);v.setText(value);v.setTextSize(size);v.setTextColor(color);return v;
 }
 private LinearLayout column(){
  LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);return l;
 }
 private LinearLayout row(){
  LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.HORIZONTAL);l.setGravity(Gravity.CENTER_VERTICAL);return l;
 }
 private Button button(String label){
  Button b=new Button(this);b.setText(label);b.setAllCaps(false);return b;
 }
 private void buildInterface(){
  LinearLayout root=column();root.setBackgroundColor(Color.rgb(13,16,23));
  LinearLayout top=row();top.setPadding(dp(14),dp(8),dp(14),dp(8));top.setBackgroundColor(Color.rgb(22,27,38));
  TextView brand=text("ORBIT  LIVE STUDIO",18,Color.WHITE);brand.setTypeface(null,1);
  top.addView(brand,new LinearLayout.LayoutParams(0,dp(52),1));
  Button close=button("Volver");close.setOnClickListener(v->finish());top.addView(close);
  root.addView(top);

  LinearLayout workspace=row();workspace.setPadding(dp(8),dp(8),dp(8),dp(8));
  LinearLayout left=column();left.setPadding(dp(8),dp(8),dp(8),dp(8));left.setBackgroundColor(Color.rgb(22,27,38));
  left.addView(text("ESCENAS",12,Color.LTGRAY));
  sceneList=column();left.addView(sceneList);
  Button addScene=button("+ Añadir escena");addScene.setOnClickListener(v->{String name="Escena "+(scenes.size()+1);scenes.add(name);renderScenes();});left.addView(addScene);
  workspace.addView(left,new LinearLayout.LayoutParams(dp(132),-1));

  LinearLayout center=column();center.setPadding(dp(8),dp(8),dp(8),dp(8));
  TextView previewTitle=text("VISTA PREVIA · CÁMARA EN DIRECTO",12,Color.LTGRAY);center.addView(previewTitle);
  previewView=new PreviewView(this);previewView.setImplementationMode(PreviewView.ImplementationMode.COMPATIBLE);
  previewView.setBackgroundColor(Color.BLACK);
  LinearLayout.LayoutParams cameraParams=new LinearLayout.LayoutParams(-1,0,1);cameraParams.setMargins(0,dp(8),0,dp(8));center.addView(previewView,cameraParams);
  status=text("Cámara pendiente",12,Color.rgb(255,190,80));center.addView(status);
  LinearLayout cameraActions=row();
  Button camera=button("Iniciar cámara");camera.setOnClickListener(v->{if(cameraRunning){cameraRunning=false;previewView.setVisibility(View.INVISIBLE);camera.setText("Iniciar cámara");status.setText("Cámara detenida");}else{previewView.setVisibility(View.VISIBLE);startCamera();camera.setText("Detener cámara");}});
  Button flip=button("Cambiar cámara");flip.setOnClickListener(v->{cameraSelector=cameraSelector==CameraSelector.DEFAULT_BACK_CAMERA?CameraSelector.DEFAULT_FRONT_CAMERA:CameraSelector.DEFAULT_BACK_CAMERA;startCamera();});
  cameraActions.addView(camera,new LinearLayout.LayoutParams(0,dp(52),1));cameraActions.addView(flip,new LinearLayout.LayoutParams(0,dp(52),1));center.addView(cameraActions);
  workspace.addView(center,new LinearLayout.LayoutParams(0,-1,1));

  LinearLayout right=column();right.setPadding(dp(10),dp(10),dp(10),dp(10));right.setBackgroundColor(Color.rgb(22,27,38));
  right.addView(text("FUENTES",12,Color.LTGRAY));
  right.addView(text("• Cámara del dispositivo",14,Color.WHITE));
  right.addView(text("MEZCLADOR",12,Color.LTGRAY));
  right.addView(text("Micrófono: permiso Android disponible",12,Color.WHITE));
  right.addView(text("EMISIÓN",12,Color.LTGRAY));
  TextView streamState=text("Sin conexión de transmisión",12,Color.rgb(255,190,80));right.addView(streamState);
  right.addView(text("La salida RTMP se integrará en una fase posterior.",11,Color.GRAY));
  workspace.addView(right,new LinearLayout.LayoutParams(dp(190),-1));
  root.addView(workspace,new LinearLayout.LayoutParams(-1,0,1));
  TextView footer=text("MODO ESTUDIO · MOTOR NATIVO ANDROID · PREVIEW LOCAL",10,Color.GRAY);footer.setGravity(Gravity.CENTER);footer.setPadding(0,dp(8),0,dp(8));root.addView(footer);
  setContentView(root);renderScenes();
 }
 private void renderScenes(){
  if(sceneList==null)return;sceneList.removeAllViews();
  for(String name:scenes){TextView item=text("▣  "+name,13,Color.WHITE);item.setPadding(dp(6),dp(10),dp(4),dp(10));sceneList.addView(item);}
 }
 private void startCamera(){
  if(ContextCompat.checkSelfPermission(this,Manifest.permission.CAMERA)!=PackageManager.PERMISSION_GRANTED){status.setText("Permiso de cámara pendiente");return;}
  ListenableFuture<ProcessCameraProvider> future=ProcessCameraProvider.getInstance(this);
  future.addListener(()->{
   try{
    ProcessCameraProvider provider=future.get();Preview preview=new Preview.Builder().build();
    preview.setSurfaceProvider(previewView.getSurfaceProvider());provider.unbindAll();
    provider.bindToLifecycle(this,cameraSelector,preview);
    cameraRunning=true;status.setText("Cámara activa · vista previa local");
   }catch(ExecutionException|InterruptedException|IllegalArgumentException e){
    cameraRunning=false;status.setText("No se pudo iniciar la cámara: "+e.getClass().getSimpleName());
    Toast.makeText(this,"Comprueba que otra aplicación no esté usando la cámara.",Toast.LENGTH_LONG).show();
   }
  },ContextCompat.getMainExecutor(this));
 }
 @Override public void onRequestPermissionsResult(int requestCode,@NonNull String[] permissions,@NonNull int[] results){
  super.onRequestPermissionsResult(requestCode,permissions,results);
  if(requestCode==CAMERA_REQUEST&&results.length>0&&results[0]==PackageManager.PERMISSION_GRANTED)startCamera();
  else if(requestCode==CAMERA_REQUEST&&status!=null)status.setText("Permiso de cámara denegado");
 }
 @Override protected void onDestroy(){if(previewView!=null){try{ProcessCameraProvider.getInstance(this).get().unbindAll();}catch(Exception ignored){}}super.onDestroy();}
}
