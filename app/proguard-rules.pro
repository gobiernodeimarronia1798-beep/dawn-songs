# Keep youtubedl-android & bundled classes
-keep class com.yausername.** { *; }
-dontwarn com.yausername.**

# Keep Jackson annotations/models used internally by youtubedl-android
-keep class com.fasterxml.jackson.** { *; }
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod
-dontwarn com.fasterxml.jackson.**

# Keep app data models (if serialized or reflected)
-keep class com.sonidodl.app.model.** { *; }
