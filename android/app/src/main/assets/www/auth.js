// Autenticación de Orbit AI con Firebase Authentication.
// Soporta Google, teléfono con SMS OTP y correo/contraseña.
// Requiere configurar auth-config.js y habilitar proveedores en Firebase Console.
import { initializeApp } from "https://www.gstatic.com/firebasejs/10.14.1/firebase-app.js";
import {
  getAuth, onAuthStateChanged, GoogleAuthProvider, signInWithPopup,
  RecaptchaVerifier, signInWithPhoneNumber, EmailAuthProvider,
  createUserWithEmailAndPassword, signInWithEmailAndPassword,
  signOut, updateProfile
} from "https://www.gstatic.com/firebasejs/10.14.1/firebase-auth.js";
import { firebaseConfig } from "./auth-config.js";

const $ = (selector) => document.querySelector(selector);
const gate = $("#authGate");
const splash = $("#splash");
const appShell = $("#app");
const formStatus = $("#authStatus");
let auth = null;
let confirmation = null;
let verifier = null;
let emailMode = "login";

function status(message, error = false) {
  if (!formStatus) return;
  formStatus.textContent = message;
  formStatus.dataset.error = error ? "true" : "false";
}
function configured() {
  return firebaseConfig.apiKey && !firebaseConfig.apiKey.startsWith("REEMPLAZAR")
    && firebaseConfig.projectId && !firebaseConfig.projectId.startsWith("REEMPLAZAR")
    && firebaseConfig.appId && !firebaseConfig.appId.startsWith("REEMPLAZAR");
}
function showGate(show) {
  gate?.classList.toggle("hidden", !show);
  if (splash) splash.classList.add("done");
  if (appShell) appShell.classList.toggle("auth-locked", show);
  if (!show) appShell?.classList.add("ready");
}
function explainSetup() {
  status("Falta configurar Firebase en auth-config.js y habilitar Google, teléfono y correo en Authentication.", true);
}
function friendlyError(error) {
  const messages = {
    "auth/invalid-email": "El correo electrónico no tiene un formato válido.",
    "auth/user-not-found": "No existe una cuenta con ese correo.",
    "auth/wrong-password": "La contraseña no es correcta.",
    "auth/invalid-credential": "El correo o la contraseña no son correctos.",
    "auth/email-already-in-use": "Ese correo ya tiene una cuenta. Inicia sesión.",
    "auth/weak-password": "Usa una contraseña de al menos 6 caracteres.",
    "auth/too-many-requests": "Demasiados intentos. Espera un momento e inténtalo de nuevo.",
    "auth/invalid-phone-number": "Escribe el número en formato internacional, por ejemplo +50588888888.",
    "auth/invalid-verification-code": "El código SMS no es correcto.",
    "auth/code-expired": "El código SMS venció. Solicita uno nuevo.",
    "auth/popup-blocked": "El navegador bloqueó la ventana de Google. Permite ventanas emergentes o usa un navegador compatible.",
    "auth/unauthorized-domain": "Este dominio todavía no está autorizado en Firebase Authentication."
  };
  return messages[error?.code] || "No se pudo completar el acceso. Comprueba tu conexión y la configuración de autenticación.";
}
function setEmailMode(mode) {
  emailMode = mode;
  $("#emailSubmit").textContent = mode === "register" ? "Crear cuenta" : "Iniciar sesión";
  $("#emailModeToggle").textContent = mode === "register"
    ? "Ya tengo una cuenta · Iniciar sesión"
    : "Crear una cuenta nueva";
  $("#displayNameField").classList.toggle("hidden", mode !== "register");
  $("#displayName").classList.toggle("hidden", mode !== "register");
}
function showPanel(name) {
  ["emailPanel", "phonePanel"].forEach(id => $("#" + id).classList.toggle("hidden", id !== name));
  $$(".auth-tab").forEach(button => button.classList.toggle("active", button.dataset.panel === name));
  status("");
}
const $$ = (selector) => [...document.querySelectorAll(selector)];

$("#emailTab").addEventListener("click", () => showPanel("emailPanel"));
$("#phoneTab").addEventListener("click", () => showPanel("phonePanel"));
$("#emailModeToggle").addEventListener("click", () => setEmailMode(emailMode === "login" ? "register" : "login"));

$("#emailForm").addEventListener("submit", async event => {
  event.preventDefault();
  if (!auth) return explainSetup();
  const email = $("#emailAddress").value.trim();
  const password = $("#emailPassword").value;
  try {
    status(emailMode === "register" ? "Creando tu cuenta…" : "Iniciando sesión…");
    let result;
    if (emailMode === "register") {
      result = await createUserWithEmailAndPassword(auth, email, password);
      const displayName = $("#displayName").value.trim();
      if (displayName) await updateProfile(result.user, { displayName });
    } else {
      result = await signInWithEmailAndPassword(auth, email, password);
    }
    status("Acceso correcto.");
  } catch (error) { status(friendlyError(error), true); }
});

$("#googleAuth").addEventListener("click", async () => {
  if (!auth) return explainSetup();
  try {
    status("Conectando con Google…");
    const provider = new GoogleAuthProvider();
    provider.setCustomParameters({ prompt: "select_account" });
    await signInWithPopup(auth, provider);
  } catch (error) { status(friendlyError(error), true); }
});

$("#sendOtp").addEventListener("click", async () => {
  if (!auth) return explainSetup();
  const phone = $("#phoneNumber").value.trim().replace(/[\s()-]/g, "");
  if (!/^\+[1-9]\d{7,14}$/.test(phone)) {
    return status("Incluye el prefijo internacional. Ejemplo: +50588888888.", true);
  }
  try {
    status("Preparando verificación SMS…");
    if (!verifier) verifier = new RecaptchaVerifier(auth, "recaptcha-container", { size: "normal" });
    confirmation = await signInWithPhoneNumber(auth, phone, verifier);
    $("#otpArea").classList.remove("hidden");
    status("Enviamos un código de 6 dígitos a tu teléfono.");
  } catch (error) {
    verifier?.clear(); verifier = null;
    status(friendlyError(error), true);
  }
});
$("#verifyOtp").addEventListener("click", async () => {
  const code = $("#otpCode").value.trim();
  if (!confirmation || !/^\d{6}$/.test(code)) return status("Escribe el código SMS de 6 dígitos.", true);
  try { status("Verificando código…"); await confirmation.confirm(code); }
  catch (error) { status(friendlyError(error), true); }
});

$("#authSignOut")?.addEventListener("click", async () => {
  if (!auth) return;
  try { await signOut(auth); } catch (error) { status(friendlyError(error), true); }
});

if (!configured()) {
  showGate(true);
  status("La pantalla de acceso está lista. Para activar el inicio de sesión real, configura el proyecto Firebase indicado en README.md.", true);
} else {
  try {
    const app = initializeApp(firebaseConfig);
    auth = getAuth(app);
    onAuthStateChanged(auth, user => {
      showGate(!user);
      if (user) {
        const name = user.displayName || user.email || user.phoneNumber || "Cuenta Orbit";
        const sideName = $("#sideUserName");
        const accountStatus = $("#accountStatus");
        if (sideName) sideName.textContent = name;
        if (accountStatus) accountStatus.textContent = user.email || user.phoneNumber || "Sesión activa";
      }
    });
  } catch (error) {
    showGate(true);
    status("No se pudo inicializar la autenticación. Revisa auth-config.js.", true);
  }
}
