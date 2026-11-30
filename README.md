# NotifyBrain
Android MVP: Dashboard and Smart Inbox. Kotlin, Compose, Hilt, Room, StateFlow. Rule-based classification, no cloud processing. Enable notification access manually. History pruned on new captures after seven days. Sensitive keyword filtering is best effort; local database is not separately encrypted. No system notifications are dismissed. Queue can lose events on overload or process death.

## Build
JDK 17, Android SDK 35, Gradle 8.9 (wrapper not bundled). Run `gradle testDebugUnitTest assembleDebug`. Device testing pending.
