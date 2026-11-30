package one.mindly.pip.core.storage

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * The single on-device database. When the schema changes, bump [version] and add a Migration;
 * the exported schemas in app/schemas/ let Room verify migrations. Never use
 * fallbackToDestructiveMigration here: that would delete thoughts.
 */
@Database(entities = [Thought::class], version = 2, exportSchema = true)
@TypeConverters(Converters::class)
abstract class PipDatabase : RoomDatabase() {
    abstract fun thoughtDao(): ThoughtDao

    companion object {
        /** Version 2 adds `doneAt` (checking an idea off). Existing thoughts are kept and start out not done. */
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE thoughts ADD COLUMN doneAt INTEGER")
            }
        }

        fun create(context: Context): PipDatabase =
            Room.databaseBuilder(context, PipDatabase::class.java, "pip.db")
                .addMigrations(MIGRATION_1_2)
                .build()
    }
}
