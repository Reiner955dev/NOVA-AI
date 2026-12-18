# CART3R AI

Android-first AI workspace with an offline local model, a searchable capability registry, knowledge ingestion, and opt-in external service connectors.

## Status
This is the rebuild foundation. The 10,000-entry registry is generated deterministically from capability templates; entries are capability definitions, not 10,000 live external integrations. A connector becomes live only after its provider credentials, scopes, and endpoint are configured and tested.

## Android build
1. Install Node.js 20+.
2. Run `npm install`.
3. Install and authenticate EAS CLI: `npx eas-cli login`.
4. Run `npx eas-cli build --platform android --profile preview`.
5. Download the APK from the EAS build page.

GitHub Actions can run the same build when the repository secret `EXPO_TOKEN` is configured.

## Offline model
The app downloads a compatible GGUF model on first setup. Internet is required for the initial download; after the model is downloaded and loaded, local inference can run offline. Model performance depends on device RAM, CPU, storage, and thermal limits.

## Security
Never commit API keys. Store service credentials in secure device storage or server-side secrets. Connectors are disabled until explicitly configured. Do not expose provider secrets in the APK.
