package me.junying.floatink;
import android.app.*;
import android.content.*;
import android.content.res.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.hardware.display.*;
import android.media.*;
import android.media.projection.*;
import android.net.*;
import android.os.*;
import android.provider.*;
import android.view.*;
import android.view.WindowManager.LayoutParams;
import android.widget.*;
import java.io.*;
public class Ink extends Service{
 static Ink live;Dock dock;Feel feel;Tools tools;
 Handler h=new Handler(Looper.getMainLooper());
 SharedPreferences p;WindowManager wm;Board b;LinearLayout bar,menu;ScrollView panel;TextView toggle;
 LayoutParams bp,tp,mp;boolean opened,busy;
 int d(int x){return Math.round(x*getResources().getDisplayMetrics().density);}
 void msg(String s){Toast.makeText(this,s,Toast.LENGTH_SHORT).show();}
 public IBinder onBind(Intent i){return null;}
 void foreground(boolean capture){
  NotificationManager nm=getSystemService(NotificationManager.class);
  nm.createNotificationChannel(new NotificationChannel("ink","浮墨批注",2));
  PendingIntent stop=PendingIntent.getService(this,1,new Intent(this,Ink.class).setAction("stop"),PendingIntent.FLAG_IMMUTABLE);
  Notification n=new Notification.Builder(this,"ink").setSmallIcon(android.R.drawable.ic_menu_edit)
   .setContentTitle(capture?"浮墨 · 已开启截图":"浮墨 · 批注中").setContentText("退出前请先保存笔迹").setOngoing(true)
   .addAction(android.R.drawable.ic_delete,"退出浮墨",stop).build();
  int type=Build.VERSION.SDK_INT>=34?0x40000000:0;
  startForeground(9,n,type|(capture?32:0));
 }
 public int onStartCommand(Intent intent,int flags,int start){
  if(intent==null||"stop".equals(intent.getAction())||!Settings.canDrawOverlays(this)){stopSelf();return START_NOT_STICKY;}
  if(b==null){
   foreground(false);live=this;p=getSharedPreferences("ink",0);wm=getSystemService(WindowManager.class);
   try{setup();}catch(Exception e){msg("悬浮窗启动失败，请检查权限");stopSelf();return START_NOT_STICKY;}
  }
  if("grant".equals(intent.getAction())){
   Intent data=intent.getParcelableExtra("data");
   if(data==null){msg("已取消截图授权");return START_NOT_STICKY;}
   try{
    foreground(true);proj=getSystemService(MediaProjectionManager.class).getMediaProjection(-1,data);
    MediaProjection ref=proj;
    proj.registerCallback(new MediaProjection.Callback(){public void onStop(){if(proj==ref)release();}},h);
    int job=intent.getIntExtra("job",0);
    if(job!=0)h.postDelayed(()->{if(proj==ref&&live==this)shot(job);},600);else msg("截图已就绪");
   }catch(Exception e){release();msg("授权失败，请重新开启截图");}
  }
  return START_NOT_STICKY;
 }
 LayoutParams window(int w,int height){
  LayoutParams l=new LayoutParams(w,height,2038,LayoutParams.FLAG_NOT_FOCUSABLE|LayoutParams.FLAG_HARDWARE_ACCELERATED,PixelFormat.TRANSLUCENT);
  l.gravity=Gravity.LEFT|Gravity.TOP;return l;
 }
 GradientDrawable round(int color,int radius){
  GradientDrawable g=new GradientDrawable();g.setColor(color);g.setCornerRadius(d(radius));return g;
 }
 TextView item(LinearLayout row,String s,int col,Runnable r){
  TextView t=new TextView(this);t.setText(s);t.setTextSize(row==bar?17:13);t.setTextColor(col);t.setGravity(17);t.setSingleLine();
  t.setBackground(round(0xffe8eff1,12));t.setOnClickListener(v->r.run());
  LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(row==bar?d(42):0,d(row==bar?42:39),row==bar?0:1);
  lp.setMargins(d(2),d(2),d(2),d(2));row.addView(t,lp);return t;
 }
 void setup(){
  feel=new Feel(this);b=new Board(this);tools=new Tools(this);bp=window(-1,-1);bp.flags|=LayoutParams.FLAG_LAYOUT_IN_SCREEN|LayoutParams.FLAG_LAYOUT_NO_LIMITS;
  bp.layoutInDisplayCutoutMode=Build.VERSION.SDK_INT>=30?3:1;if(Build.VERSION.SDK_INT>=30)bp.setFitInsetsTypes(0);
  wm.addView(b,bp);
  dock=new Dock(this);mode(false);
 }
 public void onConfigurationChanged(Configuration c){super.onConfigurationChanged(c);if(dock!=null){close();dock.layout();}}
 void mode(boolean pass){
  close();b.cancel();b.pass=pass;feel.off();bp.alpha=pass?.60f:1f;
  if(pass)bp.flags|=16;else bp.flags&=~16;
  wm.updateViewLayout(b,bp);b.invalidate();
  dock.refresh();
 }
 void close(){if(opened){opened=false;wm.removeViewImmediate(panel);panel=null;menu=null;}}
 LinearLayout row(){LinearLayout r=new LinearLayout(this);menu.addView(r);return r;}
 void key(LinearLayout r,String s,boolean on,Runnable run){
  item(r,s,on?0xff00765f:0xff233746,run);
 }
 void open(){
  close();panel=new ScrollView(this);panel.setBackground(round(0xfef9fcfd,18));menu=new LinearLayout(this);menu.setOrientation(1);
  menu.setPadding(d(6),d(6),d(6),d(6));panel.addView(menu);
  tools.show();
  int space=Math.max(d(112),dock.H()-d(80)),width=Math.min(d(340),dock.W()-d(76));
  mp=window(width,Math.min(space-d(56),d(tools.tab==2?490:tools.tab==1?542:313)));
  mp.x=dock.left?d(64):dock.W()-width-d(64);
  mp.y=dock.pos.y+d(56)+mp.height<=space?dock.pos.y+d(56):Math.max(0,dock.pos.y-mp.height);
  wm.addView(panel,mp);opened=true;
 }
 MediaProjection proj;VirtualDisplay vd;ImageReader reader;int vw,vh;boolean saving;
 void showLayers(boolean visible){if(!visible){b.cancel();feel.off();}int state=visible?View.VISIBLE:View.INVISIBLE;b.setVisibility(state);bar.setVisibility(state);dock.top.setVisibility(visible&&!b.pass?0:8);}
 void shot(int job){
  close();if(busy||saving){msg("正在处理上一张");return;}
  if(proj==null){
   try{startActivity(new Intent(this,Grant.class).putExtra("job",job).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));}
   catch(Exception e){msg("无法打开系统授权");}return;
  }
  busy=true;b.cancel();showLayers(false);
  h.postDelayed(()->capture(job),100);
 }
 void capture(int job){
  if(!busy||proj==null)return;
  try{
   android.util.DisplayMetrics dm=new android.util.DisplayMetrics();wm.getDefaultDisplay().getRealMetrics(dm);
   int w=dm.widthPixels,height=dm.heightPixels;
   reader=ImageReader.newInstance(w,height,PixelFormat.RGBA_8888,2);
   ImageReader current=reader;
   reader.setOnImageAvailableListener(source->{
    if(source!=reader)return;
    Bitmap raw=null;
    try(Image image=source.acquireLatestImage()){
     if(image==null)return;
     Image.Plane plane=image.getPlanes()[0];int stride=plane.getRowStride()/4;
     java.nio.ByteBuffer buf=plane.getBuffer();
     raw=Bitmap.createBitmap(stride,height,Bitmap.Config.ARGB_8888);
     if(buf.remaining()<raw.getByteCount()){
      java.nio.ByteBuffer copy=java.nio.ByteBuffer.allocateDirect(raw.getByteCount());copy.put(buf);copy.rewind();buf=copy;}
     raw.copyPixelsFromBuffer(buf);
     Bitmap frame=Bitmap.createBitmap(w,height,Bitmap.Config.ARGB_8888);
     Canvas c=new Canvas(frame);c.drawBitmap(raw,0,0,null);raw.recycle();
     if(job==1){b.still=frame;b.bg=3;}
     else{int[] xy=new int[2];b.getLocationOnScreen(xy);c.translate(xy[0],xy[1]);b.grid(c,0);b.drawInk(c);save(frame);}
    }catch(Exception|OutOfMemoryError e){msg("取帧失败，请重试");}
    finally{restore();if(job==1&&b.still!=null)mode(false);}
   },h);
   if(vd==null){
    vd=proj.createVirtualDisplay("FloatInk",w,height,dm.densityDpi,DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,reader.getSurface(),null,h);
   }else{
    if(w!=vw||height!=vh)vd.resize(w,height,dm.densityDpi);
    vd.setSurface(reader.getSurface());
   }
   vw=w;vh=height;
   h.postDelayed(()->{if(reader==current){restore();msg("未取得画面，请停止截图后重新开启");}},2800);
  }catch(Exception|OutOfMemoryError e){release();msg("截图未成功，请重新授权");}
 }
 void restore(){
  if(vd!=null)try{vd.setSurface(null);}catch(Exception ignored){}
  if(reader!=null){reader.close();reader=null;}
  busy=false;showLayers(true);
 }
 void release(){
  if(busy)restore();
  if(vd!=null){vd.release();vd=null;}
  MediaProjection prev=proj;proj=null;if(prev!=null)prev.stop();
  if(live==this)foreground(false);
 }
 void export(int mode){
  close();if(saving){msg("正在保存");return;}
  try{Bitmap img=Bitmap.createBitmap(b.getWidth(),b.getHeight(),Bitmap.Config.ARGB_8888);Canvas c=new Canvas(img);
   b.paper(c,mode);b.drawInk(c);save(img);
  }catch(OutOfMemoryError e){msg("内存不足，未保存");}
 }
 void save(Bitmap img){
  saving=true;
  new Thread(()->{
   ContentResolver cr=getContentResolver();Uri file=null;
   try{
    ContentValues v=new ContentValues();v.put("_display_name","FloatInk_"+System.currentTimeMillis()+".png");
    v.put("mime_type","image/png");v.put("relative_path","Pictures/FloatInk");v.put("is_pending",1);
    file=cr.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI,v);
    try(OutputStream out=cr.openOutputStream(file)){if(!img.compress(Bitmap.CompressFormat.PNG,100,out))throw new IOException();}
    v.clear();v.put("is_pending",0);if(cr.update(file,v,null,null)<1)throw new IOException();
    h.post(()->msg("已保存至相册 · FloatInk"));
   }catch(Exception e){if(file!=null)try{cr.delete(file,null,null);}catch(Exception ignored){}
    h.post(()->msg("保存失败，请检查可用空间"));}finally{img.recycle();h.post(()->saving=false);}
  },"PNG").start();
 }
 public void onDestroy(){
  live=null;if(feel!=null)feel.off();h.removeCallbacksAndMessages(null);release();
  for(View v:new View[]{panel,bar,dock==null?null:dock.top,b})if(v!=null&&v.isAttachedToWindow())wm.removeViewImmediate(v);
  stopForeground(true);super.onDestroy();
 }
}
