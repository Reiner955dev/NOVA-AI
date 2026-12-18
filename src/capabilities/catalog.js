// Deterministic catalog of 10,000 capability definitions (not live service connections).
const domains = ["reasoning","writing","research","coding","math","data","files","media","productivity","automation"];
const verbs = ["analyze","summarize","transform","classify","extract","generate","validate","compare","plan","search"];
const objects = ["text","documents","tables","images","audio","code","datasets","workflows","knowledge","messages"];
const catalog = [];
for (let i=0;i<10000;i++) {
  const domain=domains[Math.floor(i/1000)];
  const verb=verbs[Math.floor((i%1000)/100)];
  const object=objects[i%10];
  catalog.push({id:"cap-"+String(i+1).padStart(5,"0"),domain,action:verb,target:object,description:`${verb} ${object} for ${domain} tasks`,status:"definition-only"});
}
export const CAPABILITY_COUNT=catalog.length;
export const capabilities=catalog;
export function searchCapabilities(query="",limit=50) {
  const q=query.trim().toLowerCase();
  if(!q) return catalog.slice(0,limit);
  return catalog.filter(x=>(x.id+" "+x.domain+" "+x.action+" "+x.target+" "+x.description).toLowerCase().includes(q)).slice(0,limit);
}
