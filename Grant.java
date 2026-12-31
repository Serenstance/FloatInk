package me.junying.floatink;
import android.app.*;
import android.content.*;
import android.os.*;
import android.media.projection.*;
public class Grant extends Activity{
 protected void onCreate(Bundle b){super.onCreate(b);
 if(Ink.live!=null)Ink.live.showLayers(false);
 if(b==null){MediaProjectionManager m=getSystemService(MediaProjectionManager.class);
 startActivityForResult(Build.VERSION.SDK_INT>=34?m.createScreenCaptureIntent(MediaProjectionConfig.createConfigForDefaultDisplay()):m.createScreenCaptureIntent(),5);}}
 protected void onDestroy(){if(Ink.live!=null&&!Ink.live.busy)Ink.live.showLayers(true);super.onDestroy();}
 protected void onActivityResult(int a,int code,Intent data){
 if(Ink.live!=null)startService(new Intent(this,Ink.class).setAction("grant").putExtra("data",code==RESULT_OK?data:null).putExtra("job",getIntent().getIntExtra("job",0)));
 finishAndRemoveTask();}
}
