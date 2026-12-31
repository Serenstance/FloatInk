package me.junying.floatink;
import android.content.*;
final class Feel {
 static final int[] effects={32,33,34,43,42,44,45,36,0,35};
 final Ink app;
 Object motor;
 boolean session,active,failed;
 int changes;
 String status="本次未启用";
 Feel(Ink app){this.app=app;}
 boolean send(String name,Object... args){
  if(motor==null)return false;
  try{
   Class<?>[] types=new Class<?>[args.length];
   for(int i=0;i<args.length;i++)types[i]=args[i] instanceof Boolean?boolean.class:int.class;
   return !Boolean.FALSE.equals(motor.getClass().getMethod(name,types).invoke(motor,args));
  }catch(Exception ex){return false;}
 }
 void toggle(){
  off();session=!session&&!failed;
  status=failed?"释放失败，已停用":session?"等待落笔":"本次未启用";
 }
 void contact(int kind){
  if(!session||failed||kind==8||active)return;
  try{motor=app.getApplicationContext().getSystemService("zui_pen_haptic");}catch(Exception ignored){motor=null;}
  if(motor==null){session=false;status="无可用服务";return;}
  active=true;
  if(!send("setUseHaptic",true)||!send("isHapticReady")){off();session=false;if(!failed)status="笔未就绪";return;}
  int force=app.p.getInt("contactForce",2),fr=app.p.getBoolean("friction",true)?1:0;
  if(!send("setHapticContinuousParams",effects[kind],force,fr)){
   off();session=false;if(!failed)status="未接受参数";return;
  }
  changes++;status="触笔中";
 }
 void off(){
  if(!active)return;
  boolean stop=send("stopHaptic",0);
  boolean release=send("setUseHaptic",false);
  active=false;motor=null;
  if(!stop||!release){failed=true;session=false;status="释放失败，已停用";}
  else status="已发停止及关闭指令";
 }
}
