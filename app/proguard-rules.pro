# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.

# Keep ViewModel constructors instantiated via reflection by ViewModelProvider
-keepclassmembers class * extends androidx.lifecycle.ViewModel {
    <init>(...);
}

# Suppress harmless warnings from Google Play Services / UMP transitive references
-dontwarn com.google.android.gms.**
-dontwarn com.google.android.ump.**

# Preserve line numbers and source file names for Play Console crash deobfuscation
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
