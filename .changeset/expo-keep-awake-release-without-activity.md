---
"expo-keep-awake": patch
---

[Android] Release a keep-awake tag when the activity is already destroyed. Before, the tag stayed active, and the screen could turn off after the user left the app with Back and opened it again.
