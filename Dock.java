package me.junying.floatink;
import android.graphics.*;
import android.graphics.drawable.*;
import android.view.*;
import android.widget.*;
import android.view.WindowManager.LayoutParams;
class Dock {
 final Ink a; final Board b; final LinearLayout top;
 final LayoutParams pos;
 final int[] colors={0xff232f40,0xffea5057,0xff326fe9,0xff149875,0xffffb834};
 boolean folded,left;float level;
 ImageView rubber;
 Dock(Ink service){
  a=service;b=a.b;top=new LinearLayout(a);pos=a.window(-2,-2);
  left=a.p.getBoolean("leftRail",false);level=a.p.getFloat("level",.42f);
  a.bar=new LinearLayout(a);a.bar.setOrientation(1);a.tp=a.window(-2,-2);
  for(LinearLayout v:new LinearLayout[]{top,a.bar}){
   GradientDrawable g=a.round(0xfffefefe,15);g.setStroke(1,0xffcedeeb);v.setBackground(g);
   v.setGravity(17);v.setPadding(d(4),d(4),d(4),d(4));
  }
  a.toggle=button(a.bar,"写",44,()->a.mode(!b.pass));a.toggle.setTextColor(-1);
  a.toggle.setContentDescription("切换写透，拖动换边");drag(a.toggle,true);
  rubber=picture(a.bar,9,44);rubber.setOnClickListener(v->{int k=b.erase?a.p.getInt("lastPen",0):9;a.tools.select(k);});
  rubber.setOnLongClickListener(v->{if(!b.erase)a.tools.select(9);panel(2);return true;});
  for(int i=0;i<2;i++){int j=i;TextView t=button(a.bar,i==0?"↶":"↷",44,()->{a.close();b.change(j);});t.setTextSize(25);t.setContentDescription(i==0?"撤销":"重做");}
  a.wm.addView(top,pos);a.wm.addView(a.bar,a.tp);layout();
 }
 int d(int n){return a.d(n);}
 int W(){return a.getResources().getDisplayMetrics().widthPixels;}
 int H(){return a.getResources().getDisplayMetrics().heightPixels;}
 int travel(){return Math.max(0,H()-d(272));}
 void layout(){
  a.tp.x=left?d(7):Math.max(0,W()-d(59));a.tp.y=Math.round(level*travel());
  pos.x=Math.max(0,(W()-Math.min(W()-d(16),d(422+55*Integer.bitCount(a.p.getInt("pins",Pens.defaults)))))/2);pos.y=d(6);refresh();
  a.wm.updateViewLayout(a.bar,a.tp);
 }
 void panel(int tab){
  if(a.opened&&a.tools.tab==tab){a.close();return;}
  a.tools.tab=tab;a.open();
 }
 TextView button(LinearLayout parent,String title,int width,Runnable task){
  TextView t=new TextView(a);t.setText(title);t.setTextColor(0xff273849);t.setTextSize(17);t.setGravity(17);
  t.setOnClickListener(v->task.run());parent.addView(t,d(width),d(44));return t;
 }
 ImageView picture(LinearLayout parent,int k,int w){
  ImageView img=new ImageView(a);img.setContentDescription(Tools.names[k]);
  img.setImageResource(a.getResources().getIdentifier("pen"+k,"drawable",a.getPackageName()));
  parent.addView(img,d(w),d(44));return img;
 }
 void drag(View v,boolean rail){
  v.setOnTouchListener(new View.OnTouchListener(){
   int ox,oy;float x,y;boolean moved;
   public boolean onTouch(View v,MotionEvent e){
    LayoutParams p=rail?a.tp:pos;
    switch(e.getActionMasked()){
     case 0: x=e.getRawX();y=e.getRawY();ox=p.x;oy=p.y;moved=false;break;
     case 2:
      float dx=e.getRawX()-x,dy=e.getRawY()-y;
      if(Math.hypot(dx,dy)>d(6))moved=true;
      if(moved){
       a.close();
       if(rail){left=e.getRawX()<W()/2;p.x=left?d(7):W()-d(59);p.y=Math.max(0,Math.min(travel(),oy+(int)dy));level=p.y/(float)Math.max(1,travel());}
       else{p.x=Math.max(0,Math.min(W()-p.width,ox+(int)dx));p.y=Math.max(0,Math.min(H()-d(128),oy+(int)dy));}
       a.wm.updateViewLayout(rail?a.bar:top,p);
      }break;
     case 1:if(!moved)v.performClick();else if(rail)a.p.edit().putBoolean("leftRail",left).putFloat("level",level).apply();break;
    }return true;
   }
  });
 }
 final TextView[] widths=new TextView[3];
 void updateSizes(){
  int k=b.kind;
  for(int i=0;i<3;i++){
   TextView t=widths[i];if(t==null)continue;
   float w=a.tools.sizes.get(k,i);boolean selected=a.tools.sizes.slot(k)==i;
   int color=selected?0xff097b64:0xff293b4c;
   int radius=d(Math.max(2,Math.min(8,Math.round(4*(float)Math.sqrt(w/Tools.defaults[k])))));
   GradientDrawable dot=a.round(color,20);dot.setBounds(0,0,2*radius,2*radius);
   t.setCompoundDrawables(null,dot,null,null);t.setGravity(Gravity.CENTER);
   t.setText(Widths.label(w));t.setTextColor(color);
   t.setBackground(a.round(selected?0xffd9f3e9:0,10));
   t.setContentDescription(Tools.names[k]+" 第"+(i+1)+"档 "+Widths.label(w)+" dp，长按编辑");
  }
 }
 void refresh(){
  boolean pass=b.pass;
  a.toggle.setText(pass?"透":"写");a.toggle.setBackground(a.round(pass?0xffb16a24:0xff127967,12));
  for(int i=1;i<a.bar.getChildCount();i++)a.bar.getChildAt(i).setVisibility(pass?8:0);
  rubber.setBackground(a.round(b.erase?0xffdff4ee:0,10));
  top.setVisibility(pass?8:0);if(pass)return;
  top.removeAllViews();
  int mask=a.p.getInt("pins",Pens.defaults),count=Integer.bitCount(mask);
  int full=Math.min(W()-d(16),d(422+55*count));pos.width=folded?d(80):full;
  pos.x=Math.max(0,Math.min(W()-pos.width,pos.x));a.wm.updateViewLayout(top,pos);
  TextView grip=button(top,"⠿",full<d(350)?18:24,()->{});drag(grip,false);grip.setTextColor(0xff93a2b2);
  if(!folded){
   int pen=b.erase?a.p.getInt("lastPen",0):b.kind;
   int ink=a.p.getInt("c"+pen,pen==1?0xff263244:pen==2?0xffffcf21:pen==8?0xffff374f:a.p.getInt("color",0xffff4e52));
   if(full>=d(555)){
    for(int c:colors){
     TextView t=button(top,"●",34,()->{a.p.edit().putInt("c"+pen,c).apply();a.tools.select(pen);});
     t.setTextSize(23);t.setTextColor(c);if(c==ink)t.setBackground(a.round(0xffdde9ee,12));
    }
   }else{TextView t=button(top,"●",34,()->panel(0));t.setTextSize(24);t.setTextColor(ink);}
   for(int i=0;i<3;i++){
    int j=i;
    TextView t=button(top,"",full<d(395)?31:42,()->a.tools.chooseWidth(j,false));
    widths[i]=t;t.setTextSize(android.util.TypedValue.COMPLEX_UNIT_DIP,full<d(395)?10:11);
    t.setSingleLine();t.setIncludeFontPadding(false);
    t.setOnLongClickListener(v->{a.tools.chooseWidth(j,true);return true;});
   }
   updateSizes();
   HorizontalScrollView list=new HorizontalScrollView(a);list.setHorizontalScrollBarEnabled(false);
   top.addView(list,new LinearLayout.LayoutParams(0,d(44),1));
   LinearLayout row=new LinearLayout(a);row.setGravity(Gravity.RIGHT);list.setFillViewport(true);list.addView(row);
   int cell=full<d(555)?40:Math.max(41,Math.min(55,(Math.round(full/a.getResources().getDisplayMetrics().density)-412)/count));
   int index=8,j=0;
   for(int k:Pens.order){if(!Pens.has(mask,k))continue;
    ImageView img=picture(row,k,cell);if(pen==k)index=j;j++;
    if(k==b.kind)img.setBackground(a.round(0xffdef4ee,10));else img.setPadding(0,d(7),0,0);
    img.setOnClickListener(v->{if(k==b.kind&&b.shape==0)panel(2);else{b.shape=0;a.tools.select(k);}});
    img.setOnLongClickListener(v->{b.shape=0;a.tools.select(k);panel(2);return true;});
   }
   int center=d(cell*index+cell/2);
   list.post(()->list.scrollTo(Math.max(0,center-list.getWidth()/2),0));
   TextView more=button(top,"•••",full<d(350)?30:42,()->panel(0));more.setContentDescription("工具和保存，长按笔盒");more.setOnLongClickListener(v->{panel(1);return true;});
  }
  button(top,folded?"﹀":"︿",full<d(350)?30:40,()->{a.close();folded=!folded;refresh();}).setContentDescription("收展笔栏");
 }
}
