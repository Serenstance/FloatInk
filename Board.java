package me.junying.floatink;
import android.graphics.*;
import android.view.*;
import java.util.*;
class Board extends View implements Graphite.Surface {
 static final int N=256;
 static class Stroke{
  Graphite.Trace graphite;boolean dot;long fadeAt;int glow,stay;
  int color,count,kind,opacity,dash,shape,tip; ColorFilter tint; boolean laser; Path path; boolean erase,physical; float[] pts=new float[96];
  void push(float x,float y,float w){
   if(count==pts.length)pts=Arrays.copyOf(pts,count*2);
   pts[count++]=x;pts[count++]=y;pts[count++]=w;
  }
 }
 int kind,opacity,sensitivity,dash,tip,smooth,shape;
 final Paint guide=new Paint(1);
 final Shader[] grain=new Shader[2];
 final Ink app;
 Shader texture(int k){
  if(grain[k]==null){
   Bitmap bm=Bitmap.createBitmap(96,96,Bitmap.Config.ARGB_8888);
   Random rnd=new Random(1234+k);
   for(int y=0;y<96;y++)for(int x=0;x<96;x++){
    int a=rnd.nextInt(256);bm.setPixel(x,y,Color.argb(a<(k==0?86:50)?0:a,255,255,255));
   }
   grain[k]=new BitmapShader(bm,Shader.TileMode.REPEAT,Shader.TileMode.REPEAT);
  }
  return grain[k];
 }
 final Paint layer=new Paint(3);

 final ArrayList<Stroke> lasers=new ArrayList<>();
 void grid(Canvas c,int mode){
  boolean dark=mode==2;
  float cx=getWidth()/2f,cy=getHeight()/2f;
  int gap=app.d(app.p.getInt("gap",26));
  if(app.p.getBoolean("grid",false)){
   guide.setStrokeWidth(1);guide.setColor(dark?0x465ac8fa:0x454586ac);
   for(float x=cx%gap;x<getWidth();x+=gap)c.drawLine(x,0,x,getHeight(),guide);
   for(float y=cy%gap;y<getHeight();y+=gap)c.drawLine(0,y,getWidth(),y,guide);
  }
  if(app.p.getBoolean("axes",false)){
   guide.setStrokeWidth(app.d(1));guide.setColor(dark?0xcce1f4ff:0xcc377aa7);
   float m=app.d(10),right=getWidth()-m;
   c.drawLine(m,cy,right,cy,guide);c.drawLine(cx,m,cx,getHeight()-m,guide);
   for(int j=-1;j<=1;j+=2){c.drawLine(right,cy,right-m,cy+j*m*.45f,guide);c.drawLine(cx,m,cx+j*m*.45f,m*2,guide);}
   for(float x=cx%gap;x<getWidth();x+=gap)c.drawLine(x,cy,x,cy-m*.4f,guide);
   for(float y=cy%gap;y<getHeight();y+=gap)c.drawLine(cx,y,cx+m*.4f,y,guide);
  }
 }
 void path(Stroke s, Canvas c){
  float[] p=s.pts;int i=s.count-3;if(i<0)return;
  float x=p[0],y=p[1],X=p[i],Y=p[i+1],w=p[2];
  Path q=s.path;
  if(s.shape!=0){
   q.rewind();q.moveTo(x,y);
   if(s.shape<=2){
    q.lineTo(X,Y);
    if(s.shape==2){
     float len=(float)Math.max(1,Math.hypot(X-x,Y-y)),r=Math.min(len*.4f,app.d(12)+w);
     float dx=(X-x)*r/len,dy=(Y-y)*r/len;
     for(int j=-1;j<=1;j+=2){q.moveTo(X,Y);q.lineTo(X-dx+j*dy*.45f,Y-dy-j*dx*.45f);}
    }
   }else if(s.shape==5)q.addCircle(x,y,(float)Math.hypot(X-x,Y-y),Path.Direction.CW);
   else{
    RectF box=new RectF(Math.min(x,X),Math.min(y,Y),Math.max(x,X),Math.max(y,Y));
    if(s.shape==3)q.addRect(box,Path.Direction.CW);else q.addOval(box,Path.Direction.CW);
   }
  }
  if(c==null)return;
  layer.reset();layer.setAntiAlias(true);layer.setStyle(Paint.Style.STROKE);layer.setColor(s.color);
  layer.setStrokeWidth(w);layer.setStrokeCap(s.kind==2?Paint.Cap.SQUARE:Paint.Cap.ROUND);layer.setStrokeJoin(Paint.Join.ROUND);
  if(s.dash!=0){float u=Math.max(app.d(2),w);layer.setPathEffect(new DashPathEffect(new float[]{s.dash==1?3*u:.1f,2*u},0));}
  if(s.kind==8){
   float alpha=s.opacity*.01f;
   if(s.fadeAt!=0)alpha*=fade(s.fadeAt,android.os.SystemClock.uptimeMillis());
   float halo=s.glow*.01f;
   for(int band=0;band<5;band++){
    float scale=band==0?3.6f:band==1?2.65f:band==2?1.65f:band==3?1:.42f;
    float strength=band==0?.12f*halo:band==1?.23f*halo:band==2?.46f*halo:band==3?1f:.94f;
    layer.setColor(band==4?Color.WHITE:s.color);
    layer.setAlpha(Math.round(255*alpha*strength));layer.setStrokeWidth(w*scale);
    if(!s.dot&&i>0)c.drawPath(q,layer);
    if(s.dot||i==0||(s==active&&s.laser)){
     layer.setStyle(Paint.Style.FILL);
     c.drawCircle(X,Y,Math.max(w*.78f,app.d(4))*scale,layer);
     layer.setStyle(Paint.Style.STROKE);
    }
   }
   return;
  }
  layer.setAlpha(s.opacity*255/100);
  if(i==0)c.drawPoint(x,y,layer);else c.drawPath(q,layer);
 }
 void allocate(int k){
  if(tiles[k]!=null)return;
  tiles[k]=Bitmap.createBitmap(N,N,Bitmap.Config.ARGB_8888);
  canvases[k]=new Canvas(tiles[k]);canvases[k].translate(-(k%cols)*N,-(k/cols)*N);
 }
 void commit(Stroke s){
  if(s.path==null)return;
  RectF bounds=new RectF();s.path.computeBounds(bounds,true);
  if(s.shape!=0){path(s,null);s.path.computeBounds(bounds,true);}
  if(s.count==3)bounds.set(s.pts[0],s.pts[1],s.pts[0],s.pts[1]);
  float pad=s.kind==8?Math.max(3*s.pts[2],app.d(16))+2:s.pts[2]*2+2;bounds.inset(-pad,-pad);
  for(int k=0;k<tiles.length;k++){
   int x=k%cols*N,y=k/cols*N;
   if(bounds.intersects(x,y,x+N,y+N)){allocate(k);path(s,canvases[k]);}
  }
 }
 void refresh(Stroke s){
  if(s.path!=null){
   s.path.rewind();s.path.moveTo(s.pts[0],s.pts[1]);
   for(int j=3;j<s.count;j+=3)s.path.lineTo(s.pts[j],s.pts[j+1]);
   commit(s);
  }else{ for(int j=0;j<s.count;j+=3)segment(s,j); }
 }

 final ArrayList<Stroke> history=new ArrayList<>(),redo=new ArrayList<>();
 final Paint dust=new Paint(Paint.ANTI_ALIAS_FLAG);
 int serial;
 public void dab(float x,float y,float radius,int alpha){
  if(alpha<1)return;
  dust.setAlpha(alpha);
  for(int row=Math.max(0,(int)((y-radius-1)/N));row<rows&&row*N<=y+radius+1;row++)
   for(int col=Math.max(0,(int)((x-radius-1)/N));col<cols&&col*N<=x+radius+1;col++){
    int tile=row*cols+col;allocate(tile);canvases[tile].drawCircle(x,y,radius,dust);
   }
 }
 final Paint pen=new Paint(3);
 final PorterDuffXfermode clear=new PorterDuffXfermode(PorterDuff.Mode.CLEAR);
 Bitmap[] tiles; Canvas[] canvases; int cols,rows;
 int bg,color,id=-1;boolean pass,erase,finger,predict;
 float width;Bitmap still;Stroke active;
 Board(Ink a){super(a);app=a;pen.setStrokeCap(Paint.Cap.ROUND);
 bg=a.p.getInt("bg",0);color=a.p.getInt("color",0xffff4e52);width=a.p.getFloat("width",2);
 finger=a.p.getBoolean("finger",false);predict=a.p.getBoolean("predict",true);
 }
 protected void onSizeChanged(int w,int h,int oldW,int oldH){
  if(w<1||h<1)return;
  app.feel.off();resetGate();lasers.clear();active=null;id=-1;cols=(w+N-1)/N;rows=(h+N-1)/N;
  tiles=new Bitmap[cols*rows];canvases=new Canvas[tiles.length];
  if(oldW>0&&oldH>0){
   float sx=w/(float)oldW,sy=h/(float)oldH;
   for(ArrayList<Stroke> list:Arrays.asList(history,redo))for(Stroke s:list)if(s.pts!=null)
    for(int j=0;j<s.count;j+=3){s.pts[j]*=sx;s.pts[j+1]*=sy;}
  }
  rebuild();
 }
 void style(Stroke s,float w){pen.setColor(s.color);pen.setAlpha(s.erase?255:s.opacity*255/100);pen.setShader(null);pen.setColorFilter(null);pen.setStrokeWidth(w);pen.setXfermode(s.erase?clear:null);}
 void segment(Stroke s,int i){
  if(s.graphite!=null){dust.setColor(s.color);s.graphite.segment(this,s.pts,i,getResources().getDisplayMetrics().density,s.opacity);return;}
  float[] p=s.pts;int j=Math.max(0,i-3);
  float x=p[j],y=p[j+1],X=p[i],Y=p[i+1],w=(p[i+2]+p[j+2])*.5f,r=w*.5f+2;
  style(s,w);
  if(!s.erase&&s.kind==6){
   pen.setShader(texture(1));if(s.tint==null)s.tint=new PorterDuffColorFilter(s.color,PorterDuff.Mode.SRC_IN);pen.setColorFilter(s.tint);
  }
  if(!s.erase&&s.kind==5)pen.setAlpha(Math.max(1,s.opacity/3));

  for(int b=Math.max(0,(int)((Math.min(y,Y)-r)/N));b<rows&&b*N<=Math.max(y,Y)+r;b++)
   for(int a=Math.max(0,(int)((Math.min(x,X)-r)/N));a<cols&&a*N<=Math.max(x,X)+r;a++){
    int k=b*cols+a;
    if(tiles[k]==null){
     if(s.erase)continue;
     allocate(k);
    }
    Canvas c=canvases[k];
    if(s.kind==5&&!s.erase&&i>0){
     for(int t=1;t<=4;t++){pen.setStrokeWidth(w*(.6f+.1f*t));c.drawLine(x,y,X,Y,pen);}
    }else if(x==X&&y==Y)c.drawCircle(x,y,w*.5f,pen);else c.drawLine(x,y,X,Y,pen);
   }
 }
 void rebuild(){
  if(tiles==null)return;
  for(Bitmap t:tiles)if(t!=null)t.eraseColor(0);
  int start=history.size()-1;while(start>=0&&history.get(start).pts!=null)start--;for(Stroke s:history.subList(start+1,history.size()))refresh(s);
  invalidate();
 }
 void change(int op){
  if(active!=null)return;
  if(op==0&&!history.isEmpty())redo.add(history.remove(history.size()-1));
  if(op==1&&!redo.isEmpty())history.add(redo.remove(redo.size()-1));
  if(op==2){lasers.clear();Stroke s=new Stroke();s.pts=null;history.add(s);redo.clear();}
  rebuild();
 }
 void drawInk(Canvas c){
  if(tiles==null)return;
  for(int k=0;k<tiles.length;k++)if(tiles[k]!=null)c.drawBitmap(tiles[k],k%cols*N,k/cols*N,null);
 }
 void paper(Canvas c,int mode){
  if(mode==1||mode==2)c.drawColor(mode==1?Color.WHITE:0xff10181e);
  if(mode==3&&still!=null)c.drawBitmap(still,null,new Rect(0,0,getWidth(),getHeight()),null);grid(c,mode);
 }
 static float fade(long at,long now){
  float t=Math.max(0,Math.min(1,(now-at)/400f));return 1-t*t*(3-2*t);
 }
 protected void onDraw(Canvas c){
  if(!pass)paper(c,bg);drawInk(c);
  Stroke s=active;
  long now=android.os.SystemClock.uptimeMillis();
  for(int i=lasers.size()-1;i>=0;i--){
   Stroke laser=lasers.get(i);
   if(now>=laser.fadeAt+400){lasers.remove(i);continue;}
   path(laser,c);
   if(now>=laser.fadeAt)postInvalidateOnAnimation();
  }
  if(s!=null&&s.path!=null){path(s,c);return;}
  if(s!=null&&s.erase&&s.count>0){
   int j=s.count-3;guide.setStyle(Paint.Style.STROKE);guide.setColor(0xff238a78);guide.setStrokeWidth(app.d(1));
   c.drawCircle(s.pts[j],s.pts[j+1],s.pts[j+2]/2,guide);guide.setStyle(Paint.Style.FILL);
  }
  if(s!=null&&s.kind==7){
   for(int j=Math.max(0,s.count-15);j<s.count;j+=3){
    int prev=Math.max(0,j-3);style(s,(s.pts[prev+2]+s.pts[j+2])*.5f);
    if(j==0)c.drawCircle(s.pts[0],s.pts[1],s.pts[2]/2,pen);
    else c.drawLine(s.pts[prev],s.pts[prev+1],s.pts[j],s.pts[j+1],pen);
   }
  }
  if(predict&&s!=null&&s.graphite==null&&!s.erase&&s.count>=9&&android.os.SystemClock.uptimeMillis()-last<24){
   float[] p=s.pts;int i=s.count-3;float dx=p[i]-p[i-3],dy=p[i+1]-p[i-2];
   if(dx*(p[i-3]-p[i-6])+dy*(p[i-2]-p[i-5])>0){
    float f=Math.min(.7f,app.d(3)/(float)Math.max(1,Math.hypot(dx,dy)));
    style(s,p[i+2]);c.drawLine(p[i],p[i+1],p[i]+dx*f,p[i+1]+dy*f,pen);postInvalidateDelayed(25);
   }
  }
 }
 float azimuth;
 long last;
 final Response gate=new Response();
 int limit,hold,velocity,rSense,rSlope,pSlope;
 boolean hard,allowTilt;
 float px,py,pt,pressureNow;
 final Runnable pressureTimer=()->{
  if(active!=null&&!active.erase&&gate.since>=0){
   switchRubber();
   sample(px,py,pressureNow,android.os.SystemClock.uptimeMillis(),true,pt,false);
   invalidate();
  }
 };
 void resetGate(){removeCallbacks(pressureTimer);gate.reset();}
 void switchRubber(){
  Stroke old=active;
  old.count=gate.mark;
  resetGate();
  if(old.count>0&&!old.laser){history.add(old);redo.clear();}
  active=new Stroke();active.kind=9;active.erase=true;active.opacity=100;
  rebuild(); // A pressure gesture changes ink only. Keep the original tactile profile.
 }
 void finishNib(Stroke s){
  if(s.kind!=7||s.path!=null)return;
  for(int j=Math.max(0,s.count-15);j<s.count;j+=3){
   if(s.count>18)s.pts[j+2]=Response.finish(s.pts[j+2],s.tip,(s.count-j)/3-1);
   segment(s,j);
  }
 }
 void contact(float x,float y,float pressure,long time,boolean stylus,float tilt,boolean end){
  if(!end&&stylus&&hard&&!active.erase&&active.shape==0){
   px=x;py=y;pt=tilt;pressureNow=pressure;
   long prev=gate.since;
   if(gate.trigger(time,pressure,limit,hold,active.count))switchRubber();
   else if(prev<0&&gate.since>=0)postDelayed(pressureTimer,hold);
   else if(prev>=0&&gate.since<0)removeCallbacks(pressureTimer);
  }
  sample(x,y,pressure,time,stylus,tilt,end);
 }
 void sample(float x,float y,float pressure,long time,boolean stylus,float tilt,boolean end){
  Stroke s=active;int n=s.count;
  float w=(s.erase?app.p.getFloat("w9",32.4f):width)*getResources().getDisplayMetrics().density;
  if(s.erase&&stylus){
   if(end&&n>0)w=s.pts[n-1];
   else w*=Response.rubber(pressure,tilt,rSense,rSlope);
  }
  if(n>0&&x==s.pts[n-3]&&y==s.pts[n-2]&&(!s.erase||Math.abs(w-s.pts[n-1])<.5f))return;
  if(!s.erase&&s.shape==0){
   float dx=n>0?x-s.pts[n-3]:0,dy=n>0?y-s.pts[n-2]:0;
   float speed=(float)Math.hypot(dx,dy)*1000/Math.max(1,time-last)/getResources().getDisplayMetrics().density;
   if(!end&&n>0){float mix=smooth*.006f/(1+speed/600);x-=dx*mix;y-=dy*mix;}
   if(s.path==null){
   float t=allowTilt?Response.tilt(tilt):0;
   float f=stylus?(float)Math.sqrt(Math.min(1,Math.max(0,pressure))):.75f;
   float low=kind==0?.70f:.8f-.007f*sensitivity;
   if(kind==7)w*=Response.nib(stylus?pressure:.5f,sensitivity,speed,velocity);
   else w*=low+(1-low)*Math.min(1.4f,f*(1+sensitivity*.006f));
   if(kind==1){
    float widthPressure=stylus?Math.max(0,Math.min(1,pressure)):.55f;
    w=width*getResources().getDisplayMetrics().density*(1+(widthPressure-.5f)*sensitivity*.008f)*(1+2*t*pSlope/100);
   }
   if(kind==6)w*=.4f*(1.7f+t);
   if(kind==4)w*=1-tip*.008f*(float)Math.abs((dx+dy)/Math.max(1,Math.hypot(dx,dy)*1.414));

   if(n>0)w=.55f*w+.45f*s.pts[n-1];
   if(end&&n>0&&kind==7)w=s.pts[n-1];
   }
  }
  if(s.graphite!=null){
   float side=allowTilt?Response.tilt(tilt)*pSlope*.01f:0;
   float q=stylus?Response.clamp(pressure):.55f;
   float value=Response.clamp(.5f+(q-.5f)*sensitivity*.018f);
   if(n>0)value=end?s.graphite.values[n-3]:.62f*value+.38f*s.graphite.values[n-3];
   s.graphite.record(n,value,side,azimuth);
  }
  last=time;s.push(x,y,Math.max(.5f,w));
  if(s.dot){s.pts[0]=x;s.pts[1]=y;s.count=3;return;}
  if(s.path!=null){if(n==0)s.path.moveTo(x,y);else if(s.shape==0)s.path.lineTo(x,y);}
  else if(s.kind==7){if(n>=15)segment(s,n-15);}
  else segment(s,n);
 }
 public boolean onTouchEvent(MotionEvent e){
  int a=e.getActionMasked(),i=e.getActionIndex();
  if(a==MotionEvent.ACTION_CANCEL){cancel();return true;}
  if(a==0)cancel();
  if(a==0||a==5){
   boolean tool=e.getToolType(i)==2||e.getToolType(i)==4;
   if(!tool&&(!finger||active!=null))return true;
   if(active!=null)cancel();
   resetGate();hard=app.p.getBoolean("hard",true);limit=app.p.getInt("limit",82);hold=app.p.getInt("hold",65);
   velocity=app.p.getInt("velocity",0);allowTilt=app.p.getBoolean("tilt",true);pSlope=app.p.getInt("tilt1",75);
   rSense=app.p.getInt("eraserSense",65);rSlope=app.p.getInt("tilt9",75);
   requestUnbufferedDispatch(e);id=e.getPointerId(i);active=new Stroke();active.color=color;
   active.erase=erase||e.getToolType(i)==4||(e.getButtonState()&MotionEvent.BUTTON_STYLUS_PRIMARY)!=0;
   Stroke s=active;s.physical=s.erase&&tool;s.kind=s.erase?9:kind;s.opacity=opacity;s.tip=tip;
   if(!s.erase){
    s.dash=dash;s.shape=shape;s.dot=kind==8&&app.p.getBoolean("dot",false);
    s.laser=kind==8&&(s.dot||!app.p.getBoolean("keep",false));
    if(kind==8){s.glow=app.p.getInt("glow",65);s.stay=app.p.getInt("stay",15)*100;hard=false;}
    if(kind==1&&dash==0&&shape==0)s.graphite=new Graphite.Trace(++serial*47381,app.p.getInt("grain",50),app.p.getInt("lead",75));
    if(kind==2||kind==8||dash!=0||shape!=0||kind==3)s.path=new Path();
   }
   if(tool)app.feel.contact(s.kind);
  }
  if(active==null)return true;
  if((a==6||a==1)&&e.getPointerId(i)!=id)return true;
  int k=e.findPointerIndex(id);if(k<0){cancel();return true;}
  boolean stylus=e.getToolType(k)==2;
  for(int l=0;l<e.getHistorySize();l++){azimuth=e.getHistoricalAxisValue(MotionEvent.AXIS_ORIENTATION,k,l);contact(e.getHistoricalX(k,l),e.getHistoricalY(k,l),e.getHistoricalPressure(k,l),e.getHistoricalEventTime(l),stylus,e.getHistoricalAxisValue(MotionEvent.AXIS_TILT,k,l),false);}
  azimuth=e.getAxisValue(MotionEvent.AXIS_ORIENTATION,k);
  contact(e.getX(k),e.getY(k),e.getPressure(k),e.getEventTime(),stylus,e.getAxisValue(MotionEvent.AXIS_TILT,k),a==1||a==6);
  if(a==1||a==6){
   app.feel.off();
   if((e.getFlags()&32)!=0)cancel();
   else{Stroke done=active;resetGate();finishNib(done);

    if(done.laser){
     if(!done.dot){done.fadeAt=android.os.SystemClock.uptimeMillis()+done.stay;lasers.add(done);postInvalidateDelayed(done.stay);}
    }
    else{commit(done);history.add(done);redo.clear();}
    active=null;id=-1;
   }
  }
  invalidate();return true;
 }
 protected void onDetachedFromWindow(){app.feel.off();resetGate();super.onDetachedFromWindow();}
 void cancel(){resetGate();if(active!=null){app.feel.off();active=null;id=-1;rebuild();}}
}
