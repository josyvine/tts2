# ==========================================
# R8 / ProGuard Hardening (Anti-Debug / Anti-Decompile)
# ==========================================

# Strip all Log.* calls in release builds
-assumenosideeffects class android.util.Log {
    public static boolean isLoggable(java.lang.String, int);
    public static int v(...);
    public static int i(...);
    public static int w(...);
    public static int d(...);
    public static int e(...);
    public static int println(...);
}

# Flatten package names and obfuscate aggressively
-repackageclasses 'o'
-allowaccessmodification

# Hide original source file names; keep line numbers for Play Console crash mapping
-renamesourcefileattribute 'SourceFile'
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod,LineNumberTable

# ==========================================
# Android System Entry Points (Protect from R8 Renaming)
# ==========================================
-keep class com.vineyard.Tts.app.MainActivity { *; }
-keep class androidx.core.content.FileProvider { *; }

# ==========================================
# OkHttp, Okio, Moshi & org.json
# ==========================================
-dontwarn okhttp3.**
-dontwarn okio.**
-keepattributes RuntimeVisibleAnnotations, RuntimeVisibleParameterAnnotations
-keep class com.squareup.moshi.** { *; }
-dontwarn com.squareup.moshi.**
-keep class org.json.** { *; }
-dontwarn org.json.**

# ==========================================
# Google Mobile Ads (AdMob) & Mediation
# ==========================================
-keep class com.google.android.gms.ads.** { *; }
-dontwarn com.google.android.gms.ads.**
-keep class com.google.ads.mediation.** { *; }
-dontwarn com.google.ads.mediation.**
-keep class com.google.android.gms.common.** { *; }
-dontwarn com.google.android.gms.**

# ==========================================
# WorkManager, Room, Startup & Coroutines (AdMob Transitive R8 Full-Mode Safety)
# ==========================================
-keep class androidx.room.RoomDatabase { *; }
-keep class * extends androidx.room.RoomDatabase { <init>(); *; }
-keep class androidx.work.impl.WorkDatabase { *; }
-keep class androidx.work.impl.WorkDatabase_Impl { <init>(); *; }
-keep class androidx.work.** { *; }
-keep class * extends androidx.work.InputMerger { <init>(); }
-keep class * extends androidx.work.ListenableWorker {
    public <init>(android.content.Context, androidx.work.WorkerParameters);
}
-keep class androidx.startup.** { *; }
-keep class * implements androidx.startup.Initializer { <init>(); }
-dontwarn androidx.work.**
-dontwarn androidx.room.**
-dontwarn kotlinx.coroutines.**

# ==========================================
# Security / JNI Guard
# ==========================================
-keep class com.vineyard.Tts.app.security.NativeBridge { *; }
-keepclasseswithmembernames,includedescriptorclasses class * {
    native <methods>;
}
