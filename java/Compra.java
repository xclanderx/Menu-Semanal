package es.mesa.semana;
import android.inputmethodservice.InputMethodService;
import android.view.*;
import android.view.inputmethod.*;
import android.widget.*;
import org.json.*;
public class Compra extends InputMethodService {
 LinearLayout root;
 int offset=0;
 public boolean onEvaluateFullscreenMode(){return false;}
 public View onCreateInputView(){
  root=new LinearLayout(this);root.setOrientation(1);root.setBackgroundColor(0xffedf5ed);
  return root;
 }
 Button key(String s, Runnable fn){
  Button b=new Button(this);b.setAllCaps(false);b.setText(s);b.setTextSize(15);b.setTextColor(0xff134939);
  b.setOnClickListener(v->fn.run());return b;
 }
 void insert(String s,boolean search){
  InputConnection c=getCurrentInputConnection();
  if(c==null)return;
  if(search)c.performContextMenuAction(android.R.id.selectAll);
  c.commitText(s,1);
  if(search&&(getCurrentInputEditorInfo().imeOptions&255)==EditorInfo.IME_ACTION_SEARCH)c.performEditorAction(EditorInfo.IME_ACTION_SEARCH);
 }
 public void onStartInputView(EditorInfo e,boolean restart){
  super.onStartInputView(e,restart);
  root.removeAllViews();
  LinearLayout bar=new LinearLayout(this);root.addView(bar);
  bar.addView(key("Cambiar teclado",()->((InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).showInputMethodPicker()));
  int variant=e.inputType&0xfff;
  if(variant==129||variant==145||variant==225||variant==18||e.inputType==0)return;
  ScrollView scroll=new ScrollView(this);
  LinearLayout rows=new LinearLayout(this);rows.setOrientation(1);scroll.addView(rows);
  root.addView(scroll,-1,(int)(210*getResources().getDisplayMetrics().density));
  try{
   JSONArray items=new JSONArray(getSharedPreferences("mesa",0).getString("items","[]"));
   StringBuilder all=new StringBuilder();
   for(int i=0;i<items.length();i++){
    JSONArray a=items.getJSONArray(i);String term=a.getString(0),line=a.getString(1);
    all.append(line).append("\n");
    rows.addView(key(line,()->insert(term,true)));
   }
   if(items.length()>0)bar.addView(key("Insertar lista",()->insert(all.toString(),false)));
   else rows.addView(key("Abre Compra en Mesa para preparar tu lista",()->{}));
   scroll.setOnScrollChangeListener((v,x,y,ox,oy)->offset=y);
   scroll.post(()->scroll.scrollTo(0,offset));
  }catch(JSONException ignored){}
 }
}
