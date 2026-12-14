<div align="center">

<!-- Animated Terminal / Pixel Typing Banner -->
<a href="#features">
  <img src="https://readme-typing-svg.demolab.com?font=Silkscreen&weight=700&size=24&duration=2600&pause=900&color=B76EFC&center=true&vCenter=true&width=720&height=55&lines=searching+for+a+streak+that+doesnt+exist;STREAK+NOT+FOUND...;can+you+lock+in%3F;100%25+offline+%E2%80%A2+1.93+MB+native+android" alt="searching for a streak that doesnt exist" />
</a>

<p>
  <strong>A deadpan, encouraging, 100% offline Minecraft-themed habit, course, document &amp; monthly KPI tracker for Android.</strong><br/>
  <sub>Launcher &amp; widget label: <code>streak not found</code> • No accounts • No ads • No cloud • Zero <code>INTERNET</code> permission</sub>
</p>

<!-- Badges -->
<p>
  <img src="https://img.shields.io/badge/100%25_Offline-No_Internet_Perm-5D9B3B?style=for-the-badge&logo=android&logoColor=white" alt="100% Offline" />
  <img src="https://img.shields.io/badge/Release_APK-1.93_MB-7B2FBE?style=for-the-badge" alt="Release APK 1.93 MB" />
  <img src="https://img.shields.io/badge/Android-8.0%2B_(API_26)-26262C?style=for-the-badge&logo=android&logoColor=80FF20" alt="Android 8.0+" />
  <img src="https://img.shields.io/badge/Kotlin-2.0-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white" alt="Kotlin 2.0" />
  <img src="https://img.shields.io/badge/Jetpack_Compose-UI_%2B_Glance-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white" alt="Jetpack Compose" />
  <img src="https://img.shields.io/badge/PRs-Welcome-80FF20?style=for-the-badge&labelColor=1B1B1F" alt="PRs Welcome" />
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-MIT_(Non--Commercial_Fan_Project)-D4AF37?style=for-the-badge&labelColor=1B1B1F" alt="MIT License" /></a>
</p>

<!-- Animated Pixel-Art Hero Banner (click through for full-res SVG) -->
<a href="docs/hero-banner.svg?v=1">
  <img src="docs/hero-banner.gif?v=1" width="920" alt="Main, Py Glace, Wembu, and Mace pixel mascots standing on Minecraft grass blocks" />
</a>

<sub><em>Custom code-drawn pixel-art banner (zero external PNGs) — click the GIF to view the full-resolution <a href="docs/hero-banner.svg">animated SVG</a>.</em></sub>

</div>

---

## What is this?

`searching for a streak that doesnt exist` is a tiny, zero-bloat native Android tracker styled like classic Minecraft inventory UI: stone-grey 3D bevel panels, strict square `0dp` corners, hard pixel shadows, `#7B2FBE` headband-purple accents, and one solitary soft oval speech bubble where your pixel mascot tells you to lock in.

Nothing is pre-filled with generic grind — **every habit, course, document, and monthly KPI is crafted by you** and stored strictly in a local SQLite (Room) database on your phone.

---

## Features

- **Home & 9-Slot Inventory Hotbar**
  - `STREAK NOT FOUND` at 0, `STREAK FOUND: n` with an RGB-split counter once you check in.
  - XP level bar (10-segment lime bar), deterministic daily mascot dialogue, and a **9-slot interactive hotbar** for one-tap daily/weekly habit check-ins.
- **3 Focused Tabs (`LEARN` / `DOCS` / `KPIs`)**
  - **LEARN (`py glace`):** Track courses by source (`IFS Academy`, `OmniByte`, or your own custom sources) with `+1 episode` and `undo`.
  - **DOCS (`wembu`):** Add reading items by title only; tap any block on the **10-block progress bar** (or `-10%` / `+10%`). Unlocks a **gold bevel frame at 100%**.
  - **KPIs (`mace`):** Monthly checklist with points earned/total, weighted completion (`sum(done weight) / sum(all weight)`), automatic redstone warning when weights ≠ 100%, and **Monthly Summary + Archive & Reset**.
- **Zero-PNG Pixel Art Engine**
  - **4 custom pixel mascots** (`Main`, `Mace`, `Py Glace`, `Wembu` — each with `idle`, `celebrating`, `slumped`, and `head` poses) + **10 pixel item icons** rendered directly on Compose `Canvas` with nearest-neighbor scaling. Zero raster PNG/JPG assets shipped in the APK.
- **Grass & Cracked-Dirt Heatmap (`Detail`)**
  - 28-day scrollable chunks showing grass blocks for completed days, diagonally cracked dirt for missed days, plus Current / Best / Total stats.
- **7 Minecraft Advancements (`Badges`)**
  - Animated `Advancement Made!` toasts: *Taking Inventory* (1st check-in), *Getting Wood* (3d), *Stone Age* (7d), *Acquire Hardware* (14d), *Diamonds!* (30d), *Unstable* (100d), and *Full Hotbar* (all 9 hotbar slots in one day).
- **Flows & Gentle Offline Reminders**
  - 3-step first-launch Onboarding (`"i am you. day 1."`), Check-In Success XP celebration, **Evening-at-Risk** night-sky hero after `18:00`, **Respawn** screen after a broken streak (`"you respawned. keep inventory is on."`), plus optional daily & 18:00 WorkManager reminders that stay silent if you already checked in.
- **Home Screen Widgets (Jetpack Glance — Light & Dark)**
  - **`1x1`**: Mascot head + pixel-digit streak counter.
  - **`2x1`**: Streak counter + your **top 2 courses** with live **`+1` episode** buttons.
  - **`4x2`**: Mascot + bubble, streak + KPI weighted % bar, **9-slot interactive hotbar**, and top 2 courses / next-up doc (`+1` / `+10%`).
  - Updates immediately after any check-in and automatically at midnight rollover.
- **Offline JSON Backup & Restore**
  - Export or import your entire Room database as portable JSON anytime from `config`.

---

## Storage & Memory Footprint Over Time

Because the app is **100% offline** (no analytics SDKs, no ads, no image-caching libraries, no network stack, and R8 + resource shrinking enabled), it stays featherweight even after years of daily use:

| Metric | Footprint | Notes |
| :--- | :--- | :--- |
| **Signed Release APK** | **`1.93 MB`** | R8 minified + shrunk (`~13 MB` only in unminified Android Studio debug builds) |
| **Installed App Size** | **`~4–6 MB`** | After Android ART optimization on device |
| **Database Growth (1 Year)** | **`~0.4 MB`** | ~10 logged actions/day × 365 days = ~3,650 SQLite rows (~100 B/row) |
| **Database Growth (5 Years)** | **`< 3 MB`** | Includes 100+ courses/docs/KPIs & 60 monthly KPI archive snapshots |
| **Active RAM Usage** | **`~45–80 MB`** | Single-Activity Compose UI with zero bitmap caches |
| **Background RAM / Battery** | **`~0 MB` idle** | No persistent background service; WorkManager wakes briefly (~100 ms) only for scheduled reminders / midnight widget refresh |
| **Network / Mobile Data** | **`0 bytes`** | `android.permission.INTERNET` is not even declared in the manifest |

---

## Software & Tech Stack Used

| Layer | Technology |
| :--- | :--- |
| **Language** | Kotlin `2.0.21` (pure-Kotlin `domain/` engine with zero `android.*` imports) |
| **UI Framework** | Jetpack Compose (BOM `2024.12.01`), Material 3, Navigation Compose `2.8.5` |
| **Home Screen Widgets** | Jetpack Glance `1.1.1` (`glance-appwidget`) + `< 1 KB` XML bevel & pixel vector drawables |
| **Local Database** | AndroidX Room `2.6.1` (SQLite) + KSP `2.0.21-1.0.28` |
| **Background Scheduling** | AndroidX WorkManager `2.9.1` (offline reminders & midnight rollover) |
| **Serialization** | `kotlinx-serialization-json` `1.7.3` (offline JSON backup & KPI archive snapshots) |
| **Pixel Font** | [Silkscreen](https://fonts.google.com/specimen/Silkscreen) Regular (`11 KB` compressed in APK) + system SansSerif & Monospace |
| **Build & Shrinking** | Android Gradle Plugin `8.7.3`, Gradle `8.11.1`, JDK 17, R8 full mode + `shrinkResources` |
| **Testing** | JUnit 4 + `kotlinx-coroutines-test` (`30` pure-JVM domain unit tests covering DST, timezones, rollovers, weekly goals, KPI math, and bounds) |

---

## Install the APK (Android 8.0+)

### Option 1: Direct Install from GitHub Releases
1. Download `app-release.apk` (`1.93 MB`) from the **Releases** tab.
2. Open the downloaded APK on your Android phone (allow *"Install unknown apps"* for your browser/file manager if prompted).
3. Tap **Install** — no internet connection or sign-in required.

### Option 2: Sideload via ADB (USB Debugging)
```bash
adb install -r app/build/outputs/apk/release/app-release.apk
```

---

## Build From Source

1. Clone the repository and open it in **Android Studio** (JDK 17 required for Gradle `8.11.1`).
2. Run the pure-Kotlin JVM unit tests:
   ```bash
   ./gradlew testDebugUnitTest
   ```
3. Build a minified Release APK:
   ```bash
   ./gradlew assembleRelease
   ```
   *(Optional signing: create a local `keystore.properties` pointing to your `.jks` file; both are gitignored.)*
4. **Debug-only test tools:** Debug builds include a hidden **Debug Tooling** screen (`config` → red `DEBUG` badge or tap `streak.exe` 5×) to shift "today" via the `AppClock` abstraction, force Evening-at-Risk, simulate a broken streak (Respawn), and fire notifications immediately. It compiles to **0 bytes** in release builds.

---

<div align="center">
  <img src="docs/grass-strip.svg" width="920" alt="Minecraft grass and cracked dirt streak heatmap divider" />
</div>

## Open to Improvements & Contributions

This project is **open to improvements, ideas, and PRs**! Some fun ideas if you want to contribute:
- Additional pixel mascots or unlockable hotbar themes (pure Canvas / `< 5 KB` vector drawables only — keep the Release APK well under 8 MB!).
- Optional CSV/Markdown export for monthly KPI archives.
- Custom reminder times per individual habit.
- Accessibility & tablet/foldable layout polish.

Please keep any contributions **100% offline** (no `INTERNET` permission, no telemetry, no third-party image libraries) and add JVM unit tests for any new `domain/` logic.

---

## License & Minecraft Shout-Out

- **Code License:** Released under the [MIT License](LICENSE).
- **Minecraft-Inspired Fan Project Notice:** Inspired by Minecraft's iconic inventory UI, grass blocks, advancements, and SMP meme culture. Built purely as a **free, non-commercial, 100% offline** personal & community habit tracker — no monetization, no ads, no paid distribution. All pixel mascots and UI panels are original code-drawn recreations.
- *NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.*
