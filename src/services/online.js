// Generic OpenAI-compatible endpoint. Keep API keys on a trusted backend; never ship secrets in the APK.
export async function requestOnlineReply({baseUrl,model,apiKey,messages}) {
  if (!baseUrl) throw new Error("Configura primero una URL de API compatible.");
  const endpoint = baseUrl.replace(/\/$/, "") + "/chat/completions";
  const response = await fetch(endpoint, {
    method:"POST",
    headers:{"Content-Type":"application/json",...(apiKey?{Authorization:"Bearer "+apiKey}:{})},
    body:JSON.stringify({model:model||"default",messages:messages.map(m=>({role:m.role,content:m.text})),temperature:0.7})
  });
  if (!response.ok) throw new Error("Servicio online respondió HTTP "+response.status);
  const data=await response.json();
  const text=data?.choices?.[0]?.message?.content;
  if(!text) throw new Error("La API no devolvió texto.");
  return text;
}
