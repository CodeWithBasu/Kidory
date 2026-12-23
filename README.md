<div align="center">

# kidory

### *Stories You Don't Just Read — You Step Inside.*

**An ultra-smooth, multi-sensory Android storytelling universe for every generation — from bedtime fables for kids to mythic epics and branching thrillers for adults.**

[![Platform](https://img.shields.io/badge/Platform-Android%207.0%2B%20(API%2024–36)-3DDC84?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com)
[![Language](https://img.shields.io/badge/Language-Kotlin%202.x-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![UI](https://img.shields.io/badge/UI-Jetpack%20Compose%20%2B%20Material%203-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)](https://developer.android.com/compose)
[![Frame Rate](https://img.shields.io/badge/Target-120Hz%20Zero--Jank-FF6B6B?style=for-the-badge)](#11-120hz-smoothness-memory--battery-blueprint)
[![Content](https://img.shields.io/badge/IP-100%25%20Original%20%26%20Public%20Domain-F5B041?style=for-the-badge)](#12-security-privacy--google-play-compliance)
[![Mode](https://img.shields.io/badge/Architecture-Offline--First-00C2A8?style=for-the-badge)](#10-offline-first-data--room-database-schema)

</div>

---

## Table of Contents

1. [Vision & Audience](#1-vision--audience)
2. [Which Language & Stack to Use (And Why)](#2-which-language--stack-to-use-and-why)
3. [Complete Feature Matrix (All Ages + Audio + Visuals)](#3-complete-feature-matrix)
4. [Design System — "Storybook Cinema"](#4-design-system--storybook-cinema)
5. [Screen-by-Screen Design & Wireframes](#5-screen-by-screen-design--wireframes)
6. [System Architecture & Diagrams](#6-system-architecture--diagrams)
7. [Interactive Story Engine & JSON Schema](#7-interactive-story-engine--json-schema)
8. [Dual-Track Audio & Adaptive Soundscape Engine](#8-dual-track-audio--adaptive-soundscape-engine)
9. [Family Co-Reading & Listen-Together Mode](#9-family-co-reading--listen-together-mode)
10. [Offline-First Data & Room Database Schema](#10-offline-first-data--room-database-schema)
11. [120Hz Smoothness, Memory & Battery Blueprint](#11-120hz-smoothness-memory--battery-blueprint)
12. [Security, Privacy & Google Play Compliance](#12-security-privacy--google-play-compliance)
13. [Project Folder Structure](#13-project-folder-structure)
14. [Getting Started, Build & Testing](#14-getting-started-build--testing)
15. [Phased Development Roadmap](#15-phased-development-roadmap)
16. [Content Ownership & License Notice](#16-content-ownership--license-notice)

---

## 1. Vision & Audience

**Kidory** reimagines reading and listening on Android. Instead of flat pages or cluttered feeds, every story behaves like a **living pocket theater**: layered artwork shifts with scroll depth, gentle ambient soundscapes (rain, temple bells, crackling campfires, night wind) crossfade seamlessly behind voice narration, kinetic typography breathes with the scene's mood, and interactive choices unlock alternate endings with tactile haptics.

### One App, Four Age Worlds (Zero Clutter)

| World | Ages | Content Tone | Signature Experience |
| :--- | :---: | :--- | :--- |
| **Tiny Tales** | 3–7 | Gentle bedtime fables, animal adventures, moral stories | Oversized illustration cards, word-by-word read-aloud highlight, auto sleep fade, Parental Gate |
| **Wonder Shelf** | 8–12 | Curiosity tales, science myths, friendly adventures | Light interactive choices (`2` paths), collectible story badges, reading streak rewards |
| **Mythic Epics** | 13+ / Family | Original retellings of public-domain epics (*Ramayan*, *Radha Krishna*, *Panchatantra*, Odia & Indian folklore) | Chapter arcs, dramatic narration + flute/temple ambience, illustrated character glossaries |
| **After Dark** | 16+ / Adults | Original mystery, cozy sci-fi, emotional dramas, late-night micro-fiction | Deep Obsidian OLED UI, full branching endings tree, ambient particle FX, headphones-recommended spatial mix |

### Languages at Launch
- **English** (Global reach)
- **Hindi** (`हिन्दी` — Devanagari script, huge Indian audience)
- **Odia** (`ଓଡ଼ିଆ` — underserved regional storytelling niche with strong loyalty)
- *Architecture supports adding Bengali, Tamil, Telugu, Marathi, and Punjabi via drop-in JSON packs without code changes.*

---

## 2. Which Language & Stack to Use (And Why)

If the goal is **120Hz buttery transitions, minimal APK size, crisp custom animations, rock-solid background audio, zero GC stutter, and first-try Google Play approval**, **native Kotlin + Jetpack Compose** is the clear winner.

### Platform & Language Comparison

| Criteria | Kotlin + Jetpack Compose *(Recommended)* | Flutter (Dart) | React Native (JS/TS) | Unity (C#) |
| :--- | :--- | :--- | :--- | :--- |
| **120Hz Transitions & Jank** | **Best** — native Skia/RenderNode + Predictive Back + `SharedTransitionLayout` | Very Good — extra engine runtime layer | Good — JS bridge/hermes overhead under heavy scroll + FX | Overkill — heavy battery drain |
| **Base APK / AAB Size** | **~5–9 MB** (R8 + resource shrinking) | ~18–25 MB minimum | ~20–30 MB minimum | ~35–60 MB minimum |
| **Background Audio + Lock Screen** | **First-class** (`Media3 ExoPlayer` + `MediaSessionService`) | Plugin wrappers | Plugin wrappers | Poor for background Android media |
| **Cold Start Time** | **< 450 ms** with Baseline Profiles | ~700–1100 ms | ~800–1400 ms | ~2000+ ms |
| **Indic Script Rendering (Hindi/Odia)** | **Native HarfBuzz / Android Font Fallback** | Good, larger bundled fonts | Good | Weak / complex setup |
| **Play Store Compliance & SDK 36** | **Day-1 official Google support** | Usually lags briefly | Often lags native updates | Heavy permissions / SDK updates |

### Recommended Production Tech Stack

| Layer | Technology | Purpose |
| :--- | :--- | :--- |
| **Language** | **Kotlin 2.x** (JVM 17) | Null-safe, expressive, coroutines-native |
| **UI Toolkit** | **Jetpack Compose + Material 3** | Declarative UI, custom Canvas FX, spring transitions, `SharedTransitionLayout` |
| **Async / State** | **Coroutines + StateFlow / SharedFlow** | Structured concurrency, zero callback hell, strict UDF |
| **Audio Engine** | **AndroidX Media3 (ExoPlayer + MediaSession)** | Dual-track narration + ambient sound loops, crossfades, lock-screen & Bluetooth controls |
| **Persistence** | **Room (SQLite) + Preferences DataStore** | Offline reading progress, unlocked endings, bookmarks, streaks, theme settings |
| **Serialization** | **kotlinx.serialization (JSON)** | Zero-reflection, ultra-fast parsing of branching story packs |
| **Image Loading** | **Coil 3 (WebP + hardware bitmaps)** | Memory-safe artwork decoding, disk cache, placeholder crossfade |
| **Performance** | **Baseline Profiles + Macrobenchmark + R8** | Ahead-of-time compilation, tiny binary, verified 120Hz frame pacing |
| **Testing** | **JUnit 4/5 + Turbine + Compose UI Test** | Branching engine correctness, Flow state transitions, critical UX smoke tests |
| **Optional Cloud** | **Firebase Storage / Hosting + Anonymous Sync** | Optional downloadable story packs, zero mandatory sign-in for MVP |
| **Build System** | **Gradle Kotlin DSL + Version Catalog (`libs.versions.toml`)** | Clean, reproducible dependency management |

---

## 3. Complete Feature Matrix

### 3.1 Multi-Sensory Reading & Watching
- **Beat-by-Beat Story Flow:** Scroll smoothly like a storybook or tap to advance dramatic beats at your own pace.
- **Kinetic Typography:** Fade-up arrival, emphasis highlights on dialogue, calm line pacing for bedtime reading.
- **Layered Parallax Stage:** Background sky, midground silhouette, and foreground accents glide at different scroll velocities (`graphicsLayer` only — zero relayout).
- **Zero-Allocation Ambient Particles:** Lightweight GPU `Canvas` renderer for gentle *rain streaks*, *fireflies*, *floating dust motes*, *lantern embers*, and *snow*.
- **Read-Aloud Sync Highlighting:** When narration plays, the active sentence glows gently in real time so kids and learners can follow along effortlessly.

### 3.2 Interactive Branching & Replayability
- **Meaningful Choices:** 2–3 floating choice cards appear at turning points, updating story flags/state variables (e.g., `courage += 1`, `met_hermit = true`).
- **Multiple Endings & Secret Routes:** Every interactive story tracks unlocked endings (`2 / 4 Endings Found`).
- **Visual Story Map:** Interactive node-graph showing visited chapters, locked branches (hints without spoilers), and instant rewind to any decision point.

### 3.3 Audio Theater (Listen Together or Hands-Free)
- **Dual-Track Mixer:** Independent **Narration Voice** and **Ambient World** volume sliders (`0–100%`).
- **Smart Voice Ducking:** Ambient rain/flute gently dips by `-4 dB` while a narrator speaks, then swells softly during dramatic pauses.
- **Sleep Timer with Audio Fade:** `5 / 15 / 30 / 45 / End of Chapter` timer smoothly fades both tracks to silence and dims the screen.
- **Background & Lock-Screen Controls:** Full Media3 notification, headset play/pause, Bluetooth metadata, and Android Auto friendly story chapters.

### 3.4 All-Ages & Family Features
- **Universal Library Filters:** Switch cleanly between `Tiny Tales`, `Wonder`, `Mythic Epics`, `After Dark`, and languages (`All | English | हिन्दी | ଓଡ଼ିଆ`).
- **Co-Reading Mode (Same Device):** Split narration prompts for parent + child (*"Parent reads gold lines · Child reads sky lines"*) — turns screen time into family time.
- **Optional Local-Network / Room Co-Listening:** Sync story audio & chapter turns with family members across devices (Phase 2).
- **Kid Mode & Parental Gate:** Math/hold-to-unlock gate protecting external links, age-world changes, settings, and future store packs.

### 3.5 Reading Habits & Offline Joy
- **100% Offline Starter Pack:** Ship 4–6 richly crafted stories bundled inside the app so it works instantly on first launch with **zero internet**.
- **Downloadable Story Packs:** Lightweight ZIP/JSON + WebP + OGG/Opus packs (each ~2–8 MB) verified by SHA-256 checksum.
- **Gentle Daily Streak & Bookmarks:** Non-stressful "Stories Finished" shelf, quotes saver (exportable 9:16 quote card PNG), and night-time reading reminders.

---

## 4. Design System — "Storybook Cinema"

Kiddoori merges the **warmth of a cloth-bound hardcover book** with the **fluid depth of modern cinema UI**.

### 4.1 Four Curated Reading & App Themes

| Token | Obsidian Night *(Default)* | Candlelight Sepia | Parchment Daylight | Starlight OLED *(Bedtime)* |
| :--- | :---: | :---: | :---: | :---: |
| `surfaceBase` | `#0B0A10` | `#1E1712` | `#FAF6EE` | `#000000` |
| `surfaceCard` | `#15131E` | `#2B211A` | `#F1EADD` | `#0D0D11` |
| `surfaceElevated` | `#201D2C` | `#382B22` | `#E7DEC9` | `#17171D` |
| `textPrimary` | `#F5F2EB` | `#F4E7D3` | `#1F1A14` | `#D8D3C8` |
| `textSecondary` | `#ABA5B8` | `#BDA88E` | `#5E5346` | `#87827A` |
| `accentPrimary` | `#F5B041` *(Lantern Gold)* | `#E08E45` *(Amber Wick)* | `#B5542B` *(Terracotta)* | `#8B9DFF` *(Moon Indigo)* |
| `accentSecondary` | `#FF7685` *(Rose Dusk)* | `#C96F53` *(Clay Rose)* | `#2D6A62` *(Forest Teal)* | `#5EEAD4` *(Soft Dew)* |
| `dividerSubtle` | `#FFFFFF1A` | `#F4E7D31A` | `#1F1A1414` | `#FFFFFF14` |
| `successMint` | `#34D399` | `#74C69D` | `#1E7A56` | `#52B788` |

> **Accessibility Rule:** Every body text pair maintains a minimum **WCAG AA contrast ratio (`>= 4.5:1`)** — and `Starlight OLED` keeps pure `#000000` backgrounds with lowered peak luminance to protect sleepy eyes at night.

### 4.2 Age-World Accent Moods
- **Tiny Tales:** Warm Buttercup `#FFD166` + Sky Mint `#73D2DE`
- **Wonder Shelf:** Teal Horizon `#2EC4B6` + Apricot `#FF9F1C`
- **Mythic Epics:** Saffron Gold `#F4A261` + Royal Maroon `#9E2A2B`
- **After Dark:** Lantern Gold `#F5B041` + Twilight Plum `#6D597A`

### 4.3 Typography Scale (Latin + Devanagari + Odia Ready)

| Style | Font Family | Size / Line Height | Weight | Usage |
| :--- | :--- | :---: | :---: | :--- |
| `displayStory` | **Literata / Playfair Display** *(Latin)* + **Noto Serif Devanagari / Noto Serif Oriya** | `30.sp / 36.sp` | Bold | Hero titles & chapter openers |
| `headlineSection` | **Plus Jakarta Sans** + **Noto Sans** fallback | `20.sp / 26.sp` | Bold | Home shelves, modal headers |
| `bodyStory` | **Literata** *(adjustable `15–24.sp`)* + **Noto Serif** Indic fallback | `18.sp / 31.sp` | Normal | Immersive reader prose (generous `1.72x` leading!) |
| `choiceLabel` | **Plus Jakarta Sans** | `15.sp / 20.sp` | SemiBold | Branching choice cards |
| `labelMeta` | **Plus Jakarta Sans** | `12.sp / 16.sp` | Medium | Duration, chapter count, language badge |

*Note: Indic scripts (Hindi Devanagari matras and Odia ascenders/descenders) need extra vertical breathing room — enforce `includeFontPadding = true` or explicit `lineHeight >= 1.7x` on story text so glyphs never clip.*

### 4.4 Motion & 120Hz Transition Physics

| Transition | Animation Spec | Feel |
| :--- | :--- | :--- |
| **Card → Story Detail** | `SharedTransitionLayout` (`spring(stiffness = 380f, dampingRatio = 0.86f)`) | Cover art flows effortlessly into the full-bleed header |
| **Page / Beat Reveal** | `fadeIn(220ms)` + `translationY(18.dp → 0.dp)` (`FastOutSlowInEasing`) | Words settle like ink drying on paper |
| **Mood Palette Shift** | `animateColorAsState(tween(900ms))` | Dawn/night chapter transitions melt gently |
| **Choice Card Press** | Scale `1.0 → 0.96 → 1.0` (`spring(dampingRatio = 0.65f)`) | Physical card tap response |
| **Ambient Audio Crossfade** | Equal-power curve (`cos/sin`) over `1800ms` | Seamless zero-pop scene shifts |
| **Reduced Motion Mode** | Checks `ANIMATOR_DURATION_SCALE == 0f` | Disables particles & parallax automatically |

### 4.5 Haptic Feedback Language
- **Soft Tick (`TEXT_HANDLE_MOVE`)**: Advancing to the next story beat (optional toggle)
- **Confirm Click (`CONFIRM`)**: Selecting a branching choice
- **Double Pulse**: Unlocking a new ending or finishing a chapter
- **Silent Mode**: Automatically suppressed when Bedtime Mode is active

### 4.6 Spatial Layout & Shapes
- **Cards:** `RoundedCornerShape(22.dp)` for hero cards, `18.dp` for shelves, `14.dp` for chips
- **Choices:** Full-width translucent rounded cards (`RoundedCornerShape(18.dp)`) with subtle `1.dp` top-lit border
- **Bottom Nav Bar:** Floating frosted pill (`62.dp` height, `CircleShape`, `4` clean tabs: `Home`, `Explore`, `Audio`, `Library`)

---

## 5. Screen-by-Screen Design & Wireframes

### 5.1 Onboarding — Age World & Language Picker
Shown once on first boot; takes < 5 seconds; **no forced login**.

```text
+------------------------------------------+
|                 [ Skip ]                 |
|                                          |
|              ( Lantern Mark )            |
|                 Kiddoori                 |
|       Stories you step right inside.     |
|                                          |
|  Who is reading today? (Neutral selector)|
|  [ Tiny Tales ]      [ Wonder Shelf ]    |
|  [ Mythic Epics ]    [ After Dark ]      |
|                                          |
|  Preferred Languages                     |
|  (✓ English)   (✓ हिन्दी)   ( ଓଡ଼ିଆ )    |
|                                          |
|        [   Start First Story   ]         |
+------------------------------------------+
```

### 5.2 Home (Discover Feed)
Calm, editorial, visual-first — **one hero story at a time**.

```text
+------------------------------------------+
| Kiddoori                 [Find] [Profile]|
| [All] [Kids] [Mythic] [Audio] [Bedtime]  |
+------------------------------------------+
| +--------------------------------------+ |
| |        TONIGHT'S FEATURED            | |
| |        (Full-bleed Parallax Art)     | |
| |                                      | |
| |  The Lantern Over Cuttack            | |
| |  Odia Folklore • 8 min • 4 Endings   | |
| |  [ ▶ Begin ]     [ 🎧 Listen ]       | |
| +--------------------------------------+ |
|                                          |
| Continue Reading                         |
| [Art]  Ramayan: Forest of Gold   62%  ▶  |
|                                          |
| Tonight's Moods                          |
| [ 🌙 Bedtime ] [ ✨ Epics ] [ 🔍 Mystery ]|
|                                          |
|      (  [Home]  Explore  Audio  Lib  )   |
+------------------------------------------+
```

### 5.3 Story Detail Sheet / Screen
Displays clear expectations before starting: age badge, runtime, audio availability, languages, endings progress, and download status.

```text
+------------------------------------------+
| ←                                 [ ♡ ]  |
|          (Blurred Hero Artwork)          |
|         [ MYTHIC • ALL AGES ]            |
|       The Flute by the Yamuna            |
|   Original retelling • By Basudev        |
|                                          |
|  [ 12 min ]  [ 🎧 Audio ]  [ 1/3 Endings]|
|  [ EN ]  [ HI ]  [ OR ]                  |
|                                          |
|  [ ▶ Read & Listen ]   [ ⤓ Save Offline ]|
|  [ 🌿 View Story Map ]                   |
|                                          |
|  Ambient World: River Breeze & Bansuri   |
|  About: A moonlit evening retold with... |
+------------------------------------------+
```

### 5.4 Immersive Story Reader *(Flagship Screen)*
Minimalist, edge-to-edge, auto-hiding chrome on tap.

```text
+------------------------------------------+
| ←  Ch. 2 • The Crossing     [Aa] [♫] [⋮] |  <- fades out while reading
|       ~~~~ Parallax Night Sky ~~~~       |
|       *   (gentle drifting fireflies)    |
|                                          |
|  The river held its breath. Somewhere    |
|  across the mist, a single earthen lamp  |
|  trembled against the monsoon wind.      |  <- active narration glow
|                                          |
|  "Do we wait until dawn," whispered Meera,|
|  "or trust the boatman's bell?"          |
|                                          |
|   +----------------------------------+   |
|   | Follow the boatman's bell        |   |  <- floating choice cards
|   +----------------------------------+   |
|   +----------------------------------+   |
|   | Light the lantern and wait       |   |
|   +----------------------------------+   |
|                                          |
|  [ ⏸  Voice ━━●─  Amb ━●──  🌙 15m ]     |  <- collapsible audio bar
+------------------------------------------+
```

### 5.5 Visual Story Map (Branching Tree)
Let readers admire their journey and replay other endings cleanly.

```text
+------------------------------------------+
| ←  Story Map            2 / 4 Endings    |
|                                          |
|             ( Ch.1: The Storm ) ●        |
|                /             \           |
|       (Ch.2A: Bell) ●     (Ch.2B: Dawn) ○|
|          /       \               |       |
|  [Ending 1 ★] [Ending 2 ★]  [Locked 🔒]  |
|                                          |
|   Tap any visited node to replay here.   |
+------------------------------------------+
```

### 5.6 Audio Theater (Screen-Off / Bedtime Mode)
Dedicated screen for listening with family or drifting off to sleep.
- Centered soft-breathing illustrated cover inside a warm circular glow ring
- Large play/pause, `-15s` / `+15s` skip, chapter selector
- Independent **Narration** & **Ambient World** sliders (`Rain`, `Forest`, `Flute`, `Fireplace`, `Ocean`)
- **Sleep Timer** pill (`5m`, `15m`, `30m`, `Chapter End`) with smooth dim-to-black Bedtime Lock

### 5.7 Library, Bookmarks & Quote Cards
- Tabs: `Saved Stories` · `Downloads` · `Bookmarks` · `Quotes` · `Achievements`
- One-tap **Export Quote Card** renders a crisp `9:16` editorial PNG with cover tint, story title, author credit, and Kiddoori mark.

### 5.8 Kid Mode & Parental Settings
- **Kid Mode Toggle:** Locks the UI to `Tiny Tales` + `Wonder Shelf`, removes `After Dark`, disables external links, simplifies controls.
- **Parental Gate:** Simple randomized prompt (e.g., *"Hold for 3 seconds"* or *"What is 7 + 5?"*) before exiting Kid Mode or opening external policies.
- **Reading Preferences:** Theme selector (`Obsidian`, `Sepia`, `Daylight`, `OLED`), Font size slider, Line spacing, Auto-advance speed, Reduced Motion, Ambient audio default.

---

## 6. System Architecture & Diagrams

### 6.1 Clean Architecture + Unidirectional Data Flow (UDF)

```mermaid
flowchart TD
    UI["Compose UI Screens (Home, Detail, Reader, Audio, StoryMap, Library)"]
    VM["Feature ViewModels (Immutable UiState via StateFlow)"]
    UseCases["Domain Layer (LoadStory, ApplyChoice, ComputeMap, MixAudio)"]
    StoryEngine["Story Engine (JSON Script Parser + Condition Evaluator)"]
    AudioCtrl["Audio Service (Media3 ExoPlayer + Dual-Track Ambient Mixer)"]
    FX["Scene FX Renderer (Animated Palette + Canvas Particles + Haptics)"]
    Repo["Offline-First Repository"]
    Bundle["Bundled Assets (Starter JSON + WebP + OGG/Opus)"]
    Room["Room DB (Progress, Choices, Unlocked Endings, Bookmarks)"]
    Prefs["DataStore (Theme, Font, KidMode, Language, SleepTimer)"]
    Cloud["Optional Cloud Pack CDN (SHA-256 Verified Downloads)"]

    UI --> VM
    VM --> UseCases
    UseCases --> StoryEngine
    UseCases --> Repo
    UseCases --> AudioCtrl
    VM --> FX
    Repo --> Bundle
    Repo --> Room
    Repo --> Prefs
    Repo --> Cloud
```

### 6.2 Branching Narrative Runtime State Machine

```mermaid
stateDiagram-v2
    [*] --> LoadingPack
    LoadingPack --> Ready : JSON + Assets Verified
    LoadingPack --> ErrorFallback : Corrupt Pack
    Ready --> PlayingBeat : Start / Resume Node
    PlayingBeat --> PlayingBeat : Next Beat (Text + Cue + SFX)
    PlayingBeat --> AwaitingChoice : Node Has Choices
    AwaitingChoice --> ApplyFlags : User Taps Choice
    ApplyFlags --> PlayingBeat : Navigate to Next Node
    PlayingBeat --> EndingUnlocked : Node Is Terminal Ending
    EndingUnlocked --> StoryMap : Save Ending + Trigger Celebration
    StoryMap --> PlayingBeat : Replay From Visited Node
    EndingUnlocked --> [*]
```

### 6.3 Dual-Track Audio Crossfade & Sleep Timer Sequence

```mermaid
sequenceDiagram
    participant Reader as "Reader UI"
    participant VM as "ReaderViewModel"
    participant Mixer as "DualTrackAudioEngine"
    participant Narr as "Narration ExoPlayer"
    participant Amb as "Ambient ExoPlayer (Loop)"

    Reader->>VM: Enter Chapter 2 (ambient = "monsoon_rain")
    VM->>Mixer: transitionAmbient("monsoon_rain", fadeMs = 1800)
    Mixer->>Amb: Equal-power fade out old loop -> swap -> fade in rain
    VM->>Mixer: playNarration("ch2_hi.ogg", startMs = 0)
    Mixer->>Amb: Duck ambient gain (-4 dB)
    Mixer->>Narr: Start narration playback
    loop Sync Highlight Tick (60ms)
        Narr-->>VM: currentPositionMs
        VM-->>Reader: highlightSentenceIndex
    end
    Narr-->>Mixer: End of narration beat
    Mixer->>Amb: Swell ambient gently back to base volume
    Note over Mixer: Sleep timer reaches 0 -> linear fade both to 0 over 10s -> pause
```

---

## 7. Interactive Story Engine & JSON Schema

Stories are authored in clean, versioned JSON files so writers can ship new tales **without writing Kotlin code**.

### Sample Story File: `lantern_over_cuttack.json`

```json
{
  "schemaVersion": 1,
  "id": "lantern-over-cuttack",
  "world": "MYTHIC",
  "ageRating": "ALL_AGES",
  "languages": ["en", "hi", "or"],
  "author": "Kiddoori Originals",
  "isPublicDomainAdaptation": false,
  "estimatedMinutes": 8,
  "coverImage": "covers/lantern_cuttack.webp",
  "themeTint": "#F5B041",
  "totalEndings": 3,
  "startNodeId": "ch1_intro",
  "nodes": [
    {
      "id": "ch1_intro",
      "chapterTitle": { "en": "The Monsoon Lamp", "hi": "बरसात का दीया", "or": "ବର୍ଷା ଦୀପ" },
      "background": "scenes/mahanadi_night.webp",
      "particle": "FIREFLIES_RAIN",
      "ambientLoop": "audio/amb_monsoon_flute.ogg",
      "beats": [
        {
          "id": "b1",
          "speakerRole": "NARRATOR",
          "text": {
            "en": "Every Kartik Purnima, the Mahanadi carries a thousand tiny paper boats.",
            "hi": "हर कार्तिक पूर्णिमा को महानदी हज़ारों कागज़ की नन्हीं नावें बहा ले जाती है।",
            "or": "ପ୍ରତି କାର୍ତ୍ତିକ ପୂର୍ଣ୍ଣିମାରେ ମହାନଦୀ ହଜାର ହଜାର କାଗଜ ଡଙ୍ଗା ଭସାଇ ନିଏ।"
          },
          "audio": { "en": "audio/loc_ch1_b1_en.ogg", "hi": "audio/loc_ch1_b1_hi.ogg" },
          "sfxCue": "audio/sfx_river_bell.ogg",
          "haptic": "SOFT_TICK"
        }
      ],
      "choices": [
        {
          "id": "c_follow_bell",
          "label": { "en": "Follow the bronze bell across the mist" },
          "nextNodeId": "ch2_boatman",
          "setFlags": { "bravePath": true },
          "deltaStats": { "courage": 1 }
        },
        {
          "id": "c_guard_lantern",
          "label": { "en": "Guard the glowing lantern on the stone steps" },
          "nextNodeId": "ch2_steps",
          "setFlags": { "calmPath": true },
          "deltaStats": { "wisdom": 1 }
        }
      ]
    },
    {
      "id": "end_dawn_keeper",
      "isEnding": true,
      "endingId": "ending_dawn",
      "endingTitle": { "en": "Keeper of the Dawn Lamp" },
      "endingBadge": "GOLDEN_BOAT",
      "beats": [
        {
          "id": "b_end",
          "speakerRole": "NARRATOR",
          "text": { "en": "When morning cleared the mist, your single lamp still guided every boat home." },
          "haptic": "DOUBLE_PULSE"
        }
      ]
    }
  ]
}
```

### Engine Guarantees
- **Schema Validation Unit Test:** Every story JSON is validated at build time so broken `nextNodeId` references, missing endings, or orphan nodes **can never reach Play Store users**.
- **Deterministic Condition Evaluator:** Supports safe flag checks (`bravePath == true`, `courage >= 2`) with zero `eval()` or unsafe scripting.

---

## 8. Dual-Track Audio & Adaptive Soundscape Engine

Using **two synchronized lightweight ExoPlayer instances** managed inside a single `MediaSessionService`:
1. **Narration Player** — streams or plays local `.ogg` (Opus 48–64 kbps: crystal-clear voice at ~0.4 MB/min!).
2. **Ambient World Player** — plays seamless `REPEAT_MODE_ONE` CC0/original loops (`Rain`, `Forest Night`, `Crackling Fire`, `Ocean Waves`, `Soft Flute`, `Evening Train`).

| Engineering Detail | Implementation |
| :--- | :--- |
| **Voice Ducking** | Smoothly reduces ambient gain when `narrationPlayer.isPlaying == true` |
| **Equal-Power Crossfade** | `fadeOut = cos(t * PI/2)`, `fadeIn = sin(t * PI/2)` over `1800ms` so volume never dips in the middle |
| **Sleep Fade** | Linearly decays master volume over last `10s` before calling `pause()` and saving exact `positionMs` |
| **Audio Focus** | Proper phone-call / alarm interruption handling via Media3 `AudioAttributes` (`CONTENT_TYPE_SPEECH`) |
| **Headphones / Car** | Lock-screen artwork, chapter title, rewind/forward `15s`, and Bluetooth play/pause |

---

## 9. Family Co-Reading & Listen-Together Mode

- **Phase 1 (On-Device Co-Reading):** Marks dialogue beats by role (`NARRATOR`, `ELDER`, `CHILD`) with warm subtle speaker pills so parents and kids can read aloud together without needing two phones.
- **Phase 2 (Optional Multi-Device Room):** Lightweight WebSocket/Firebase room code lets family members living in different cities listen to the same narrated bedtime story in sync with host-controlled pause/chapter advance.

---

## 10. Offline-First Data & Room Database Schema

```mermaid
erDiagram
    STORY_PACK ||--o{ READING_PROGRESS : tracks
    STORY_PACK ||--o{ UNLOCKED_ENDING : unlocks
    STORY_PACK ||--o{ BOOKMARK : contains
    STORY_PACK ||--o{ SAVED_QUOTE : saves

    STORY_PACK {
        string storyId PK
        string title
        string world
        string ageRating
        string languagesJson
        string localBasePath
        string sha256
        boolean isBundled
        boolean isDownloaded
        long downloadedAt
    }

    READING_PROGRESS {
        string storyId PK
        string currentNodeId
        int currentBeatIndex
        long audioPositionMs
        string flagsJson
        string visitedNodeIdsJson
        string activeLanguage
        long updatedAt
    }

    UNLOCKED_ENDING {
        string storyId PK
        string endingId PK
        string endingTitle
        string badgeKey
        long unlockedAt
    }

    BOOKMARK {
        string id PK
        string storyId FK
        string nodeId
        int beatIndex
        string previewText
        long createdAt
    }

    SAVED_QUOTE {
        string id PK
        string storyId FK
        string quoteText
        string language
        string tintHex
        long createdAt
    }
```

- **Integrity Verification:** Any downloaded story pack is extracted into `filesDir/packs/<id>` only after passing a **SHA-256 checksum verification** (atomic rename on success — zero half-broken downloads).
- **Backup Safe:** Room database excludes large cached audio packs from Android Auto Backup to stay well under backup quotas while preserving progress, choices, and unlocked endings.

---

## 11. 120Hz Smoothness, Memory & Battery Blueprint

| Optimization | Target / Rule |
| :--- | :--- |
| **Zero Main-Thread I/O** | JSON parsing, Room queries, and SHA-256 verification strictly on `Dispatchers.IO` / `Default` |
| **Compose Stability** | `@Immutable` UI models + `compose_stability.conf` + zero unstable lambdas inside `LazyColumn` items |
| **GPU-Only Animation** | Parallax, fades, choice scales, and particle drift run inside `graphicsLayer { ... }` and `Canvas` (no per-frame layout pass!) |
| **Smart Frame Gating** | Particle Canvas pauses automatically when Reader is scrolled off-screen, app is backgrounded, or Battery Saver / Reduced Motion is ON |
| **Asset Budget** | WebP (`q=78`) illustrations (`<= 180 KB` hero, `<= 45 KB` thumb); Opus `.ogg` voice (`~400 KB/min`); total base `.aab` **`<= 10 MB`** |
| **Baseline Profiles** | Generated via Macrobenchmark for instant cold start (`< 450 ms`) and zero shader jank on first swipe |
| **Performance Budgets** | `P99` frame time `< 8.3 ms` (120Hz) · PSS RAM `< 140 MB` while reading with audio · `< 0.5%` wake overhead while screen-off listening |

---

## 12. Security, Privacy & Google Play Compliance

Designed from **Day 1** to pass Google Play review cleanly without rejections or copyright strikes.

### 12.1 100% Copyright-Safe Content Rules
- ✅ **Allowed:**
  - Stories written originally by you / your contributors.
  - Original retellings of **public-domain epics & folklore** (*Ramayan*, *Mahabharata*, *Radha Krishna* tales, *Panchatantra*, *Jataka Tales*, classic Odia folklore, Aesop's fables) — **written in your own words** with your own artwork and narration.
  - Original or verified **CC0 / royalty-free** ambient soundscapes & music beds (keep license URLs/receipts logged in `ASSETS_LICENSES.md`).
- ❌ **Never Allowed:**
  - Copying or lightly rewriting another creator's Instagram Reels, YouTube scripts, books, or movie plots.
  - Raw unedited copy-pasted AI stories without genuine human creative authorship/editing.
  - Using copyrighted commercial film songs or unverified background tracks.

### 12.2 Google Play Families Policy (Because Kids & Adults Share Kiddoori)
- **Neutral Age Screen:** Onboarding lets users select their world neutrally without nudging them to fake their age.
- **No Behavioral Tracking or Intrusive Ads:** Keep Kiddoori ad-free for kids (zero third-party ad SDKs in `Tiny Tales` / `Wonder` worlds!).
- **Parental Gate:** Protect Kid Mode exit, external links (Privacy Policy, support email), and any future one-time purchases behind a parental check.
- **Teacher / Family Safe Language:** Clear `E / Everyone` IARC content rating for Starter Pack; separate `13+` label for *After Dark* mysteries.

### 12.3 Minimal Permissions Table

| Permission | Reason | Required? |
| :--- | :--- | :---: |
| `INTERNET` | Optional story pack downloads & Privacy Policy link | Yes (only if cloud packs enabled) |
| `FOREGROUND_SERVICE` + `FOREGROUND_SERVICE_MEDIA_PLAYBACK` | Continuous narrated audio playback with screen off | Yes |
| `POST_NOTIFICATIONS` | Media playback controls & optional gentle bedtime reminder | Runtime prompt only |
| `WAKE_LOCK` | Keep ExoPlayer audio alive while screen is off | Yes |
| *Microphone / Contacts / Location / Storage* | **NOT requested** | **Removed** |

### 12.4 Pre-Launch Play Console Checklist
- [ ] Signed release `.aab` (`isMinifyEnabled = true`, `isShrinkResources = true`, R8 mapping uploaded)
- [ ] `targetSdk = 36`, `minSdk = 24`, verified 16 KB page-size native alignment
- [ ] Hosted **Privacy Policy** URL (matching Data Safety form 1:1)
- [ ] Completed **Content Rights**, **Target Audience**, **App Access**, and **IARC Content Rating** declarations
- [ ] `ASSETS_LICENSES.md` documenting authorship/license of every story, font, illustration, and audio clip
- [ ] Closed test (`14 days` / `12+ testers` if new personal Play Developer account) passing with zero ANRs & zero crashes

---

## 13. Project Folder Structure

```text
Kiddoori/
├── app/
│   ├── build.gradle.kts
│   ├── proguard-rules.pro
│   ├── compose_stability.conf
│   └── src/
│       ├── main/
│       │   ├── assets/
│       │   │   └── starter_packs/
│       │   │       ├── catalog.json
│       │   │       └── lantern_over_cuttack/
│       │   │           ├── story.json
│       │   │           ├── covers/
│       │   │           ├── scenes/
│       │   │           └── audio/
│       │   ├── kotlin/com/kiddoori/app/
│       │   │   ├── KiddooriApp.kt
│       │   │   ├── MainActivity.kt
│       │   │   ├── core/
│       │   │   │   ├── theme/          # 4 Reading Themes, Typography, Shapes, Motion
│       │   │   │   ├── haptics/        # Tactile Feedback Controller
│       │   │   │   └── parental/       # Kid Mode & Parental Gate helpers
│       │   │   ├── model/              # @Immutable StoryPack, Node, Beat, Choice DTOs
│       │   │   ├── engine/             # StoryParser, BranchEvaluator, Validation
│       │   │   ├── audio/              # MediaSessionService, DualTrackAudioEngine, Ducking
│       │   │   ├── data/
│       │   │   │   ├── db/             # Room Entities, DAOs, Migrations
│       │   │   │   ├── prefs/          # DataStore ReadingPreferences
│       │   │   │   └── repo/           # StoryRepository, PackDownloader (SHA-256)
│       │   │   └── ui/
│       │   │       ├── components/     # FloatingNavPill, ParallaxStage, ParticleCanvas, ChoiceCard
│       │   │       ├── onboarding/     # Age World & Language Picker
│       │   │       ├── home/           # Discover Feed & Continue Reading
│       │   │       ├── detail/         # Story Preview & Download Card
│       │   │       ├── reader/         # Immersive Kinetic Reader
│       │   │       ├── map/            # Visual Branching Story Map
│       │   │       ├── audio/          # Audio Theater & Sleep Timer
│       │   │       ├── library/        # Saved, Downloads, Bookmarks, Quote Card Exporter
│       │   │       └── settings/       # Theme, Fonts, Kid Mode, About & Policies
│       │   └── res/
│       └── test/
│           └── kotlin/com/kiddoori/app/
│               ├── StorySchemaValidationTest.kt
│               ├── BranchEvaluatorTest.kt
│               └── AudioCrossfadeCurveTest.kt
├── benchmark/                          # Macrobenchmark + Baseline Profile generator
├── gradle/libs.versions.toml
├── ASSETS_LICENSES.md                  # Mandatory IP/audio/font provenance ledger
├── PRIVACY_POLICY.md
└── README.md
```

---

## 14. Getting Started, Build & Testing

### Prerequisites
- **Android Studio** (latest stable, JDK 17+)
- **Android SDK 36** (`minSdk 24`)
- Physical Android device (recommended for verifying **120Hz scrolling, haptics, and audio ducking**)

### Common Commands
```bash
# 1. Run unit tests + validate every bundled story JSON graph
./gradlew testDebugUnitTest

# 2. Install debug build to connected device
./gradlew installDebug

# 3. Generate Baseline Profile (for instant startup & zero first-scroll jank)
./gradlew :app:generateBaselineProfile

# 4. Build signed Play Store App Bundle (.aab)
./gradlew bundleRelease
```

### Release Signing Setup
Keep keystore credentials strictly outside Git (`keystore.properties` in `.gitignore`):
```properties
storeFile=keys/kiddoori-upload.jks
storePassword=YOUR_STORE_PASSWORD
keyAlias=kiddoori-upload
keyPassword=YOUR_KEY_PASSWORD
```

---

## 15. Phased Development Roadmap

```mermaid
flowchart LR
    P1["Phase 1: Core Foundation (Weeks 1–2)"] --> P2["Phase 2: Reader & Audio (Weeks 3–4)"]
    P2 --> P3["Phase 3: Starter Anthology (Weeks 5–6)"]
    P3 --> P4["Phase 4: Polish & Play Launch (Weeks 7–8)"]
    P4 --> P5["Phase 5: Co-Listen & Cloud Packs (Post-Launch)"]
```

| Phase | Deliverables | Exit Criteria |
| :--- | :--- | :--- |
| **Phase 1 — Foundation** | Project scaffold, 4 themes, typography with Indic fallbacks, JSON schema + validator, Room DB, DataStore, Onboarding | App launches < 500 ms; theme switching & schema tests green |
| **Phase 2 — Core Engine** | Parallax stage, GPU particles, kinetic Reader, branching choices, Story Map, Dual-track Media3 audio + sleep fade | Smooth 120Hz reader; seamless rain/flute crossfades; progress persists across restarts |
| **Phase 3 — Starter Anthology** | 4–6 fully original/public-domain stories (e.g., *Tiny Tales* fable, *Ramayan* original retelling, *Radha Krishna* moonlit chapter, *Odia folklore*, *After Dark* mystery) + WebP art + voice narration | `ASSETS_LICENSES.md` 100% populated; zero broken JSON branches |
| **Phase 4 — Play Launch** | Kid Mode + Parental Gate, Quote Card PNG export, Baseline Profile, adaptive icon, Play Store screenshots, Privacy Policy, signed `.aab`, closed testing | Zero crashes/ANRs during closed test; Play Console approved |
| **Phase 5 — Expansion** | Optional downloadable cloud story packs, multi-device Family Listen-Together rooms, creator submission portal (moderated original writers), additional Indian languages | Pack download SHA-256 verified; fast CDN delivery |

---

## 16. Content Ownership & License Notice

- All **Kiddoori** original story scripts, custom illustrations, narration recordings, branding, and application source code are proprietary and protected by copyright of their respective creators.
- Public-domain epic retellings (*Ramayan*, *Mahabharata*, *Radha Krishna*, folklore) use only public-domain narrative motifs; **every written line, translation, illustration, and audio performance in Kiddoori is originally authored.**
- Every third-party font, icon, and CC0/royalty-free ambient audio loop is explicitly attributed in `ASSETS_LICENSES.md`.

---

<div align="center">

**Built with care for curious kids, sleepless dreamers, and families who still love a great story.**

*Kiddoori — Press Play. Turn the Page. Step Inside.*

</div>
