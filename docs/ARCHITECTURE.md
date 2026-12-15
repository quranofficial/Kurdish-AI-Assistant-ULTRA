# Architecture and delivery plan

## App layers
- Compose UI: Sorani RTL-ready screens and accessible controls.
- Presentation: ViewModels and UI state.
- Domain: use cases, feature contracts, confirmation policy.
- Data: repositories and remote/local data sources.
- Backend: authenticated API proxy; provider secrets never ship in the APK.

## Feature rollout
All 48 planned systems are listed in `FeatureCatalog.kt`. A catalog entry is not a claim that the feature is already implemented. Each feature must gain its own implementation, permission rationale, tests, error states and documentation before it is marked available.

## Required integrations
- AI chat / speech: approved provider API and server-side credentials.
- Gmail: Google OAuth with minimum scopes.
- Social publishing: platform APIs, app review and account eligibility.
- Android device actions: user-enabled Accessibility service and Android system restrictions.
- Location, camera, microphone and notifications: runtime permission and clear user intent.
- Live finance data: attributed data source; never fabricate quotes.

## Safety
Require confirmation before sending messages, publishing content, deleting/moving user files, or initiating financial transactions. Provide a global stop control for active agent jobs. Log actions transparently and allow the user to inspect and clear history.

## Offline scope
Offline mode is limited to local functions that Android permits. Web research, live market data, social integrations and hosted AI require connectivity.
