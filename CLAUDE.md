# Orbisym (Aniyomi fork) — working rules

## Project
- Android app, applicationId `com.rehan.orbisym`, arm64-only.
- Goal: premium Nuvio/Spotify-like look. Current focus: anime details page cover/grey wash with no hard cut-off line.
- Keep Aniyomi LICENSE and credits. Repo is PUBLIC — never commit keys, tokens, or personal links.

## Build rules (HARD)
- NEVER run Gradle or assembleDebug locally. GitHub Actions builds the APK.
- "Debug Build" green = compiles. "Release Test Build" = installable APK. The red `CI` lint job is separate and can be ignored.
- When a build fails, only look at error lines starting with `e:`.
- If red repeatedly, revert rather than patch.

## Code-change rules (HARD)
- Never change function signatures, parameters, or types.
- Never delete existing composables.
- Only add missing imports. No new dependencies.
- No FlowRow, ExperimentalLayoutApi, Modifier.blur, or graphicsLayer.
- Edit only the files I name. Do not refactor, restyle, or "clean up" surrounding code.
- Do not explore the whole codebase; do not claim things are "stable and clean" without evidence.
- Never let an agent loose on `AnimeScreen.kt` — edit it only with exact, line-targeted commands I paste.

## How to work with me
- One simple step at a time. Short, plain-language replies.
- Give me exact terminal blocks I can paste; do not run commands yourself.
- Show the diff and the build result before moving on.
