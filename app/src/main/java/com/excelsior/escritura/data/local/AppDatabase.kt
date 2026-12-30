package com.excelsior.escritura.data.local

import android.content.Context
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import net.zetetic.database.sqlcipher.SupportOpenHelperFactory

@Database(
    entities = [
        ProjectEntity::class,
        AreaEntity::class,
        FragmentEntity::class,
        ConnectionEntity::class,
        ImportSourceEntity::class,
        RecommendationEntity::class,
        TopicEntity::class,
        FragmentAreaEntity::class,
        FragmentTopicEntity::class,
        TagEntity::class,
        FragmentTagEntity::class,
        FragmentVersionEntity::class,
        StoryEntity::class,
        WorldEntryEntity::class,
        StoryWorldEntryEntity::class,
        WorldOverrideEntity::class,
        ArcEntity::class,
        ChapterEntity::class,
        SceneEntity::class,
        WorldRelationshipEntity::class
    ],
    version = 13,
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

        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(database: SupportSQLiteDatabase) {
                    database.execSQL("ALTER TABLE fragments ADD COLUMN title TEXT NOT NULL DEFAULT ''")
                    database.execSQL("ALTER TABLE fragments ADD COLUMN status TEXT NOT NULL DEFAULT 'IDEA'")
                    database.execSQL("ALTER TABLE fragments ADD COLUMN priority INTEGER NOT NULL DEFAULT 0")
                    database.execSQL("ALTER TABLE fragments ADD COLUMN isFavorite INTEGER NOT NULL DEFAULT 0")
                    database.execSQL(
                        "CREATE TABLE IF NOT EXISTS topics (" +
                            "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, projectId INTEGER NOT NULL, " +
                            "areaId INTEGER NOT NULL, parentTopicId INTEGER, name TEXT NOT NULL, sortOrder INTEGER NOT NULL, " +
                            "FOREIGN KEY(projectId) REFERENCES projects(id) ON UPDATE NO ACTION ON DELETE CASCADE, " +
                            "FOREIGN KEY(areaId) REFERENCES areas(id) ON UPDATE NO ACTION ON DELETE CASCADE, " +
                            "FOREIGN KEY(parentTopicId) REFERENCES topics(id) ON UPDATE NO ACTION ON DELETE SET NULL)"
                    )
                    database.execSQL("CREATE INDEX IF NOT EXISTS index_topics_projectId ON topics(projectId)")
                    database.execSQL("CREATE INDEX IF NOT EXISTS index_topics_areaId ON topics(areaId)")
                    database.execSQL("CREATE INDEX IF NOT EXISTS index_topics_parentTopicId ON topics(parentTopicId)")
                    database.execSQL(
                        "CREATE TABLE IF NOT EXISTS fragment_areas (" +
                            "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, fragmentId INTEGER NOT NULL, areaId INTEGER NOT NULL, " +
                            "FOREIGN KEY(fragmentId) REFERENCES fragments(id) ON UPDATE NO ACTION ON DELETE CASCADE, " +
                            "FOREIGN KEY(areaId) REFERENCES areas(id) ON UPDATE NO ACTION ON DELETE CASCADE)"
                    )
                    database.execSQL("CREATE INDEX IF NOT EXISTS index_fragment_areas_fragmentId ON fragment_areas(fragmentId)")
                    database.execSQL("CREATE INDEX IF NOT EXISTS index_fragment_areas_areaId ON fragment_areas(areaId)")
                    database.execSQL(
                        "CREATE UNIQUE INDEX IF NOT EXISTS index_fragment_areas_fragmentId_areaId " +
                            "ON fragment_areas(fragmentId, areaId)"
                    )
                    database.execSQL(
                        "CREATE TABLE IF NOT EXISTS fragment_topics (" +
                            "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, fragmentId INTEGER NOT NULL, topicId INTEGER NOT NULL, " +
                            "FOREIGN KEY(fragmentId) REFERENCES fragments(id) ON UPDATE NO ACTION ON DELETE CASCADE, " +
                            "FOREIGN KEY(topicId) REFERENCES topics(id) ON UPDATE NO ACTION ON DELETE CASCADE)"
                    )
                    database.execSQL("CREATE INDEX IF NOT EXISTS index_fragment_topics_fragmentId ON fragment_topics(fragmentId)")
                    database.execSQL("CREATE INDEX IF NOT EXISTS index_fragment_topics_topicId ON fragment_topics(topicId)")
                    database.execSQL(
                        "CREATE UNIQUE INDEX IF NOT EXISTS index_fragment_topics_fragmentId_topicId " +
                            "ON fragment_topics(fragmentId, topicId)"
                    )
                    database.execSQL(
                        "CREATE TABLE IF NOT EXISTS tags (" +
                            "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, projectId INTEGER NOT NULL, " +
                        "name TEXT NOT NULL, color TEXT NOT NULL DEFAULT '', " +
                            "FOREIGN KEY(projectId) REFERENCES projects(id) ON UPDATE NO ACTION ON DELETE CASCADE)"
                    )
                    database.execSQL("CREATE INDEX IF NOT EXISTS index_tags_projectId ON tags(projectId)")
                    database.execSQL(
                        "CREATE UNIQUE INDEX IF NOT EXISTS index_tags_projectId_name ON tags(projectId, name)"
                    )
                    database.execSQL(
                        "CREATE TABLE IF NOT EXISTS fragment_tags (" +
                            "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, fragmentId INTEGER NOT NULL, tagId INTEGER NOT NULL, " +
                            "FOREIGN KEY(fragmentId) REFERENCES fragments(id) ON UPDATE NO ACTION ON DELETE CASCADE, " +
                            "FOREIGN KEY(tagId) REFERENCES tags(id) ON UPDATE NO ACTION ON DELETE CASCADE)"
                    )
                    database.execSQL("CREATE INDEX IF NOT EXISTS index_fragment_tags_fragmentId ON fragment_tags(fragmentId)")
                    database.execSQL("CREATE INDEX IF NOT EXISTS index_fragment_tags_tagId ON fragment_tags(tagId)")
                    database.execSQL(
                        "CREATE UNIQUE INDEX IF NOT EXISTS index_fragment_tags_fragmentId_tagId " +
                            "ON fragment_tags(fragmentId, tagId)"
                    )
            }
        }

        private val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE fragments ADD COLUMN customFields TEXT NOT NULL DEFAULT ''")
            }
        }

        private val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL(
                    "CREATE TABLE IF NOT EXISTS fragment_versions (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, fragmentId INTEGER NOT NULL, " +
                        "title TEXT NOT NULL, text TEXT NOT NULL, areaId INTEGER, sourcePage INTEGER, " +
                        "sortOrder INTEGER NOT NULL, contentHash TEXT, status TEXT NOT NULL, " +
                        "priority INTEGER NOT NULL, isFavorite INTEGER NOT NULL, customFields TEXT NOT NULL, " +
                        "savedAt INTEGER NOT NULL, " +
                        "FOREIGN KEY(fragmentId) REFERENCES fragments(id) ON UPDATE NO ACTION ON DELETE CASCADE)"
                )
                database.execSQL("CREATE INDEX IF NOT EXISTS index_fragment_versions_fragmentId ON fragment_versions(fragmentId)")
            }
        }

        private val MIGRATION_7_8 = object : Migration(7, 8) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE fragment_versions ADD COLUMN assignedAreaIds TEXT NOT NULL DEFAULT ''")
                database.execSQL("ALTER TABLE fragment_versions ADD COLUMN assignedTopicIds TEXT NOT NULL DEFAULT ''")
                database.execSQL("ALTER TABLE fragment_versions ADD COLUMN assignedTagIds TEXT NOT NULL DEFAULT ''")
            }
        }

        private val MIGRATION_8_9 = object : Migration(8, 9) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE fragments ADD COLUMN mergedIntoFragmentId INTEGER")
                database.execSQL("ALTER TABLE fragment_versions ADD COLUMN mergedFragmentIds TEXT NOT NULL DEFAULT ''")
                database.execSQL("CREATE INDEX IF NOT EXISTS index_fragments_mergedIntoFragmentId ON fragments(mergedIntoFragmentId)")
            }
        }

        private val MIGRATION_9_10 = object : Migration(9, 10) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE fragment_versions ADD COLUMN spawnedFragmentIds TEXT NOT NULL DEFAULT ''")
            }
        }

        private val MIGRATION_10_11 = object : Migration(10, 11) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("CREATE TABLE IF NOT EXISTS stories (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, projectId INTEGER NOT NULL, name TEXT NOT NULL, kind TEXT NOT NULL, basedOnStoryId INTEGER, description TEXT NOT NULL, sortOrder INTEGER NOT NULL, createdAt INTEGER NOT NULL, updatedAt INTEGER NOT NULL, FOREIGN KEY(projectId) REFERENCES projects(id) ON UPDATE NO ACTION ON DELETE CASCADE, FOREIGN KEY(basedOnStoryId) REFERENCES stories(id) ON UPDATE NO ACTION ON DELETE SET NULL)")
                database.execSQL("CREATE INDEX IF NOT EXISTS index_stories_projectId ON stories(projectId)")
                database.execSQL("CREATE INDEX IF NOT EXISTS index_stories_basedOnStoryId ON stories(basedOnStoryId)")
                database.execSQL("CREATE TABLE IF NOT EXISTS world_entries (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, projectId INTEGER NOT NULL, type TEXT NOT NULL, name TEXT NOT NULL, summary TEXT NOT NULL, details TEXT NOT NULL, imageUris TEXT NOT NULL, customData TEXT NOT NULL, createdAt INTEGER NOT NULL, updatedAt INTEGER NOT NULL, FOREIGN KEY(projectId) REFERENCES projects(id) ON UPDATE NO ACTION ON DELETE CASCADE)")
                database.execSQL("CREATE INDEX IF NOT EXISTS index_world_entries_projectId ON world_entries(projectId)")
                database.execSQL("CREATE INDEX IF NOT EXISTS index_world_entries_type ON world_entries(type)")
                database.execSQL("CREATE INDEX IF NOT EXISTS index_world_entries_name ON world_entries(name)")
                database.execSQL("CREATE TABLE IF NOT EXISTS story_world_entries (storyId INTEGER NOT NULL, worldEntryId INTEGER NOT NULL, PRIMARY KEY(storyId, worldEntryId), FOREIGN KEY(storyId) REFERENCES stories(id) ON UPDATE NO ACTION ON DELETE CASCADE, FOREIGN KEY(worldEntryId) REFERENCES world_entries(id) ON UPDATE NO ACTION ON DELETE CASCADE)")
                database.execSQL("CREATE INDEX IF NOT EXISTS index_story_world_entries_worldEntryId ON story_world_entries(worldEntryId)")
                database.execSQL("CREATE TABLE IF NOT EXISTS world_overrides (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, storyId INTEGER NOT NULL, worldEntryId INTEGER NOT NULL, fieldKey TEXT NOT NULL, value TEXT NOT NULL, updatedAt INTEGER NOT NULL, FOREIGN KEY(storyId) REFERENCES stories(id) ON UPDATE NO ACTION ON DELETE CASCADE, FOREIGN KEY(worldEntryId) REFERENCES world_entries(id) ON UPDATE NO ACTION ON DELETE CASCADE)")
                database.execSQL("CREATE INDEX IF NOT EXISTS index_world_overrides_storyId ON world_overrides(storyId)")
                database.execSQL("CREATE INDEX IF NOT EXISTS index_world_overrides_worldEntryId ON world_overrides(worldEntryId)")
                database.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_world_overrides_storyId_worldEntryId_fieldKey ON world_overrides(storyId, worldEntryId, fieldKey)")
                database.execSQL("CREATE TABLE IF NOT EXISTS arcs (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, storyId INTEGER NOT NULL, title TEXT NOT NULL, summary TEXT NOT NULL, sortOrder INTEGER NOT NULL, updatedAt INTEGER NOT NULL, FOREIGN KEY(storyId) REFERENCES stories(id) ON UPDATE NO ACTION ON DELETE CASCADE)")
                database.execSQL("CREATE INDEX IF NOT EXISTS index_arcs_storyId ON arcs(storyId)")
                database.execSQL("CREATE TABLE IF NOT EXISTS chapters (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, arcId INTEGER NOT NULL, title TEXT NOT NULL, content TEXT NOT NULL, sortOrder INTEGER NOT NULL, dailyWordGoal INTEGER NOT NULL, updatedAt INTEGER NOT NULL, FOREIGN KEY(arcId) REFERENCES arcs(id) ON UPDATE NO ACTION ON DELETE CASCADE)")
                database.execSQL("CREATE INDEX IF NOT EXISTS index_chapters_arcId ON chapters(arcId)")
                database.execSQL("CREATE TABLE IF NOT EXISTS scenes (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, chapterId INTEGER NOT NULL, title TEXT NOT NULL, content TEXT NOT NULL, sortOrder INTEGER NOT NULL, updatedAt INTEGER NOT NULL, FOREIGN KEY(chapterId) REFERENCES chapters(id) ON UPDATE NO ACTION ON DELETE CASCADE)")
                database.execSQL("CREATE INDEX IF NOT EXISTS index_scenes_chapterId ON scenes(chapterId)")
            }
        }

        private val MIGRATION_11_12 = object : Migration(11, 12) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE fragments ADD COLUMN storyId INTEGER")
                database.execSQL("CREATE INDEX IF NOT EXISTS index_fragments_storyId ON fragments(storyId)")
            }
        }

        private val MIGRATION_12_13 = object : Migration(12, 13) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("CREATE TABLE IF NOT EXISTS world_relationships (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, projectId INTEGER NOT NULL, sourceEntryId INTEGER NOT NULL, targetEntryId INTEGER NOT NULL, label TEXT NOT NULL, description TEXT NOT NULL, updatedAt INTEGER NOT NULL, FOREIGN KEY(projectId) REFERENCES projects(id) ON UPDATE NO ACTION ON DELETE CASCADE, FOREIGN KEY(sourceEntryId) REFERENCES world_entries(id) ON UPDATE NO ACTION ON DELETE CASCADE, FOREIGN KEY(targetEntryId) REFERENCES world_entries(id) ON UPDATE NO ACTION ON DELETE CASCADE)")
                database.execSQL("CREATE INDEX IF NOT EXISTS index_world_relationships_projectId ON world_relationships(projectId)")
                database.execSQL("CREATE INDEX IF NOT EXISTS index_world_relationships_sourceEntryId ON world_relationships(sourceEntryId)")
                database.execSQL("CREATE INDEX IF NOT EXISTS index_world_relationships_targetEntryId ON world_relationships(targetEntryId)")
                database.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_world_relationships_projectId_sourceEntryId_targetEntryId_label ON world_relationships(projectId, sourceEntryId, targetEntryId, label)")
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
                ).openHelperFactory(
                    SupportOpenHelperFactory(
                        DatabaseEncryption.prepare(
                            context.applicationContext,
                            context.getDatabasePath("excelsior.db")
                        )
                    )
                ).addMigrations(
                    MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6,
                    MIGRATION_6_7, MIGRATION_7_8, MIGRATION_8_9, MIGRATION_9_10, MIGRATION_10_11,
                    MIGRATION_11_12, MIGRATION_12_13
                )
                    .build().also { instance = it }
            }
    }
}
