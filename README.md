<div align="center">

<!-- Animated Pixel Typing Banner -->
<a href="#whats-inside">
  <img src="https://readme-typing-svg.demolab.com?font=Silkscreen&weight=700&size=24&duration=2600&pause=900&color=B76EFC&center=true&vCenter=true&width=720&height=55&lines=searching+for+a+streak+that+doesnt+exist;can+you+lock+in%3F;100%25+offline+%E2%80%A2+1.93+MB+apk;keep+inventory+is+on." alt="searching for a streak that doesnt exist" />
</a>

<p>
  <strong>A deadpan, encouraging, 100% offline Minecraft-inspired habit &amp; study tracker for Android.</strong><br/>
  <sub>No accounts • No ads • No cloud • Tiny <strong>1.93 MB</strong> APK • Your data stays on your phone</sub>
</p>

<!-- Badges -->
<p>
  <img src="https://img.shields.io/badge/100%25_Offline-Zero_Internet-5D9B3B?style=for-the-badge&logo=android&logoColor=white" alt="100% Offline" />
  <img src="https://img.shields.io/badge/APK_Size-1.93_MB-7B2FBE?style=for-the-badge" alt="1.93 MB APK" />
  <img src="https://img.shields.io/badge/Android-8.0%2B-26262C?style=for-the-badge&logo=android&logoColor=80FF20" alt="Android 8.0+" />
  <img src="https://img.shields.io/badge/Open_to-Improvements-80FF20?style=for-the-badge&labelColor=1B1B1F" alt="Open to Improvements" />
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-MIT-D4AF37?style=for-the-badge&labelColor=1B1B1F" alt="MIT License" /></a>
</p>

<!-- Animated Pixel-Art Hero Banner (click for full-res SVG) -->
<a href="docs/hero-banner.svg?v=1">
  <img src="docs/hero-banner.gif?v=1" width="920" alt="Main, Py Glace, Wembu, and Mace pixel mascots standing on Minecraft grass blocks" />
</a>

<sub><em>Click the banner to open the full-resolution <a href="docs/hero-banner.svg">animated SVG</a>.</em></sub>

</div>

---

## Why I Made This

Most habit apps want you to make an account, pay a subscription, and download 80 MB of bloat just to check off a box.

**`streak not found`** is the opposite:
- **100% Offline — Literally Zero Internet:** The app doesn't even ask for internet permission. No servers, no trackers, no sign-ups, no ads. Works on airplane mode forever.
- **Tiny Storage Footprint:** The signed APK is just **1.93 MB** (~4–6 MB installed). Even if you log 10 things every single day for a whole year, your database only grows by **~0.4 MB** — and stays under **3 MB after 5 years**. Zero background battery drain.
- **Easy Local Backup:** Switch phones or reset anytime with **one-tap JSON Export & Import** built right into Settings. Copy your backup, save it anywhere you like, and restore your whole world in seconds.
- **Keep Inventory Is On:** Miss a day and your streak resets with a deadpan Respawn screen — but your courses, docs, and monthly KPIs stay right where you left them.

---

## What's Inside

- **9-Slot Minecraft Hotbar** — Tap a slot to check in your daily/weekly habits, earn XP, and watch `STREAK NOT FOUND` flip to `STREAK FOUND: n`.
- **LEARN (`py glace`)** — Track courses by source (`IFS Academy`, `OmniByte`, or add your own) with `+1 episode` and `undo`.
- **DOCS (`wembu`)** — Add reading items by title and tap through a 10-block progress bar (`+10%` per block). Hit **100%** to unlock the **gold bevel frame**.
- **KPIs (`mace`)** — Monthly goals with points, weighted `%`, a redstone warning if weights don't add up to 100%, and **Monthly Summary + Archive & Reset**.
- **Grass & Cracked-Dirt Heatmap** — Green grass blocks for days you showed up, cracked dirt for days you missed.
- **7 Minecraft Advancements** — Sliding `Advancement Made!` popups from *Taking Inventory* (day 1) all the way to *Unstable* (day 100) and *Full Hotbar*.
- **Home Screen Widgets (`1x1`, `2x1`, `4x2`)** — Track your streak and tap **`+1`** on your **top 2 courses** or hotbar slots straight from your home screen, in Light or Dark mode.
- **Gentle Offline Nudges** — Optional daily reminder + an `18:00` nudge (*"night is coming. mobs spawn at dark. check in."*) that stays completely silent if you already checked in.

<div align="center">
  <img src="docs/grass-strip.svg" width="920" alt="Minecraft grass and cracked dirt streak heatmap divider" />
</div>

---

## Download & Install (Android 8.0+)

1. Go to the [**Releases**](../../releases) tab and download **`app-release.apk`** (**1.93 MB**).
2. Tap the file on your Android phone (allow *"Install unknown apps"* if prompted).
3. Open **`streak not found`** and craft your first habit, course, doc, or KPI.

---

## Feel Free to Improve It!

This project is completely open to improvements, forks, ideas, and pull requests! If you want to tweak it or make it your own, go for it:
- Add new pixel mascots, icons, or light/dark stone themes
- Add CSV/Markdown export for monthly KPI archives
- Add per-habit reminder times or tablet layouts
- Suggest a feature or report a bug in **Issues**

Just keep the core rule intact: **100% offline, tiny storage, and zero trackers.**

<details>
<summary><strong>For Developers: Tech Stack &amp; Build Commands</strong></summary>

- **Built with:** Kotlin 2.0, Jetpack Compose, Jetpack Glance (widgets), Room (local SQLite), WorkManager (offline reminders), Kotlinx Serialization (JSON backup), Silkscreen pixel font, R8 minification.
- **Run tests:** `./gradlew testDebugUnitTest` (30 pure-JVM unit tests covering streaks, DST, timezones, KPIs, and bounds)
- **Build Release APK:** `./gradlew assembleRelease` (JDK 17 required)
- **Sideload via ADB:** `adb install -r app/build/outputs/apk/release/app-release.apk`

</details>

---

## License & Minecraft Shout-Out

- **License:** [MIT License](LICENSE) — free to use, fork, and improve.
- **Minecraft-Inspired Fan Project:** Inspired by Minecraft's iconic inventory UI, grass blocks, advancements, and SMP meme culture. Made purely as a **free, non-commercial, 100% offline** app — no monetization, no ads, no paid distribution. All pixel mascots and UI panels are original code-drawn recreations.
- *NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.*
