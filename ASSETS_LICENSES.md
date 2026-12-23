# Kidory — Assets, Content & IP License Ledger

Every bundled story, illustration, audio loop, font, and icon shipped inside Kidory is logged here for Google Play Content Rights review.

## Stories (`app/src/main/assets/stories_pack.json`)

| Story ID | Title | World | Languages | Ownership / License |
| :--- | :--- | :--- | :--- | :--- |
| `lantern_cuttack` | The Lantern Over Cuttack | Mythic Epics | EN, HI, OR | Original work authored for Kidory (Odia folklore motif). All rights reserved. |
| `mountain_bear` | The Boy and The Mountain Bear | Tiny Tales | EN, HI, OR | Original work authored for Kidory. All rights reserved. |
| `yamuna_flute` | The Flute by the Yamuna | Mythic Epics | EN, HI, OR | Original poetic retelling of public-domain classical motifs, authored for Kidory. |
| `little_hippo` | My Little Hippo | Tiny Tales | EN, HI, OR | Original work authored for Kidory. All rights reserved. |
| `forest_bird` | Bird in the Forest | Wonder Shelf | EN, HI, OR | Original work authored for Kidory. All rights reserved. |
| `observatory_midnight` | Signal at the Observatory | After Dark | EN, HI, OR | Original late-night fiction authored for Kidory. All rights reserved. |

## Illustrations & Icons

- All story cards, parallax chapter banners, adaptive launcher icons (`ic_launcher_*.xml`), and UI icons (`KidoryIcons.kt`) are 100% original procedural Compose `Canvas` and vector XML assets created for Kidory. No third-party stock imagery is bundled.

## Ambient Audio Soundscapes

- `RAIN`, `FIRE`, `FOREST`, `OCEAN`, `FLUTE`, `VINTAGE`: 100% procedurally synthesized in pure Kotlin (`AmbientSynth.kt`) on-device into cache WAV loops. Zero external copyrighted audio samples bundled.
- Narration uses the user's device-provided Android `TextToSpeech` engine.

## Typography

- Uses system Android Serif and Sans-Serif font families with native HarfBuzz shaping and fallback for Latin, Devanagari (`हिन्दी`), and Odia (`ଓଡ଼ିଆ`).
