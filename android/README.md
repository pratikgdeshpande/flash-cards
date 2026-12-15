# Pattern / Practice for Android

A native, offline flashcard deck built with Kotlin and Jetpack Compose. It needs no account or backend. Problem links open in a browser and require a network connection.

## Build and run

Open the `android` directory in Android Studio, allow Gradle to sync, and run the `app` configuration on an Android 7.0 (API 24) or newer device or emulator. Install Android SDK Platform 36 and JDK 17 or newer. Alternatively, from this directory run:

```sh
./gradlew :app:assembleDebug :app:testDebugUnitTest
```

The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

## Deck maintenance

`app/src/main/assets/cards.json` is a snapshot of the web app's `cards.js`. To refresh it after editing the web deck, run from the repository root:

```sh
python3 -c 'import json; s=open("cards.js").read(); data=json.loads(s[s.index("["):s.rindex("]")+1]); open("android/app/src/main/assets/cards.json", "w").write(json.dumps(data, ensure_ascii=False, indent=2)+"\n")'
```

The `list` field is `neetcode`, `leetcode`, or `both`; shared problems are represented once. `url` overrides the default LeetCode link derived from `slug`. The deck retains the web app's source material and its limitations: some brute-force runtimes are unspecified, descriptions may be incomplete, and explanations and list membership have not all been independently verified. See the repository README and `licenses/` for source credits and license notices.

The **Data structures** deck contains one card per row of the supplied complexity reference. Its editable data is in `app/src/main/assets/data_structures.json`; descriptions were added for the card fronts. Complexity entries and their qualifications reflect the supplied reference and have not been independently audited.
