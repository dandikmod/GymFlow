# Keep rules for GymFlow
-keep class com.gymflow.app.data.local.** { *; }
-keepattributes *Annotation*
-keepclassmembers class * {
    @androidx.room.* <methods>;
}
