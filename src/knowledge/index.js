// Minimal in-memory knowledge index. Production persistence/vector search is a future module.
export function normalizeDocument({id,title,text,source="local"}) {
  if(!text || typeof text!=="string") throw new Error("Document text is required");
  return {id:id||`doc-${Date.now()}`,title:title||"Untitled",text:text.trim(),source,createdAt:new Date().toISOString()};
}
export function searchDocuments(documents,query,limit=10) {
  const terms=String(query||"").toLowerCase().split(/\s+/).filter(Boolean);
  return documents.map(d=>({doc:d,score:terms.reduce((n,t)=>n+(d.text.toLowerCase().includes(t)?1:0)+(d.title.toLowerCase().includes(t)?2:0),0)})).filter(x=>x.score>0).sort((a,b)=>b.score-a.score).slice(0,limit).map(x=>x.doc);
}
