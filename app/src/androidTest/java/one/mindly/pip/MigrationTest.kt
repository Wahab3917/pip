package one.mindly.pip

import androidx.room.testing.MigrationTestHelper
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import one.mindly.pip.core.storage.PipDatabase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Updating the app must never cost anyone a thought. This opens a real version-1 database (built from
 * the exported schema in app/schemas), puts a thought in it, runs the 1 -> 2 migration and checks the
 * thought is still there, intact, and starts out not done.
 */
@RunWith(AndroidJUnit4::class)
class MigrationTest {
    @get:Rule
    val helper = MigrationTestHelper(InstrumentationRegistry.getInstrumentation(), PipDatabase::class.java)

    @Test
    fun migrationFrom1To2KeepsThoughtsAndAddsDoneAt() {
        val id = "0fc90537-9ea2-4e24-862b-3830025ac78b"
        helper.createDatabase(TEST_DB, 1).apply {
            execSQL(
                "INSERT INTO thoughts (id, createdAt, audioPath, durationMs, transcript, category, categorySource, remindAt, status, state) " +
                    "VALUES ('$id', 1700000000000, 'thoughts/$id.wav', 4269, 'Remember to email Sarah.', 'THOUGHT', 'RULE', NULL, 'READY', 'POCKET')",
            )
            close()
        }

        val db = helper.runMigrationsAndValidate(TEST_DB, 2, true, PipDatabase.MIGRATION_1_2)

        db.query("SELECT transcript, audioPath, durationMs, status, doneAt FROM thoughts WHERE id = '$id'").use { c ->
            assertTrue("the thought is still there", c.moveToFirst())
            assertEquals("Remember to email Sarah.", c.getString(0))
            assertEquals("thoughts/$id.wav", c.getString(1))
            assertEquals(4269L, c.getLong(2))
            assertEquals("READY", c.getString(3))
            assertTrue("it starts out not done", c.isNull(4))
        }
    }

    private companion object {
        const val TEST_DB = "migration-test"
    }
}
