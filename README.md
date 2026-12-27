# CineNexus — Native Android Cinema Catalog, Reviews & AI Studio

CineNexus is a native Android application built with **Kotlin**, **Jetpack Compose**, and **Material 3**, adapted from the CineNexus editorial movie catalog reference into a touch-first mobile and tablet experience.

## Features Implemented

- **Discover**: 30 curated Indian, Hollywood, Avengers, World Cinema, and 2026–2028 upcoming titles with Featured Spotlight carousel, inline AI Picks For You shelf, global search, voice search, natural-language AI Smart Search with saved Smart Filter shortcuts, genre and language filters, and sorting.
- **CineNexus Live (TMDB v3)**: Trending, Now Playing, Upcoming, Telugu, Hindi, Tamil, and Kannada/Malayalam feeds backed by Retrofit + OkHttp + Moshi with pagination, Room offline caching, and graceful sample fallback when unconfigured or offline.
- **Movie Details**: Poster & scene gallery lightbox, synopsis, genres, release countdown, official YouTube trailers, regional Where to Watch (OTT) availability (`IN`, `US`, `GB`, `CA`, `AU`), Box Office & ROI with instant `USD $` / `INR ₹` toggle, studios/countries, clickable Directors/Producers/Cast profiles, AI Critic Consensus with Text-to-Speech, 1–10 ratings & written reviews with AI Co-Writer drafting, and Helpful review votes.
- **Cast & Crew**: Searchable Actors, Directors, and Producers directory with role filters and detailed Person Profile screens showing biographies, portrait galleries, and clickable filmographies.
- **Watchlist**: Save/remove curated or live TMDB titles with Flat and Smart Groups views, offline Room persistence, and Firebase Firestore cloud sync when signed in.
- **Upcoming Releases ("Notify Me")**: Track upcoming films, view live release countdowns, check TMDB for trailer/OTT/date updates, and receive Android notifications (gated by runtime `POST_NOTIFICATIONS` permission on Android 13+ and dispatched only when verified live updates are detected).
- **AI Studio**: 4-tab suite (**Chat**, **For You** mood tuner, **Voice** via Android Speech Recognition + Text-to-Speech, and **Story Lab** with Deep Themes, What If?, and 60s Reel scripts).
- **Settings & Visual Studio**: Editorial Light & Dark themes, all **6 procedural Compose Canvas Texture Studio themes** (*Autumn Canopy*, *Noir Celluloid*, *Broadsheet Press*, *35mm Film Dust*, *Stucco Plaster*, *Crumpled Paper*) with matched bundled Google Fonts and intensity control, **Liquid Glass** translucent frosted surfaces, language/currency/OTT region preferences, motion intensity (`Kinetic` / `Subtle` + Android reduced-motion support), Google Sign-In, and Android Keystore-encrypted API credential management.

## Architecture

- **UI**: Jetpack Compose + Material 3, edge-to-edge layout (`enableEdgeToEdge()`), adaptive `NavigationBar` (phones) and `NavigationRail` (tablets/foldables), Navigation Compose.
- **State**: MVVM (`CineNexusViewModel`) with `StateFlow` and `collectAsStateWithLifecycle`.
- **Persistence**:
  - **Room** (`CineNexusDatabase`) for offline-first Watchlist, Reviews, Helpful Votes, Upcoming Alerts, Smart Filters, and cached TMDB movies.
  - **Firebase Firestore + Firebase Auth (Google Sign-In via Jetpack Credential Manager)** for durable per-user cloud sync under `/users/{userId}/...`, protected by verified zero-trust `firestore.rules`.
  - **Jetpack DataStore** (`PreferencesRepository`) for visual, locale, motion, and AI provider preferences.
  - **Android Keystore (AES-256-GCM)** (`KeystoreVault`) for optional user-supplied credentials.
- **AI**: `CineNexusAiEngine` / `AiRepository` supporting built-in **Firebase AI Logic** (`Firebase.ai` with Gemini primary + fallback models, no client API key needed) plus optional user-supplied Gemini or Groq API keys.

## Credentials & Setup

1. **Firebase (Already Provisioned for AI Studio)**:
   - `app/google-services.json`, `app/src/main/res/values/firebase_applet_config.xml`, and `firestore.rules` are pre-configured for Firebase Auth (Google Sign-In), Firestore cloud sync, App Check, and Firebase AI Logic (Gemini).
2. **TMDB v3 API (Required for Live Feeds, Live Search, Trailers & Streaming Availability)**:
   - Option A (Recommended for testing in-app): Open **Settings → API Credentials (Keystore Vault)** inside the app and enter your TMDB v3 API Key or Read Access Token (Bearer). Credentials are encrypted locally with Android Keystore.
   - Option B (Build-time secrets in AI Studio): Add `TMDB_API_KEY` and/or `TMDB_READ_TOKEN` in the **Secrets panel in AI Studio** (see `.env.example`).
3. **Optional User AI Keys**:
   - Built-in Gemini works out of the box via Firebase AI Logic with no key required.
   - If you prefer to use your own Gemini or Groq API key, enter it in **Settings → API Credentials (Keystore Vault)** and switch **AI Studio Provider** accordingly.

> **Production Security Note**: Never hardcode API keys in source code or commit secrets to version control. Even though user-supplied keys are encrypted on-device with Android Keystore, **a production consumer app should route third-party API requests (TMDB, Groq, or custom LLM endpoints) through a backend proxy server** rather than embedding or holding raw API keys on client devices.

## Known Limitations & Honest Scope

- **Authentication**: Only real **Google Sign-In** (Jetpack Credential Manager + Firebase Auth) is connected. Other social buttons (Apple, Facebook, Instagram, X) and Phone/Email OTP flows from the web prototype are intentionally omitted rather than simulated. Full **Guest Mode** remains available offline via Room.
- **TMDB Live Data**: Without TMDB credentials or network connectivity, Live Releases and global search display clear status banners and fall back cleanly to offline cached/curated catalog data.
- **AI Features**: All AI Studio responses, Smart Filters, AI Review Co-Writer drafts, and Critic Consensus summaries require an active network connection and a configured provider (Firebase AI Logic or a user-supplied Gemini/Groq key). No responses are fabricated offline.
- **Voice Features**: Voice search and Voice AI use Android's system speech recognition (`RecognizerIntent`) and `TextToSpeech`; devices/emulators without a speech recognizer service can still type queries directly.

## Build & Run

```bash
# Build debug APK
./gradlew :app:assembleDebug

# Run local JVM unit tests
./gradlew :app:testDebugUnitTest
```
