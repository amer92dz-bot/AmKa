# AmKa R8 / ProGuard surgical keep rules

# Preserve annotations, generic signatures, and inner-class metadata used by Firestore,
# Room, WorkManager, and Kotlin serialization reflection.
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod

# Firestore .toObject(...) data model classes and @PropertyName-annotated members
-keep class com.amka.ubayusuf.data.remote.** { *; }
-keepclassmembers class * {
    @com.google.firebase.firestore.PropertyName <fields>;
    @com.google.firebase.firestore.PropertyName <methods>;
}

# WorkManager ListenableWorker / CoroutineWorker subclasses instantiated via reflection
-keep class * extends androidx.work.ListenableWorker {
    public <init>(android.content.Context, androidx.work.WorkerParameters);
}

# Manifest-declared application components and FileProvider
-keep public class com.amka.ubayusuf.AmKaApplication
-keep public class com.amka.ubayusuf.MainActivity
-keep public class androidx.core.content.FileProvider { *; }
