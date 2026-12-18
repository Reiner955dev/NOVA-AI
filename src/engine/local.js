import { initLlama } from "llama.rn";
import AsyncStorage from "@react-native-async-storage/async-storage";
import * as FileSystem from "expo-file-system/legacy";

const MODEL_NAME = "Qwen2.5-1.5B-Instruct-Q4_K_M.gguf";
const MODEL_URL = "https://huggingface.co/bartowski/Qwen2.5-1.5B-Instruct-GGUF/resolve/main/Qwen2.5-1.5B-Instruct-Q4_K_M.gguf";
const MODEL_URI = FileSystem.documentDirectory + MODEL_NAME;
const HISTORY_KEY = "cart3r.chat.v1";
let context = null;

export async function getModelStatus() {
  const info = await FileSystem.getInfoAsync(MODEL_URI);
  return { downloaded: !!info.exists, uri: info.exists ? MODEL_URI : null, size: info.size || 0 };
}
export async function downloadModel(onProgress = () => {}) {
  const existing = await getModelStatus();
  if (existing.downloaded) return existing;
  const task = FileSystem.createDownloadResumable(
    MODEL_URL,
    MODEL_URI,
    {},
    progress => {
      const total = progress.totalBytesExpectedToWrite || 0;
      onProgress({ written: progress.totalBytesWritten, total, percent: total ? Math.floor(progress.totalBytesWritten / total * 100) : 0 });
    }
  );
  const result = await task.downloadAsync();
  if (!result?.uri) throw new Error("La descarga del modelo no terminó.");
  return getModelStatus();
}
export async function loadLocalModel(onStatus = () => {}) {
  if (context) return true;
  const model = await getModelStatus();
  if (!model.downloaded) throw new Error("Primero descarga el modelo GGUF.");
  onStatus("Cargando modelo en memoria…");
  context = await initLlama({
    model: model.uri,
    n_ctx: 2048,
    n_batch: 128,
    n_threads: 4,
    n_gpu_layers: 0,
    use_mlock: false,
    use_mmap: true
  });
  onStatus("Modelo local listo");
  return true;
}
export async function generateLocalReply(messages, onToken = () => {}) {
  if (!context) throw new Error("El modelo local no está cargado.");
  const promptMessages = [
    { role: "system", content: "Eres CART3R AI, un asistente útil, claro y seguro. Responde en el idioma del usuario." },
    ...messages.slice(-12).map(m => ({ role: m.role === "assistant" ? "assistant" : "user", content: m.text }))
  ];
  const result = await context.completion({ messages: promptMessages, n_predict: 320, temperature: 0.7, top_p: 0.9 }, data => {
    if (data?.token) onToken(data.token);
  });
  return result.text || "";
}
export async function loadHistory() {
  try { return JSON.parse((await AsyncStorage.getItem(HISTORY_KEY)) || "[]"); }
  catch { return []; }
}
export async function saveHistory(messages) {
  await AsyncStorage.setItem(HISTORY_KEY, JSON.stringify(messages.slice(-100)));
}
export async function unloadLocalModel() {
  if (context) { await context.release(); context = null; }
}
export const LOCAL_MODEL = { name: MODEL_NAME, url: MODEL_URL, sizeLabel: "986 MB", license: "Apache-2.0" };
