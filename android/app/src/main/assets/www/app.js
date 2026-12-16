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
function renderModelChoices(){const pop=$("#modelPopover");pop.innerHTML=MODELS.map(m=>`<button class="model-option" data-model="${m.id}">${m.icon} &nbsp;${m.name}<small>${m.role}</small></button>`).join("");}
function chooseModel(id){selected=id;$("#selectedModel").textContent=currentModel().name;$("#modelPopover").classList.add("hidden");}
function showView(name){$$(".view").forEach(v=>v.classList.remove("active-view"));$("#"+name+"View").classList.add("active-view");$$(".nav-item").forEach(b=>b.classList.toggle("active",b.dataset.view===name));$("#viewName").textContent={chat:"Chat",models:"Modelos IA",memory:"Memoria",system:"Sistema y RAM"}[name];$("#sidebar").classList.remove("open");if(name==="memory")renderMemories();if(name==="system")updateResources();}
function renderRecent(){$("#recentChats").innerHTML=chats.slice().reverse().slice(0,8).map(c=>`<button class="recent-chat" data-chat="${c.id}">${escapeHtml(c.title)}</button>`).join("");}
function escapeHtml(s){return String(s).replace(/[&<>"']/g,c=>({"&":"&amp;","<":"&lt;",">":"&gt;",'"':"&quot;","'":"&#39;"}[c]));}
function startChat(){activeChat={id:Date.now(),title:"Nuevo chat",model:selected,messages:[]};chats.push(activeChat);save();$("#messages").innerHTML="";$("#welcome").classList.remove("hidden");renderRecent();showView("chat");}
function loadChat(id){activeChat=chats.find(c=>c.id===id);if(!activeChat)return;selected=activeChat.model||"core";chooseModel(selected);$("#messages").innerHTML="";$("#welcome").classList.toggle("hidden",activeChat.messages.length>0);activeChat.messages.forEach(m=>addMessage(m.text,m.role,false));showView("chat");}
function addMessage(text,role,persist=true){$("#welcome").classList.add("hidden");const wrap=document.createElement("div");wrap.className="message "+role;const av=document.createElement("div");av.className="msg-avatar";av.textContent=role==="user"?"T":"✧";const bubble=document.createElement("div");bubble.className="bubble";bubble.textContent=text;wrap.append(av,bubble);if(role==="assistant"){const read=document.createElement("button");read.className="tool-btn read-aloud";read.textContent="🔊 Leer";read.onclick=()=>orbitSpeak(text);bubble.append(read);}$("#messages").append(wrap);$("#chatArea").scrollTop=$("#chatArea").scrollHeight;if(persist&&activeChat){activeChat.messages.push({text,role});if(role==="user"&&activeChat.messages.filter(x=>x.role==="user").length===1)activeChat.title=text.slice(0,34);activeChat.model=selected;save();renderRecent();}}
function send(){const input=$("#promptInput"),text=input.value.trim();if(!text)return;if(!activeChat)startChat();addMessage(text,"user");input.value="";input.style.height="auto";const model=currentModel();const wait=document.createElement("div");wait.className="message";wait.id="thinking";wait.innerHTML='<div class="msg-avatar">✧</div><div class="bubble">Preparando respuesta…</div>';$("#messages").append(wait);setTimeout(()=>{wait.remove();const reply=window.OrbitEngine?window.OrbitEngine.generate(text,model.id):"Orbit Engine Local funciona dentro del APK de Android. Abre la aplicación instalada para usar el motor sin conexión.";addMessage(reply,"assistant");},550);}
function renderMemories(){$("#memoryList").innerHTML=memories.map((m,i)=>`<div class="memory-item"><span>▤ &nbsp;${escapeHtml(m)}</span><button data-remove-memory="${i}" aria-label="Eliminar recuerdo">Eliminar</button></div>`).join("");$("#memoryEmpty").classList.toggle("hidden",memories.length>0);}
function updateResources(){let usage=0;try{usage=new Blob(Object.values(localStorage)).size;}catch{}const kb=usage/1024;$("#storageValue").textContent=kb<1024?kb.toFixed(1)+" KB":(kb/1024).toFixed(2)+" MB";$("#storageDetail").textContent=kb.toFixed(1)+" KB utilizados (estimación)";$("#storageBar").style.width=Math.min(100,kb/50)+"%";if(performance.memory){const used=performance.memory.usedJSHeapSize/1048576,limit=performance.memory.jsHeapSizeLimit/1048576;$("#heapValue").textContent=used.toFixed(1)+" MB";$("#heapDetail").textContent=used.toFixed(1)+" MB usados de "+limit.toFixed(0)+" MB reportados";$("#heapBar").style.width=Math.min(100,used/limit*100)+"%";}else{$("#heapValue").textContent="No disponible";$("#heapDetail").textContent="Este navegador no expone el heap JS";$("#heapBar").style.width="0%";}}
$("#sendBtn").addEventListener("click",send);$("#promptInput").addEventListener("keydown",e=>{if(e.key==="Enter"&&!e.shiftKey){e.preventDefault();send();}});$("#promptInput").addEventListener("input",e=>{e.target.style.height="auto";e.target.style.height=Math.min(e.target.scrollHeight,150)+"px";});$("#modelChip").onclick=()=>$("#modelPopover").classList.toggle("hidden");$("#modelPopover").onclick=e=>{const b=e.target.closest("[data-model]");if(b)chooseModel(b.dataset.model);};$("#newChat").onclick=startChat;$("#recentChats").onclick=e=>{const b=e.target.closest("[data-chat]");if(b)loadChat(Number(b.dataset.chat));};$$(".nav-item").forEach(b=>b.onclick=()=>showView(b.dataset.view));$("#menuToggle").onclick=()=>$("#sidebar").classList.add("open");$("#closeSidebar").onclick=()=>$("#sidebar").classList.remove("open");$("#settingsBtn").onclick=()=>toast("Ajustes adicionales: próximamente");$("#themeBtn")?.addEventListener("click",()=>toast("Tema oscuro activo"));$("#addMemory").onclick=()=>{const value=prompt("¿Qué quieres que Orbit recuerde en este dispositivo?");if(value&&value.trim()){memories.push(value.trim());localStorage.setItem("orbit_memories",JSON.stringify(memories));renderMemories();toast("Recuerdo guardado");}};$("#memoryList").onclick=e=>{const b=e.target.closest("[data-remove-memory]");if(!b)return;memories.splice(Number(b.dataset.removeMemory),1);localStorage.setItem("orbit_memories",JSON.stringify(memories));renderMemories();};$("#chatArea").onclick=e=>{const b=e.target.closest("[data-prompt]");if(b){$("#promptInput").value=b.dataset.prompt;send();}};$$(".suggestion").forEach(b=>b.onclick=()=>{$("#promptInput").value=b.dataset.prompt;send();});
renderModelChoices();renderRecent();setInterval(()=>{if($("#systemView").classList.contains("active-view"))updateResources();},3000);window.addEventListener("load",()=>setTimeout(()=>{$("#splash").classList.add("done");$("#app").classList.add("ready");},850));
/* Orbit 1.0.4 profile, voice dictation and TTS */
let orbitProfile=JSON.parse(localStorage.getItem("orbit_profile")||'{"name":"Mi espacio","avatar":"O"}');
function orbitRenderProfile(){["topAvatar","sideAvatar"].forEach(id=>{const e=document.getElementById(id);if(e)e.textContent=orbitProfile.avatar||"O";});const n=orbitProfile.name||"Mi espacio";if($("#topUserName"))$("#topUserName").textContent=n;if($("#sideUserName"))$("#sideUserName").textContent=n;if($("#accountStatus"))$("#accountStatus").textContent="Perfil en este dispositivo";}
function orbitOpenProfile(){if(!$("#accountModal"))return;$("#displayName").value=orbitProfile.name||"";$$("[data-avatar]").forEach(b=>b.classList.toggle("chosen",b.dataset.avatar===(orbitProfile.avatar||"O")));$("#accountModal").classList.remove("hidden");}
function orbitSpeak(text){if(window.OrbitEngine&&window.OrbitEngine.speak){window.OrbitEngine.speak(text);}else if("speechSynthesis"in window){speechSynthesis.cancel();const u=new SpeechSynthesisUtterance(text);u.lang="es";speechSynthesis.speak(u);}else toast("Lectura en voz alta no disponible.");}
window.OrbitVoice={
 onStart:()=>{$("#micBtn")?.classList.add("listening");toast("Escuchando…");},
 onEnd:()=>$("#micBtn")?.classList.remove("listening"),
 onError:m=>{$("#micBtn")?.classList.remove("listening");toast(m);},
 onResult:t=>{$("#micBtn")?.classList.remove("listening");$("#promptInput").value=($("#promptInput").value+" "+t).trim();$("#promptInput").focus();}
};
function orbitStartVoice(){if(window.OrbitEngine&&window.OrbitEngine.startListening){window.OrbitEngine.startListening();}else toast("El dictado por voz está disponible en la aplicación Android.");}
$("#micBtn")?.addEventListener("click",orbitStartVoice);
$("#accountBtn")?.addEventListener("click",orbitOpenProfile);
$("#settingsBtn")?.addEventListener("click",orbitOpenProfile);
$("#closeAccount")?.addEventListener("click",()=>$("#accountModal").classList.add("hidden"));
$("#accountModal")?.addEventListener("click",e=>{if(e.target.id==="accountModal")$("#accountModal").classList.add("hidden");});
$$("[data-avatar]").forEach(b=>b.addEventListener("click",()=>{$$("[data-avatar]").forEach(x=>x.classList.remove("chosen"));b.classList.add("chosen");orbitProfile.avatar=b.dataset.avatar;}));
$("#saveProfile")?.addEventListener("click",()=>{orbitProfile.name=$("#displayName").value.trim()||"Mi espacio";localStorage.setItem("orbit_profile",JSON.stringify(orbitProfile));orbitRenderProfile();$("#accountModal").classList.add("hidden");toast("Perfil guardado en este dispositivo.");});
$("#googleSignIn")?.addEventListener("click",()=>toast("Google necesita configurar el cliente OAuth de Android antes de habilitar el acceso."));
orbitRenderProfile();

/* Orbit AI 1.0.8 — memoria explícita y contexto de conversación */
send=function(){
 const input=$("#promptInput"),text=input.value.trim();if(!text)return;
 if(!activeChat)startChat();
 addMessage(text,"user");input.value="";input.style.height="auto";
 const match=text.match(/^(?:orbit[, ]*)?(?:recuerda|guarda en memoria|acuérdate)\s+(?:que\s+)?(.+)$/i);
 if(match){
  const item=match[1].trim();
  if(item&&!memories.some(m=>m.toLowerCase()===item.toLowerCase())){
   memories.push(item);localStorage.setItem("orbit_memories",JSON.stringify(memories));renderMemories();
  }
  addMessage("Lo guardaré en la memoria de este dispositivo. Puedes revisarlo o eliminarlo desde la sección Memoria.","assistant");return;
 }
 if(/^(?:qué|que) (?:recuerdas|sabes de mí|sabes de mi)/i.test(text.toLowerCase())){
  addMessage(memories.length?"Estos son los recuerdos que guardaste:\n• "+memories.join("\n• "):"Todavía no has guardado recuerdos. Puedes decir «Recuerda que…» para guardar uno.","assistant");return;
 }
 const context=[
  "RECUERDOS EXPLÍCITOS DEL USUARIO:",
  memories.length?memories.map((m,i)=>(i+1)+". "+m).join("\n"):"Ninguno guardado.",
  "MENSAJES RECIENTES:",
  (activeChat.messages||[]).slice(-8).map(m=>(m.role==="user"?"Usuario: ":"Orbit: ")+m.text).join("\n")
 ].join("\n");
 const model=currentModel(),wait=document.createElement("div");
 wait.className="message";wait.id="thinking";wait.innerHTML='<div class="msg-avatar">✧</div><div class="bubble">Orbit está pensando…</div>';
 $("#messages").append(wait);
 setTimeout(()=>{wait.remove();const reply=window.OrbitEngine?window.OrbitEngine.generate(text,model.id,context):"Orbit Engine Local está disponible dentro de Android.";addMessage(reply,"assistant");},120);
};


/* Orbit AI 1.0.8 — privacy-first input handling and explicit web navigation */
function orbitRedactSecrets(value){
 let s=String(value||"");
 s=s.replace(/(password|contrase(?:ñ|n)a|token|api[_ -]?key|secret|authorization)\s*[:=]\s*([^\s,;]+)/gi,"$1=[REDACTADO]");
 s=s.replace(/Bearer\s+[A-Za-z0-9._~+/-]+=*/gi,"Bearer [REDACTADO]");
 s=s.replace(/\b(?:gh[pousr]_[A-Za-z0-9_]{12,}|github_pat_[A-Za-z0-9_]{12,}|sk-[A-Za-z0-9]{16,}|AIza[0-9A-Za-z_-]{20,})\b/g,"[SECRETO REDACTADO]");
 s=s.replace(/-----BEGIN [A-Z ]*PRIVATE KEY-----[\s\S]*?-----END [A-Z ]*PRIVATE KEY-----/g,"[CLAVE PRIVADA REDACTADA]");
 s=s.replace(/-----BEGIN [A-Z ]*PRIVATE KEY-----[\\s\\S]*?-----END [A-Z ]*PRIVATE KEY-----/g,"[CLAVE PRIVADA REDACTADA]");
 return s;
}
// Migrate old saved chats and memories through the same redaction before rendering or reuse.
let orbitHadRedactions=false;
memories=memories.map(item=>{const safe=orbitRedactSecrets(item);if(safe!==item)orbitHadRedactions=true;return safe;});
chats=chats.map(chat=>({...chat,messages:(chat.messages||[]).map(message=>{const safe=orbitRedactSecrets(message.text);if(safe!==message.text)orbitHadRedactions=true;return {...message,text:safe};})}));
localStorage.setItem("orbit_memories",JSON.stringify(memories));
localStorage.setItem("orbit_chats",JSON.stringify(chats));
renderMemories();renderRecent();
if(orbitHadRedactions)toast("Se ocultaron credenciales que estaban guardadas anteriormente.");
const orbitOriginalAddMessage=addMessage;
addMessage=function(text,role){return orbitOriginalAddMessage(orbitRedactSecrets(text),role);};
send=function(){
 const input=$("#promptInput"),raw=input.value.trim();if(!raw)return;
 const text=orbitRedactSecrets(raw);
 if(text!==raw)toast("Por seguridad, se ocultaron posibles claves o contraseñas.");
 input.value="";input.style.height="auto";
 if(!activeChat)startChat();
 addMessage(text,"user");
 const searchMatch=text.match(/^(?:busca|buscar|investiga|investigar)\s+(?:en\s+(?:la\s+)?(?:web|internet))\s*:?\s*(.+)$/i);
 const urlMatch=text.match(/^(?:abre|visita|navega a)\s+(https?:\/\/\S+)$/i);
 if(searchMatch){
  const query=orbitRedactSecrets(searchMatch[1]).slice(0,300);
  addMessage("Voy a abrir una búsqueda web en tu navegador. Solo se enviará la consulta indicada; no se enviarán tus recuerdos ni el resto de esta conversación.","assistant");
  if(window.OrbitEngine&&window.OrbitEngine.searchWeb)window.OrbitEngine.searchWeb(query);
  else toast("La navegación web está disponible en la aplicación Android.");
  return;
 }
 if(urlMatch){
  addMessage("Voy a abrir esa página en tu navegador. Orbit no comparte tu historial ni tus recuerdos con el sitio.","assistant");
  if(window.OrbitEngine&&window.OrbitEngine.openWebsite)window.OrbitEngine.openWebsite(urlMatch[1]);
  else toast("La apertura de páginas web está disponible en la aplicación Android.");
  return;
 }
 const match=text.match(/^(?:orbit[, ]*)?(?:recuerda|guarda en memoria|acuérdate)\s+(?:que\s+)?(.+)$/i);
 if(match){
  const item=orbitRedactSecrets(match[1].trim());
  if(item&&!memories.some(m=>m.toLowerCase()===item.toLowerCase())){
   memories.push(item);localStorage.setItem("orbit_memories",JSON.stringify(memories));renderMemories();
  }
  addMessage("Lo guardaré en la memoria de este dispositivo. No guardes contraseñas, tokens ni claves privadas en tus recuerdos.","assistant");return;
 }
 if(/^(?:qué|que) (?:recuerdas|sabes de mí|sabes de mi)/i.test(text.toLowerCase())){
  addMessage(memories.length?"Estos son los recuerdos que guardaste:\n• "+memories.join("\n• "):"Todavía no has guardado recuerdos. Puedes decir «Recuerda que…» para guardar uno.","assistant");return;
 }
 const context=[
  "RECUERDOS EXPLÍCITOS DEL USUARIO:",
  memories.map((m,i)=>(i+1)+". "+orbitRedactSecrets(m)).join("\n")||"Ninguno guardado.",
  "MENSAJES RECIENTES:",
  (activeChat.messages||[]).slice(-8).map(m=>(m.role==="user"?"Usuario: ":"Orbit: ")+orbitRedactSecrets(m.text)).join("\n")
 ].join("\n");
 const model=currentModel(),wait=document.createElement("div");
 wait.className="message";wait.id="thinking";wait.innerHTML='<div class="msg-avatar">✧</div><div class="bubble">Orbit está pensando…</div>';
 $("#messages").append(wait);
 setTimeout(()=>{
  wait.remove();
  const reply=window.OrbitEngine?window.OrbitEngine.generate(text,model.id,context):"No se pudo iniciar el asistente. Cierra y vuelve a abrir la aplicación.";
  addMessage(reply,"assistant");
 },120);
};
