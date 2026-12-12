# FitnessRPG
Android fitness companion with a futuristic RPG presentation and an evidence-informed Adaptive Fitness Engine (AFE).

## Stack
- Kotlin
- Jetpack Compose
- Android Gradle Plugin 8.7.3
- Kotlin 2.0.21
- Minimum Android API 26

## Current status: 0.1.0 foundation
- Dark RPG-style Compose dashboard
- Optional age field
- Age-group classification
- Curated public-health reference summaries
- Rule-based safety gate
- Constrained AI prompt builder (no model/network integration yet)

## Medical-data policy
Summaries are educational, population-level public-health guidance. They are not individualized prescriptions, diagnoses, or a substitute for a qualified health professional. Review source pages, dates and wording before every release. Never invent medical citations. If age is omitted, do not infer an age group. Validate AI output against the engine's allowed categories and safety rules before display. XP must never encourage unsafe intensity or exercising through symptoms.

Sources:
- WHO, Guidelines on Physical Activity and Sedentary Behaviour (2020): https://www.who.int/publications/i/item/9789240015128
- CDC, Physical Activity Guidelines: https://www.cdc.gov/physical-activity-basics/guidelines/

## Build
Open the repository in Android Studio, allow Gradle sync, then run the app configuration on an Android device or emulator.

## Roadmap
1. Add automated unit tests for age classification and safety gates.
2. Add local persistence for profile and progress.
3. Add a reviewed activity catalogue with source provenance.
4. Add AI integration behind a server-side proxy; never ship API keys in the APK.
5. Validate AI output against strict structured schemas.
6. Add CameraX/pose tracking after the core experience is stable.
