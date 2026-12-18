import AsyncStorage from "@react-native-async-storage/async-storage";
const KEY="cart3r.knowledge.v1";
export function normalizeDocument({id,title,text,source="local"}) {
 if(!text||typeof text!=="string") throw new Error("El texto del documento es obligatorio.");
 return {id:id||"doc-"+Date.now(),title:title||"Sin título",text:text.trim(),source,createdAt:new Date().toISOString()};
}
export async function loadDocuments(){try{return JSON.parse((await AsyncStorage.getItem(KEY))||"[]");}catch{return [];}}
export async function addDocument(doc){const all=await loadDocuments();const next=[doc,...all].slice(0,500);await AsyncStorage.setItem(KEY,JSON.stringify(next));return next;}
export function searchDocuments(documents,query,limit=10){
 const terms=String(query||"").toLowerCase().split(/\s+/).filter(Boolean);
 return documents.map(doc=>({doc,score:terms.reduce((n,t)=>n+(doc.text.toLowerCase().includes(t)?1:0)+(doc.title.toLowerCase().includes(t)?2:0),0)})).filter(x=>x.score>0).sort((a,b)=>b.score-a.score).slice(0,limit).map(x=>x.doc);
}
