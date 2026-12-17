// Autenticación local persistente de Orbit AI 1.1.1.
// Android usa SharedPreferences como almacenamiento principal; web usa localStorage.
// La contraseña nunca se guarda en texto plano: solo hash PBKDF2 + salt aleatorio.
const $ = (selector) => document.querySelector(selector);
const gate = $("#authGate"), shell = $("#app"), splash = $("#splash");
const statusNode = $("#authStatus");
const DB_KEY = "orbit_local_accounts_v1";
const SESSION_KEY = "orbit_local_session_v1";
const ITERATIONS = 600000;
function status(message, error = false) {
  if (!statusNode) return;
  statusNode.textContent = message;
  statusNode.dataset.error = error ? "true" : "false";
}
function showGate(show) {
  gate?.classList.toggle("hidden", !show);
  shell?.classList.toggle("auth-locked", show);
  if (!show) shell?.classList.add("ready");
  splash?.classList.add("done");
}
function nativeStorageAvailable() {
  return typeof window.OrbitEngine?.readAuthStorage === "function"
    && typeof window.OrbitEngine?.writeAuthStorage === "function";
}
function readStored(key) {
  if (nativeStorageAvailable()) {
    try {
      const value = window.OrbitEngine.readAuthStorage(key);
      if (typeof value === "string" && value.length) {
        try { localStorage.removeItem(key); } catch { /* La copia nativa es la fuente principal. */ }
        return value;
      }
    } catch { /* Recupera los datos web anteriores si el puente no responde. */ }
  }
  try {
    const legacy = localStorage.getItem(key);
    if (legacy && nativeStorageAvailable()) {
      try { if (window.OrbitEngine.writeAuthStorage(key, legacy) === true) localStorage.removeItem(key); }
      catch { /* Conserva la copia web si la migración falla. */ }
    }
    return legacy;
  } catch { return null; }
}
function writeStored(key, value) {
  if (nativeStorageAvailable()) {
    let nativeSaved = false;
    try { nativeSaved = window.OrbitEngine.writeAuthStorage(key, value) === true; }
    catch { nativeSaved = false; }
    if (!nativeSaved) throw new Error("PERSISTENCE_FAILED");
    try { localStorage.removeItem(key); } catch { /* La copia nativa ya quedó guardada. */ }
    return;
  }
  localStorage.setItem(key, value);
}
function removeStored(key) {
  let nativeRemoved = false;
  if (typeof window.OrbitEngine?.removeAuthStorage === "function") {
    try { nativeRemoved = window.OrbitEngine.removeAuthStorage(key) === true; } catch { /* fallback */ }
  }
  try { localStorage.removeItem(key); }
  catch { if (!nativeRemoved) throw new Error("PERSISTENCE_FAILED"); }
}
function readAccounts() {
  try {
    const value = JSON.parse(readStored(DB_KEY) || "[]");
    return Array.isArray(value) ? value : [];
  } catch { return []; }
}
function saveAccounts(accounts) { writeStored(DB_KEY, JSON.stringify(accounts)); }
function normalizeUsername(value) { return value.trim().toLowerCase(); }
function validUsername(value) { return /^[a-zA-Z0-9_.-]{3,24}$/.test(value); }
function toBase64(bytes) {
  let binary = "";
  bytes.forEach(byte => binary += String.fromCharCode(byte));
  return btoa(binary);
}
function fromBase64(value) {
  return Uint8Array.from(atob(value), char => char.charCodeAt(0));
}
async function derivePassword(password, salt, iterations = ITERATIONS) {
  if (!globalThis.crypto?.subtle) throw new Error("SECURE_CRYPTO_UNAVAILABLE");
  const material = await crypto.subtle.importKey("raw", new TextEncoder().encode(password), "PBKDF2", false, ["deriveBits"]);
  const bits = await crypto.subtle.deriveBits({ name: "PBKDF2", salt, iterations, hash: "SHA-256" }, material, 256);
  return new Uint8Array(bits);
}
async function passwordRecord(password) {
  const salt = crypto.getRandomValues(new Uint8Array(16));
  const hash = await derivePassword(password, salt);
  return { salt: toBase64(salt), hash: toBase64(hash), iterations: ITERATIONS };
}
async function passwordMatches(password, record) {
  const savedIterations = Number(record.iterations) || 210000;
  const iterations = Math.max(100000, Math.min(1000000, savedIterations));
  const hash = await derivePassword(password, fromBase64(record.salt), iterations);
  const expected = fromBase64(record.hash);
  if (hash.length !== expected.length) return false;
  let difference = 0;
  for (let i = 0; i < hash.length; i++) difference |= hash[i] ^ expected[i];
  return difference === 0;
}
function setSignedIn(username) {
  writeStored(SESSION_KEY, JSON.stringify({ username, signedInAt: Date.now() }));
  const account = readAccounts().find(item => item.username === username);
  const name = account?.displayName || username;
  if (window.OrbitProfile) {
    window.OrbitProfile.name = name;
    try { localStorage.setItem("orbit_profile", JSON.stringify(window.OrbitProfile)); } catch { /* Perfil de cuenta sigue en almacenamiento nativo. */ }
  }
  const sideName = $("#sideUserName"), accountStatus = $("#accountStatus");
  if (sideName) sideName.textContent = name;
  if (accountStatus) accountStatus.textContent = "@" + username;
  showGate(false);
}
window.OrbitAuth = {
  updateDisplayName(name) {
    const session = currentSession();
    if (!session) return false;
    const accounts = readAccounts();
    const account = accounts.find(item => item.username === session.username);
    if (!account) return false;
    account.displayName = String(name || "").trim().slice(0, 28) || account.username;
    try { saveAccounts(accounts); return true; } catch { return false; }
  }
};
function currentSession() {
  try {
    const session = JSON.parse(readStored(SESSION_KEY) || "null");
    if (!session?.username) return null;
    return readAccounts().some(item => item.username === session.username) ? session : null;
  } catch { return null; }
}
let mode = "login";
function setMode(next) {
  mode = next;
  $("#authSubmit").textContent = mode === "register" ? "Crear cuenta" : "Iniciar sesión";
  $("#authModeToggle").textContent = mode === "register" ? "Ya tengo cuenta · Iniciar sesión" : "Crear una cuenta nueva";
  $("#authTitle").textContent = mode === "register" ? "Crear tu cuenta" : "Bienvenido";
  $("#authDescription").textContent = mode === "register" ? "Elige un usuario y una contraseña." : "Inicia sesión con tu usuario y contraseña.";
  $("#authPassword").autocomplete = mode === "register" ? "new-password" : "current-password";
  status("");
}
$("#authForm")?.addEventListener("submit", async event => {
  event.preventDefault();
  const username = normalizeUsername($("#authUsername").value);
  const password = $("#authPassword").value;
  if (!validUsername(username)) return status("El usuario debe tener entre 3 y 24 caracteres: letras, números, punto, guion o guion bajo.", true);
  if (password.length < 8) return status("La contraseña debe tener al menos 8 caracteres.", true);
  const button = $("#authSubmit");
  button.disabled = true;
  try {
    const accounts = readAccounts();
    const existing = accounts.find(item => item.username === username);
    if (mode === "register") {
      if (existing) return status("Ese nombre de usuario ya está ocupado.", true);
      status("Protegiendo y guardando tu cuenta…");
      const record = await passwordRecord(password);
      accounts.push({ username, displayName: username, ...record, createdAt: Date.now() });
      saveAccounts(accounts);
      setSignedIn(username);
      status("Cuenta creada y guardada correctamente en este dispositivo.");
    } else {
      if (!existing || !(await passwordMatches(password, existing))) return status("Usuario o contraseña incorrectos.", true);
      if ((Number(existing.iterations) || 210000) < ITERATIONS) {
        Object.assign(existing, await passwordRecord(password));
        saveAccounts(accounts);
      }
      setSignedIn(username);
      status("Sesión iniciada correctamente.");
    }
  } catch (error) {
    if (error.message === "SECURE_CRYPTO_UNAVAILABLE") {
      status("No está disponible el cifrado seguro. Actualiza Android System WebView e inténtalo de nuevo.", true);
    } else if (error.message === "PERSISTENCE_FAILED" || error.name === "QuotaExceededError") {
      status("No se pudo guardar la cuenta en el almacenamiento del dispositivo. Libera espacio y vuelve a intentarlo.", true);
    } else {
      status("No se pudo completar el registro. Comprueba los datos e inténtalo de nuevo.", true);
    }
  } finally { button.disabled = false; }
});
$("#authModeToggle")?.addEventListener("click", () => setMode(mode === "login" ? "register" : "login"));
$("#authSignOut")?.addEventListener("click", () => {
  try { removeStored(SESSION_KEY); } catch { /* La cuenta permanece guardada. */ }
  showGate(true);
  setMode("login");
  status("Has cerrado sesión.");
});
$("#googleAuth")?.remove();
$("#phoneTab")?.remove();
$("#phonePanel")?.remove();
$("#googleSignIn")?.remove();
document.querySelector(".auth-divider")?.remove();
document.querySelector(".auth-legal")?.remove();
const session = currentSession();
if (session) setSignedIn(session.username);
else showGate(true);
