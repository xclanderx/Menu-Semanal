package es.mesa.semana;
import android.app.*;
import android.content.*;
import android.os.*;
import android.net.Uri;
import android.view.*;
import android.view.inputmethod.*;
import android.webkit.*;
import android.widget.Toast;
import android.provider.Settings;
import java.net.*;
import java.io.*;
import org.json.*;

public class Main extends Activity {
 WebView page;
 boolean checking,manual;
 String version;
 static final String REPO="xclanderx/Menu-Semanal";
 protected void onResume(){
  super.onResume();
  page.evaluateJavascript("window.refreshKeyboard && window.refreshKeyboard()",null);
  long elapsed=System.currentTimeMillis()-getSharedPreferences("mesa",0).getLong("checked",0);
  if(elapsed<0||elapsed>=6*3600000L)checkUpdate(false);
 }
 void checkUpdate(boolean explicit){
  manual|=explicit;
  if(checking)return;
  checking=true;
  new Thread(()->{
   String result=null;
   try{
    HttpURLConnection conn=(HttpURLConnection)new URL("https://api.github.com/repos/"+REPO+"/releases/latest").openConnection();
    conn.setConnectTimeout(8000);conn.setReadTimeout(8000);conn.setUseCaches(false);
    conn.setRequestProperty("User-Agent","Mesa-Semanal/"+version);
    try(BufferedReader reader=new BufferedReader(new InputStreamReader(conn.getInputStream(),"UTF-8"))){
     StringBuilder body=new StringBuilder();String line;
     while((line=reader.readLine())!=null){body.append(line);if(body.length()>1000000)throw new IOException();}
     JSONObject r=new JSONObject(body.toString());
     String tag=r.getString("tag_name");
     if(!tag.matches("v[0-9]+(\\.[0-9]+){1,3}")||r.getBoolean("draft")||r.getBoolean("prerelease"))throw new IOException();
     String name="Mesa-semanal-"+tag+".apk";
     JSONArray files=r.getJSONArray("assets");
     for(int i=0;i<files.length();i++){
      JSONObject f=files.getJSONObject(i);
      if(name.equals(f.getString("name"))&&"uploaded".equals(f.getString("state"))&&f.getLong("size")>0){
       result=Versions.newer(tag.substring(1),version)?tag:"";break;
      }
     }
    }finally{conn.disconnect();}
   }catch(Exception ignored){result=null;}
   final String latest=result;
   runOnUiThread(()->{
    checking=false;boolean requested=manual;manual=false;
    if(isFinishing()||isDestroyed()||!hasWindowFocus()&&!requested)return;
    if(latest!=null)getSharedPreferences("mesa",0).edit().putLong("checked",System.currentTimeMillis()).apply();
    if(latest!=null&&!latest.isEmpty()){
     new AlertDialog.Builder(this).setTitle("Mesa semanal "+latest+" disponible")
      .setMessage("Tienes la versión "+version+". Puedes descargar la actualización desde GitHub y abrir el APK para instalarla.")
      .setPositiveButton("Descargar APK",(d,i)->show(new Intent(Intent.ACTION_VIEW,Uri.parse("https://github.com/"+REPO+"/releases/download/"+latest+"/Mesa-semanal-"+latest+".apk"))))
      .setNegativeButton("Más tarde",null).show();
    }else if(requested)Toast.makeText(this,latest==null?"No se pudo consultar GitHub. Inténtalo más tarde.":"Tienes la última versión ("+version+").",Toast.LENGTH_LONG).show();
   });
  }).start();
 }
 public void onCreate(Bundle b){
  super.onCreate(b);
  try{version=getPackageManager().getPackageInfo(getPackageName(),0).versionName;}catch(Exception e){throw new IllegalStateException(e);}
  page=new WebView(this);
  setContentView(page);
  getWindow().getDecorView().setSystemUiVisibility(8192|16);
  page.setOnApplyWindowInsetsListener((v,i)->{
   v.setPadding(i.getSystemWindowInsetLeft(),i.getSystemWindowInsetTop(),i.getSystemWindowInsetRight(),i.getSystemWindowInsetBottom());return i;
  });
  WebSettings s=page.getSettings();
  s.setJavaScriptEnabled(true);s.setDomStorageEnabled(true);s.setAllowFileAccess(false);s.setAllowContentAccess(false);s.setBlockNetworkLoads(true);
  page.setWebViewClient(new WebViewClient(){
   public boolean shouldOverrideUrlLoading(WebView w,WebResourceRequest r){return true;}
  });
  page.addJavascriptInterface(new Bridge(),"Mesa");
  page.loadUrl("file:///android_asset/index.html");
 }
 public void onBackPressed(){page.evaluateJavascript("back()",r->{if(!"true".equals(r))moveTaskToBack(true);});}
 private void show(Intent i){
  try{startActivity(i);}catch(Exception e){Toast.makeText(this,"No se pudo abrir la aplicación",Toast.LENGTH_SHORT).show();}
 }
 private boolean launch(Intent i){
  if(i==null)return false;
  try{startActivity(i);return true;}catch(ActivityNotFoundException|SecurityException ex){return false;}
 }
 private void openShop(String pkg,String url){
  if(!pkg.isEmpty()&&launch(getPackageManager().getLaunchIntentForPackage(pkg)))return;
  show(new Intent(Intent.ACTION_VIEW,Uri.parse(url)));
 }
 private Intent textIntent(String data){
  Intent i=new Intent(Intent.ACTION_SEND).setType("text/plain");
  i.putExtra(Intent.EXTRA_TEXT,data);
  i.setClipData(ClipData.newPlainText("Lista de la compra",data));
  return i;
 }
 private boolean putClipboard(String data){
  try{
   ((ClipboardManager)getSystemService(CLIPBOARD_SERVICE)).setPrimaryClip(ClipData.newPlainText("Compra",data));
   return true;
  }catch(RuntimeException e){
   Toast.makeText(this,"No se pudo copiar. Usa Compartir lista.",Toast.LENGTH_LONG).show();
   return false;
  }
 }
 public class Bridge{
  @JavascriptInterface public String report(){return getSharedPreferences("mesa",0).getString("report","");}
  @JavascriptInterface public void automatic(String pkg){runOnUiThread(()->{
   if(!java.util.Arrays.asList(Cesta.packages.split(" ")).contains(pkg))return;
   Intent launch=getPackageManager().getLaunchIntentForPackage(pkg);
   if(launch==null){Toast.makeText(Main.this,"Instala la app de esta tienda o usa Compra guiada.",Toast.LENGTH_LONG).show();return;}
   boolean ready=Cesta.service!=null;
   new AlertDialog.Builder(Main.this).setTitle("Cesta automática")
    .setMessage("Mesa usa Accesibilidad para leer los controles visibles de la tienda elegida, escribir búsquedas y pulsar Añadir. Los datos se procesan en el móvil. La tienda recibe las búsquedas. Puedes parar en cualquier momento.\n\n"+(ready?"Se intentará añadir un envase del primer resultado compatible por ingrediente. Puede haber errores o duplicados si ya tienes productos. Revisa precios y cantidades. No se realizará el pedido.":"Si aceptas, activa Mesa · Cesta automática en Accesibilidad y vuelve para iniciar la compra."))
    .setNegativeButton("Cancelar",null).setPositiveButton(ready?"Iniciar":"Aceptar y abrir ajustes",(d,i)->{
     if(!ready){show(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS));return;}
     Cesta svc=Cesta.service;
     if(svc!=null&&launch(launch))svc.start(pkg,getSharedPreferences("mesa",0).getString("items","[]"));
    }).show();
  });}
  @JavascriptInterface public int keyboardStatus(){
   InputMethodManager manager=(InputMethodManager)getSystemService(INPUT_METHOD_SERVICE);
   String current=Settings.Secure.getString(getContentResolver(),Settings.Secure.DEFAULT_INPUT_METHOD);
   for(InputMethodInfo info:manager.getEnabledInputMethodList()){
    if(getPackageName().equals(info.getPackageName()))return info.getId().equals(current)?2:1;
   }
   return 0;
  }
  @JavascriptInterface public boolean acceptsText(String pkg){
   return !pkg.isEmpty()&&textIntent("Compra").setPackage(pkg).resolveActivity(getPackageManager())!=null;
  }
  @JavascriptInterface public String version(){return version;}
  @JavascriptInterface public void update(){runOnUiThread(()->checkUpdate(true));}
  @JavascriptInterface public void list(String data){getSharedPreferences("mesa",0).edit().putString("items",data).apply();}
  @JavascriptInterface public void copy(String data){runOnUiThread(()->{
   if(putClipboard(data))Toast.makeText(Main.this,"Copiado",Toast.LENGTH_SHORT).show();
  });}
  @JavascriptInterface public void keyboard(boolean setup){runOnUiThread(()->{
   if(setup)show(new Intent(Settings.ACTION_INPUT_METHOD_SETTINGS));
   else {
    ((InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).showInputMethodPicker();
    page.postDelayed(()->page.evaluateJavascript("window.refreshKeyboard && window.refreshKeyboard()",null),1200);
   }
  });}
  @JavascriptInterface public void send(String data,String pkg,String url,String mode){runOnUiThread(()->{
   if(!url.startsWith("https://"))return;
   if(mode.equals("guided")){
    show(new Intent(Main.this,Tienda.class).putExtra("base",url));return;
   }
   if(mode.equals("open")){openShop(pkg,url);return;}
   if(data.trim().isEmpty()){Toast.makeText(Main.this,"No quedan productos pendientes",Toast.LENGTH_LONG).show();return;}
   if(mode.equals("share")){show(Intent.createChooser(textIntent(data),"Compartir lista de la compra"));return;}
   if(mode.equals("product")){
    if(putClipboard(data))openShop(pkg,url);
    return;
   }
   if(mode.equals("direct")){
    if(!pkg.isEmpty()&&launch(textIntent(data).setPackage(pkg)))return;
    new AlertDialog.Builder(Main.this).setTitle("La tienda no ha recibido la lista")
     .setMessage("Puedes compartirla con otra aplicación o copiar los productos uno a uno desde Mesa.")
     .setPositiveButton("Compartir lista",(d,i)->show(Intent.createChooser(textIntent(data),"Compartir lista")))
     .setNegativeButton("Volver",null).show();
   }
  });}
 }
}
