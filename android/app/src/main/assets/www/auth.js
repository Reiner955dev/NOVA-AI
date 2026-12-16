// Autenticación local de Orbit AI 1.1.0: usuario y contraseña, sin Firebase.
const $ = (selector) => document.querySelector(selector);
const gate = $("#authGate"), shell = $("#app"), splash = $("#splash");
const statusNode = $("#authStatus");
const DB_KEY = "orbit_local_accounts_v1";
const SESSION_KEY = "orbit_local_session_v1";
const ITERATIONS = 210000;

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
function readAccounts() {
  try {
    const value = JSON.parse(localStorage.getItem(DB_KEY) || "[]");
    return Array.isArray(value) ? value : [];
  } catch { return []; }
}
function saveAccounts(accounts) {
  localStorage.setItem(DB_KEY, JSON.stringify(accounts));
}
function normalizeUsername(value) {
  return value.trim().toLowerCase();
}
function validUsername(value) {
  return /^[a-zA-Z0-9_.-]{3,24}$/.test(value);
}
function toBase64(bytes) {
  let binary = "";
  bytes.forEach(byte => binary += String.fromCharCode(byte));
  return btoa(binary);
}
function fromBase64(value) {
  return Uint8Array.from(atob(value), char => char.charCodeAt(0));
}
async function derivePassword(password, salt) {
  if (!crypto?.subtle) throw new Error("SECURE_CRYPTO_UNAVAILABLE");
  const material = await crypto.subtle.importKey("raw", new TextEncoder().encode(password), "PBKDF2", false, ["deriveBits"]);
  const bits = await crypto.subtle.deriveBits({ name: "PBKDF2", salt, iterations: ITERATIONS, hash: "SHA-256" }, material, 256);
  return new Uint8Array(bits);
}
async function passwordRecord(password) {
  const salt = crypto.getRandomValues(new Uint8Array(16));
  const hash = await derivePassword(password, salt);
  return { salt: toBase64(salt), hash: toBase64(hash), iterations: ITERATIONS };
}
async function passwordMatches(password, record) {
  const hash = await derivePassword(password, fromBase64(record.salt));
  const expected = fromBase64(record.hash);
  if (hash.length !== expected.length) return false;
  let difference = 0;
  for (let i = 0; i < hash.length; i++) difference |= hash[i] ^ expected[i];
  return difference === 0;
}
function setSignedIn(username) {
  localStorage.setItem(SESSION_KEY, JSON.stringify({ username, signedInAt: Date.now() }));
  const account = readAccounts().find(item => item.username === username);
  const name = account?.displayName || username;
  const sideName = $("#sideUserName");
  const accountStatus = $("#accountStatus");
  if (sideName) sideName.textContent = name;
  if (accountStatus) accountStatus.textContent = "@" + username;
  showGate(false);
}
function currentSession() {
  try {
    const session = JSON.parse(localStorage.getItem(SESSION_KEY) || "null");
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
      status("Protegiendo tu cuenta…");
      const record = await passwordRecord(password);
      accounts.push({ username, displayName: username, ...record, createdAt: Date.now() });
      saveAccounts(accounts);
      setSignedIn(username);
      status("Cuenta creada correctamente.");
    } else {
      if (!existing || !(await passwordMatches(password, existing))) return status("Usuario o contraseña incorrectos.", true);
      setSignedIn(username);
      status("Sesión iniciada correctamente.");
    }
  } catch (error) {
    status(error.message === "SECURE_CRYPTO_UNAVAILABLE"
      ? "Este dispositivo no permite proteger contraseñas de forma segura. Actualiza Android System WebView e inténtalo de nuevo."
      : "No se pudo completar el acceso. Inténtalo de nuevo.", true);
  } finally {
    button.disabled = false;
  }
});
$("#authModeToggle")?.addEventListener("click", () => setMode(mode === "login" ? "register" : "login"));
$("#authSignOut")?.addEventListener("click", () => {
  localStorage.removeItem(SESSION_KEY);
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
