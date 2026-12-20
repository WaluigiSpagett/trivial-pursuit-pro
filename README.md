# Trivial Pursuit Pro

A native Android (Kotlin + Jetpack Compose) companion for a modernised, 1985-style Trivial Pursuit.

- ~2,680 hard, punchy-answer questions across the 6 classic categories (547 Science)
- Art & Literature split 80% literature / 20% art
- Always randomised (SecureRandom Fisher-Yates), non-repeating, persisted across sessions
- Single-page, no-scroll card: tap to flip, swipe for next card
- Six-category card mode, wedge tracker, era / difficulty filters (default excludes "Fiendish")
- 1985 Genus-inspired navy and gold theme

## Build

```bash
./gradlew assembleRelease   # needs JDK 21 + Android SDK (set sdk.dir in local.properties)
```

APK: `app/build/outputs/apk/release/app-release.apk`

## Questions

`question-shards*/` hold the source JSON. `python3 scripts/compile_bank.py` dedupes, enforces the 80/20 Lit/Art ratio and writes `app/src/main/assets/questions.json`.

`web/` is the earlier browser version.
