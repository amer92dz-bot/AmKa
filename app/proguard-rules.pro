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
-keep public class com.amka.ubayusuf.chatheads.ChatHeadService
-keep public class com.amka.ubayusuf.chatheads.ChatHeadActionReceiver
-keep public class com.amka.ubayusuf.notifications.ConnectionKeepAliveService
-keep public class androidx.core.content.FileProvider { *; }

# End-to-end encrypted wire payloads & local encrypted contact list (kotlinx.serialization JSON)
-keep class com.amka.ubayusuf.core.crypto.Wire** { *; }
-keep class com.amka.ubayusuf.core.crypto.Wire**$* { *; }
-keep class com.amka.ubayusuf.core.preferences.LocalContact** { *; }
-keep class com.amka.ubayusuf.core.preferences.LocalContact**$* { *; }
-keep class com.amka.ubayusuf.core.backup.** { *; }
-keep class com.amka.ubayusuf.core.backup.**$* { *; }

# Type-safe Navigation Compose @Serializable routes
-keep class com.amka.ubayusuf.ui.shell.*Route* { *; }
-keep class com.amka.ubayusuf.ui.shell.*Route*$* { *; }

# Room database & DAO implementations
-keep class com.amka.ubayusuf.data.local.AmKaDatabase* { *; }
-keep interface com.amka.ubayusuf.data.local.*Dao { *; }
-keep class com.amka.ubayusuf.data.local.*Dao_Impl* { *; }

# LibSignal Java/JNI SignalProtocolStore implementation, interfaces & protocol types
-keep,includedescriptorclasses class com.amka.ubayusuf.core.crypto.SqlCipherSignalProtocolStore { *; }
-keepclassmembers,includedescriptorclasses class com.amka.ubayusuf.core.crypto.SqlCipherSignalProtocolStore { *; }
-keep,includedescriptorclasses interface org.signal.libsignal.protocol.state.SignalProtocolStore { *; }
-keep,includedescriptorclasses class * implements org.signal.libsignal.protocol.state.SignalProtocolStore { *; }
-keep,includedescriptorclasses class org.signal.libsignal.protocol.** { *; }
-keep,includedescriptorclasses interface org.signal.libsignal.protocol.** { *; }
-keep,includedescriptorclasses enum org.signal.libsignal.protocol.** { *; }
-keepclassmembers,includedescriptorclasses class org.signal.libsignal.protocol.** { *; }
-keep,includedescriptorclasses class org.signal.libsignal.protocol.state.** { *; }
-keep,includedescriptorclasses interface org.signal.libsignal.protocol.state.** { *; }
-keep,includedescriptorclasses class org.signal.libsignal.protocol.IdentityKeyPair { *; }
