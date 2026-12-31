package me.junying.floatink;
import android.content.SharedPreferences;

final class Widths {
 private final SharedPreferences prefs;
 Widths(SharedPreferences p){prefs=p;}
 private String key(int pen,int slot){return "size."+pen+"."+slot;}
 int slot(int pen){return Math.max(0,Math.min(2,prefs.getInt("slot."+pen,1)));}
 float clamp(int k,float value){return Math.max(Tools.min[k],Math.min(Tools.max[k],Math.round(value*100)/100f));}
 float standard(int k,int j){return clamp(k,Tools.defaults[k]*(j==0?.5f:j==1?1f:2f));}
 float get(int k,int j){return clamp(k,prefs.getFloat(key(k,j),standard(k,j)));}
 float load(int k){
  if(!prefs.contains(key(k,1))){
   float legacy=prefs.getFloat("w"+k,k==0?prefs.getFloat("width",Tools.defaults[k]):Tools.defaults[k]);
   prefs.edit().putFloat(key(k,1),clamp(k,legacy)).apply();
  }
  return get(k,slot(k));
 }
 float use(int k,int j,float requested){
  float w=clamp(k,requested);
  prefs.edit().putInt("slot."+k,j).putFloat(key(k,j),w).putFloat("w"+k,w).apply();
  return w;
 }
 void reset(int k){
  SharedPreferences.Editor edit=prefs.edit().remove("slot."+k).remove("w"+k);
  for(int j=0;j<3;j++)edit.remove(key(k,j));
  edit.apply();
 }
 static String label(float w){String s=Float.toString(w);return s.endsWith(".0")?s.substring(0,s.length()-2):s;}
}
