package tw.liteframe.encoder;
import android.app.*;
import android.content.*;
import android.os.*;
import com.arthenica.ffmpegkit.*;
import java.io.*;
import java.util.*;
import org.json.*;
public class Job extends Service {
 static volatile boolean running,cancelled,error;
 static volatile JSONObject spec;
 static volatile String message="",info="",resultName="";
 static volatile File result;
 static volatile int percent=-1;
 static final StringBuilder logs=new StringBuilder();
 static synchronized void log(String s){if(logs.length()<3000000)logs.append(s);else if(logs.length()<3000020)logs.append("\n[日誌超過上限，停止記錄後續內容。]\n");}
 static synchronized void prepare(JSONObject s){
  spec=s;logs.setLength(0);cancelled=error=false;running=true;message="啟動原生引擎…";percent=-1;info="";Main.note="";
 }
 static synchronized String snapshot(int offset){
  try{return new JSONObject().put("running",running).put("error",error).put("message",message).put("note",Main.note)
   .put("info",info).put("progress",percent).put("log",logs.substring(Math.min(logs.length(),Math.max(0,offset))))
   .put("name",result==null?"":resultName).put("size",result==null?0:result.length()).toString();}catch(Exception e){return "{}";}
 }
 static void cancel(){if(running){cancelled=true;message="正在取消…";new Thread(()->{try{FFmpegKit.cancel();}catch(Throwable ignored){}}).start();}}
 Notification make(){
  PendingIntent p=PendingIntent.getActivity(this,0,new Intent(this,Main.class),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);
  return new Notification.Builder(this,"jobs").setSmallIcon(android.R.drawable.stat_sys_download).setContentTitle("輕幀 · 影音處理").setContentText(message).setContentIntent(p).setOnlyAlertOnce(true).setOngoing(true).setProgress(100,Math.max(0,percent),percent<0).build();
 }
 public IBinder onBind(Intent i){return null;}
 public int onStartCommand(Intent it,int flags,int id){
  NotificationManager manager=getSystemService(NotificationManager.class);
  manager.createNotificationChannel(new NotificationChannel("jobs","影音轉檔進度",NotificationManager.IMPORTANCE_LOW));
  startForeground(72,make());
  new Thread(()->{
   PowerManager.WakeLock wake=getSystemService(PowerManager.class).newWakeLock(PowerManager.PARTIAL_WAKE_LOCK,"LiteFrame:encoding");
   try{
    wake.acquire(6L*3600000L);
    runJob(manager);
   }catch(Throwable e){error=!cancelled;message=cancelled?"已取消。":"處理失敗 · "+e;log("\n"+message+"\n");}
   finally{
    if(wake.isHeld())wake.release();
    try{FFmpegKitConfig.enableLogCallback(null);FFmpegKitConfig.enableStatisticsCallback(null);FFmpegKitConfig.clearSessions();}catch(Throwable ignored){}
    stopForeground(STOP_FOREGROUND_REMOVE);stopSelf(id);running=false;
   }
  }).start();
  return START_NOT_STICKY;
 }
 void check() throws IOException {if(cancelled)throw new IOException("取消");}
 volatile double duration;
 long last;
 void runJob(NotificationManager manager)throws Exception{
  FFmpegKitConfig.setLogRedirectionStrategy(LogRedirectionStrategy.NEVER_PRINT_LOGS);
  FFmpegKitConfig.enableLogCallback(l->log(l.getMessage()));
  FFmpegKitConfig.setSessionHistorySize(3);
  JSONArray fs=spec.getJSONArray("files"),args=spec.getJSONArray("args");
  boolean probe=spec.getBoolean("probe");
  ArrayList<String> paths=new ArrayList<>(),cmd=new ArrayList<>();
  JSONArray media=new JSONArray();
  for(int i=0;i<fs.length();i++){
   check();
   JSONObject f=fs.getJSONObject(i);
   message="分析素材 "+(i+1)+" / "+fs.length();
   android.net.Uri u=Main.selected.get(f.getString("id"));
   log("\n#"+i+" "+f.getString("name")+"\n");
   MediaInformationSession ses=FFprobeKit.getMediaInformation(FFmpegKitConfig.getSafParameterForRead(this,u));
   MediaInformation m=ses.getMediaInformation();
   if(m!=null){
    media.put(m.getAllProperties());
    try{double sec=Double.parseDouble(m.getDuration());if(spec.optString("preset").equals("join"))duration+=sec;else if(i==0)duration=sec;}catch(Exception ignored){}
   }else if(probe)throw new IOException("無法辨識檔案 #"+i);
   if(!probe)paths.add(FFmpegKitConfig.getSafParameterForRead(this,u));
  }
  check();
  if(probe){info=media.toString();message="分析完成";return;}
  String ext=spec.getString("ext");
  if(!ext.matches("[a-z0-9]{1,12}"))throw new IOException("副檔名無效");
  File dir=new File(getCacheDir(),"jobs");dir.mkdirs();
  File[] stale=dir.listFiles();if(stale!=null)for(File f:stale)if(!f.equals(result))f.delete();
  File dest=new File(dir,UUID.randomUUID()+"."+ext);
  cmd.add("-hide_banner");cmd.add("-nostdin");cmd.add("-y");
  for(int i=0;i<args.length();i++){
   String a=args.getString(i);
   if(a.equals("-i")){
    String source=args.getString(++i);
    if(!source.matches("/mediaIn/[0-9]+"))throw new IOException("請用系統選檔");
    cmd.add("-i");cmd.add(paths.get(Integer.parseInt(source.substring(9))));
   }else{
    if(a.startsWith("/")||a.contains("../")||a.contains("://")||a.startsWith("file:")||a.startsWith("saf:"))throw new IOException("請勿指定外部路徑");
    cmd.add(a);
   }
  }
  cmd.add(dest.getAbsolutePath());
  log("\nffmpeg "+String.join(" ",cmd)+"\n");
  message="原生轉檔中…";
  FFmpegKitConfig.enableStatisticsCallback(s->{
   if(cancelled)return;
   long now=SystemClock.elapsedRealtime();if(now-last<800)return;last=now;
   double sec=s.getTime()/1000.0;
   if(duration>0)percent=Math.min(99,(int)(100*sec/duration));
   message="轉檔中 "+(percent<0?"":"約 "+percent+"%")+" · 已輸出 "+(int)sec+" 秒";
   try{manager.notify(72,make());}catch(Exception ignored){}
  });
  try{
   check();
   FFmpegSession session=FFmpegKit.executeWithArguments(cmd.toArray(new String[0]));
   session.getAllLogs(1000);
   check();
   if(!ReturnCode.isSuccess(session.getReturnCode())||dest.length()==0)throw new IOException("請檢查指令、來源與可用空間，詳見日誌");
   if(result!=null)result.delete();
   result=dest;resultName=spec.getString("name");message="轉檔完成";percent=100;
  }finally{if(!dest.equals(result))dest.delete();}
 }
}
