package es.mesa.semana;
import android.app.*;
import android.os.*;
import android.net.Uri;
import android.content.*;
import android.view.*;
import android.webkit.*;
import android.widget.*;
import org.json.*;
import java.util.*;

public class Tienda extends Activity {
 WebView web;
 TextView product,host;
 ArrayList<String> terms=new ArrayList<>(),labels=new ArrayList<>();
 int pos;
 String base;
 void notice(String t){Toast.makeText(this,t,Toast.LENGTH_LONG).show();}
 Button button(LinearLayout row,String title,Runnable fn){
  Button b=new Button(this);b.setText(title);b.setTextSize(13);b.setAllCaps(false);
  b.setOnClickListener(v->fn.run());row.addView(b,new LinearLayout.LayoutParams(0,-2,1));return b;
 }
 void display(){
  product.setText((pos+1)+"/"+labels.size()+"   "+labels.get(pos)+"   ▾");
 }
 void pick(){
  new AlertDialog.Builder(this).setTitle("Productos pendientes").setItems(labels.toArray(new String[0]),(d,i)->{pos=i;display();search();}).show();
 }
 void search(){
  String q=terms.get(pos).split(" o ")[0].trim();
  if(base.equals("https://tienda.mercadona.es/")){
   web.loadUrl(base+"search-results?query="+Uri.encode(q));return;
  }
  String origin=Uri.parse(base).getHost();
  if(!origin.equals(Uri.parse(web.getUrl()==null?"":web.getUrl()).getHost())){
   notice("Vuelve a la página de la tienda para buscar.");return;
  }
  String js="(()=>{if(location.hostname!=="+JSONObject.quote(origin)+")return false;"+
   "const a=[...document.querySelectorAll('input')].find(e=>['text','search'].includes(e.type)&&!e.disabled&&!e.readOnly&&e.offsetWidth&&e.offsetHeight&&(e.type==='search'||/buscar|busca |search|qué necesitas|qué estás buscando/i.test([e.placeholder,e.name,e.getAttribute('aria-label')].join(' '))));"+
   "if(!a)return false;a.focus();Object.getOwnPropertyDescriptor(HTMLInputElement.prototype,'value').set.call(a,"+JSONObject.quote(q)+");"+
   "a.dispatchEvent(new Event('input',{bubbles:true}));a.dispatchEvent(new Event('change',{bubbles:true}));return true})()";
  web.evaluateJavascript(js,r->{
   if(!"true".equals(r)){
    ((ClipboardManager)getSystemService(CLIPBOARD_SERVICE)).setPrimaryClip(ClipData.newPlainText("Producto",q));
    notice("Nombre copiado. Abre la lupa de la tienda y pulsa Buscar otra vez o pega el nombre.");
   }else notice("Elige una sugerencia o confirma la búsqueda en la tienda.");
  });
 }
 public void onCreate(Bundle b){
  super.onCreate(b);
  base=getIntent().getStringExtra("base");
  try{
   JSONArray a=new JSONArray(getSharedPreferences("mesa",0).getString("items","[]"));
   for(int i=0;i<a.length();i++){JSONArray x=a.getJSONArray(i);terms.add(x.getString(0));labels.add(x.getString(1));}
  }catch(Exception e){finish();return;}
  if(labels.isEmpty()){finish();return;}
  LinearLayout layout=new LinearLayout(this);layout.setOrientation(1);layout.setFitsSystemWindows(true);
  setContentView(layout);
  host=new TextView(this);host.setTextSize(12);host.setGravity(17);layout.addView(host);
  product=new TextView(this);product.setGravity(17);product.setTextSize(17);product.setTextColor(0xff14513f);product.setPadding(10,12,10,12);product.setOnClickListener(v->pick());layout.addView(product);
  LinearLayout controls=new LinearLayout(this);layout.addView(controls);
  button(controls,"Lista",this::pick);
  button(controls,"Buscar",this::search);
  button(controls,"Siguiente",()->{pos=(pos+1)%terms.size();display();search();});
  button(controls,"Salir",this::finish);
  web=new WebView(this);layout.addView(web,new LinearLayout.LayoutParams(-1,0,1));
  WebSettings s=web.getSettings();s.setJavaScriptEnabled(true);s.setDomStorageEnabled(true);s.setAllowFileAccess(false);s.setAllowContentAccess(false);s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
  web.setWebViewClient(new WebViewClient(){
   public boolean shouldOverrideUrlLoading(WebView w,WebResourceRequest r){return !"https".equals(r.getUrl().getScheme());}
   public void onPageStarted(WebView w,String url,android.graphics.Bitmap icon){host.setText(Uri.parse(url).getHost());}
   public void onReceivedHttpError(WebView w,WebResourceRequest r,WebResourceResponse res){if(r.isForMainFrame())notice("La tienda no está disponible aquí. Usa Salir y abre su app con el teclado de compra.");}
  });
  display();web.loadUrl(base);
 }
 public void onBackPressed(){if(web.canGoBack())web.goBack();else finish();}
 protected void onDestroy(){if(web!=null)web.destroy();super.onDestroy();}
}
