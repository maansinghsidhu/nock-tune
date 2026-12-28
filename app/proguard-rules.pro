# Room & App Entities
-keep class com.northfield.nocktune.data.local.** { *; }
-keep class * extends androidx.room.RoomDatabase { <init>(); }
-keep @androidx.room.Entity class * { *; }
-keep @androidx.room.Dao interface * { *; }
-dontwarn androidx.room.paging.**

# Kotlinx Serialization (required under R8 fullMode)
-keepattributes *Annotation*,InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keep @kotlinx.serialization.Serializable class com.northfield.nocktune.** { *; }
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.northfield.nocktune.**$$serializer { *; }
-keepclassmembers class com.northfield.nocktune.** {
    *** Companion;
}
-keepclasseswithmembers class com.northfield.nocktune.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Play Billing v8
-keep class com.android.billingclient.api.** { *; }
-dontwarn com.android.billingclient.api.**

# Firebase AI Logic, Auth & Firestore
-keep class com.google.firebase.ai.** { *; }
-keep class com.google.firebase.auth.** { *; }
-keep class com.google.firebase.firestore.** { *; }
-keepattributes Signature,RuntimeVisibleAnnotations

# Jetpack Glance Widgets
-keep class com.northfield.nocktune.widget.** { *; }
-keep class androidx.glance.** { *; }

# Keep source file and line numbers for crash stacktraces
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
