# Changelog

All notable changes to **Udaya Panchannam** are documented here.

## [0.1.0-beta.2] - 2026-12-27

### Added
- **Native home-screen widgets:** Replaced Glance widgets with native `AppWidgetProvider` + `RemoteViews` XML layouts for all 4 widget sizes (`4×1`, `2×2`, `4×2`, `4×3`) with **Light**, **Dark**, and **Transparent** themes.
- **Transparent widget contrast:** Added hardware drop shadows (`UdayaWidgetShadowText`) so text stays legible over bright or busy wallpapers.
- **Calendar lunar markers:** Added a localized two-row legend for **Purnima** (filled gold disc), **Amavasya** (outlined ring), major festivals (`★`), Vrats, India, and Public holidays.
- **Dynamic app version in About:** Settings > About now reads `versionName` directly from Android `PackageManager`.

### Changed
- **Simplified, cleaner Calendar grid:** Removed `K.`, `S.`, `Ama`, `Pur`, and Paksha numerals from calendar day cells; enlarged and bolded calendar dates (`17sp` SemiBold / Bold for today & selected) for quick scanning.
- **Minimal Material 3 top bar:** Removed the repeated full app title from top-level tabs (**Today**, **Calendar**, **Holidays**) to give a sleek single-row header with the location pill on the left and reclaim vertical space; full app name (`Udaya Panchannam` / `उदय पंचांगम`) now lives in **Settings > About**.
- **Today screen clarity:** Enlarged Lunar Month / Paksha (`16sp`) and illumination percentage (`14sp`), moved the luminous moon phase icon to the top-right corner, separated the sunrise-to-sunset progress arc directly between **Sunrise** and **Sunset**, and added subtle sage-green / muted-rose semantic tints to **Abhijit Muhurat** and **Rahu Kaal** tiles (Light & Dark).
- **Brighter Moon Phase icons:** Fixed light-mode Dynamic Color contrast so `LunarPhaseIcon` renders a warm ivory-gold illuminated face over a dark shadow disc on Hero and Selected Day cards, while preserving the subtle theme-tinted Moonrise icon.
- **Simplified Hindi localization:** Updated Hindi UI and month strings to modern simplified spellings (`उदय पंचांगम`, `पंचांग विवरण`, `चंद्रोदय`, `चंद्रास्त`, `पंचमी`, `सितंबर`, `नवंबर`, `दिसंबर`, `व्रत`, `भारत`, `पूर्णिमा`, `अमावस्या`, `चयनित दिन`).
- **Streamlined widgets & previews:** Removed Paksha and Nakshatra clutter from widgets, bumped widget font sizes for readability, equalized Light/Dark/Transparent preview container sizes, and removed the `Jetpack Glance · Material You` subtitle.

### Fixed
- Fixed **Holidays** tab always starting at November 2026 instead of today onwards (now auto-positions at today's upcoming events while keeping past events accessible by scrolling up, with header/search/filters pinned above).
- Fixed `4×1` widget content stretching and clipping out of margins over time.
- Fixed Transparent widget preview appearing larger than Light and Dark previews.

## [0.1.0-beta.1] - 2026-12-25

### Added
- Initial beta release of **Udaya Panchannam** with offline Jean Meeus Panchang engine, dual-date Calendar, Holidays & Vrats explorer, 8 regional languages, Material You theming, and 4 home-screen widgets.
