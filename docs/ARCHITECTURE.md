# Architecture and delivery plan

## Implemented foundation in this revision
- Jetpack Compose Sorani UI and 48-module catalog.
- Android chat client using OkHttp.
- Vercel serverless endpoint at api/chat.js proxies requests to Gemini; GEMINI_API_KEY is read only from server environment.
- Android TextToSpeech output and speech-recognition intent.
- Backend URL can be configured in app Settings.

## Important status
The 48 catalog entries are planned modules, not 48 completed integrations. The current working slice is Gemini chat wiring and Android speech integration. Gemini requires a deployed Vercel backend and a valid server-side key. TTS language availability depends on installed Android engines and voice data.

## Next architecture steps
- Add authentication (e.g. Supabase Auth) and durable rate limiting before public backend rollout.
- Add Room for local history and encrypted credential/session storage.
- Add module-specific repositories and ViewModels, runtime permission flows, tests and error states.
- Add OAuth integrations separately for Gmail and supported social platform APIs.
- Add live data providers with source attribution and freshness checks.

## Safety
Require confirmation before sending messages, publishing content, deleting/moving user files, or initiating financial transactions. Provide a global stop control for active agent jobs. Log actions transparently and allow the user to inspect and clear history.

## Platform limits
Android Accessibility only permits user-authorized, policy-compliant actions. Camera, microphone, location and screen capture require explicit permission. Background tasks are subject to Android execution and battery limits. Third-party services require credentials, API scopes and sometimes app review.

## Offline scope
Offline mode is limited to local functions that Android permits. Web research, live market data, social integrations and hosted AI require connectivity.
