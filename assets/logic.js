const profiles=['Dieta','Sano','Equilibrado','Sin restricciones']
const plans=['LHPVLA PCLVAPH L','LHPALV PCLVAPH L','LHPAVC MLPHAVP L','MHPA VLCMPHAVPL'].map(x=>x.replaceAll(' ',''))
const shuffle=a=>a.map(x=>[Math.random(),x]).sort((a,b)=>a[0]-b[0]).map(x=>x[1])
const recipe=id=>db.find(x=>x.id===id)
const family=r=>r.n.toLowerCase().match(/merluza|pollo|bacalao|salmón|lentejas|garbanzos|alubias|pavo|tofu|tortilla|quinoa|berenjena|calabacín|arroz/)?.[0]||r.n
function generate(level,old=[]){
 let a=[],pattern=plans[level]
 let lunch=shuffle([...pattern].filter((_,i)=>!(i%2))),dinner=shuffle([...pattern].filter((_,i)=>i%2))
 for(let i=0;i<14;i++){
 let g=(i%2?dinner:lunch).pop()
 let score=r=>old.includes(r.id)*50+a.filter(x=>family(x)==family(r)).length*8+(a.at(-1)?.group===r.group)*3+a.filter(x=>x.n.split(' ')[0]===r.n.split(' ')[0]).length*2
 let pool=shuffle(db.filter(r=>r.group==g&&r.l<=level&&!a.includes(r)))
 if(!pool.length)pool=shuffle(db.filter(r=>r.l<=level&&!a.includes(r)))
 a.push(pool.sort((x,y)=>score(x)-score(y))[0])
 }
 return a.map(x=>x.id)
}
const simplify=s=>s.toLowerCase().normalize('NFD').replace(/[\u0300-\u036f]/g,'')
function ingredient(line,scale){
 let s=line.toLowerCase().replace(/½/g,' 1/2').replace(/¼/g,' 1/4').replace(/¾/g,' 3/4').trim().replace(/^medio |^media /,'1/2 ').replace(/^un |^una /,'1 ').replace(/(\d),(\d)/g,'$1.$2').replace(/\s+/g,' ')
 s=s.replace(/–/g,'-').replace(/^(?:opcional|para un toque diferente):?\s*/,'').replace(/^un chorrito de /,'').replace(/^(\d+) y media /,'$1.5 ').replace(/^un poco de /,'').replace(/^1 poco de /,'').replace(/^1 chorrito de /,'')
 let m=s.match(/^(\d+ \d+\/\d+|\d+\/\d+|\d+(?:\.\d+)?)(?:\s*(?:-|a|o)\s*(\d+))?\s*(kilogramos?|kg|gramos?|grs?|g|ml|litros?|l|count|dientes?|cucharaditas?|cucharadas?|latas?|pizcas?|ramitas?|vasos?|tazas?|hojas?|rebanadas?|lonchas?|unidades?|manojos?|ramilletes?)?\.?(?=\s|$)/)
 let value=0,u=''
 if(m){
 let a=m[2]||m[1]
 value=a.split(' ').reduce((v,z)=>{let [x,y]=z.split('/');return v+Number(x)/(Number(y)||1)},0)*scale
 u=m[3]||'ud'
 s=s.slice(m[0].length).trim().replace(/^(?:soperas? |de postre )?(?:colmad[oa]s? |rasas? )?(?:de |del )?/,'')
 if(/^(count|unidad)/.test(u))u='ud'
 if(/^k/.test(u)){u='g';value*=1000}
 if(/^g/.test(u))u='g'
 if(/^(l|litros?)$/.test(u)){u='ml';value*=1000}
 if(/^cuchara/.test(u))u=u.startsWith('cucharadit')?'cdta':'cda'
 else u=u.replace(/s$/,'')
 }
 s=s.replace(/\s*\(.*?\)/g,'').split(/,| o bien /)[0].replace(/^unas? (?:hojas |ramitas )?de |^un poco de |^al gusto de /,'').replace(/ (?:al gusto|recién molida|molida|medianos?|medianas?|grandes?|pequeñas?|pequeños?|picad[ao]s?|en trozos|pelad[ao]s?|escurridos?)$/g,'').trim()
 s=s.replace(/^de |^la parte blanca del /,'').replace(/ para la crema y .+| con su piel .+| en remojo desde .+| de tamaño medio| de tamaño mediano| de tamaño grande| tiernas?$| frescos?$/,'').replace(/^(tomate frito|salsa de tomate) casero$/,'$1').trim()
 if(!s)s=line.toLowerCase()
 if(/^(aceite de oliva virgen extra|aove)$/.test(s))s='aceite de oliva virgen extra'
 if(/^(huevos|cebollas|zanahorias|patatas|calabacines|tomates|limones|ajos|pimientos|puerros|aguacates|pepinos|manzanas|berenjenas|limas|cebolletas|boniatos)$/.test(s))s=s.replace(/nes$/,'n').replace(/s$/,'').replace(/^limon$/,'limón').replace('calabacine','calabacín')
 if(s==='calabacin')s='calabacín'
 if(s==='pimientos rojos'||s==='pimientos verdes')s=s.replace('os ','o ').slice(0,-1)
 if(s==='pimienta negra molida'||s==='pimienta negra recién molida')s='pimienta negra'
 if(s==='ajos')s='ajo'
 return {s,u,value}
}
function category(s){
 return /^(sal\b|pimienta|aceite|vinagre|orégano|pimentón|comino|curry|laurel|azúcar|mostaza|tomillo|especias|nuez moscada|salsa de soja)/.test(s)?4:
 /pollo|pavo|pescado|salmón|bacalao|atún|merluza|dorada|cerdo|ternera|langostino|carne|jamón|gamba|almeja|chorizo|bonito|anchoa|marisco|mejill|lubina|lenguado/.test(s)&&!s.startsWith('caldo')?1:
 /queso|yogur|nata|huevo|leche|mantequilla|mozzarella|tofu/.test(s)?2:
 /tomate|ajo|pimiento|ceboll|espinaca|patata|calab|aguacate|perejil|brócoli|lechuga|zanahoria|puerro|fruta|lima|limón|naranja|setas|champiñ|canónigo|rúcula|berenjena|pepino|manzana|espárrago|coliflor|apio|albahaca|cilantro|judía verde|papa|guisante|mango|melón|jengibre/.test(s)?0:3
}
function basket(ids,count){
 let map=new Map()
 for(let id of ids){
 let r=recipe(id)
 for(let line of r.ing){
 for(let piece of /^sal y pimienta.*$/i.test(line)?['Sal','Pimienta']: [line]){
 let {s,u,value}=ingredient(piece,count/r.p)
 if(/^agua\b|^y media de agua$|^para un toque diferente$/.test(s))continue
 if(!map.has(s))map.set(s,{s,cat:category(s),units:{},from:new Set})
 let row=map.get(s);row.from.add(id)
 row.units[u]=(row.units[u]||0)+value
 }
 }
 }
 return [...map.values()].sort((a,b)=>a.cat-b.cat||a.s.localeCompare(b.s,'es')).map(row=>{
 row.q=Object.entries(row.units).map(([u,v])=>v?String(Math.max(.01,Math.round(v*100)/100)).replace('.',',')+' '+u:'al gusto').join(' + ')
 row.label=row.s[0].toUpperCase()+row.s.slice(1)+' · '+row.q
 return row})
}
