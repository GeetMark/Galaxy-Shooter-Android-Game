# ProGuard rules for Galaxy Shooter

# Keep the game classes
-keep class com.galaxyshooter.** { *; }

# Keep Kotlin metadata
-keep class kotlin.** { *; }
-keep class kotlin.Metadata { *; }
-dontwarn kotlin.**

# Keep Android classes
-keep class android.** { *; }
-dontwarn android.**
