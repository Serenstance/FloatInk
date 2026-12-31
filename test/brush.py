from pathlib import Path
s=Path('Board.java').read_text()
Path('test/Rendering.java').write_text('''class Rendering implements Graphite.Surface {
 long hash;int n;double total,sy;
 public void dab(float x,float y,float r,int alpha){
  assert r>0&&alpha>=0&&alpha<=255;
  hash=hash*31+Float.floatToIntBits(x)+Float.floatToIntBits(y)+Float.floatToIntBits(r)+alpha;
  n++;total+=alpha*r*r;sy+=y;
 }
 '''+s[s.index(' static float fade('):s.index(' protected void onDraw(')]+'''
 static Rendering draw(float press,float tilt,int seed){
  Rendering out=new Rendering();Graphite.Trace t=new Graphite.Trace(seed,50,75);
  float[] p=new float[3000];
  for(int i=0;i<p.length;i+=3){
   p[i]=i/3f;p[i+1]=50;p[i+2]=4;t.record(i,press,tilt,0);t.segment(out,p,i,2,100);
  }
  return out;
 }
 public static void main(String[] args){
  Rendering a=draw(.2f,0,1),b=draw(.8f,0,1),c=draw(.8f,1,1);
  assert a.n>1000&&a.total<b.total&&b.sy/b.n>c.sy/c.n;
  assert a.hash==draw(.2f,0,1).hash&&a.hash!=draw(.2f,0,2).hash;
  assert fade(1500,0)==1&&fade(1500,1700)==.5f&&fade(1500,1900)==0;
  assert Integer.bitCount(Pens.defaults)==4&&Pens.first(Pens.defaults)==7;
  for(int mask=1;mask<512;mask++)for(int j=0;j<9;j++)assert Pens.toggle(mask,j)>0;
  System.out.println("PASS pressure density, tilt direction, stable replay, fade, pins");
 }
}
'''+''.join(Path(k+'.java').read_text().split(';',1)[1] for k in ['Graphite','Pens']))
