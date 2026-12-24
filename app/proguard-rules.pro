# Keep Android components & services referenced from AndroidManifest.xml
-keep class com.spinelauncher.service.** { *; }
-keep class com.spinelauncher.MainActivity { *; }

# Keep enum names & values() used by DataStore and SpineBackupCodec JSON serialization
-keepclassmembers enum com.spinelauncher.data.** {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# Keep data models used across DataStore & backup codec
-keep class com.spinelauncher.data.LauncherPrefs { *; }
-keep class com.spinelauncher.data.FocusTask { *; }
-keep class com.spinelauncher.data.StudioMoodPreset { *; }
