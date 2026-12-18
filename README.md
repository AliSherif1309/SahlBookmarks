# SahlBookmarks (سهل للروابط)

Offline-first Android bookmark, YouTube link, and text snippet saver in the Sahl Apps suite.

## Features (Phase 1 + Phase 2 MVP)
- **100% Offline-First**: Zero login, zero cloud dependency, zero unnecessary permissions, powered by Room SQLite.
- **URL Cleaner & Auto-Classifier**: Automatically strips tracking parameters (`utm_*`, `si`, `fbclid`, `igshid`, `ref`, `feature`, `pp`) and classifies entries into **YouTube**, **Links**, or **Snippets**.
- **Share to Save**: Lightweight transparent Activity (`ACTION_SEND`, `text/plain`) opens a compact Material 3 Bottom Sheet over the source app (YouTube, Chrome, Telegram, etc.) with 1-tap tag chips, quick tag creation, note field, and instant Save.
- **Inbox & Archive UI**: Dark-emerald (`#091E18`) & gold (`#E5BC54`) Material 3 interface with instant search across title, domain, URL, snippet text, note, and tag names; type filter tabs; tag filter chips; star/open/copy/archive with Undo snackbar; and full English + Arabic (RTL) localization.

## Build & Test
```bash
./gradlew testDebugUnitTest :app:assembleDebug
```
