# Keep generic signatures, annotations, and native JNI methods
-keepattributes Signature, InnerClasses, EnclosingMethod, *Annotation*
-keepclasseswithmembernames class * {
    native <methods>;
}

# Media3 + FFmpeg extension (loaded via Class.forName in DefaultRenderersFactory)
-keep class androidx.media3.decoder.ffmpeg.** { *; }
-keep class androidx.media3.decoder.SimpleDecoderOutputBuffer { *; }
-keep class androidx.media3.exoplayer.** { *; }
-keep class androidx.media3.session.** { *; }

# Jetpack Glance widgets, ActionCallbacks, and DataStore state
-keep class * extends androidx.glance.appwidget.GlanceAppWidget { *; }
-keep class * implements androidx.glance.appwidget.action.ActionCallback {
    public <init>();
}
-keep class * extends androidx.glance.appwidget.GlanceAppWidgetReceiver { *; }
-keep class androidx.glance.appwidget.protobuf.** { *; }

# App entry points, playback service, and widgets
-keep class com.waver.music.WaverApp { *; }
-keep class com.waver.music.playback.** { *; }
-keep class com.waver.music.widget.** { *; }

# WorkManager & Room (used internally by Jetpack Glance)
-keep class * extends androidx.room.RoomDatabase
-keep class **_Impl extends androidx.room.RoomDatabase {
    <init>();
}
-keep class androidx.work.impl.WorkDatabase { *; }
-keep class androidx.work.impl.WorkDatabase_Impl { *; }
-keep class * extends androidx.work.ListenableWorker {
    public <init>(android.content.Context, androidx.work.WorkerParameters);
}
-keep class * implements androidx.startup.Initializer {
    public <init>();
}