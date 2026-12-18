# Daily Self Care

An Android daily self-care and wellness habit tracking application built in Java using Android Studio.

## Features
- **Login & Session Persistence:** Sign in with email/username or quick demo access using `SharedPreferences`, plus a `Sign Out` option.
- **Self-Care Routine Management:** Create, view, toggle completion status (`Pending` / `Completed`), and delete entries backed by a local **Room Database**.
- **Quick Presets & Progress Summary:** One-tap habit presets (`Hydrate`, `15m Walk`, `Journal`) and a live completion counter on the home screen.
- **Custom Visual Theme:** Styled with a **Purple, Pink, Blue, and Green** palette, custom rounded card/pill drawables, and a custom lotus vector logo (`ic_selfcare_logo.xml`).

## Tech Stack
- **Language:** Java
- **UI & Layout:** XML Layouts, `ViewBinding`, Custom Shape & Vector Drawables
- **Local Storage:** Room Database (`AppDatabase`, `SelfCareDao`, `SelfCareEntry`), `SharedPreferences`
- **Background Execution:** `ExecutorService`

## Screens
- `LoginActivity` — Sign-in screen with quick demo login.
- `MainActivity` — Progress banner, completion counter, and `RecyclerView` list of routines.
- `AddEntryActivity` — Add new entries with quick presets and reflection notes.
- `DetailActivity` — Inspect full entry details, toggle completion status, or delete an entry.
