from pathlib import Path
src=Path('Feel.java').read_text()
Path('test/HapticCheck.java').write_text('''class HapticCheck{
 static class Ink {
  Ink p=this; int lookups,starts,stops,ons,offs; boolean fail,ready=true,enabled;
  Ink getApplicationContext(){return this;}
  Object getSystemService(String s){lookups++;return this;}
  int getInt(String k,int v){return v;}boolean getBoolean(String k,boolean v){return v;}
  public boolean isHapticReady(){return ready;}
  public void setUseHaptic(boolean v){enabled=v;if(v)ons++;else offs++;}
  public boolean setHapticContinuousParams(int k,int f,int fr){assert f==2;starts++;return true;}
  public boolean stopHaptic(int code){stops++;return !fail;}
 }
 static final class Feel '''+src.split("final class Feel")[1]+'''
 public static void main(String[] a){
  Ink m=new Ink();Feel f=new Feel(m);
  for(int i=0;i<1000;i++){f.contact(i%10);f.off();}
  assert m.lookups==0&&m.starts==0&&m.stops==0&&m.offs==0;
  f.toggle();f.contact(8);assert m.lookups==0;
  for(int i=0;i<100;i++){f.contact(7);f.contact(9);f.off();f.off();}
  assert m.starts==100&&m.stops==100&&m.ons==m.offs&&!m.enabled;
  m.ready=false;f.contact(1);assert !f.session&&!m.enabled;
  m.ready=true;f.toggle();m.fail=true;f.contact(1);f.off();f.toggle();
  assert !f.session&&f.failed&&!m.enabled&&m.ons==m.offs;
  System.out.println("PASS disabled zero lookups, laser silent, up, cancellation, failure");
 }
}''')
