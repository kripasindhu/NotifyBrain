# NotifyBrain
Android MVP: Dashboard and Smart Inbox only. Kotlin, Compose, Hilt, Room, StateFlow. Rule-based classification, not AI. No network permission or cloud processing. Notification access must be enabled manually. Local database is app-private but not separately encrypted; sensitive keyword filtering is best effort. No original system notifications are dismissed. Queue is bounded and can lose events during overload or process death.

## Build
Use Android Studio with JDK 17, Android SDK 35 and Gradle 8.9 (wrapper not bundled). Run `gradle testDebugUnitTest assembleDebug`. Install debug APK and enable notification access. Build and device tests have not been run locally.
