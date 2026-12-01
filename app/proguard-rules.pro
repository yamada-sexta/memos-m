# Gson reads these fields by their JSON names. Preserve their no-arg
# constructors where present so Gson can still apply Kotlin defaults.
# allowobfuscation on these rules would rename both classes and JSON fields.
# Retrofit and Gson supply consumer rules for annotations and generic signatures.
-keep class org.example.memosm.model.** {
    !static !transient <fields>;
    <init>();
}
-keep class org.example.memosm.api.*V0*,org.example.memosm.api.*CredentialsUnversioned,org.example.memosm.api.SignInRequestUnversioned,org.example.memosm.api.NominatimResponse,org.example.memosm.api.Address {
    !static !transient <fields>;
    <init>();
}
-keep class org.example.memosm.data.offline.*SnapshotData,org.example.memosm.data.cache.CachedMemo,org.example.memosm.data.backup.BackupManifest,org.example.memosm.data.backup.BackupAccountData,org.example.memosm.data.backup.BackupIdentity,org.example.memosm.data.backup.BackupMemo,org.example.memosm.data.backup.BackupMedia,org.example.memosm.data.sync.PendingOp,org.example.memosm.data.sync.ReactionOpPayload {
    !static !transient <fields>;
    <init>();
}
-keep class org.example.memosm.ui.component.composer.EditorRequest,org.example.memosm.ui.component.composer.EditorSnapshot,org.example.memosm.ui.component.composer.EditorAttachment,org.example.memosm.ui.component.composer.StoredEditorSession {
    !static !transient <fields>;
    <init>();
}

# The optional minified instrumentation test calls the production serializer.
-keep class org.example.memosm.data.store.SnapshotGson {
    public static ** INSTANCE;
    public com.google.gson.Gson getGson();
}

# Gson uses enum constant names and values, including in persisted data.
-keepclassmembers enum org.example.memosm.** {
    <fields>;
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# WorkManager persists worker names and looks up their constructors.
-keep class org.example.memosm.** extends androidx.work.ListenableWorker {
    public <init>(android.content.Context, androidx.work.WorkerParameters);
}

# msgpack selects these buffer implementations via Class.forName.
-keep class org.msgpack.core.buffer.MessageBufferU,org.msgpack.core.buffer.MessageBufferBE {
    <init>(byte[], int, int);
    <init>(java.nio.ByteBuffer);
}
# DirectBufferAccess probes this JDK class and falls back on Android.
-dontwarn sun.nio.ch.DirectBuffer
