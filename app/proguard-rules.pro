-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod

-keep class com.lord.chess.ChessApplication { *; }
-keep @dagger.hilt.android.HiltAndroidApp class * { *; }
-keep @dagger.hilt.android.AndroidEntryPoint class * { *; }
-keep @dagger.hilt.android.lifecycle.HiltViewModel class * { *; }

-keep class dagger.hilt.** { *; }
-keep class javax.inject.** { *; }
-keep class * extends dagger.hilt.android.internal.managers.ViewComponentManager$FragmentContextWrapper { *; }

-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-keep class * extends androidx.room.RoomDatabase$Callback
-keepclassmembers class * {
    @androidx.room.* <methods>;
}

-keep class com.lord.chess.core.chess.** { *; }
-keep class com.lord.chess.core.stockfish.** { *; }
-keep class com.lord.chess.core.database.** { *; }
-keep class com.lord.chess.core.datastore.** { *; }

-keep class kotlin.Metadata { *; }
-keepclassmembers class **$WhenMappings {
    <fields>;
}
-keepclassmembers class kotlinx.serialization.** { *; }

-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}

-keepclasseswithmembernames class * {
    native <methods>;
}

-dontwarn org.conscrypt.**
-dontwarn org.bouncycastle.**
-dontwarn org.openjsse.**
