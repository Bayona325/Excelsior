package com.excelsior.escritura.data.local

import android.content.Context
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        ProjectEntity::class,
        AreaEntity::class,
        FragmentEntity::class,
        ConnectionEntity::class,
        ImportSourceEntity::class,
        RecommendationEntity::class
    ],
    version = 4,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun projectDao(): ProjectDao

    companion object {
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE fragments ADD COLUMN contentHash TEXT")
                database.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS index_fragments_projectId_contentHash " +
                        "ON fragments(projectId, contentHash)"
                )
                database.execSQL(
                    "CREATE TABLE IF NOT EXISTS import_sources (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "projectId INTEGER NOT NULL, " +
                        "fileHash TEXT NOT NULL, " +
                        "fileName TEXT NOT NULL, " +
                        "importedAt INTEGER NOT NULL, " +
                        "FOREIGN KEY(projectId) REFERENCES projects(id) ON UPDATE NO ACTION ON DELETE CASCADE)"
                )
                database.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS index_import_sources_projectId_fileHash " +
                        "ON import_sources(projectId, fileHash)"
                )
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
                override fun migrate(database: SupportSQLiteDatabase) {
                    database.execSQL(
                        "CREATE TABLE IF NOT EXISTS recommendations (" +
                            "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                            "projectId INTEGER NOT NULL, " +
                            "areaId INTEGER, " +
                            "whatMissing TEXT NOT NULL, " +
                            "why TEXT NOT NULL, " +
                            "status TEXT NOT NULL, " +
                            "recommendationHash TEXT NOT NULL, " +
                            "createdAt INTEGER NOT NULL, " +
                            "completedFragmentId INTEGER, " +
                            "FOREIGN KEY(projectId) REFERENCES projects(id) ON UPDATE NO ACTION ON DELETE CASCADE, " +
                            "FOREIGN KEY(areaId) REFERENCES areas(id) ON UPDATE NO ACTION ON DELETE SET NULL, " +
                            "FOREIGN KEY(completedFragmentId) REFERENCES fragments(id) ON UPDATE NO ACTION ON DELETE SET NULL)"
                    )
                    database.execSQL(
                        "CREATE INDEX IF NOT EXISTS index_recommendations_projectId ON recommendations(projectId)"
                    )
                    database.execSQL(
                        "CREATE INDEX IF NOT EXISTS index_recommendations_areaId ON recommendations(areaId)"
                    )
                    database.execSQL(
                        "CREATE INDEX IF NOT EXISTS index_recommendations_completedFragmentId " +
                            "ON recommendations(completedFragmentId)"
                    )
                    database.execSQL(
                        "CREATE UNIQUE INDEX IF NOT EXISTS index_recommendations_projectId_recommendationHash " +
                            "ON recommendations(projectId, recommendationHash)"
                    )
                }
            }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL(
                    "CREATE TABLE IF NOT EXISTS connections (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "projectId INTEGER NOT NULL, " +
                        "sourceFragmentId INTEGER NOT NULL, " +
                        "targetFragmentId INTEGER NOT NULL, " +
                        "label TEXT NOT NULL, " +
                        "createdAt INTEGER NOT NULL, " +
                        "FOREIGN KEY(projectId) REFERENCES projects(id) ON UPDATE NO ACTION ON DELETE CASCADE, " +
                        "FOREIGN KEY(sourceFragmentId) REFERENCES fragments(id) ON UPDATE NO ACTION ON DELETE CASCADE, " +
                        "FOREIGN KEY(targetFragmentId) REFERENCES fragments(id) ON UPDATE NO ACTION ON DELETE CASCADE)"
                )
                database.execSQL("CREATE INDEX IF NOT EXISTS index_connections_projectId ON connections(projectId)")
                database.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_connections_sourceFragmentId ON connections(sourceFragmentId)"
                )
                database.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_connections_targetFragmentId ON connections(targetFragmentId)"
                )
                database.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS index_connections_projectId_sourceFragmentId_targetFragmentId " +
                        "ON connections(projectId, sourceFragmentId, targetFragmentId)"
                )
            }
        }

        @Volatile
        private var instance: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "excelsior.db"
                ).addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4).build().also { instance = it }
            }
    }
}
