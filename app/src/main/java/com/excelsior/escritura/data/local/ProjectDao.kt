package com.excelsior.escritura.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import androidx.room.OnConflictStrategy
import kotlinx.coroutines.flow.Flow

@Dao
interface ProjectDao {
    @Query("SELECT * FROM stories WHERE projectId = :projectId ORDER BY sortOrder, id")
    fun observeStories(projectId: Long): Flow<List<StoryEntity>>

    @Query("SELECT * FROM stories WHERE projectId = :projectId ORDER BY sortOrder, id")
    suspend fun getStories(projectId: Long): List<StoryEntity>

    @Query("SELECT * FROM stories WHERE id = :storyId LIMIT 1")
    suspend fun getStory(storyId: Long): StoryEntity?

    @Insert
    suspend fun insertStory(story: StoryEntity): Long

    @Update
    suspend fun updateStory(story: StoryEntity)

    @Delete
    suspend fun deleteStory(story: StoryEntity)

    @Query("SELECT * FROM world_entries WHERE projectId = :projectId ORDER BY type, name, id")
    fun observeWorldEntries(projectId: Long): Flow<List<WorldEntryEntity>>

    @Query("SELECT * FROM world_entries WHERE projectId = :projectId ORDER BY type, name, id")
    suspend fun getWorldEntries(projectId: Long): List<WorldEntryEntity>

    @Insert
    suspend fun insertWorldEntry(entry: WorldEntryEntity): Long

    @Query("SELECT * FROM world_entries WHERE id = :entryId LIMIT 1")
    suspend fun getWorldEntry(entryId: Long): WorldEntryEntity?

    @Update
    suspend fun updateWorldEntry(entry: WorldEntryEntity)

    @Delete
    suspend fun deleteWorldEntry(entry: WorldEntryEntity)

    @Query("SELECT * FROM story_world_entries WHERE storyId IN (SELECT id FROM stories WHERE projectId = :projectId)")
    fun observeStoryWorldEntries(projectId: Long): Flow<List<StoryWorldEntryEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertStoryWorldEntry(link: StoryWorldEntryEntity)

    @Query("SELECT * FROM world_overrides WHERE storyId IN (SELECT id FROM stories WHERE projectId = :projectId)")
    fun observeWorldOverrides(projectId: Long): Flow<List<WorldOverrideEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveWorldOverride(override: WorldOverrideEntity)

    @Query("DELETE FROM world_overrides WHERE storyId = :storyId AND worldEntryId = :worldEntryId AND fieldKey = :fieldKey")
    suspend fun deleteWorldOverride(storyId: Long, worldEntryId: Long, fieldKey: String)

    @Query("SELECT * FROM world_relationships WHERE projectId = :projectId ORDER BY label, sourceEntryId, targetEntryId")
    fun observeWorldRelationships(projectId: Long): Flow<List<WorldRelationshipEntity>>

    @Query("SELECT * FROM world_relationships WHERE projectId = :projectId ORDER BY label, sourceEntryId, targetEntryId")
    suspend fun getWorldRelationships(projectId: Long): List<WorldRelationshipEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertWorldRelationship(relationship: WorldRelationshipEntity): Long

    @Query("SELECT * FROM arcs WHERE storyId = :storyId ORDER BY sortOrder, id")
    fun observeArcs(storyId: Long): Flow<List<ArcEntity>>

    @Query("SELECT * FROM arcs WHERE storyId = :storyId ORDER BY sortOrder, id")
    suspend fun getArcs(storyId: Long): List<ArcEntity>

    @Query("SELECT * FROM arcs WHERE id = :arcId LIMIT 1")
    suspend fun getArc(arcId: Long): ArcEntity?

    @Insert
    suspend fun insertArc(arc: ArcEntity): Long

    @Update
    suspend fun updateArc(arc: ArcEntity)

    @Delete
    suspend fun deleteArc(arc: ArcEntity)

    @Query("SELECT chapters.* FROM chapters INNER JOIN arcs ON arcs.id = chapters.arcId WHERE arcs.storyId = :storyId ORDER BY arcs.sortOrder, chapters.sortOrder, chapters.id")
    fun observeChapters(storyId: Long): Flow<List<ChapterEntity>>

    @Query("SELECT * FROM chapters WHERE arcId = :arcId ORDER BY sortOrder, id")
    suspend fun getChapters(arcId: Long): List<ChapterEntity>

    @Insert
    suspend fun insertChapter(chapter: ChapterEntity): Long

    @Update
    suspend fun updateChapter(chapter: ChapterEntity)

    @Delete
    suspend fun deleteChapter(chapter: ChapterEntity)

    @Query("SELECT scenes.* FROM scenes INNER JOIN chapters ON chapters.id = scenes.chapterId INNER JOIN arcs ON arcs.id = chapters.arcId WHERE arcs.storyId = :storyId ORDER BY chapters.sortOrder, scenes.sortOrder, scenes.id")
    fun observeScenes(storyId: Long): Flow<List<SceneEntity>>

    @Query("SELECT * FROM scenes WHERE chapterId = :chapterId ORDER BY sortOrder, id")
    suspend fun getScenes(chapterId: Long): List<SceneEntity>

    @Insert
    suspend fun insertScene(scene: SceneEntity): Long

    @Update
    suspend fun updateScene(scene: SceneEntity)

    @Delete
    suspend fun deleteScene(scene: SceneEntity)

    @Query("SELECT * FROM projects ORDER BY updatedAt DESC")
    fun observeProjects(): Flow<List<ProjectEntity>>

    @Query("SELECT * FROM projects WHERE id = :projectId")
    suspend fun getProject(projectId: Long): ProjectEntity?

    @Insert
    suspend fun insertProject(project: ProjectEntity): Long

    @Update
    suspend fun updateProject(project: ProjectEntity)

    @Delete
    suspend fun deleteProject(project: ProjectEntity)

    @Query("SELECT * FROM areas WHERE projectId = :projectId ORDER BY sortOrder, id")
    fun observeAreas(projectId: Long): Flow<List<AreaEntity>>

    @Query("SELECT * FROM areas WHERE projectId = :projectId ORDER BY sortOrder, id")
    suspend fun getAreas(projectId: Long): List<AreaEntity>

    @Query("SELECT * FROM areas WHERE id = :areaId LIMIT 1")
    suspend fun getArea(areaId: Long): AreaEntity?

    @Query("SELECT * FROM topics WHERE id = :topicId LIMIT 1")
    suspend fun getTopic(topicId: Long): TopicEntity?

    @Query("SELECT * FROM areas WHERE projectId = :projectId ORDER BY sortOrder DESC LIMIT 1")
    suspend fun getLastArea(projectId: Long): AreaEntity?

    @Insert
    suspend fun insertArea(area: AreaEntity): Long

    @Update
    suspend fun updateArea(area: AreaEntity)

    @Delete
    suspend fun deleteArea(area: AreaEntity)

    @Query("SELECT * FROM topics WHERE projectId = :projectId ORDER BY areaId, parentTopicId, sortOrder, id")
    fun observeTopics(projectId: Long): Flow<List<TopicEntity>>

    @Insert
    suspend fun insertTopic(topic: TopicEntity): Long

    @Update
    suspend fun updateTopic(topic: TopicEntity)

    @Delete
    suspend fun deleteTopic(topic: TopicEntity)

    @Query("SELECT * FROM fragments WHERE projectId = :projectId AND mergedIntoFragmentId IS NULL ORDER BY sortOrder, id")
    fun observeFragments(projectId: Long): Flow<List<FragmentEntity>>

    @Query("SELECT * FROM fragments WHERE projectId = :projectId AND mergedIntoFragmentId IS NULL ORDER BY sortOrder, id")
    suspend fun getFragments(projectId: Long): List<FragmentEntity>

    @Query("SELECT * FROM fragments WHERE mergedIntoFragmentId = :fragmentId ORDER BY id")
    suspend fun getMergedFragments(fragmentId: Long): List<FragmentEntity>

    @Query("SELECT * FROM fragments WHERE projectId = :projectId ORDER BY sortOrder, id")
    suspend fun getAllProjectFragments(projectId: Long): List<FragmentEntity>

    @Query("SELECT * FROM fragments WHERE id = :fragmentId LIMIT 1")
    suspend fun getFragment(fragmentId: Long): FragmentEntity?

    @Query("SELECT MAX(sortOrder) FROM fragments WHERE projectId = :projectId")
    suspend fun getLastFragmentOrder(projectId: Long): Int?

    @Insert
    suspend fun insertFragment(fragment: FragmentEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertImportedFragment(fragment: FragmentEntity): Long

    @Update
    suspend fun updateFragment(fragment: FragmentEntity)

    @Delete
    suspend fun deleteFragment(fragment: FragmentEntity)

    @Query("SELECT * FROM fragment_versions WHERE fragmentId = :fragmentId ORDER BY savedAt DESC, id DESC")
    fun observeFragmentVersions(fragmentId: Long): Flow<List<FragmentVersionEntity>>

    @Query("SELECT * FROM fragment_versions WHERE fragmentId = :fragmentId ORDER BY savedAt DESC, id DESC")
    suspend fun getFragmentVersions(fragmentId: Long): List<FragmentVersionEntity>

    @Query("SELECT * FROM fragment_versions WHERE id = :versionId LIMIT 1")
    suspend fun getFragmentVersion(versionId: Long): FragmentVersionEntity?

    @Insert
    suspend fun insertFragmentVersion(version: FragmentVersionEntity): Long

    @Update
    suspend fun updateFragmentVersion(version: FragmentVersionEntity)

    @Delete
    suspend fun deleteFragmentVersion(version: FragmentVersionEntity)

    @Query("SELECT * FROM fragment_areas WHERE fragmentId IN (SELECT id FROM fragments WHERE projectId = :projectId)")
    fun observeFragmentAreas(projectId: Long): Flow<List<FragmentAreaEntity>>

    @Query("SELECT * FROM fragment_areas WHERE fragmentId IN (SELECT id FROM fragments WHERE projectId = :projectId)")
    suspend fun getFragmentAreas(projectId: Long): List<FragmentAreaEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertFragmentArea(assignment: FragmentAreaEntity): Long

    @Query("SELECT areaId FROM fragment_areas WHERE fragmentId = :fragmentId")
    suspend fun getAssignedAreaIds(fragmentId: Long): List<Long>

    @Query("DELETE FROM fragment_areas WHERE fragmentId = :fragmentId AND areaId = :areaId")
    suspend fun deleteFragmentArea(fragmentId: Long, areaId: Long)

    @Query("DELETE FROM fragment_areas WHERE fragmentId = :fragmentId")
    suspend fun deleteFragmentAreas(fragmentId: Long)

    @Query("SELECT * FROM fragment_topics WHERE fragmentId IN (SELECT id FROM fragments WHERE projectId = :projectId)")
    fun observeFragmentTopics(projectId: Long): Flow<List<FragmentTopicEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertFragmentTopic(assignment: FragmentTopicEntity): Long

    @Query("SELECT topicId FROM fragment_topics WHERE fragmentId = :fragmentId")
    suspend fun getAssignedTopicIds(fragmentId: Long): List<Long>

    @Query("DELETE FROM fragment_topics WHERE fragmentId = :fragmentId AND topicId = :topicId")
    suspend fun deleteFragmentTopic(fragmentId: Long, topicId: Long)

    @Query("DELETE FROM fragment_topics WHERE fragmentId = :fragmentId")
    suspend fun deleteFragmentTopics(fragmentId: Long)

    @Query("SELECT * FROM tags WHERE projectId = :projectId ORDER BY name")
    fun observeTags(projectId: Long): Flow<List<TagEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertTag(tag: TagEntity): Long

    @Query("SELECT * FROM tags WHERE projectId = :projectId AND name = :name LIMIT 1")
    suspend fun findTag(projectId: Long, name: String): TagEntity?

    @Delete
    suspend fun deleteTag(tag: TagEntity)

    @Query("SELECT * FROM fragment_tags WHERE fragmentId IN (SELECT id FROM fragments WHERE projectId = :projectId)")
    fun observeFragmentTags(projectId: Long): Flow<List<FragmentTagEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertFragmentTag(assignment: FragmentTagEntity): Long

    @Query("SELECT tagId FROM fragment_tags WHERE fragmentId = :fragmentId")
    suspend fun getAssignedTagIds(fragmentId: Long): List<Long>

    @Query("DELETE FROM fragment_tags WHERE fragmentId = :fragmentId AND tagId = :tagId")
    suspend fun deleteFragmentTag(fragmentId: Long, tagId: Long)

    @Query("DELETE FROM fragment_tags WHERE fragmentId = :fragmentId")
    suspend fun deleteFragmentTags(fragmentId: Long)

    @Query("SELECT * FROM connections WHERE projectId = :projectId ORDER BY createdAt DESC, id DESC")
    fun observeConnections(projectId: Long): Flow<List<ConnectionEntity>>

    @Query("SELECT * FROM connections WHERE sourceFragmentId = :fragmentId OR targetFragmentId = :fragmentId")
    suspend fun getConnectionsForFragment(fragmentId: Long): List<ConnectionEntity>

    @Insert
    suspend fun insertConnection(connection: ConnectionEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertConnectionIgnoringConflict(connection: ConnectionEntity): Long

    @Update
    suspend fun updateConnection(connection: ConnectionEntity)

    @Delete
    suspend fun deleteConnection(connection: ConnectionEntity)

    @Query("SELECT * FROM import_sources WHERE projectId = :projectId AND fileHash = :fileHash LIMIT 1")
    suspend fun findImportSource(projectId: Long, fileHash: String): ImportSourceEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertImportSource(source: ImportSourceEntity): Long

    @Query("SELECT * FROM recommendations WHERE projectId = :projectId ORDER BY createdAt DESC, id DESC")
    fun observeRecommendations(projectId: Long): Flow<List<RecommendationEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertRecommendation(recommendation: RecommendationEntity): Long

    @Update
    suspend fun updateRecommendation(recommendation: RecommendationEntity)
}
