package es.mesa.semana;
import java.text.Normalizer;
import java.util.Locale;
final class Match {
 static String clean(String s){
  return Normalizer.normalize(s.toLowerCase(Locale.ROOT),Normalizer.Form.NFD)
   .replaceAll("\\p{M}","").replaceAll("[^a-z0-9]+"," ").trim().replaceAll(" +"," ");
 }
 static boolean add(String label){
  return clean(label).matches("(anadir|agregar|meter)( producto)?( (a la cesta|al carrito|al carro|a la bolsa))?");
 }
 static boolean product(String term,String title){
  String t=clean(term),p=clean(title);
  if(t.length()<3||p.length()>190||p.matches(".*\\b(agotado|no disponible|sin stock|no disponible online|sustituir|comprar ahora|pagar|tramitar|pedido|mas vendidos|recomendados|publicidad)\\b.*"))return false;
  if(p.matches(".*\\b(sin|sabor|aroma|para|con) "+java.util.regex.Pattern.quote(t)+"s?\\b.*"))return false;
  String first=t.split(" ")[0];
  if(!p.matches("^([a-z0-9]+ )?"+first+"(s|es)?\\b.*"))return false;
  if(!p.startsWith(first)&&p.matches("^(salsa|crema|zumo|sopa|pure|caldo|galletas|bebida|batido|yogur|pizza|snack|pan|harina|aceite|helado|comida|patatas|sin|con|para) .*"))return false;
  for(String word:t.split(" "))if(!word.matches("de|del|la|el|en|con|y")&&!p.matches(".*\\b"+word+"(s|es)?\\b.*"))return false;
  return true;
 }
}
