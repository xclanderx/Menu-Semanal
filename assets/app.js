const $=id=>document.getElementById(id), esc=x=>String(x).replaceAll('&','&amp;').replaceAll('<','&lt;').replaceAll('>','&gt;')
const shops=[["Mercadona","es.mercadona.tienda","https://tienda.mercadona.es/"],["Carrefour","com.munrodev.crfmobile","https://www.carrefour.es/supermercado/"],["DIA","es.dia","https://www.dia.es/"],["Alcampo","com.osp.alcampo","https://www.compraonline.alcampo.es/"],["Eroski","com.tempos21.eroskiclub.pro","https://supermercado.eroski.es/"],["El Corte Inglés","com.elcorteingles.app","https://www.elcorteingles.es/supermercado/"],["Consum","com.consum","https://tienda.consum.es/"],["Lidl Plus","com.lidl.eci.lidlplus","https://www.lidl.es/"]]
const sources=['Recetas de Escándalo','PequeRecetas','Directo al Paladar','Bon Viveur']
function source(r){return sources[r.id<57?0:r.id<104?1:r.id<163?2:3]}
const paths=['M3 5h18v16H3z M7 3v5m10-5v5M3 11h18M8 16h2m4 0h2','M12 6Q7 2 2 5v15q5-3 10 0 5-3 10 0V5q-5-3-10 1v14','M3 9h18l-2 12H5z M7 9l3-6m7 6-3-6M9 13v4m6-4v4','M12 3a9 9 0 1 0 .1 0M12 7v5l3 2','M3 7h18M3 17h18M8 4v6m8 4v6']
const icon=i=>'<svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="'+paths[i]+'"/></svg>'
function art(r,mini=false){
let [bg,food]=({L:['#f6deb5','#cb7137'],P:['#cde9e3','#ed815b'],A:['#f7d8c4','#d58940'],C:['#ffe4a8','#ef952f'],V:['#dfebbe','#7ab448'],H:['#f5e4ad','#ffbf23'],M:['#f6cdc2','#ac4939']})[r.group]
let b='',g=r.group
for(let i=0;i<28;i++){
let a=i*2.4+r.id,d=Math.sqrt(i)*6,x=50+Math.cos(a)*d,y=50+Math.sin(a)*d
b+='<ellipse cx="'+x+'" cy="'+y+'" rx="'+(g=='L'?5:10)+'" ry="'+(g=='L'?5:6)+'" fill="'+(g=='L'?['#db934b','#fbc875','#bb622e'][i%3]:['#468647','#9bb949','#fdf0be','#dc5b34','#79ad54'][i%5])+'" transform="rotate('+i*34+' '+x+' '+y+')"/>'
}
if(g=='C')b='<circle cx="50" cy="50" r="37" fill="'+food+'"/><path d="M25 51 C25 18 82 20 73 58 S22 65 37 46 Q50 30 58 51" fill="none" stroke="#fff1cd" stroke-width="4"/>'
if(g=='H')b+='<path d="M23 41Q21 23 43 26Q71 12 74 41T61 75Q42 88 34 68Q13 63 23 41" fill="ivory"/><circle cx="47" cy="48" r="15" fill="#ffb512"/>'
if('PAM'.includes(g))b+='<g transform="rotate(-32 50 50)"><rect x="17" y="34" width="65" height="32" rx="14" fill="'+food+'"/><path d="M28 37l4 25m7-26 4 28m7-28 4 28m7-28 4 27m6-26 4 21" stroke="'+(g=='P'?'#ffcd99':'#8c4426')+'" stroke-width="3" stroke-linecap="round"/></g>'
return '<div class="'+(mini?'mini':'art')+'" style="background:'+bg+'"><svg viewBox="0 0 100 100"><circle cx="51" cy="54" r="46" fill="#433017" opacity=".14"/><circle cx="50" cy="50" r="46" fill="#fffdf4"/><circle cx="50" cy="50" r="38" fill="#efe9d8"/>'+b+'<path d="M53 51Q32 51 35 36Q48 35 53 51Q52 32 67 34Q68 48 53 51" fill="#185d39"/></svg></div>'
}
let saved=JSON.parse(localStorage.mesa||'{"level":2,"people":2,"shop":0,"weeks":{}}')
let today=new Date(),day=(today.getDay()+6)%7,offset=0,w,view=0,detail=-1,slot=-1,origin=0,filter='',shop=saved.shop
function date(i){let d=new Date(today);d.setDate(today.getDate()-((today.getDay()+6)%7)+7*offset+i);return d}
function week(delta=0){
 offset+=delta
 let k=date(0).toDateString()
 if(!saved.weeks[k])saved.weeks[k]={level:saved.level,people:saved.people,ids:generate(saved.level,[...saved.weeks[date(-7).toDateString()]?.ids||[],...saved.weeks[date(7).toDateString()]?.ids||[]]),done:[]}
 w=saved.weeks[k]
 if(delta)day=0
 go(0)
}
const rows=()=>basket(w.ids,w.people),pending=()=>rows().filter(x=>!w.done.includes(x.s))
function save(){
 localStorage.mesa=JSON.stringify(saved)
 window.Mesa?.list(JSON.stringify(pending().map(x=>[x.s,x.label])))
}
function go(i){view=i;slot=-1;filter='';render()}
function back(){if(view==0)return false;if(view==3&&origin===1){view=1;render()}else go(view==5?2:0);return true}
const backBtn='<button class="back" onclick="back()">‹　Volver</button>'
function link(url){window.Mesa?.send('','',url,'open')}
function openDish(id,at=-1){origin=view;view=3;detail=id;if(at>=0)slot=at;render()}
function choose(i){slot=i;view=1;filter='';render()}
function replaceDish(){w.ids[slot]=detail;w.done=[];day=Math.floor(slot/2);go(0)}
function change(){let l=+$('level').value,p=+$('people').value
 if(l!==w.level||$('regen').checked)w.ids=generate(l,w.ids)
 if(l!==w.level||p!==w.people||$('regen').checked)w.done=[]
 saved.level=w.level=l;saved.people=w.people=p;go(0)}
const meta=r=>(r.t?r.t+' min · ':'')+({L:'Legumbres',P:'Pescado y marisco',A:'Aves',C:'Sopas y cremas',H:'Huevos',V:'Vegetales',M:'Carnes'})[r.group]
function home(){
let range=[0,6].map(i=>date(i).toLocaleDateString('es-ES',{day:'numeric',month:'short'})).join(' – ')
return `<div class="row"><div class="brand"><i class="logo"></i>Mesa</div><button class="pill" onclick="go(4)">${icon(4)} ${profiles[w.level]} · ${w.people}</button></div>
<div class="row"><h1>Tu semana</h1><div><button class="arrow" onclick="week(-1)">‹</button><button onclick="offset=0;day=(today.getDay()+6)%7;week()" style="font-size:13px">${range}</button><button class="arrow" onclick="week(1)">›</button></div></div>
<div class="days">${['Lun','Mar','Mié','Jue','Vie','Sáb','Dom'].map((x,i)=>`<button class="${i===day?'on':''}" onclick="day=${i};render()">${x}<b>${date(i).getDate()}</b></button>`).join('')}</div>
${[day*2,day*2+1].map(i=>{let r=recipe(w.ids[i]);return `<button class="card" onclick="openDish(${r.id},${i})">${art(r)}<div class="content"><div class="row"><span class="tag">${i%2?'☾　Cena':'☀　Comida'}</span>↗</div><strong>${esc(r.n)}</strong><small>${icon(3)} ${meta(r)}</small></div></button>`}).join('')}
<button class="dark" onclick="go(2)">${icon(2)}　Ver lista de la compra</button><button class="wide" onclick="go(4)">↻　Planificar otra combinación</button>`
}
function settings(){return backBtn+`<h1>Planificar semana</h1><label>Tipo de menú<select id="level">${[1,2,0,3].map(i=>'<option value="'+i+'" '+(w.level===i?'selected':'')+'>'+profiles[i]+'</option>').join('')}</select></label>
<label>Comensales<select id="people">${Array.from({length:12},(_,i)=>'<option '+(w.people==i+1?'selected':'')+'>'+(i+1)+'</option>').join('')}</select></label>
<div class="box"><p><b>Sano</b> prioriza legumbres, verduras y pescado.</p><p><b>Equilibrado</b> combina estos grupos con más opciones de carne y pasta.</p><p><b>Dieta</b> limita la selección a platos sencillos con más vegetales y preparaciones ligeras. Sin objetivo calórico ni personalización médica.</p><p><b>Sin restricciones</b> incluye también fritos y platos más contundentes.</p></div>
<label class="row"><input id="regen" type="checkbox" style="width:22px;height:22px;margin:6px">Generar 14 platos nuevos</label>
<p class="hint">Al cambiar de perfil se genera otra semana. Cualquier cambio reinicia los productos marcados. Las preferencias se usarán en las semanas nuevas.</p><button class="dark" onclick="change()">Guardar semana</button>
<div class="box"><h3>Mesa semanal · v${window.Mesa?.version()||'1.4'}</h3><p>Al abrir la aplicación se comprueban las novedades en GitHub cada seis horas como máximo. Tus menús y tu lista se quedan en tu móvil.</p><button class="pill wide" style="background:white" onclick="Mesa.update()">Buscar actualizaciones</button></div>`}

function library(){return (slot>=0?backBtn:'')+'<h1>'+(slot>=0?'Cambiar plato':'Recetario')+'</h1><p>'+(slot>=0?profiles[w.level]+' · Se excluyen los platos de la semana.':db.length+' recetas de cuatro webs de cocina')+'</p><input type="search" id="query" placeholder="Buscar plato o ingrediente" oninput="filter=this.value;results()"><div id="found"></div>'}
function results(){
 let list=db.filter(r=>(slot<0||r.l<=w.level&&!w.ids.includes(r.id))&&simplify(r.n+' '+r.ing.join(' ')).includes(simplify(filter))).sort((a,b)=>a.n.localeCompare(b.n,'es'))
 $('found').innerHTML=list.map(r=>`<button class="item" onclick="openDish(${r.id})">${art(r,true)}<span>${esc(r.n)}<small>${meta(r)}</small></span>›</button>`).join('')||'No hay coincidencias.'
}
function dish(){
 let r=recipe(detail)
 return backBtn+`<h1>${esc(r.n)}</h1><p>${meta(r)} · ${w.people} comensales</p>
<button class="dark" onclick="link(recipe(detail).url)">Preparación en ${source(r)} ↗</button>
${slot<0?'':origin==1?'<button class="pill wide" onclick="replaceDish()">Usar este plato y reiniciar la lista</button>':'<button class="pill wide" onclick="choose(slot)">Cambiar plato</button>'}
<h3>Ingredientes ajustados</h3>${basket([r.id],w.people).map(x=>'<div class="item"><span>'+esc(x.s)+'</span><small>'+esc(x.q)+'</small></div>').join('')}
<details><summary>Original para ${r.p} · ${source(r)}</summary>${r.ing.map(x=>'<p>'+esc(x)+'</p>').join('')}</details><p class="hint">Cantidades aproximadas. Consulta el original para el agua, los ingredientes opcionales y las medidas sin especificar.</p>`
}
function tick(i){let s=rows()[i].s;w.done=w.done.includes(s)?w.done.filter(x=>x!=s):[...w.done,s];render(false)}
function shopping(){
 let a=rows(),p=pending(),cat=-1
 return `<h1>Tu compra</h1><div class="row"><b>${a.length-p.length} de ${a.length} productos</b><small>14 platos · ${w.people} pers.</small></div><div class="bar"><div style="width:${100*(1-p.length/a.length)}%"></div></div>
<button class="dark" onclick="go(5)" ${p.length?'':'disabled'}>Comprar en supermercado　→</button>
<div class="row"><button class="pill" ${p.length?'':'disabled'} onclick="copy()">Copiar</button><button class="pill" ${p.length?'':'disabled'} onclick="send('share')">Compartir</button><button onclick="w.done=[];render()">Reiniciar</button></div>
<p class="hint" style="margin-top:12px">Marca lo que ya tienes. Solo se envían los pendientes. Revisa las cantidades y redondea según el envase. «Al gusto» indica cantidad sin especificar.</p>
${a.map((x,i)=>{let title=cat===x.cat?'':'<h3>'+['Fruta y verdura','Carne y pescado','Refrigerados y huevos','Despensa y otros','Aceites y condimentos'][x.cat]+'</h3>';cat=x.cat;let done=w.done.includes(x.s);return title+`<button class="item ${done?'done':''}" onclick="tick(${i})"><b class="check">${done?'✓':''}</b><span>${esc(x.s)}</span><small>${esc(x.q)}</small></button>`}).join('')}`
}
const lines=()=>pending().map(x=>x.label).join('\n')
function copy(){window.Mesa?.copy(lines())}
function send(mode){let [name,pkg,url]=shops[shop];window.Mesa?.send(lines(),pkg,url,mode)}
function product(i){
 let term=rows()[i].s.split(/ o /)[0].trim()
 if(shop===0)link(shops[0][2]+'search-results?query='+encodeURIComponent(term))
 else window.Mesa?.send(term,shops[shop][1],shops[shop][2],'product')
}
function keyboardPanel(){
 const status=window.Mesa?.keyboardStatus()||0
 return `<h3 style="margin-top:0">Tu lista en el teclado</h3><p>${['Activa Mesa · Compra en los ajustes de Android. Después vuelve aquí para elegirlo. Es opcional.','Selecciona Mesa · Compra en el selector de Android.','Teclado listo. Abre la tienda y toca su buscador para ver los productos pendientes.'][status]}</p>
 <button class="pill wide" style="background:white" onclick="keyboardStep(${status})">${['Activar teclado','Elegir teclado','Abrir '+shops[shop][0]+' ↗'][status]}</button>
 <details><summary>Cómo usarlo</summary><p>Toca un producto para escribir su nombre en el buscador. Selecciona el formato y añádelo a la cesta. «Insertar lista» sirve para campos que acepten varias líneas.</p><p>Pulsa «Cambiar teclado» antes de iniciar sesión o pagar. Mesa no registra pulsaciones.</p></details>`
}
function refreshKeyboard(){if($('keyboardPanel'))$('keyboardPanel').innerHTML=keyboardPanel();if($('report'))$('report').textContent=window.Mesa?.report?.()||''}
window.addEventListener('focus',refreshKeyboard)
function keyboardStep(status){
 if(window.Mesa?.keyboardStatus()!==status){refreshKeyboard();return}
 if(status===2)send('open')
 else Mesa.keyboard(status===0)
}
function storePage(){
 let [name,pkg]=shops[shop],a=rows(),left=pending().length
 return backBtn+`<h1>Supermercado</h1><p>${left} productos pendientes</p>
<div class="chips">${shops.map(([s],i)=>'<button class="pill '+(i===shop?'chosen':'')+'" onclick="saved.shop=shop='+i+';render(false)">'+s+'</button>').join('')}</div>
<div class="box">
<h2>Cesta automática · Beta</h2>
<p>Abre primero la app de ${name}, elige tu zona y deja visible el buscador. Vuelve aquí para iniciar. Requiere Accesibilidad y controles compatibles.</p>
<button class="dark" onclick="Mesa.automatic(shops[shop][1])" ${left?'':'disabled'}>Buscar y añadir en ${name}</button>
<p>Un envase por ingrediente. Revisa coincidencias, cantidades y precios antes de pagar. No reinicies sin comprobar duplicados.</p>
<details><summary>Informe de la última sesión</summary><p id="report" style="white-space:pre-wrap;overflow-wrap:anywhere">${esc(window.Mesa?.report?.()||'')}</p></details></div>
<div class="box"><h2>Compra guiada</h2>
<p>Abre la web de ${name} con la lista encima. Elige tu zona y pulsa Buscar. Añade el formato que quieras y pulsa Siguiente. Lista permite saltar a otro ingrediente.</p>
<button class="dark" onclick="send('guided')" ${left?'':'disabled'}>Comprar con mi lista</button>
<p class="hint">La cesta y el acceso pueden ser distintos de los de la app. Si la tienda bloquea el navegador integrado, usa su app con el teclado de compra.</p>
${left?`<div class="row"><button class="pill" style="background:white" onclick="send('share')">Compartir lista</button><button class="pill" style="background:white" onclick="copy()">Copiar lista</button></div>`:'<b>Compra completada</b>'}
</div>
<button class="dark" onclick="send('open')">Abrir ${name} ↗</button>
<p class="hint">Abrir la tienda no añade productos al carrito. ${shop===7?'Lidl Plus puede limitarse a ofertas y compra presencial.':''}</p>
<div id="keyboardPanel" class="box">${keyboardPanel()}</div>
<h2>Comprar por producto</h2>
<p>${shop===0?'Pulsa Buscar para ver resultados en la tienda online de Mercadona.':'Pulsa Copiar y abrir. En la tienda, mantén pulsado el buscador y elige Pegar.'} Vuelve a Mesa y marca lo que hayas añadido.</p>
${a.map((x,i)=>{let done=w.done.includes(x.s);return `<div class="row"><button style="flex:1;min-width:0" class="item ${done?'done':''}" onclick="tick(${i})"><b class="check">${done?'✓':''}</b><span>${esc(x.s)}<br><small>${esc(x.q)}</small></span></button>${done?'':`<button class="pill" onclick="product(${i})">${shop===0?'Buscar ↗':'Copiar y abrir'}</button>`}</div>`}).join('')}
<button class="wide" onclick="link(shops[shop][2])">Abrir web oficial ↗</button>`}
function render(top=true){
 save()
 $('app').innerHTML=[home,library,shopping,dish,settings,storePage][view]()
 if(view===1){$('query').value=filter;results()}
 $('nav').innerHTML=['Semana','Recetas','Compra'].map((x,i)=>'<button class="'+(i===[0,1,2,origin,0,2][view]?'active':'')+'" onclick="go('+i+')">'+icon(i)+x+(i==2?' · '+pending().length:'')+'</button>').join('')
 if(top)scrollTo(0,0)
}
week()
