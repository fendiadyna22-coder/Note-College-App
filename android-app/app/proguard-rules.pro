# ─── ProGuard Rules ───────────────────────────────────────────────────────────

# Room — jangan obfuscate entitas database
-keep class com.notecollege.app.data.model.** { *; }

# Hilt
-dontwarn dagger.hilt.**

# Kotlin Coroutines
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}
