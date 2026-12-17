package es.mesa.semana;
import android.accessibilityservice.AccessibilityService;
import android.view.accessibility.*;
import android.view.*;
import android.widget.*;
import android.graphics.PixelFormat;
import android.content.*;
import android.os.*;
import org.json.*;
import java.util.*;

public class Cesta extends AccessibilityService {
 static Cesta service;
 static final String packages="es.mercadona.tienda com.munrodev.crfmobile es.dia com.osp.alcampo com.tempos21.eroskiclub.pro com.elcorteingles.app com.consum com.lidl.eci.lidlplus";
 final Handler h=new Handler(Looper.getMainLooper());
 ArrayList<String> queue=new ArrayList<>();
 ArrayList<String> attempted=new ArrayList<>(),skipped=new ArrayList<>();
 String pkg,q;
 LinearLayout bar;
 TextView status;
 WindowManager wm;
 int index,step,tries;
 boolean entered;
 protected void onServiceConnected(){service=this;}
 public void onAccessibilityEvent(AccessibilityEvent e){}
 public void onInterrupt(){stop("Interrumpido");}
 public void onDestroy(){stop("Servicio cerrado");if(service==this)service=null;super.onDestroy();}
 void start(String target,String data){
  if(!Arrays.asList(packages.split(" ")).contains(target)||bar!=null)return;
  queue.clear();attempted.clear();skipped.clear();
  try{
   JSONArray items=new JSONArray(data);
   for(int i=0;i<items.length();i++){
    String term=items.getJSONArray(i).getString(0).trim();
    if(term.isEmpty()||term.length()>55||term.contains(" o ")||term.matches(".*[\\r\\n].*"))skipped.add(term);
    else if(!queue.contains(term))queue.add(term);
   }
  }catch(Exception e){return;}
  if(queue.isEmpty())return;
  wm=(WindowManager)getSystemService(WINDOW_SERVICE);
  bar=new LinearLayout(this);bar.setBackgroundColor(0xff134939);bar.setGravity(Gravity.CENTER_VERTICAL);
  status=new TextView(this);status.setTextColor(-1);status.setMaxLines(2);status.setPadding(12,0,4,0);
  bar.addView(status,new LinearLayout.LayoutParams(0,-2,1));
  Button skip=new Button(this);skip.setText("Saltar");skip.setOnClickListener(v->next(false));bar.addView(skip);
  Button halt=new Button(this);halt.setText("Parar");halt.setOnClickListener(v->stop("Detenido"));bar.addView(halt);
  WindowManager.LayoutParams lp=new WindowManager.LayoutParams(-1,-2,WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,PixelFormat.TRANSLUCENT);
  lp.gravity=Gravity.BOTTOM;
  try{wm.addView(bar,lp);}catch(Exception e){bar=null;Toast.makeText(this,"No se pudo mostrar el botón de parada",1).show();return;}
  pkg=target;index=step=tries=0;entered=false;q=queue.get(0);status.setText("Abriendo tienda…");save("En curso");later(1400);
 }
 void save(String reason){
  String summary=reason+" · "+index+"/"+queue.size()+" búsquedas revisadas.\nPulsaciones en Añadir (comprueba la cesta): "+(attempted.isEmpty()?"ninguna":String.join(", ",attempted))+"\nSin coincidencia o saltados: "+(skipped.isEmpty()?"ninguno":String.join(", ",skipped));
  if(!reason.equals("En curso")&&index<queue.size())summary+="\nPendientes: "+String.join(", ",queue.subList(index,queue.size()));
  getSharedPreferences("mesa",0).edit().putString("report",summary).apply();
 }
 void stop(String reason){
  if(bar==null)return;
  h.removeCallbacksAndMessages(null);wm.removeView(bar);bar=null;save(reason);
  Toast.makeText(this,reason+". Revisa la cesta y el informe en Mesa.",Toast.LENGTH_LONG).show();
 }
 void later(int ms){h.removeCallbacksAndMessages(null);h.postDelayed(this::tick,ms);}
 void next(boolean added){
  if(bar==null)return;
  (added?attempted:skipped).add(q);index++;
  if(index==queue.size()){stop("Fin de la lista");return;}
  q=queue.get(index);step=tries=0;save("En curso");status.setText("Siguiente · "+q);later(1500);
 }
 void walk(AccessibilityNodeInfo n,List<AccessibilityNodeInfo> out,int depth){
  if(n==null||depth>22||out.size()>=450||n.isPassword())return;
  if(n.isVisibleToUser())out.add(n);
  for(int i=0;i<n.getChildCount()&&out.size()<450;i++)walk(n.getChild(i),out,depth+1);
 }
 String str(CharSequence s){return s==null?"":s.toString();}
 String label(AccessibilityNodeInfo n){return str(n.getText()).isEmpty()?str(n.getContentDescription()):str(n.getText());}
 boolean search(AccessibilityNodeInfo n){
  String a=Match.clean(str(n.getHintText())+" "+str(n.getContentDescription())+" "+str(n.getViewIdResourceName())+" "+(n.isEditable()?"":label(n)));
  return n.isEnabled()&&a.matches(".*(buscar|busca |busqueda|search|que necesitas|que estas buscando).*");
 }
 boolean matchesCard(AccessibilityNodeInfo btn){
  AccessibilityNodeInfo card=btn.getParent();
  for(int k=0;k<4&&card!=null;k++,card=card.getParent()){
   ArrayList<AccessibilityNodeInfo> group=new ArrayList<>();walk(card,group,0);
   if(group.size()>32)return false;
   int count=0;boolean match=false;
   for(AccessibilityNodeInfo n:group){
    if(n.isEditable())return false;
    String l=label(n);
    if(Match.add(l))count++;
    else if(!l.isEmpty()&&Match.product(q,l))match=true;
    if(Match.clean(l).matches(".*\\b(agotado|no disponible|sin stock|tramitar|pagar|finalizar compra|pedido)\\b.*"))return false;
   }
   if(count>1)return false;
   if(match&&count==1)return true;
  }
  return false;
 }
 void tick(){
  if(bar==null)return;
  try{scan();}catch(RuntimeException e){stop("Pantalla incompatible");}
 }
 void scan(){
  AccessibilityNodeInfo root=getRootInActiveWindow();
  if(root==null||!pkg.equals(str(root.getPackageName()))){
   if(!entered&&tries++<12){later(500);return;}
   stop("Tienda fuera de primer plano");return;
  }
  entered=true;
  ArrayList<AccessibilityNodeInfo> nodes=new ArrayList<>();walk(root,nodes,0);
  AccessibilityNodeInfo field=null,open=null;
  for(AccessibilityNodeInfo n:nodes){
   if(n.isEditable()&&search(n))field=n;
   if(!n.isEditable()&&n.isClickable()&&search(n)&&Match.clean(label(n)).matches("buscar( productos)?|busqueda|search|busca productos|que necesitas|que estas buscando|"))open=n;
  }
  status.setText((index+1)+"/"+queue.size()+" · "+q);
  if(step==0){
   if(field!=null){
    field.performAction(AccessibilityNodeInfo.ACTION_FOCUS);
    Bundle args=new Bundle();args.putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE,q);
    if(!field.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT,args)){stop("No se puede escribir en el buscador");return;}
    step=1;tries=0;later(900);return;
   }
   if(open!=null&&tries==0)open.performAction(AccessibilityNodeInfo.ACTION_CLICK);
   status.setText("Abre el buscador de la tienda");
   if(++tries>30)stop("Buscador no detectado");else later(700);
   return;
  }
  if(step==1){
   if(field!=null&&q.equals(str(field.getText()))&&Build.VERSION.SDK_INT>=30)
    for(AccessibilityNodeInfo.AccessibilityAction a:field.getActionList())
     if(a.getId()==AccessibilityNodeInfo.AccessibilityAction.ACTION_IME_ENTER.getId()){field.performAction(a.getId());break;}
   step=2;later(2100);return;
  }
  boolean queryVisible=false;
  for(AccessibilityNodeInfo n:nodes)if(Match.clean(label(n)).equals(Match.clean(q))&&(n.isEditable()||search(n)))queryVisible=true;
  if(queryVisible){
   for(AccessibilityNodeInfo n:nodes){
    if(!n.isEnabled()||!n.isClickable()||!Match.add(label(n))||!matchesCard(n))continue;
    next(n.performAction(AccessibilityNodeInfo.ACTION_CLICK));return;
   }
  }
  if(++tries<5){later(700);return;}
  if(!queryVisible)stop("No se pudo verificar la búsqueda");
  else next(false);
 }
}
