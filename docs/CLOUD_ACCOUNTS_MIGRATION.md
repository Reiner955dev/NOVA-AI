# Orbit AI — Cloud accounts and safe local-data migration

## Current implementation verified in this repository

The current Android app uses a local-only account system:
- `auth.js` stores account records under `orbit_local_accounts_v1` and session state under `orbit_local_session_v1`.
- Android exposes those keys through `OrbitBridge` and stores them in private `SharedPreferences`.
- Passwords are represented by PBKDF2-HMAC-SHA-256 hashes with per-account random salts; plaintext passwords are not stored.
- Conversation and memory data are held in WebView/browser local storage.
- The current manifest has `allowBackup="false"`; there is no remote identity provider or remote conversation sync in this revision.

Do not remove or rename these stores during cloud-auth work. Do not ask users to uninstall the app or clear app data during migration.

## Target architecture

1. Firebase Authentication is the identity provider (Google and email/password).
2. Cloud Firestore stores account profile, conversations, messages and memories under the Firebase UID.
3. Orbit Engine remains an independent Android/Java component. Firebase is not an AI model and must not replace the engine.
4. Firestore Android SDK offline persistence provides a local cache and queued writes; the app must still show pending/sync status and handle conflicts.
5. Firestore Security Rules enforce UID isolation. The starter rules are in `firebase/firestore.rules`.

Suggested paths:
- `users/{uid}/profile/main`
- `users/{uid}/conversations/{conversationId}`
- `users/{uid}/conversations/{conversationId}/messages/{messageId}`
- `users/{uid}/memories/{memoryId}`
- `users/{uid}/migration/local-v1`

## Safe migration requirements

- Keep the existing local account and local data intact until a verified cloud copy exists.
- Require the user to sign in to the existing local account on the same device before linking it to a Firebase identity.
- Link Google/email credentials to the same Firebase user where supported; if Firebase reports a credential collision, stop and present an account-recovery/linking flow. Never silently merge two identities by matching email text alone.
- Never upload local PBKDF2 password hashes or salts to Firebase. They are not Firebase credentials and must not be reused as passwords.
- Read local chats, memories and profile data; upload them beneath the authenticated UID using stable IDs and idempotent writes.
- Verify server acknowledgements and compare item counts/IDs before writing a migration-complete marker.
- Only after verification, mark cloud sync active. Retain local data as an offline cache/fallback; do not delete it as part of migration.
- If upload fails or the app closes mid-migration, retry safely without creating duplicate records.
- Provide an export/recovery path and clear sync status to the user.

## Android dependencies and setup

Use the Firebase Android BoM and current Firebase Auth + Firestore Android SDKs. Google sign-in should use Android Credential Manager, not the deprecated legacy Google Sign-In API. See the official docs:
- https://firebase.google.com/docs/android/setup
- https://firebase.google.com/docs/auth/android/google-signin
- https://firebase.google.com/docs/auth/android/password-auth
- https://firebase.google.com/docs/auth/android/account-linking
- https://firebase.google.com/docs/firestore/security/get-started
- https://firebase.google.com/docs/firestore/manage-data/enable-offline

The app's Firebase project must be created/configured by the project owner. The Android package ID currently read from Gradle is `com.orbitai.app`. Add the app to that Firebase project, register the SHA-1/SHA-256 fingerprints for the exact signing certificates used by debug/release builds, enable Google and email/password providers, then download the matching `google-services.json` into `android/app/`.

Do not commit service-account private keys, OAuth client secrets, signing keys, or user data. The Firebase client config file is app configuration, not a server credential; still review it and repository visibility before committing. Never invent a Firebase project ID or OAuth client ID.

## Current status

This commit is preparation only: it adds a UID-scoped Firestore rules starter and a migration design. It does not activate Firebase, does not migrate any existing account, and does not claim that Google sign-in or cloud backup already works. Runtime integration must wait for the real Firebase project configuration and must be tested before distributing an APK.
