# releaseSmoke only. AndroidJUnitRunner lives in a separate APK. Its dependencies
# shared with the app must still expose the ABI against which the runner compiled.
-keep class androidx.tracing.Trace { *; }
-keep class androidx.concurrent.futures.CallbackToFutureAdapter** { *; }
-keep interface com.google.common.util.concurrent.ListenableFuture { *; }
-keep class androidx.core.os.HandlerCompat { *; }
-keep class androidx.core.os.ConfigurationCompat { *; }
-keep class kotlin.jvm.internal.Lambda { *; }
-keep class kotlin.jvm.internal.Intrinsics { *; }
-keep class kotlin.jvm.internal.FunctionBase { *; }
-keep interface kotlin.jvm.functions.Function* { *; }
-keep interface kotlin.Function { *; }
-keep interface kotlin.Lazy { *; }
-keep class kotlin.LazyThreadSafetyMode { *; }
-keep class kotlin.LazyKt* { *; }
-keep class kotlin.Unit { *; }
-keep class kotlin.Pair { *; }
-keep class kotlin.Result** { *; }
-keep class kotlin.ExceptionsKt* { *; }
-keep class kotlin.NoWhenBranchMatchedException { *; }
-keep class kotlin.KotlinNothingValueException { *; }
-keep class kotlin.enums.EnumEntries* { *; }
-keep class kotlin.collections.MapsKt* { *; }
-keep class kotlin.collections.CollectionsKt* { *; }
-keep class kotlin.collections.ArraysKt* { *; }
-keep class kotlin.text.Charsets { public static final java.nio.charset.Charset US_ASCII; }
-keep class kotlin.text.StringsKt* { *; }
-keep class kotlin.io.**Kt* { *; }

# The fixture calls runBlocking and invokes the recognizer via suspend methods.
-keep class kotlin.coroutines.** { *; }
-keep class kotlinx.coroutines.BuildersKt* {
    public static *** runBlocking*(...);
}
-keep interface kotlinx.coroutines.CoroutineScope { *; }

# Preserve just the external test entry points. Keep R8 on the implementation
# and the same production keep rules for the native bridge.
-keep,allowoptimization class com.iqraa.core.asr.ModelInfo { public <init>(...); }
-keep,allowoptimization class com.iqraa.core.asr.SherpaOnnxRecognizer {
    public <init>(...);
    public *** load(...);
    public *** decode(...);
    public *** close(...);
}
-keep,allowoptimization class com.iqraa.core.asr.AsrResult {
    public *** getWords();
    public *** getText();
}
