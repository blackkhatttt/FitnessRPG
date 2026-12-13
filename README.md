# FitnessRPG

## Version 0.3.0
- Daily guided workouts: each workout is the lesson, with step-by-step movements and flexible rest.
- Optional first-launch setup for age, experience and activity preference.
- Daily workout streak saved locally, with a home-screen widget.
- Spanish and English interface and Reppy companion.
- Workout completion awards XP; users can skip movements or stop at any time.


Android fitness companion with a futuristic RPG presentation and an evidence-informed Adaptive Fitness Engine (AFE).

## Version 0.2.0 (previous release)
- Kotlin + Jetpack Compose dark RPG interface
- Home dashboard with XP, level and progress
- Mission board with low-pressure movement ideas
- Local-only persistence for XP, completed missions and optional age
- Profile experience selector and temporary safety checks
- Evidence library showing institution, document, year and source URL
- Rule-based safety gate in front of mission availability
- Unit tests for age classification and safety gates
- GitHub Actions workflow to run tests and build a debug APK

## Stack
- Kotlin 2.0.21
- Android Gradle Plugin 8.7.3
- Jetpack Compose
- Minimum Android API 26
- Gradle 8.9

## Medical-data policy
The summaries are educational, population-level public-health guidance. They are not individualized prescriptions, diagnoses, or a substitute for a qualified health professional. Source pages, dates and wording must be reviewed before each release. Never invent medical citations. If age is omitted, do not infer an age group. Any future AI output must be validated against the engine's allowed categories and safety rules before display. XP must never encourage unsafe intensity or exercising through symptoms.

The app stores profile age and game progress locally on the device. Temporary precaution toggles are not persisted. Do not collect diagnoses or unnecessary health details.

Sources:
- WHO, Guidelines on Physical Activity and Sedentary Behaviour (2020): https://www.who.int/publications/i/item/9789240015128
- CDC, Physical Activity Guidelines: https://www.cdc.gov/physical-activity-basics/guidelines/

## Build locally
Open the repository in Android Studio, allow Gradle sync, then run the `app` configuration on an Android device or emulator.

## GitHub Actions
The `Android CI` workflow runs unit tests, assembles the debug APK and uploads it as an artifact. Open the repository's Actions tab, select the latest workflow run, and download `FitnessRPG-debug-apk` after it succeeds.

## Roadmap
1. Validate source summaries and add review dates and provenance metadata.
2. Add a reviewed activity catalogue and more safety tests.
3. Add AI integration behind a server-side proxy; never ship API keys in the APK.
4. Validate AI responses against strict structured schemas and the safety engine.
5. Add CameraX/pose tracking only after the core experience is stable.
