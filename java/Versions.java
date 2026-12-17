package es.mesa.semana;
final class Versions {
 static boolean newer(String candidate,String current){
  String[] a=candidate.split("\\."), b=current.split("\\.");
  for(int i=0;i<Math.max(a.length,b.length);i++){
   int x=i<a.length?Integer.parseInt(a[i]):0;
   int y=i<b.length?Integer.parseInt(b[i]):0;
   if(x!=y)return x>y;
  }
  return false;
 }
}
