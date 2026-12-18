// Deterministic catalog: 10 domains x 10 actions x 10 targets x 10 contexts = 10,000 unique definitions.
// These are capability descriptors, not 10,000 live external integrations.
const domains=["reasoning","writing","research","coding","math","data","files","media","productivity","automation"];
const actions=["analyze","summarize","transform","classify","extract","generate","validate","compare","plan","search"];
const targets=["text","documents","tables","images","audio","code","datasets","workflows","knowledge","messages"];
const contexts=["personal","academic","business","creative","technical","multilingual","offline","collaborative","secure","batch"];
export const capabilities=domains.flatMap(domain=>actions.flatMap(action=>targets.flatMap(target=>contexts.map(context=>({
 id:"cap-"+String(1+domains.indexOf(domain)*1000+actions.indexOf(action)*100+targets.indexOf(target)*10+contexts.indexOf(context)).padStart(5,"0"),
 domain,action,target,context,
 description:`${action} ${target} for ${domain} in ${context} context`,
 status:"definition-only"
})))));
export const CAPABILITY_COUNT=capabilities.length;
export function searchCapabilities(query="",limit=50){
 const q=query.trim().toLowerCase();
 if(!q)return capabilities.slice(0,limit);
 return capabilities.filter(x=>(x.id+" "+x.domain+" "+x.action+" "+x.target+" "+x.context+" "+x.description).toLowerCase().includes(q)).slice(0,limit);
}
