package me.junying.floatink;
import android.app.*;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.os.*;
import android.provider.Settings;
import android.view.*;
import android.widget.*;
public class Home extends Activity {
 LinearLayout box; SharedPreferences p;
 int d(int n){return Math.round(getResources().getDisplayMetrics().density*n);}
 TextView line(String s,int size,int color){
  TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);t.setPadding(0,d(7),0,d(7));t.setLineSpacing(d(3),1);box.addView(t);return t;
 }
 void button(String s,boolean primary,Runnable r){
  TextView t=line(s,16,primary?Color.WHITE:0xff115553);t.setGravity(17);t.setMinHeight(d(50));
  GradientDrawable g=new GradientDrawable();g.setColor(primary?0xff10685f:0xffdcece8);g.setCornerRadius(d(15));t.setBackground(g);
  ((LinearLayout.LayoutParams)t.getLayoutParams()).topMargin=d(10);t.setOnClickListener(v->r.run());
 }
 protected void onResume(){super.onResume();p=getSharedPreferences("ink",0);
  ScrollView scroll=new ScrollView(this);scroll.setBackgroundColor(0xfff4f8f6);
  box=new LinearLayout(this);box.setOrientation(1);int pad=Math.max(d(22),(getResources().getDisplayMetrics().widthPixels-d(480))/2);
  box.setPadding(pad,d(49),pad,d(55));scroll.addView(box);setContentView(scroll);
  line("浮墨",32,0xff103535).setTypeface(Typeface.DEFAULT_BOLD);
  line("边看视频，边写批注",16,0xff41625f);
  if(!Settings.canDrawOverlays(this))button("允许显示在其他应用上层",true,()->{
   try{startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,android.net.Uri.parse("package:"+getPackageName())));}catch(Exception e){startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION));}});
  else {
   button(Ink.live==null?"开启浮墨":"返回批注",true,()->{startForegroundService(new Intent(this,Ink.class));finish();});
   if(Ink.live!=null)button("关闭浮墨并丢弃未保存笔迹",false,()->stopService(new Intent(this,Ink.class)));
   if(Build.VERSION.SDK_INT>=33 && checkSelfPermission("android.permission.POST_NOTIFICATIONS")!=0)
    button("允许通知栏快捷退出",false,()->requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"},1));
  }
  line("\n默认背景",15,0xff103535);
  RadioGroup group=new RadioGroup(this);group.setOrientation(0);box.addView(group);
  String[] a={"透明","白纸","黑板"};for(int i=0;i<3;i++){RadioButton b=new RadioButton(this);b.setText(a[i]);b.setId(i+1);group.addView(b,new RadioGroup.LayoutParams(0,d(46),1));}
  group.check(p.getInt("bg",0)+1);group.setOnCheckedChangeListener((g,id)->p.edit().putInt("bg",id-1).apply());
  line("点右侧「写」切换穿透，点「透」恢复。拖动可换边。顶部点笔切换，再点调参。长按橡皮设置重压阈值。",15,0xff264845);
  line("点数字切换笔宽，长按编辑，三档按笔保存。长按顶部 ··· 打开笔盒。点笔名临时使用，右侧按钮控制顶栏显示。联想笔震感默认关闭。",14,0xff41625f);
  line("定格与合影需要系统授权，请选整个屏幕。可先在菜单开启截图，再回到视频选取瞬间。授权期间仅按需取帧，退出即停止。",14,0xff41625f);
  line("图片存入相册 Pictures / FloatInk。退出前请保存。",14,0xff41625f);
 }
}
