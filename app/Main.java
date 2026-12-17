package tw.liteframe.encoder;
import android.app.*;
import android.os.*;
import android.content.*;
import android.database.Cursor;
import android.net.Uri;
import android.provider.OpenableColumns;
import android.webkit.*;
import android.widget.Toast;
import java.io.*;
import java.util.*;
import org.json.*;

public class Main extends Activity {
 WebView web;
 static final Map<String,Uri> selected=new java.util.concurrent.ConcurrentHashMap<>();
 static volatile File pending;
 static volatile String note="";
 static volatile boolean saving;
 static volatile String savedLog;
 protected void onCreate(Bundle state){
  super.onCreate(state);
  web=new WebView(this); setContentView(web);
  WebSettings s=web.getSettings();
  s.setJavaScriptEnabled(true);s.setAllowFileAccess(false);s.setAllowContentAccess(false);s.setBlockNetworkLoads(true);
  web.setWebViewClient(new WebViewClient(){
   public boolean shouldOverrideUrlLoading(WebView w,WebResourceRequest r){return true;}
  });
  web.setWebChromeClient(new WebChromeClient());
  web.addJavascriptInterface(new Bridge(),"Device");
  web.loadUrl("file:///android_asset/index.html");
  if(Build.VERSION.SDK_INT>=33&&checkSelfPermission("android.permission.POST_NOTIFICATIONS")!=0&&state==null)
   requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"},11);
 }
 public void onBackPressed(){moveTaskToBack(true);}
 protected void onDestroy(){web.removeJavascriptInterface("Device");web.destroy();super.onDestroy();}
 void tell(String text){runOnUiThread(()->Toast.makeText(this,text,Toast.LENGTH_LONG).show());}
 void send(String fn,String json){runOnUiThread(()->{if(!isDestroyed())web.evaluateJavascript(fn+"("+json+")",null);});}
 void action(Intent it,int request){
  try{startActivityForResult(it,request);}catch(Exception e){tell("無法開啟系統檔案選擇器");}
 }
 public class Bridge {
  @JavascriptInterface public void pick(){runOnUiThread(()->action(new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("*/*").putExtra(Intent.EXTRA_ALLOW_MULTIPLE,true),1));}
  @JavascriptInterface public void copy(String text){runOnUiThread(()->{
   try{((ClipboardManager)getSystemService(CLIPBOARD_SERVICE)).setPrimaryClip(ClipData.newPlainText("FFmpeg",text));tell("已複製日誌");}catch(Exception e){tell("請改用儲存 TXT");}
  });}
  @JavascriptInterface public String start(String json){
   synchronized(Job.class){
    if(Job.running||saving)return "任務仍在進行，請稍候。";
    try{
     JSONObject spec=new JSONObject(json);
     JSONArray inputs=spec.getJSONArray("files");
     if(inputs.length()<1)throw new Exception();
     for(int i=0;i<inputs.length();i++)if(!selected.containsKey(inputs.getJSONObject(i).getString("id")))return "請重新選擇檔案。";
     Job.prepare(spec);
     startForegroundService(new Intent(Main.this,Job.class));
     return "";
    }catch(Throwable e){Job.running=false;return "無法啟動轉檔，請在前景重試。";}
   }
  }
  @JavascriptInterface public String poll(int offset){return Job.snapshot(offset);}
  @JavascriptInterface public void cancel(){Job.cancel();}
  @JavascriptInterface public String restore(){return Job.spec==null?"":Job.spec.toString();}
  @JavascriptInterface public void save(boolean log,String text){runOnUiThread(()->{
   if(saving||Job.running)return;
   pending=Job.result;savedLog=log?text:null;
   if(!log&&(pending==null||!pending.isFile())){tell("找不到結果，請重新執行");return;}
   String name=log?"FFmpeg-log.txt":Job.resultName;
   String mime=log?"text/plain":MimeTypeMap.getSingleton().getMimeTypeFromExtension(name.substring(name.lastIndexOf('.')+1).toLowerCase(Locale.US));
   action(new Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType(mime==null?"application/octet-stream":mime).putExtra(Intent.EXTRA_TITLE,name),2);
  });}
 }
 protected void onActivityResult(int req,int res,Intent data){
  super.onActivityResult(req,res,data);
  if(res!=RESULT_OK||data==null)return;
  if(req==1){
   ArrayList<Uri> list=new ArrayList<>();ClipData cd=data.getClipData();
   if(cd!=null){for(int i=0;i<cd.getItemCount();i++)list.add(cd.getItemAt(i).getUri());}
   else list.add(data.getData());
   new Thread(()->{
    JSONArray out=new JSONArray();
    for(Uri u:list){
     if(u==null||!"content".equals(u.getScheme()))continue;
     try{
      String id=UUID.randomUUID().toString(),name="media";long size=-1;
      try(Cursor c=getContentResolver().query(u,new String[]{OpenableColumns.DISPLAY_NAME,OpenableColumns.SIZE},null,null,null)){
       if(c!=null&&c.moveToFirst()){if(!c.isNull(0))name=c.getString(0);if(!c.isNull(1))size=c.getLong(1);}
      }catch(Exception ignored){}
      selected.put(id,u);out.put(new JSONObject().put("id",id).put("name",name).put("size",size));
     }catch(Exception e){tell("讀取檔案資料失敗");}
    }
    send("add",out.toString());
   }).start();
  }else if(req==2&&data.getData()!=null){
   Uri target=data.getData();
   if(selected.containsValue(target)){tell("請另選位置，避免覆蓋輸入檔。");return;}
   saving=true;note="正在儲存…";
   new Thread(()->{
    try(InputStream in=savedLog==null?new FileInputStream(pending):new ByteArrayInputStream(savedLog.getBytes("UTF-8")); OutputStream out=getContentResolver().openOutputStream(target,"wt")){
     byte[] buf=new byte[262144];int n;while((n=in.read(buf))!=-1)out.write(buf,0,n);out.flush();
     note="已儲存至選定位置。";
    }catch(Exception e){note="儲存失敗，請檢查空間或更換資料夾。";}
    finally{saving=false;tell(note);}
   }).start();
  }
 }
}
