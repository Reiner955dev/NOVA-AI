// External integrations are intentionally disabled until configured and tested.
export const services = [
  {id:"openai-compatible",category:"ai",label:"OpenAI-compatible API",enabled:false,requiresSecret:true},
  {id:"huggingface",category:"models",label:"Hugging Face model hub",enabled:false,requiresSecret:false},
  {id:"github",category:"developer",label:"GitHub",enabled:false,requiresSecret:true},
  {id:"google-drive",category:"storage",label:"Google Drive",enabled:false,requiresSecret:true},
  {id:"dropbox",category:"storage",label:"Dropbox",enabled:false,requiresSecret:true},
  {id:"notion",category:"productivity",label:"Notion",enabled:false,requiresSecret:true},
  {id:"slack",category:"communication",label:"Slack",enabled:false,requiresSecret:true},
  {id:"discord",category:"communication",label:"Discord",enabled:false,requiresSecret:true},
  {id:"telegram",category:"communication",label:"Telegram Bot API",enabled:false,requiresSecret:true},
  {id:"custom-rest",category:"developer",label:"Custom REST connector",enabled:false,requiresSecret:true}
];
export function getServiceStatus(id){return services.find(s=>s.id===id)||null;}
