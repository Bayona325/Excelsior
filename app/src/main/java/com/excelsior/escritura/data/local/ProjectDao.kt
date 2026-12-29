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
