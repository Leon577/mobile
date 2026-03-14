# osmdroid
-keep class org.osmdroid.** { *; }
-dontwarn org.osmdroid.**

# Moshi
-keep class com.worldmap.app.data.remote.** { *; }
-keepclassmembers class com.worldmap.app.data.remote.** { *; }

# Retrofit
-keepattributes Signature
-keepattributes *Annotation*
