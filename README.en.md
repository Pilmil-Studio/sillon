# Sillon

[Français](README.fr.md) · **English**

[![Build](https://github.com/Pilmil-Studio/sillon/actions/workflows/android.yml/badge.svg)](https://github.com/Pilmil-Studio/sillon/actions/workflows/android.yml)
[![License: MPL 2.0](https://img.shields.io/badge/License-MPL_2.0-brightgreen.svg)](LICENSE)
[![Offline](https://img.shields.io/badge/Network-100%25%20Offline-orange.svg)](app/src/main/AndroidManifest.xml)
[![Android](https://img.shields.io/badge/Android-8.0%2B-brightgreen.svg)](app/build.gradle.kts)

<p align="center">
  <img src="docs/marketing/out/en/readme_banner.png" alt="Sillon — Offline vegetable garden planner and frost-based sowing calendar." width="100%">
</p>

Sillon is a free, open-source vegetable garden planner for Android with no account, no ads and no Internet permission. It calculates fortnightly sowing, transplanting and harvest tasks from your local last-frost date, organizes raised beds or balcony pots, labels companion-planting evidence honestly, tracks 4-year crop rotations and offers on-device leaf screening for common issues.

**[Website](https://sillon.pilmil.org/en/)** · **[Google Play](https://play.google.com/store/apps/details?id=fr.pilmil.sillon)** · **[Download APK](https://github.com/Pilmil-Studio/sillon/releases/latest)** · [Privacy](https://sillon.pilmil.org/en/privacy.html) · [Sources (FR)](https://sillon.pilmil.org/sources.html)

## Screenshots

<p align="center"><img src="docs/captures/s1.webp" width="150" alt="Fortnightly garden tasks"> <img src="docs/captures/s2.webp" width="150" alt="Garden bed layout"> <img src="docs/captures/s3.webp" width="150" alt="Plant encyclopedia"> <img src="docs/captures/s4.webp" width="150" alt="Plant sheet"> <img src="docs/captures/s5.webp" width="150" alt="Plant doctor"> <img src="docs/captures/s6.webp" width="150" alt="Settings"></p>

## What Sillon does

- **Last-frost sowing calendar.** Indoor starts, direct sowing, transplanting and harvests adjust automatically to your custom last-frost date anywhere in the world, or to one of 104 preloaded French temperate and tropical territories. Median dates are guidelines you can fine-tune to the day.
- **Bed, balcony and indoor planner.** Square-foot beds, row beds, pots and windowsills with indoor light estimation and three views: perspective, flat grid and an accessible structured list.
- **Evidence-tagged companion planting.** 223 plant relationships (141 beneficial, 82 to avoid), each tagged with its evidence level: supported by trials, plausible but under-studied, or gardening tradition. Claims contradicted by open trials (such as broad olfactory masking by aromatic herbs) were removed. Details in [`docs/sources-compagnonnage.md`](docs/sources-compagnonnage.md).
- **4-year crop rotation.** Flags same-family repeats and persistent diseases (late blight, early blight) recorded in a bed square's journal.
- **73 vegetable, herb and flower sheets.** Square-foot density, row spacing, germination temperatures, watering, sun exposure and practical growing advice.
- **Plant health guide and on-device screening.** Symptom-based key covering 21 common garden diseases and pests with organic remedies, plus optional local photo screening (indicative aid: photos never leave the device and are immediately discarded, and uncertain results explicitly say so). Journal follow-ups include optional local reminders.

## Languages and privacy

- **6 languages:** English, French, German, Spanish, Italian and Dutch (complete English and French catalogs for all 73 vegetables, 223 companion notes and 21 diseases).
- **No Internet permission.** Only optional camera access and notifications (when you enable reminders) are declared.
- **Local backups** in encrypted `.pilmil` (AES-256-GCM), re-importable JSON and CSV formats.

## Build and test

```sh
git submodule update --init --recursive
./gradlew testDebugUnitTest :app:lintDebug
```

Licensed under [MPL-2.0](LICENSE). Architecture notes: [`documentation/ARCHITECTURE.md`](documentation/ARCHITECTURE.md).
