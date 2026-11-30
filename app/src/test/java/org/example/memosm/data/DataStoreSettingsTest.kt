package org.example.memosm.data

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import java.io.File
import java.nio.file.Files
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.example.memosm.data.backup.BackupCategory
import org.example.memosm.data.backup.BackupManifest
import org.example.memosm.model.MemoEditGesture
import org.junit.Assert.*
import org.junit.Test

class DataStoreSettingsTest {
    @Test
    fun `fresh install requires setup and completion survives reopening`() = runBlocking {
        val directory = Files.createTempDirectory("setup-settings").toFile()
        val file = directory.resolve("settings.preferences_pb")
        try {
            open(file) {
                assertFalse(it.setupCompleted.first())
                it.completeSetup()
            }
            open(file) { assertTrue(it.setupCompleted.first()) }
        } finally { directory.deleteRecursively() }
    }

    @Test
    fun `adding an account completes setup and removing accounts does not reset it`() = withSettings { settings ->
        settings.addAccount("https://example.invalid/", "test-token")
        assertTrue(settings.setupCompleted.first())
        assertEquals(1, settings.getAccounts().size)
        settings.saveAccounts(emptyList())
        assertTrue(settings.setupCompleted.first())
        assertFalse(settings.backupSettings().has(DataStoreManager.SETUP_COMPLETED.name))
    }

    @Test
    fun `restoring only settings completes setup without requiring an account`() = withSettings { settings ->
        val manifest = BackupManifest(
            createdAt = 0L,
            categories = setOf(BackupCategory.SETTINGS),
            accounts = emptyList(),
            settings = settings.backupSettings()
        )
        settings.applyBackup(manifest)
        assertTrue(settings.setupCompleted.first())
        assertTrue(settings.getAccounts().isEmpty())
        assertFalse(settings.backupSettings().has(DataStoreManager.SETUP_COMPLETED.name))
    }

    @Test
    fun `edit gesture defaults to none and survives reopening and backup restore`() = runBlocking {
        val directory = Files.createTempDirectory("memo-edit-gesture").toFile()
        val file = directory.resolve("settings.preferences_pb")
        try {
            open(file) {
                assertEquals(MemoEditGesture.NONE, it.memoEditGesture.first())
                it.saveMemoEditGesture(MemoEditGesture.DOUBLE_TAP)
            }
            open(file) { settings ->
                assertEquals(MemoEditGesture.DOUBLE_TAP, settings.memoEditGesture.first())
                val backup = BackupManifest(
                    createdAt = 0L,
                    categories = setOf(BackupCategory.SETTINGS),
                    accounts = emptyList(),
                    settings = settings.backupSettings(),
                )
                settings.saveMemoEditGesture(MemoEditGesture.LONG_PRESS)
                settings.applyBackup(backup)
                assertEquals(MemoEditGesture.DOUBLE_TAP, settings.memoEditGesture.first())
            }
        } finally { directory.deleteRecursively() }
    }

    private fun withSettings(check: suspend (DataStoreManager) -> Unit) = runBlocking {
        val directory = Files.createTempDirectory("setup-settings").toFile()
        try {
            open(directory.resolve("settings.preferences_pb"), check)
        } finally { directory.deleteRecursively() }
    }

    private suspend fun open(file: File, check: suspend (DataStoreManager) -> Unit) {
        val job = SupervisorJob()
        try {
            val store = PreferenceDataStoreFactory.create(scope = CoroutineScope(Dispatchers.IO + job)) { file }
            check(DataStoreManager(store))
        } finally { job.cancelAndJoin() }
    }
}
