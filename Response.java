package me.junying.floatink;
// Normalized stylus values. Only contact samples participate in the pressure gate.
final class Response {
 static float clamp(float v){return Math.max(0,Math.min(1,v));}
 static float tilt(float angle){return clamp((angle-.35f)/.95f);}
 static float rubber(float force,float angle,int strength,int slope){
  return (1+(2*clamp(force)-1)*strength*.008f)*(1+tilt(angle)*slope*.01f);
 }
 static float nib(float force,int sensitivity,float speed,int velocity){
  float pressure=1+(2*clamp(force)-1)*sensitivity*.008f;
  return pressure*(1-velocity*.0065f*clamp((speed-130)/170));
 }
 static float finish(float w,int tip,int back){
  return w*(1-tip*.007f*clamp(1-back/5f));
 }
 long since=-1;int mark;
 void reset(){since=-1;mark=0;}
 boolean trigger(long time,float force,int limit,int hold,int count){
  if(force*100<limit){reset();return false;}
  if(since<0){since=time;mark=count;}
  return time-since>=hold;
 }
}
