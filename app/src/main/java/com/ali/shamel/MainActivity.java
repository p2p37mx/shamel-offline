package com.ali.shamel;
import android.app.*;import android.content.*;import android.net.Uri;import android.os.Bundle;import android.provider.*;import android.webkit.*;import android.widget.EditText;
import androidx.webkit.WebViewAssetLoader;import androidx.core.content.FileProvider;import java.io.*;import java.net.*;import org.json.JSONObject;
public class MainActivity extends Activity {
 static final String API="https://api.github.com/repos/p2p37mx/shamel-offline/releases/latest";
 WebView w;ValueCallback<Uri[]> fcb;
 void js(final String s){runOnUiThread(()->w.evaluateJavascript(s,null));}
 @Override protected void onCreate(Bundle b){super.onCreate(b);w=new WebView(this);setContentView(w);
  WebSettings s=w.getSettings();s.setJavaScriptEnabled(true);s.setDomStorageEnabled(true);s.setAllowFileAccess(false);
  final WebViewAssetLoader L=new WebViewAssetLoader.Builder().addPathHandler("/assets/",new WebViewAssetLoader.AssetsPathHandler(this)).build();
  w.setWebViewClient(new WebViewClient(){
   @Override public WebResourceResponse shouldInterceptRequest(WebView v,WebResourceRequest r){return L.shouldInterceptRequest(r.getUrl());}
   @Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){Uri u=r.getUrl();if("appassets.androidplatform.net".equals(u.getHost()))return false;try{startActivity(new Intent(Intent.ACTION_VIEW,u));}catch(Exception e){}return true;}});
  w.setWebChromeClient(new WebChromeClient(){
   @Override public boolean onShowFileChooser(WebView v,ValueCallback<Uri[]> cb,FileChooserParams p){if(fcb!=null)fcb.onReceiveValue(null);fcb=cb;try{startActivityForResult(p.createIntent(),1);}catch(Exception e){fcb=null;return false;}return true;}
   @Override public boolean onJsAlert(WebView v,String u,String m,final JsResult r){new AlertDialog.Builder(MainActivity.this).setMessage(m).setPositiveButton("حسناً",(d,i)->r.confirm()).setOnCancelListener(d->r.cancel()).show();return true;}
   @Override public boolean onJsConfirm(WebView v,String u,String m,final JsResult r){new AlertDialog.Builder(MainActivity.this).setMessage(m).setPositiveButton("نعم",(d,i)->r.confirm()).setNegativeButton("لا",(d,i)->r.cancel()).setOnCancelListener(d->r.cancel()).show();return true;}
   @Override public boolean onJsPrompt(WebView v,String u,String m,String def,final JsPromptResult r){final EditText e=new EditText(MainActivity.this);e.setText(def);new AlertDialog.Builder(MainActivity.this).setMessage(m).setView(e).setPositiveButton("موافق",(d,i)->r.confirm(e.getText().toString())).setNegativeButton("إلغاء",(d,i)->r.cancel()).setOnCancelListener(d->r.cancel()).show();return true;}});
  w.addJavascriptInterface(new Br(),"Android");
  w.loadUrl("https://appassets.androidplatform.net/assets/www/index.html");}
 @Override protected void onActivityResult(int q,int c,Intent d){if(q==1&&fcb!=null){fcb.onReceiveValue(WebChromeClient.FileChooserParams.parseResult(c,d));fcb=null;}}
 @Override public void onBackPressed(){if(w.canGoBack())w.goBack();else finish();}
 class Br{
  @JavascriptInterface public void exit(){runOnUiThread(()->finish());}
  @JavascriptInterface public int ver(){try{return getPackageManager().getPackageInfo(getPackageName(),0).versionCode;}catch(Exception e){return 0;}}
  @JavascriptInterface public boolean saveBackup(String data,String name){try{ContentValues v=new ContentValues();v.put(MediaStore.MediaColumns.DISPLAY_NAME,name);v.put(MediaStore.MediaColumns.MIME_TYPE,"application/json");v.put(MediaStore.MediaColumns.RELATIVE_PATH,"Documents/iQ37Html/shamel");Uri u=getContentResolver().insert(MediaStore.Files.getContentUri("external"),v);OutputStream o=getContentResolver().openOutputStream(u);o.write(data.getBytes("UTF-8"));o.close();return true;}catch(Exception e){return false;}}
  @JavascriptInterface public void update(){new Thread(()->{try{
   js("onUpd('جاري التحقق من التحديث',-1)");
   int cur=getPackageManager().getPackageInfo(getPackageName(),0).versionCode;
   HttpURLConnection c=(HttpURLConnection)new URL(API).openConnection();c.setConnectTimeout(15000);c.setReadTimeout(15000);c.setRequestProperty("Accept","application/vnd.github+json");
   ByteArrayOutputStream bo=new ByteArrayOutputStream();InputStream in=c.getInputStream();byte[] bf=new byte[8192];int n;while((n=in.read(bf))>0)bo.write(bf,0,n);in.close();
   JSONObject j=new JSONObject(bo.toString("UTF-8"));int nv=Integer.parseInt(j.getString("tag_name").replaceAll("\\D",""));
   if(nv<=cur){js("onUpd('أنت على آخر نسخة ✅',-2)");return;}
   if(!getPackageManager().canRequestPackageInstalls()){js("onUpd('فعّل السماح بالتثبيت ثم اضغط تحديث مرة ثانية',-2)");Intent st=new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,Uri.parse("package:"+getPackageName()));runOnUiThread(()->startActivity(st));return;}
   String url=j.getJSONArray("assets").getJSONObject(0).getString("browser_download_url");
   HttpURLConnection d=(HttpURLConnection)new URL(url).openConnection();d.setConnectTimeout(15000);d.setReadTimeout(30000);
   int len=d.getContentLength();File dir=new File(getCacheDir(),"upd");dir.mkdirs();final File f=new File(dir,"shamel.apk");
   InputStream di=d.getInputStream();FileOutputStream fo=new FileOutputStream(f);long t=0;int last=-1;
   while((n=di.read(bf))>0){fo.write(bf,0,n);t+=n;if(len>0){int p=(int)(t*100/len);if(p!=last){last=p;js("onUpd('جاري التنزيل',"+p+")");}}}
   fo.close();di.close();js("onUpd('جاري التثبيت',100)");
   final Intent it=new Intent(Intent.ACTION_VIEW);it.setDataAndType(FileProvider.getUriForFile(MainActivity.this,getPackageName()+".fp",f),"application/vnd.android.package-archive");it.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION|Intent.FLAG_ACTIVITY_NEW_TASK);
   runOnUiThread(()->startActivity(it));
  }catch(Exception e){js("onUpd('فشل التحديث، تأكد من الإنترنت',-2)");}}).start();}
 }
}
