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

public class Main extends Activity {
 WebView page;
 public void onCreate(Bundle b){
  super.onCreate(b);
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
 public class Bridge{
  @JavascriptInterface public void list(String data){getSharedPreferences("mesa",0).edit().putString("items",data).apply();}
  @JavascriptInterface public void copy(String data){runOnUiThread(()->{
   ((ClipboardManager)getSystemService(CLIPBOARD_SERVICE)).setPrimaryClip(ClipData.newPlainText("Compra",data));
   Toast.makeText(Main.this,"Copiado",Toast.LENGTH_SHORT).show();
  });}
  @JavascriptInterface public void keyboard(boolean setup){runOnUiThread(()->{
   if(setup)show(new Intent(Settings.ACTION_INPUT_METHOD_SETTINGS));
   else ((InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).showInputMethodPicker();
  });}
  @JavascriptInterface public void send(String data,String pkg,String url,String mode){runOnUiThread(()->{
   if(!url.startsWith("https://"))return;
   Intent share=new Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT,data);
   if(mode.equals("share")){show(Intent.createChooser(share,"Enviar compra"));return;}
   if(mode.equals("direct")){
    share.setPackage(pkg);
    if(share.resolveActivity(getPackageManager())!=null){show(share);return;}
    copy(data);
    Toast.makeText(Main.this,"Sin recepción de texto. Lista copiada para pegar en tienda.",Toast.LENGTH_LONG).show();
   }
   Intent launch=pkg.isEmpty()?null:getPackageManager().getLaunchIntentForPackage(pkg);
   show(launch==null?new Intent(Intent.ACTION_VIEW,Uri.parse(url)):launch);
  });}
 }
}
