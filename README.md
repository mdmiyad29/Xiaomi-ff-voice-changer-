# Turbo Voice (Xiaomi Game Turbo & Voice Sidebar)

Native Android application rewritten in Kotlin and Jetpack Compose, replacing the original WebView/HTML implementation while preserving all features.

## Features

- **System-Wide Floating Overlay Sidebar**: Foreground service (`FloatingSidebarService`) displaying an edge-docked orange handle and quick-access floating panel over games and other apps.
- **In-App Game Turbo Sidebar**: Edge handle and swipe-to-open drawer synchronized with the main dashboard.
- **Real-Time Native Voice Changer**: Low-latency `AudioRecord` / `AudioTrack` DSP engine supporting 6 presets (`Normal`, `Girl / Sweet`, `Deep / Monster`, `Robot / Sci-Fi`, `Kid / Chipmunk`, `Hall Echo`), real-time pitch shifting (`0.65x`–`1.45x`), tone EQ (`350 Hz`–`4500 Hz`), and live audio level metering.
- **Game Launcher & RAM Boost**: Direct launch for Free Fire / Free Fire MAX (`com.dts.freefireth`, `com.dts.freefiremax`) and quick RAM boost action.
