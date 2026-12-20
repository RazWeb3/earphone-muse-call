# Earphone Muse Call / イヤホンMuseコール

Call Muse from your earbuds. Your phone stays in your pocket.

Android app that relays the earbud assistant gesture to the Muse app and starts a voice call, screen off included. Free, no ads, no data collection. Not affiliated with Meta.

- Website: https://convly.jp/earphone-muse/en/ (日本語: https://convly.jp/earphone-muse/ja/)
- Google Play: https://play.google.com/store/apps/details?id=jp.convly.earphonemuse

## How it works

1. The earbud assistant gesture sends `ACTION_VOICE_COMMAND`. Muse has no receiver for it, so this app receives it instead.
2. The relay activity briefly wakes the screen and calls `showAssist()`, bringing up Muse's assist overlay (Muse must be the default assistant).
3. An accessibility service, scoped to the Muse package only, taps the "Start voice call" button once, only within 15 seconds of the gesture.
4. Unless "keep the screen on" is enabled, the screen turns off again 3 seconds after the call starts. The conversation continues with the phone in your pocket.

The accessibility service does nothing else: it never looks at other apps, collects nothing, and the app has no INTERNET permission.

## Setup

Follow the in-app checklist, or the [setup guide](https://convly.jp/earphone-muse/en/#setup). Note the trap: when the chooser appears, tap this app first, trigger the gesture again, then tap "Always" while this app is on top — tapping "Always" while another app is on top fixes that app instead.

## Build

`manual-build.sh` builds and tests with `aapt2`/`javac`/`d8` (requires `JAVA_HOME` and `ANDROID_HOME`, platform android-36, build-tools 36.0.0). The Gradle project files are included; `gradlew` is not generated.

## License

MIT. See [LICENSE](LICENSE).
