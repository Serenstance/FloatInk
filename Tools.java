package me.junying.floatink;
import android.content.*;
import android.graphics.*;
import android.view.*;
import android.widget.*;
class Tools {
 static final String[] names={"圆珠笔","铅笔","荧光笔","等宽笔","扁锋钢笔","水彩笔","蜡笔","书法钢笔","激光笔","橡皮"};
 static final float[] defaults={2,2,23,1,2,20,20,2.3f,5,32.4f};
 static final float[] min={.8f,1.2f,5,.25f,.3f,2,5,.5f,.8f,5};
 static final float[] max={25.66f,16,60,4,14,50,50,10,30,80};
 final Ink a;final Board b;final SharedPreferences p;
 final Widths sizes;int tab;
 Tools(Ink app){a=app;b=a.b;p=a.p;sizes=new Widths(p);int pins=p.getInt("pins",Pens.defaults),k=p.getInt("brush",7);load(Pens.has(pins,k)?k:Pens.first(pins));}
 void load(int k){
  b.kind=k;b.erase=k==9;b.width=sizes.load(k);
  b.color=p.getInt("c"+k,k==1?0xff263244:k==2?0xffffcf21:k==8?0xffff374f:p.getInt("color",0xffff4e52));
  b.sensitivity=p.getInt("s"+k,k==1?40:65);
  b.opacity=p.getInt("o"+k,k==2?36:k==5?60:100);
  b.tip=p.getInt(k==7?"end7":"t"+k,k==4?60:k==7?20:0);
  b.dash=p.getInt("dash"+k,0);
  b.smooth=p.getInt("smooth"+k,15);
 }
 void select(int k){
  if(k!=9)p.edit().putInt("lastPen",k).apply();
  tab=0;load(k);p.edit().putInt("brush",k).apply();a.mode(false);
 }
 void chooseWidth(int j,boolean adjust){
  int k=b.kind;b.width=sizes.use(k,j,sizes.get(k,j));a.close();a.dock.refresh();
  if(adjust){tab=2;a.open();}
 }
 void setWidth(int k,int j,float w,boolean redraw){
  b.width=sizes.use(k,j,w);a.dock.updateSizes();
  if(redraw)a.open();
 }
 void slider(String label,int lo,int hi,int value,int scale,java.util.function.IntConsumer action){
  LinearLayout r=a.row();r.setGravity(16);
  TextView t=new TextView(a);t.setTextSize(12);t.setTextColor(0xff25384a);t.setGravity(17);
  r.addView(t,a.d(108),a.d(36));SeekBar s=new SeekBar(a);
  s.setMax(hi-lo);s.setProgress(value-lo);s.setProgressTintList(android.content.res.ColorStateList.valueOf(0xff70e4c8));
  r.addView(s,new LinearLayout.LayoutParams(0,a.d(36),1));
  java.util.function.IntConsumer display=v->t.setText(label+"  "+(scale==1?Integer.toString(v):Float.toString(v/(float)scale)));
  display.accept(value);
  s.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
   public void onStartTrackingTouch(SeekBar s){}
   public void onStopTrackingTouch(SeekBar s){}
   public void onProgressChanged(SeekBar s,int v,boolean user){display.accept(v+lo);if(user)action.accept(v+lo);}
  });
 }
 void flag(LinearLayout row,String label,String name,boolean def){
  boolean on=p.getBoolean(name,def);
  a.key(row,label,on,()->{p.edit().putBoolean(name,!on).apply();if(name.equals("friction"))a.feel.off();b.invalidate();a.open();});
 }
 void show(){
  LinearLayout r=a.row();String[] tabs={"常用","笔盒","调笔","震感","画板"};
  for(int i=0;i<5;i++){int n=i;a.key(r,tabs[i],tab==n,()->{tab=n;a.open();});}
  int k=b.kind;
  if(tab==0){
   r=a.row();a.key(r,names[k]+" ▾",true,()->{tab=1;a.open();});
   a.key(r,k==9?"换回笔":"橡皮",false,()->select(k==9?p.getInt("lastPen",0):9));
   a.key(r,"撤销",false,()->b.change(0));a.key(r,"重做",false,()->b.change(1));
   a.key(r,"清空",false,()->{b.change(2);a.close();});
   r=a.row();for(int c:new int[]{0xffff4e52,0xffffc83d,0xff27c99a,0xff378afa,0xffb582ff,-1,0xff101419}){
    TextView t=a.item(r,b.color==c?"✓":"",c==-1||c==0xffffc83d?Color.BLACK:-1,()->{
     int pen=k==9?p.getInt("lastPen",0):k;p.edit().putInt("c"+pen,c).apply();select(pen);});
    t.setBackground(a.round(c,16));
   }
   r=a.row();for(int i=0;i<4;i++){int z=i;a.key(r,new String[]{"实时","白纸","黑板","上次定格"}[i],b.bg==z,()->{
    if(z==3&&b.still==null){a.msg("请先定格一帧");return;}b.bg=z;a.mode(false);});}
   r=a.row();a.key(r,"定格新画面",false,()->a.shot(1));a.key(r,"实时合影",false,()->a.shot(2));
   r=a.row();a.key(r,"保存当前",false,()->{if(b.pass||b.bg==0)a.shot(2);else a.export(b.bg);});a.key(r,"仅存笔迹",false,()->a.export(0));
   r=a.row();a.key(r,a.proj==null?"开启截图":"停止截图",a.proj!=null,()->{a.close();if(a.proj==null)a.shot(0);else a.release();});
   a.key(r,"收起",false,a::close);
   TextView quit=a.item(r,"退出",0xffbb3036,()->{});quit.setOnClickListener(v->{if(quit.getText().equals("确认退出"))a.stopSelf();else quit.setText("确认退出");});
   return;
  }
  if(tab==1){
   int mask=p.getInt("pins",Pens.defaults);
   r=a.row();a.key(r,"恢复常用四笔",true,()->{p.edit().putInt("pins",Pens.defaults).apply();a.dock.refresh();a.open();});
   for(int j:new int[]{7,1,2,8,0,3,4,5,6}){
    int n=j;boolean pinned=Pens.has(mask,n);
    r=a.row();a.key(r,(k==n?"✓  ":"")+names[n],k==n,()->{b.shape=0;select(n);});
    a.key(r,pinned?"已固定 · 隐藏":"加入顶栏",pinned,()->{
     int next=Pens.toggle(mask,n);
     if(next==mask){a.msg("至少保留一支笔");return;}
     p.edit().putInt("pins",next).apply();a.dock.refresh();int y=a.panel.getScrollY();a.open();ScrollView panel=a.panel;panel.post(()->panel.scrollTo(0,y));
    });
   }
  }else if(tab==2){
   int active=sizes.slot(k);r=a.row();
   for(int i=0;i<3;i++){int j=i;a.key(r,(j==active?"✓ ":"")+(j+1)+" 档  "+Widths.label(sizes.get(k,j)),j==active,()->chooseWidth(j,true));}
   slider(names[k],Math.round(min[k]*100),Math.round(max[k]*100),Math.round(b.width*100),100,v->setWidth(k,active,v/100f,false));
   r=a.row();float step=k==9||k==2||k==6||k==5?.5f:.05f;
   a.key(r,"− "+step,false,()->setWidth(k,active,b.width-step,true));
   a.key(r,"本档复位",false,()->setWidth(k,active,sizes.standard(k,active),true));
   a.key(r,"+ "+step,false,()->setWidth(k,active,b.width+step,true));
   if(k!=9){
    slider("不透明度",5,100,b.opacity,1,v->{b.opacity=v;p.edit().putInt("o"+k,v).apply();});
    if(k!=2&&k!=3&&k!=8)slider("压感",0,100,b.sensitivity,1,v->{b.sensitivity=v;p.edit().putInt("s"+k,v).apply();});
    if(k==4||k==7)slider(k==4?"扁平度":"收锋",0,100,b.tip,1,v->{b.tip=v;p.edit().putInt(k==7?"end7":"t"+k,v).apply();});
    if(k==7)slider("速度变细",0,100,p.getInt("velocity",0),1,v->p.edit().putInt("velocity",v).apply());
    if(k==1)slider("倾斜放大",0,100,p.getInt("tilt1",75),1,v->p.edit().putInt("tilt1",v).apply());
    if(k==1){
     slider("颗粒",0,100,p.getInt("grain",50),1,v->p.edit().putInt("grain",v).apply());
     slider("石墨浓度",15,100,p.getInt("lead",75),1,v->p.edit().putInt("lead",v).apply());
    }
    if(k==8){
     slider("停留 秒",2,50,p.getInt("stay",15),10,v->p.edit().putInt("stay",v).apply());
     slider("光晕",0,100,p.getInt("glow",65),1,v->p.edit().putInt("glow",v).apply());
     r=a.row();
     for(int m=0;m<3;m++){
      int option=m;
      int current=p.getBoolean("dot",false)?1:p.getBoolean("keep",false)?2:0;
      a.key(r,new String[]{"淡出","仅光点","保留轨迹"}[m],m==current,()->{
       p.edit().putBoolean("dot",option==1).putBoolean("keep",option==2).apply();a.open();
      });
     }
    }
    slider("防抖",0,100,b.smooth,1,v->{b.smooth=v;p.edit().putInt("smooth"+k,v).apply();});
    r=a.row();for(int i=0;i<3;i++){int n=i;a.key(r,new String[]{"实线","虚线","点线"}[i],b.dash==i,()->{b.dash=n;p.edit().putInt("dash"+k,n).apply();a.open();});}
   }
   if(k==9){
    slider("擦除压感",0,100,p.getInt("eraserSense",65),1,v->p.edit().putInt("eraserSense",v).apply());
    slider("倾斜放大",0,100,p.getInt("tilt9",75),1,v->p.edit().putInt("tilt9",v).apply());
   }
   if(k!=8){r=a.row();flag(r,"重压橡皮","hard",true);
   if(k==1||k==6)flag(r,"倾斜铺色","tilt",true);
   if(p.getBoolean("hard",true)){
    slider("触发压力 %",45,100,p.getInt("limit",82),1,v->p.edit().putInt("limit",v).apply());
    slider("保持 ms",20,200,p.getInt("hold",65),1,v->p.edit().putInt("hold",v).apply());
   }
   }
   r=a.row();
   a.key(r,"恢复本笔默认",false,()->{SharedPreferences.Editor e=p.edit();for(String key:new String[]{"w","o","s","t","smooth","dash","c"})e.remove(key+k);if(k==0)e.remove("width");if(k==7)e.remove("velocity").remove("end7");if(k==9)e.remove("eraserSense").remove("tilt9");if(k==1)e.remove("tilt1").remove("grain").remove("lead");if(k==8)e.remove("dot").remove("glow").remove("stay").remove("keep");e.apply();sizes.reset(k);load(k);a.dock.refresh();a.open();});
  }else if(tab==3){
   r=a.row();a.key(r,a.feel.session?"关闭本次笔震":"仅本次开启笔震",a.feel.session,()->{a.feel.toggle();a.open();});
   r=a.row();a.key(r,"默认关闭 · 仅落笔时调用联想服务",false,()->a.open());
   slider("书写强度",1,5,p.getInt("contactForce",2),1,v->p.edit().putInt("contactForce",v).apply());
   r=a.row();flag(r,"摩擦感","friction",true);
   r=a.row();a.key(r,a.feel.status+" · "+a.feel.changes+" 次",false,()->a.open());
  }else{
   r=a.row();a.key(r,b.finger?"手指开":"仅用笔",b.finger,()->{b.finger=!b.finger;p.edit().putBoolean("finger",b.finger).apply();a.open();});
   a.key(r,"预测",b.predict,()->{b.predict=!b.predict;p.edit().putBoolean("predict",b.predict).apply();a.open();});
   r=a.row();flag(r,"方格纸","grid",false);flag(r,"坐标轴","axes",false);
   slider("网格间距",12,60,p.getInt("gap",26),1,v->{p.edit().putInt("gap",v).apply();b.invalidate();});
   for(int i=0;i<6;i+=3){r=a.row();for(int j=i;j<i+3;j++){int n=j;a.key(r,new String[]{"手写","直线","箭头","矩形","椭圆","正圆"}[n],b.shape==n,()->{b.shape=n;if(n!=0)select(3);else a.mode(false);});}}
  }
  r=a.row();a.key(r,"返回常用",false,()->{tab=0;a.open();});a.key(r,"开始书写",true,()->{tab=0;a.mode(false);});
 }
}
