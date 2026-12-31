from pathlib import Path
src=Path("Board.java").read_text()
s=src[src.index(" static class Stroke"):src.index(" int kind,opacity,sensitivity")]
s+=src[src.index(" void refresh"):src.index(" final ArrayList<Stroke> history")]
s+=src[src.index(" void rebuild"):src.index(" void drawInk")]
s+=src[src.index("  if(oldW>0"):src.index(" void style")]
s=s.replace('  if(oldW>0',' void resize(int w,int h,int oldW,int oldH){if(oldW>0')
s+=src[src.index(' long last;'):src.index(' public boolean onTouchEvent')]
s=s.replace("android.os.SystemClock.uptimeMillis()", "100L")
Path("test/Check.java").write_text('''import java.util.*;
class Check {
 static final class Response '''+Path('Response.java').read_text().split('final class Response')[1]+'''
 static final class Graphite '''+Path("Graphite.java").read_text().split("final class Graphite")[1]+'''
 float azimuth;
 static class Bitmap {void eraseColor(int c){}}
 static class ColorFilter{}
 static class Path {ArrayList<Float> x=new ArrayList<>();void rewind(){x.clear();}void moveTo(float a,float b){x.add(a);}void lineTo(float a,float b){x.add(a);}}
 Bitmap[] tiles={};Stroke active;
 ArrayList<Stroke> history=new ArrayList<>(),redo=new ArrayList<>(),lasers=new ArrayList<>();ArrayList<Float> out=new ArrayList<>();
 Check app=this,p=this; float width=2,density=2;int kind,smooth=15,sensitivity=65,tip=60;Check feel=this;
 void arm(int k,boolean i,Check c){throw new AssertionError("mid-stroke profile change");}
 Runnable timer;void postDelayed(Runnable r,int ms){timer=r;}void removeCallbacks(Runnable r){timer=null;}
 Check getResources(){return this;}Check getDisplayMetrics(){return this;}
 boolean getBoolean(String k,boolean b){return b;}float getFloat(String k,float v){return v;}
 void invalidate(){}
 void segment(Stroke s,int j){out.add(s.pts[j]);}
 void commit(Stroke s){out.addAll(s.path.x);}
 void verify(int op, Float... values){out.clear();change(op);assert out.equals(Arrays.asList(values)):out;}
'''+s+'''
 public static void main(String[] args){
 Check c=new Check();Stroke a=new Stroke(),b=new Stroke();a.push(50,20,1);b.push(20,90,2);b.path=new Path();
 c.history.add(a);c.history.add(b);
 c.verify(2);c.verify(0,50f,20f);c.verify(1);Stroke extra=new Stroke();extra.push(3,4,1);extra.path=new Path();extra.shape=4;c.history.add(extra);c.verify(0);c.verify(0,50f,20f);
 c.resize(100,200,200,100);assert b.pts[0]==10&&b.pts[1]==180;
 c.verify(1);c.verify(0,25f,10f);c.verify(0,25f);c.verify(0);
 for(int k=0;k<10;k++){
 c.kind=k;c.active=new Stroke();c.active.kind=k;c.active.erase=k==9;if(k==2||k==3||k==8)c.active.path=new Path();
 for(int j=0;j<10000;j++)c.sample(j,5,j%100*.01f,j*4,true,.9f,j==9999);
 assert c.active.count==30000&&c.active.pts[29997]==9999;
 for(int j=2;j<c.active.count;j+=3)assert c.active.pts[j]>0&&Float.isFinite(c.active.pts[j]);
 }
 c=new Check();c.smooth=0;c.hard=true;c.hold=65;c.limit=82;c.active=new Stroke();
 c.contact(20,40,.9f,1,true,.3f,false);
 c.contact(25,40,.9f,65,true,.3f,false);
 assert !c.active.erase;
 c.contact(28,40,.6f,66,true,.3f,false);assert c.timer==null;
 c.contact(30,40,.9f,70,true,.3f,false);
 c.contact(33,40,.9f,135,true,.3f,false);
 assert c.active.erase&&c.history.size()==1&&c.history.get(0).count==9;
 c.history.add(c.active);c.active=null;c.verify(0,20f,25f,28f);
 c=new Check();c.smooth=0;c.hard=true;c.hold=65;c.limit=82;c.active=new Stroke();
 c.contact(20,40,.92f,1,true,.3f,false);c.timer.run();
 assert c.active.erase&&c.history.isEmpty()&&c.active.count==3;
 assert Response.rubber(.8f,1.2f,65,75)>Response.rubber(.8f,0,65,75);
 assert Response.rubber(.8f,0,65,75)>Response.rubber(.2f,0,65,75);
 assert Response.nib(.6f,65,0,0)==Response.nib(.6f,65,1000,0);
 assert Response.nib(.6f,65,0,90)>Response.nib(.6f,65,1000,90);
 for(int n=1;n<=100;n++){
  c=new Check();c.smooth=0;c.active=new Stroke();c.active.kind=c.kind=7;c.active.tip=20;
  for(int i=0;i<n;i++)c.sample(i,10,.5f,i*5,true,0,false);
  c.finishNib(c.active);assert c.out.size()==n;
  for(int i=0;i<n;i++)assert c.out.get(i)==i;
 }
 System.out.println("PASS pressure threshold, timeout, undo, tilt, nib speed, tail commit");
 System.out.println("PASS history, path replay, resize, 10 x 10000 samples");
 }
}''')
