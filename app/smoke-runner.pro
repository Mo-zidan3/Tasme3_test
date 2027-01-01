# Only the debug-signed releaseSmoke variant has an external instrumentation APK.
# Its runner calls Trace before it reports even a single test to Gradle.
-keep class androidx.tracing.Trace { *; }
-keep class androidx.concurrent.futures.CallbackToFutureAdapter** { *; }
-keep interface com.google.common.util.concurrent.ListenableFuture { *; }
-keep class androidx.core.os.HandlerCompat { *; }
-keep class androidx.core.os.ConfigurationCompat { *; }

# Kotlin entry points used directly by the test APK (runBlocking and WAV fixture IO).
# The minified recognizer and JNI bridge still use the production rules.
-keep class kotlin.jvm.internal.Intrinsics { *; }
-keep class kotlin.io.**Kt* { *; }
-keep class kotlin.ResultKt { *; }
-keep class kotlin.Result$Companion { *; }
-keep class kotlin.ExceptionsKt* { *; }
-keep class kotlin.LazyKt* { *; }
-keep class kotlin.collections.MapsKt* { *; }
-keep class kotlin.coroutines.intrinsics.IntrinsicsKt* { *; }
-keep class kotlin.coroutines.jvm.internal.ContinuationImpl { *; }
-keep class kotlin.coroutines.jvm.internal.BaseContinuationImpl { *; }
-keep class kotlin.coroutines.jvm.internal.SuspendLambda { *; }
-keep class kotlin.coroutines.jvm.internal.Boxing { *; }
-keep interface kotlin.coroutines.Continuation { *; }
-keep interface kotlin.coroutines.CoroutineContext { *; }
-keep interface kotlin.jvm.functions.Function2 { *; }
-keep class kotlinx.coroutines.BuildersKt* {
    public static *** runBlocking*(...);
}
-keep interface kotlinx.coroutines.CoroutineScope { *; }
