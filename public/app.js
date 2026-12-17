const MODELS=[
 {id:"core",name:"Orbit Core",role:"Asistente equilibrado",desc:"Para conversar, resolver dudas y organizar ideas.",icon:"✧",tone:"balanced"},
 {id:"nova",name:"Orbit Nova",role:"Creatividad e ideas",desc:"Pensado para historias, conceptos y lluvia de ideas.",icon:"✦",tone:"creative"},
 {id:"logic",name:"Orbit Logic",role:"Razonamiento y estudio",desc:"Explicaciones ordenadas y resolución paso a paso.",icon:"⌘",tone:"logic"},
 {id:"code",name:"Orbit Code",role:"Programación",desc:"Ayuda conceptual para aprender y revisar código.",icon:"⌁",tone:"code"},
 {id:"vision",name:"Orbit Vision",role:"Análisis visual (próximamente)",desc:"Espacio reservado para futuras funciones visuales.",icon:"◉",tone:"vision"}
];
const $=s=>document.querySelector(s);const $$=s=>[...document.querySelectorAll(s)];
let selected="core",chats=JSON.parse(localStorage.getItem("orbit_chats")||"[]"),activeChat=null,memories=JSON.parse(localStorage.getItem("orbit_memories")||"[]");
const save=()=>localStorage.setItem("orbit_chats",JSON.stringify(chats));
function toast(t){const el=$("#toast");el.textContent=t;el.classList.add("show");setTimeout(()=>el.classList.remove("show"),2300)}
function currentModel(){return MODELS.find(m=>m.id===selected)||MODELS[0]}
function renderModelChoices(){const pop=$("#modelPopover");pop.innerHTML=MODELS.map(m=>`<button class="model-option" data-model="${m.id}">${m.icon} &nbsp;${m.name}<small>${m.role}</small></button>`).join("");$("#modelGrid").innerHTML=MODELS.map(m=>`<article class="model-card"><div class="model-card-top"><div class="model-icon">${m.icon}</div><div><h3>${m.name}</h3><p style="margin:4px 0 0">${m.role}</p></div><span class="tag">${m.id==="vision"?"PRÓXIMAMENTE":"CONCEPTO"}</span></div><p>${m.desc}</p><button class="outline-btn" data-use-model="${m.id}">Usar modelo</button></article>`).join("");}
function chooseModel(id){selected=id;$("#selectedModel").textContent=currentModel().name;$("#modelPopover").classList.add("hidden");}
function showView(name){$$(".view").forEach(v=>v.classList.remove("active-view"));$("#"+name+"View").classList.add("active-view");$$(".nav-item").forEach(b=>b.classList.toggle("active",b.dataset.view===name));$("#viewName").textContent={chat:"Chat",models:"Modelos IA",memory:"Memoria",system:"Sistema y RAM",library:"Biblioteca",images:"Imágenes",projects:"Proyectos",plugins:"Complementos MCP"}[name];$("#sidebar").classList.remove("open");if(name==="memory")renderMemories();if(name==="system")updateResources();if(name==="library")renderLibrary();if(name==="images")orbitRenderImages();if(name==="projects")orbitRenderProjects();if(name==="plugins")orbitRenderMcp();}
function renderRecent(){$("#recentChats").innerHTML=chats.slice().reverse().slice(0,8).map(c=>`<button class="recent-chat" data-chat="${c.id}">${escapeHtml(c.title)}</button>`).join("");}
function escapeHtml(s){return String(s).replace(/[&<>"']/g,c=>({"&":"&amp;","<":"&lt;",">":"&gt;",'"':"&quot;","'":"&#39;"}[c]));}
function startChat(){activeChat={id:Date.now(),title:"Nuevo chat",model:selected,messages:[]};chats.push(activeChat);save();$("#messages").innerHTML="";$("#welcome").classList.remove("hidden");renderRecent();showView("chat");}
function loadChat(id){activeChat=chats.find(c=>c.id===id);if(!activeChat)return;selected=activeChat.model||"core";chooseModel(selected);$("#messages").innerHTML="";$("#welcome").classList.toggle("hidden",activeChat.messages.length>0);activeChat.messages.forEach(m=>addMessage(m.text,m.role,false));showView("chat");}
function addMessage(text,role,persist=true){$("#welcome").classList.add("hidden");const wrap=document.createElement("div");wrap.className="message "+role;const av=document.createElement("div");av.className="msg-avatar";av.textContent=role==="user"?"T":"✧";const bubble=document.createElement("div");bubble.className="bubble";bubble.textContent=text;wrap.append(av,bubble);$("#messages").append(wrap);$("#chatArea").scrollTop=$("#chatArea").scrollHeight;if(persist&&activeChat){activeChat.messages.push({text,role});if(role==="user"&&activeChat.messages.filter(x=>x.role==="user").length===1)activeChat.title=text.slice(0,34);activeChat.model=selected;save();renderRecent();}}
function demoReply(prompt,model){const p=prompt.toLowerCase();if(model.id==="vision")return "Orbit Vision todavía está en preparación. En esta versión puedes explorar su espacio, pero aún no analiza imágenes.";if(model.tone==="creative")return "¡Vamos a explorar esa idea!\n\n1. Define el objetivo principal.\n2. Dale una identidad que la haga memorable.\n3. Construye una primera versión sencilla.\n4. Pruébala y mejora lo que haga falta.\n\nPuedo ayudarte a desarrollar cada parte. (Respuesta de demostración)";if(model.tone==="code")return "Podemos abordarlo como un proyecto de programación. Primero definimos qué debe hacer, después elegimos la tecnología y finalmente dividimos el trabajo en componentes pequeños.\n\nNota: este modelo es una simulación local; todavía no ejecuta ni genera código mediante un motor de IA.";if(model.tone==="logic")return "Vamos paso a paso:\n\n1. Identifiquemos exactamente qué queremos resolver.\n2. Separemos los datos importantes.\n3. Revisemos las posibles soluciones.\n4. Comprobemos el resultado.\n\nEsta es una respuesta de demostración, no una inferencia de un modelo real.";if(p.includes("hola")||p.includes("buenas"))return "¡Hola! Soy Orbit Core, uno de los modelos conceptuales de Orbit AI. ¿Qué te gustaría crear o aprender hoy?\n\n(Respuesta de demostración: conecta un proveedor de IA para obtener respuestas reales.)";return "Entendido. Puedo ayudarte a convertirlo en un plan claro.\n\n• Objetivo: definir qué resultado buscas.\n• Primer paso: preparar una versión pequeña que podamos probar.\n• Siguiente paso: mejorarla con tus comentarios.\n\nSoy un modelo de demostración local. Para respuestas reales tendremos que conectar un servicio de IA."; }
function send(){const input=$("#promptInput"),text=input.value.trim();if(!text)return;if(!activeChat)startChat();addMessage(text,"user");input.value="";input.style.height="auto";const model=currentModel();const wait=document.createElement("div");wait.className="message";wait.id="thinking";wait.innerHTML='<div class="msg-avatar">✧</div><div class="bubble">Preparando respuesta…</div>';$("#messages").append(wait);window.orbitReplyTimer=setTimeout(()=>{wait.remove();addMessage(demoReply(text,model),"assistant");},550);}
function renderMemories(){$("#memoryList").innerHTML=memories.map((m,i)=>`<div class="memory-item"><span>▤ &nbsp;${escapeHtml(m)}</span><button data-remove-memory="${i}" aria-label="Eliminar recuerdo">Eliminar</button></div>`).join("");$("#memoryEmpty").classList.toggle("hidden",memories.length>0);}
function updateResources(){let usage=0;try{usage=new Blob(Object.values(localStorage)).size;}catch{}const kb=usage/1024;$("#storageValue").textContent=kb<1024?kb.toFixed(1)+" KB":(kb/1024).toFixed(2)+" MB";$("#storageDetail").textContent=kb.toFixed(1)+" KB utilizados (estimación)";$("#storageBar").style.width=Math.min(100,kb/50)+"%";if(performance.memory){const used=performance.memory.usedJSHeapSize/1048576,limit=performance.memory.jsHeapSizeLimit/1048576;$("#heapValue").textContent=used.toFixed(1)+" MB";$("#heapDetail").textContent=used.toFixed(1)+" MB usados de "+limit.toFixed(0)+" MB reportados";$("#heapBar").style.width=Math.min(100,used/limit*100)+"%";}else{$("#heapValue").textContent="No disponible";$("#heapDetail").textContent="Este navegador no expone el heap JS";$("#heapBar").style.width="0%";}}
$("#sendBtn").addEventListener("click",send);$("#promptInput").addEventListener("keydown",e=>{if(e.key==="Enter"&&!e.shiftKey){e.preventDefault();send();}});$("#promptInput").addEventListener("input",e=>{e.target.style.height="auto";e.target.style.height=Math.min(e.target.scrollHeight,150)+"px";});$("#modelChip").onclick=()=>$("#modelPopover").classList.toggle("hidden");$("#modelPopover").onclick=e=>{const b=e.target.closest("[data-model]");if(b)chooseModel(b.dataset.model);};$("#modelGrid").onclick=e=>{const b=e.target.closest("[data-use-model]");if(b){chooseModel(b.dataset.useModel);showView("chat");toast(currentModel().name+" seleccionado");}};$("#newChat").onclick=startChat;$("#recentChats").onclick=e=>{const b=e.target.closest("[data-chat]");if(b)loadChat(Number(b.dataset.chat));};$$(".nav-item").forEach(b=>b.onclick=()=>showView(b.dataset.view));$("#menuToggle").onclick=()=>$("#sidebar").classList.add("open");$("#closeSidebar").onclick=()=>$("#sidebar").classList.remove("open");$("#settingsBtn").onclick=()=>toast("Ajustes adicionales: próximamente");$("#themeBtn").onclick=()=>toast("Tema oscuro activo");$("#addMemory").onclick=()=>{const value=prompt("¿Qué quieres que Orbit recuerde en este dispositivo?");if(value&&value.trim()){memories.push(value.trim());localStorage.setItem("orbit_memories",JSON.stringify(memories));renderMemories();toast("Recuerdo guardado");}};$("#memoryList").onclick=e=>{const b=e.target.closest("[data-remove-memory]");if(!b)return;memories.splice(Number(b.dataset.removeMemory),1);localStorage.setItem("orbit_memories",JSON.stringify(memories));renderMemories();};$("#chatArea").onclick=e=>{const b=e.target.closest("[data-prompt]");if(b){$("#promptInput").value=b.dataset.prompt;send();}};$$(".suggestion").forEach(b=>b.onclick=()=>{$("#promptInput").value=b.dataset.prompt;send();});
renderModelChoices();renderRecent();setInterval(()=>{if($("#systemView").classList.contains("active-view"))updateResources();},3000);window.addEventListener("load",()=>setTimeout(()=>{$("#splash").classList.add("done");$("#app").classList.add("ready");},850));

/* Orbit AI 1.1.0 — barra de estado, acciones de respuesta y actualizador */

function orbitReadText(text){
 if(orbitIsAndroid&&window.OrbitEngine?.speak){window.OrbitEngine.speak(text);return;}
 if("speechSynthesis"in window){speechSynthesis.cancel();const utterance=new SpeechSynthesisUtterance(text);utterance.lang=navigator.language||"es";speechSynthesis.speak(utterance);}
 else toast("La lectura en voz alta no está disponible en este navegador.");
}
if(!orbitIsAndroid&&$("#micBtn")){
 $("#micBtn").addEventListener("click",()=>{
  const Speech=window.SpeechRecognition||window.webkitSpeechRecognition;
  if(!Speech){toast("El dictado no está disponible en este navegador.");return;}
  const recognition=new Speech();recognition.lang=navigator.language||"es";recognition.interimResults=false;
  recognition.onstart=()=>$("#micBtn").classList.add("listening");
  recognition.onend=()=>$("#micBtn").classList.remove("listening");
  recognition.onerror=()=>toast("No se pudo reconocer la voz.");
  recognition.onresult=event=>{$("#promptInput").value=($("#promptInput").value+" "+event.results[0][0].transcript).trim();$("#promptInput").dispatchEvent(new Event("input"));};
  recognition.start();
 });
}

const APP_VERSION="1.1.0";
const ORBIT_VERSION_URL="https://raw.githubusercontent.com/Reiner955dev/NOVA-AI/release/v1.0.0/public/version.json";
const ORBIT_RELEASE_URL="https://github.com/Reiner955dev/NOVA-AI/releases/download/v1.1.0/Orbit-AI-v1.1.0.apk";
const orbitIsAndroid=!!(window.OrbitEngine&&typeof window.OrbitEngine.openWebsite==="function");
function orbitSetBusy(value){
 window.orbitBusy=!!value;
 const button=$("#sendBtn");if(!button)return;
 button.innerHTML=value
  ?'<svg viewBox="0 0 24 24" aria-hidden="true"><rect x="7" y="7" width="10" height="10" rx="1.5"/></svg>'
  :'<svg viewBox="0 0 24 24" aria-hidden="true"><path d="M12 19V5M5 12l7-7 7 7"/></svg>';
 button.setAttribute("aria-label",value?"Detener":"Enviar");
 button.title=value?"Detener respuesta":"Enviar";
 button.disabled=!value&&!$("#promptInput").value.trim();
}
function orbitUpdateSendState(){if(!window.orbitBusy)orbitSetBusy(false);}
$("#promptInput")?.addEventListener("input",orbitUpdateSendState);
const orbitBaseSend=send;
send=function(){
 if(window.orbitBusy){
  if(window.orbitReplyTimer)clearTimeout(window.orbitReplyTimer);
  $("#thinking")?.remove();
  orbitSetBusy(false);
  toast("Respuesta detenida.");
  return;
 }
 if(!$("#promptInput").value.trim())return;
 orbitBaseSend();
 if($("#thinking"))orbitSetBusy(true);
};
$("#sendBtn")?.addEventListener("click",()=>{if(window.orbitBusy)send();});
$("#sendBtn")?.addEventListener("click",event=>{if(window.orbitBusy){event.stopImmediatePropagation();send();}},true);
if($("#messages")){
 new MutationObserver(()=>{
  if($("#thinking")&&!window.orbitBusy)orbitSetBusy(true);
  else if(window.orbitBusy&&!$("#thinking"))orbitSetBusy(false);
 }).observe($("#messages"),{childList:true});
}
const orbitBaseAddMessage=addMessage;
addMessage=function(message,role,persist=true){
 orbitBaseAddMessage(message,role,persist);
 if(role!=="assistant")return;
 const wrap=$("#messages")?.lastElementChild;if(!wrap)return;
 wrap.querySelector(".read-aloud")?.remove();
 if(wrap.querySelector(".message-actions"))return;
 const actions=document.createElement("div");actions.className="message-actions";
 actions.innerHTML='<button class="message-action" data-action="copy" aria-label="Copiar respuesta" title="Copiar"><svg viewBox="0 0 24 24"><rect x="8" y="8" width="12" height="12" rx="2"/><path d="M16 8V5a2 2 0 0 0-2-2H5a2 2 0 0 0-2 2v9a2 2 0 0 0 2 2h3"/></svg></button><button class="message-action" data-action="speak" aria-label="Leer en voz alta" title="Leer en voz alta"><svg viewBox="0 0 24 24"><path d="M4 10v4h4l5 4V6l-5 4H4Zm13-1a5 5 0 0 1 0 6m2-9a9 9 0 0 1 0 12"/></svg></button><button class="message-action" data-action="regenerate" aria-label="Regenerar respuesta" title="Regenerar"><svg viewBox="0 0 24 24"><path d="M20 7v5h-5M4 17v-5h5"/><path d="M5.5 9A7 7 0 0 1 18 6l2 6M4 12l2 6a7 7 0 0 0 12.5-3"/></svg></button><button class="message-action" data-action="like" aria-label="Me gusta" aria-pressed="false" title="Me gusta"><svg viewBox="0 0 24 24"><path d="M7 10v11H4a2 2 0 0 1-2-2v-7a2 2 0 0 1 2-2h3Zm0 0 5-8c2 0 3 1 3 3l-1 5h5a2 2 0 0 1 2 2l-2 7a2 2 0 0 1-2 2H7"/></svg></button>';
 wrap.append(actions);
};
$("#messages")?.addEventListener("click",async event=>{
 const button=event.target.closest("[data-action]");if(!button)return;
 const wrap=button.closest(".message"),text=wrap?.querySelector(".bubble")?.childNodes[0]?.textContent?.trim()||"";
 const action=button.dataset.action;
 if(action==="copy"){
  try{await navigator.clipboard.writeText(text);toast("Respuesta copiada.");}
  catch{const area=document.createElement("textarea");area.value=text;document.body.append(area);area.select();document.execCommand("copy");area.remove();toast("Respuesta copiada.");}
 }else if(action==="speak"){
  if(button.dataset.reading==="true"){
   if(window.OrbitEngine?.stopSpeaking)window.OrbitEngine.stopSpeaking();
   if("speechSynthesis"in window)speechSynthesis.cancel();
   button.dataset.reading="false";button.innerHTML='<svg viewBox="0 0 24 24"><path d="M4 10v4h4l5 4V6l-5 4H4Zm13-1a5 5 0 0 1 0 6m2-9a9 9 0 0 1 0 12"/></svg>';
  }else{
   button.dataset.reading="true";button.innerHTML='<svg viewBox="0 0 24 24"><rect x="7" y="7" width="10" height="10" rx="1.5"/></svg>';
   orbitReadText(text);
   if("speechSynthesis"in window)speechSynthesis.onend=()=>{button.dataset.reading="false";};
   setTimeout(()=>{button.dataset.reading="false";button.innerHTML='<svg viewBox="0 0 24 24"><path d="M4 10v4h4l5 4V6l-5 4H4Zm13-1a5 5 0 0 1 0 6m2-9a9 9 0 0 1 0 12"/></svg>';},30000);
  }
 }else if(action==="regenerate"){
  const last=[...document.querySelectorAll(".message.user .bubble")].pop();
  if(last){$("#promptInput").value=last.textContent;orbitUpdateSendState();send();}
 }else if(action==="like"){
  const liked=button.getAttribute("aria-pressed")!=="true";button.setAttribute("aria-pressed",String(liked));toast(liked?"Gracias por tu valoración.":"Valoración retirada.");
 }
});
function orbitStatusRefresh(){
 const now=new Date();
 const time=$("#statusTime"),country=$("#statusCountry");
 if(time)time.textContent=new Intl.DateTimeFormat(undefined,{hour:"2-digit",minute:"2-digit"}).format(now);
 if(country){
  const locale=(navigator.language||"es").split("-")[1]||"";
  const zone=Intl.DateTimeFormat().resolvedOptions().timeZone||"";
  const zones={"America/Managua":"Nicaragua","America/Costa_Rica":"Costa Rica","America/Mexico_City":"México","America/Guatemala":"Guatemala","America/Tegucigalpa":"Honduras","America/El_Salvador":"El Salvador"};
  country.textContent=zones[zone]||locale||zone.split("/").pop()?.replace(/_/g," ")||"Local";
 }
 const network=$("#networkState");
 if(network)network.textContent=navigator.onLine?(navigator.connection?.effectiveType||"Conectado"):"Sin red";
}
orbitStatusRefresh();setInterval(orbitStatusRefresh,15000);
window.addEventListener("online",orbitStatusRefresh);window.addEventListener("offline",orbitStatusRefresh);
if(navigator.getBattery){
 navigator.getBattery().then(battery=>{
  const draw=()=>{$("#batteryState").textContent=Math.round(battery.level*100)+"%";};
  draw();battery.addEventListener("levelchange",draw);battery.addEventListener("chargingchange",draw);
 }).catch(()=>{if($("#batteryState"))$("#batteryState").textContent="--";});
}else if($("#batteryState"))$("#batteryState").textContent="N/D";
$("#statusBell")?.addEventListener("click",()=>$("#notificationPopover")?.classList.toggle("hidden"));
document.addEventListener("click",event=>{
 if(!event.target.closest("#statusBell")&&!event.target.closest("#notificationPopover"))$("#notificationPopover")?.classList.add("hidden");
});
function orbitCompareVersion(a,b){
 const x=String(a).split(".").map(v=>parseInt(v,10)||0),y=String(b).split(".").map(v=>parseInt(v,10)||0);
 for(let i=0;i<Math.max(x.length,y.length);i++){const d=(x[i]||0)-(y[i]||0);if(d)return d;}return 0;
}
function orbitHideUpdate(){ $("#updateBanner")?.classList.add("hidden");}
async function orbitClearWebCaches(){
 try{if("caches"in window){const keys=await caches.keys();await Promise.all(keys.map(key=>caches.delete(key)));}}catch{}
 try{if("serviceWorker"in navigator){const regs=await navigator.serviceWorker.getRegistrations();await Promise.all(regs.map(reg=>reg.unregister()));}}catch{}
}
async function orbitCheckUpdate(){
 try{
  const response=await fetch(ORBIT_VERSION_URL+"?t="+Date.now(),{cache:"no-store",headers:{"Cache-Control":"no-cache"}});
  if(!response.ok)return;
  const remote=await response.json(),version=String(remote.version||"");
  if(!/^\d+\.\d+\.\d+$/.test(version)||orbitCompareVersion(version,APP_VERSION)<=0){localStorage.removeItem("orbit_update_retry");localStorage.removeItem("orbit_update_applied");orbitHideUpdate();return;}
  const snooze=Number(localStorage.getItem("orbit_update_snooze_until")||0);
  if(!remote.force&&Date.now()<snooze)return;
  const applied=localStorage.getItem("orbit_update_applied");
  if(applied===version){
   const retries=Number(localStorage.getItem("orbit_update_retry")||0);
   if(retries>=2)return;
   localStorage.setItem("orbit_update_retry",String(retries+1));
   await orbitClearWebCaches();
   setTimeout(()=>location.replace(location.pathname+"?orbit_refresh="+Date.now()+location.hash),250);
   return;
  }
  $("#updateTitle").textContent="Nueva versión disponible · "+version;
  $("#updateNotes").textContent=(Array.isArray(remote.notes)?remote.notes:[]).join(" · ");
  $("#updateBanner")?.classList.remove("hidden");
  $("#updateLater").onclick=()=>{if(!remote.force)localStorage.setItem("orbit_update_snooze_until",String(Date.now()+86400000));orbitHideUpdate();};
  $("#updateNow").onclick=async()=>{
   if(orbitIsAndroid){window.OrbitEngine.openWebsite("https://github.com/Reiner955dev/NOVA-AI/releases/download/v"+version+"/Orbit-AI-v"+version+".apk");return;}
   localStorage.setItem("orbit_update_applied",version);
   localStorage.setItem("orbit_update_retry","0");
   await orbitClearWebCaches();
   location.replace(location.pathname+"?orbit_refresh="+Date.now()+location.hash);
  };
 }catch{/* Sin conexión o fallo remoto: no interrumpir al usuario. */}
}
orbitCheckUpdate();
document.addEventListener("visibilitychange",()=>{if(!document.hidden)orbitCheckUpdate();});
window.addEventListener("online",orbitCheckUpdate);
setInterval(orbitCheckUpdate,30*60*1000);
orbitUpdateSendState();

/* Orbit AI — Imágenes, proyectos y servidores MCP (almacenamiento local). */
function orbitReadList(key){try{const value=JSON.parse(localStorage.getItem(key)||"[]");return Array.isArray(value)?value:[];}catch{return [];}}
let orbitImages=orbitReadList("orbit_images_v1");
let orbitProjects=orbitReadList("orbit_projects_v1");
let orbitMcpServers=orbitReadList("orbit_mcp_servers_v1");
function orbitPersist(key,value){try{localStorage.setItem(key,JSON.stringify(value));return true;}catch(e){toast("No hay espacio suficiente en el almacenamiento del dispositivo.");return false;}}
function orbitSafeWebUrl(raw){try{const u=new URL(String(raw||"").trim());return ["http:","https:"].includes(u.protocol)&&!u.username&&!u.password?u.href:null;}catch{return null;}}
function orbitRenderImages(){
 const grid=$("#orbitImageGrid"),empty=$("#orbitImagesEmpty");if(!grid)return;
 grid.innerHTML=orbitImages.map((item,i)=>'<article class="orbit-image-card"><img loading="lazy" src="'+escapeHtml(item.url)+'" alt="'+escapeHtml(item.title||"Imagen guardada")+'" onerror="this.closest(\'.orbit-image-card\').classList.add(\'image-error\')"><div class="orbit-image-meta"><b>'+escapeHtml(item.title||"Imagen")+'</b><button type="button" data-remove-orbit-image="'+i+'">Eliminar</button></div><small class="image-error-label">No se pudo cargar esta imagen.</small></article>').join("");
 empty?.classList.toggle("hidden",orbitImages.length>0);
}
function orbitRenderProjects(){
 const list=$("#orbitProjectsList"),empty=$("#orbitProjectsEmpty");if(!list)return;
 list.innerHTML=orbitProjects.map((item,i)=>'<article class="orbit-project-card"><div class="orbit-project-icon">▣</div><h3>'+escapeHtml(item.name)+'</h3><p>'+escapeHtml(item.description||"Sin descripción")+'</p><small>Creado: '+escapeHtml(item.created||"")+'</small><button type="button" data-remove-orbit-project="'+i+'">Eliminar proyecto</button></article>').join("");
 empty?.classList.toggle("hidden",orbitProjects.length>0);
}
function orbitRenderMcp(){
 const list=$("#orbitMcpList"),empty=$("#orbitMcpEmpty");if(!list)return;
 list.innerHTML=orbitMcpServers.map((item,i)=>'<div class="memory-item orbit-mcp-item"><span><b>⌘ '+escapeHtml(item.name)+'</b><br><small>'+escapeHtml(item.url)+'</small><br><small class="mcp-pending">Guardado · conexión pendiente de integración</small></span><button type="button" data-remove-orbit-mcp="'+i+'">Eliminar</button></div>').join("");
 empty?.classList.toggle("hidden",orbitMcpServers.length>0);
}
function orbitAddImage(){
 const url=orbitSafeWebUrl(prompt("Pega el enlace directo de la imagen (https:// o http://):"));if(!url){toast("Introduce un enlace de imagen válido.");return;}
 const title=(prompt("Nombre para esta imagen:")||"Imagen guardada").trim().slice(0,80);
 orbitImages.unshift({url,title:title||"Imagen guardada",created:new Date().toLocaleDateString()});
 if(orbitPersist("orbit_images_v1",orbitImages)){orbitRenderImages();toast("Imagen añadida a tu colección.");}
}
function orbitAddProject(){
 const name=(prompt("Nombre del proyecto:")||"").trim();if(!name)return;
 const description=(prompt("Descripción u objetivo del proyecto:")||"").trim().slice(0,1200);
 orbitProjects.unshift({name:name.slice(0,80),description,created:new Date().toLocaleDateString()});
 if(orbitPersist("orbit_projects_v1",orbitProjects)){orbitRenderProjects();toast("Proyecto creado.");}
}
function orbitAddMcp(){
 const name=(prompt("Nombre del servidor MCP:")||"").trim();if(!name)return;
 const url=orbitSafeWebUrl(prompt("URL HTTPS/HTTP del servidor MCP:"));
 if(!url){toast("La dirección del servidor no es válida.");return;}
 if(orbitMcpServers.some(x=>x.url===url)){toast("Ese servidor ya está guardado.");return;}
 orbitMcpServers.unshift({name:name.slice(0,80),url,created:new Date().toISOString()});
 if(orbitPersist("orbit_mcp_servers_v1",orbitMcpServers)){orbitRenderMcp();toast("Servidor MCP guardado. Aún no está conectado.");}
}
$("#addOrbitImage")?.addEventListener("click",orbitAddImage);
$("#addOrbitProject")?.addEventListener("click",orbitAddProject);
$("#addOrbitMcp")?.addEventListener("click",orbitAddMcp);
$("#orbitImageGrid")?.addEventListener("click",e=>{const b=e.target.closest("[data-remove-orbit-image]");if(!b)return;orbitImages.splice(Number(b.dataset.removeOrbitImage),1);if(orbitPersist("orbit_images_v1",orbitImages))orbitRenderImages();});
$("#orbitProjectsList")?.addEventListener("click",e=>{const b=e.target.closest("[data-remove-orbit-project]");if(!b)return;orbitProjects.splice(Number(b.dataset.removeOrbitProject),1);if(orbitPersist("orbit_projects_v1",orbitProjects))orbitRenderProjects();});
$("#orbitMcpList")?.addEventListener("click",e=>{const b=e.target.closest("[data-remove-orbit-mcp]");if(!b)return;orbitMcpServers.splice(Number(b.dataset.removeOrbitMcp),1);if(orbitPersist("orbit_mcp_servers_v1",orbitMcpServers))orbitRenderMcp();});
orbitRenderImages();orbitRenderProjects();orbitRenderMcp();

/* Biblioteca de notas de Orbit AI para la versión web. */
let orbitLibrary=orbitReadList("orbit_library");
function renderLibrary(){
 const list=$("#libraryList"),empty=$("#libraryEmpty");if(!list)return;
 list.innerHTML=orbitLibrary.map((item,i)=>'<div class="memory-item"><span><b>'+escapeHtml(item.title)+'</b><br><small>'+escapeHtml(item.text.slice(0,180))+'</small></span><button type="button" data-remove-orbit-note="'+i+'">Eliminar</button></div>').join("");
 empty?.classList.toggle("hidden",orbitLibrary.length>0);
}
$("#addLibraryItem")?.addEventListener("click",()=>{
 const title=(prompt("Título de la nota:")||"").trim();if(!title)return;
 const body=(prompt("Texto que quieres guardar:")||"").trim();if(!body)return;
 orbitLibrary.unshift({title:title.slice(0,80),text:body.slice(0,6000)});
 if(orbitPersist("orbit_library",orbitLibrary)){renderLibrary();toast("Nota guardada en tu biblioteca.");}
});
$("#libraryList")?.addEventListener("click",e=>{
 const b=e.target.closest("[data-remove-orbit-note]");if(!b)return;
 orbitLibrary.splice(Number(b.dataset.removeOrbitNote),1);
 if(orbitPersist("orbit_library",orbitLibrary))renderLibrary();
});
renderLibrary();
