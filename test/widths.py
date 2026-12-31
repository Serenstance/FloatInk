from pathlib import Path
t=Path('Tools.java').read_text()
w=Path('Widths.java').read_text()
Path('test/WidthsCheck.java').write_text('''import java.util.*;
class WidthsCheck {
 static class SharedPreferences {
  HashMap<String,Number> m=new HashMap<>();
  boolean contains(String k){return m.containsKey(k);}
  float getFloat(String k,float v){return m.getOrDefault(k,v).floatValue();}
  int getInt(String k,int v){return m.getOrDefault(k,v).intValue();}
  class Editor {
   Editor remove(String k){m.remove(k);return this;}
   Editor putInt(String k,int n){m.put(k,n);return this;}
   Editor putFloat(String k,float n){m.put(k,n);return this;}
   void apply(){}
  }
  Editor edit(){return new Editor();}
 }
 static class Tools {
 '''+t[t.index(' static final float[] defaults'):t.index(' final Ink a')]+''' }
 static final class Widths '''+w.split("final class Widths")[1]+'''
 public static void main(String[] args){
  SharedPreferences p=new SharedPreferences();Widths w=new Widths(p);
  p.edit().putFloat("w7",1.85f).apply();
  assert w.load(7)==1.85f&&w.slot(7)==1;
  float[][] expected=new float[10][3];
  for(int k=0;k<10;k++){
   w.load(k);
   for(int j=0;j<3;j++){float f=Tools.min[k]+(Tools.max[k]-Tools.min[k])*(.15f+.25f*j);
    expected[k][j]=w.use(k,j,f);}
   w.use(k,k%3,expected[k][k%3]);
  }
  Widths next=new Widths(p);
  for(int k=0;k<10;k++){
   assert next.load(k)==expected[k][k%3]&&next.slot(k)==k%3;
   for(int j=0;j<3;j++)assert next.get(k,j)==expected[k][j];
  }
  next.use(7,1,next.standard(7,1));assert next.get(7,0)==expected[7][0]&&next.get(7,2)==expected[7][2];
  next.reset(7);assert next.load(7)==2.3f&&next.get(1,1)==expected[1][1];
  assert next.use(9,0,999)==80f&&next.use(3,2,-1)==.25f;
  System.out.println("PASS migration, 30 independent slots, selected slot, limits, reset");
 }
}''')
