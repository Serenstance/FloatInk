package me.junying.floatink;
// Resample by distance, preserving grain phase across events and tile edges.
final class Graphite {
 interface Surface {void dab(float x,float y,float radius,int alpha);}
 static final class Trace {
  float[] values=new float[96];
  final int seed,grain,lead;
  int rng;float next;
  Trace(int seed,int grain,int lead){this.seed=seed;this.grain=grain;this.lead=lead;}
  void record(int n,float pressure,float side,float azimuth){
   if(n>=values.length)values=java.util.Arrays.copyOf(values,values.length*2);
   values[n]=pressure;values[n+1]=side*(float)Math.sin(azimuth);values[n+2]=-side*(float)Math.cos(azimuth);
  }
  float rand(){rng=1664525*rng+1013904223;return (rng>>>8)*0x1.0p-24f;}
  void segment(Surface out,float[] p,int i,float scale,int opacity){
   if(i==0){rng=seed;next=0;}
   int j=Math.max(0,i-3);
   float dx=p[i]-p[j],dy=p[i+1]-p[j+1];
   float len=(float)Math.hypot(dx,dy);
   if(len==0&&i>0)return;
   while(next<=len){
    float mix=len==0?0:next/len;
    float w=p[j+2]+(p[i+2]-p[j+2])*mix;
    float pressure=values[j]+(values[i]-values[j])*mix;
    float ax=values[j+1]+(values[i+1]-values[j+1])*mix;
    float ay=values[j+2]+(values[i+2]-values[j+2])*mix;
    float side=(float)Math.sqrt(ax*ax+ay*ay);
    float x=p[j]+dx*mix,y=p[j+1]+dy*mix;
    float d=Math.max(.6f,Math.min(w*.30f,scale*.52f));
    float size=Math.min(w*.46f,Math.max(.46f,(.25f*scale+.10f*w)*(.60f+grain*.008f)));
    float dark=(.13f+.87f*(float)Math.sqrt(pressure))*lead*.01333f*opacity*.01f;
    float core=Math.max(.42f,w*(.39f-.22f*side));
    out.dab(x,y,core,Math.min(220,Math.round(dark*(98-37*side))));
    int num=Math.max(4,Math.min(16,Math.round(2+w*d/(size*size)*1.35f)));
    for(int m=0;m<num;m++){
     float u=rand()*2-1,v=rand()*2-1,rr=u*u+v*v;
     if(rr>1)continue;
     float offset=rand()*.60f;
     float cx=x+w*(u*(.45f-.26f*side)+offset*ax),cy=y+w*(v*(.45f-.26f*side)+offset*ay);
     float radius=Math.max(.34f,size*(.30f+.61f*rand()));
     float alpha=dark*(1-.48f*rr)*(1-.8f*offset*side)*(.32f+rand()*.63f);
     out.dab(cx,cy,radius,Math.min(235,Math.round(192*alpha)));
    }
    next+=d;
   }
   next-=len;
  }
 }
}
