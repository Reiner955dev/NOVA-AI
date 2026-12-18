# CART3R AI · Android

Android-first assistant with a local GGUF inference engine powered by llama.rn.

## Included
- Chat interface and persistent local chat history.
- Qwen2.5 1.5B Instruct Q4_K_M downloader and llama.cpp runtime.
- 10,000 deterministic capability descriptors (not 10,000 live integrations).
- Knowledge document storage/search module.
- External connector registry and OpenAI-compatible API client foundation.
- EAS APK build workflow.

## Requirements
- Node.js 20+
- Expo account and EAS CLI
- Android device with sufficient free storage and RAM for a ~986 MB GGUF model plus runtime overhead.

## Local development
```bash
npm install
npx expo install --check
npx expo start
```
For native Android, use an EAS development/preview build. Expo Go cannot load the llama.rn native module.

## Build APK
1. Run `npx eas-cli login`.
2. Run `npx eas-cli init` and link this project to your Expo account.
3. Add GitHub repository secrets `EXPO_TOKEN` and `EAS_PROJECT_ID`.
4. In GitHub Actions, run **CART3R Android APK** on branch `cart3r-ai-rebuild`.
5. Download the generated APK from the EAS build page.

## Model
The app downloads Qwen2.5-1.5B-Instruct Q4_K_M from Hugging Face (~986 MB) on first use. Internet is required for the initial download. After it is downloaded and loaded, text generation runs locally. Performance depends on device RAM, CPU and thermal limits.

## Security and service status
External integrations shown in the app are catalog entries, not active integrations. Add OAuth/API implementations one provider at a time. Never embed private API keys in the APK; use secure device storage for user-owned tokens or a trusted backend for shared secrets.

## Not implemented yet
Image/audio input, document import UI, OAuth flows, cloud sync, push notifications, and production backend deployment.
