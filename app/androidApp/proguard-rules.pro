# Preserve line numbers for crash stack traces while obfuscating file names
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Keep WorkManager worker and Alarm/Boot receiver instantiated via reflection under R8 full mode
-keep class com.cynide.ipogmp.sync.IpoSyncWorker {
    public <init>(android.content.Context, androidx.work.WorkerParameters);
}
-keep class com.cynide.ipogmp.sync.DailySyncReceiver {
    public <init>();
}

# Strip verbose/debug/info logs in release builds
-assumenosideeffects class android.util.Log {
    public static *** v(...);
    public static *** d(...);
    public static *** i(...);
}
