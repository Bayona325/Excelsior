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

    @Query("SELECT * FROM areas WHERE projectId = :projectId ORDER BY sortOrder DESC LIMIT 1")
    suspend fun getLastArea(projectId: Long): AreaEntity?

    @Insert
    suspend fun insertArea(area: AreaEntity): Long

    @Update
    suspend fun updateArea(area: AreaEntity)

    @Delete
    suspend fun deleteArea(area: AreaEntity)

    @Query("SELECT * FROM fragments WHERE projectId = :projectId ORDER BY sortOrder, id")
    fun observeFragments(projectId: Long): Flow<List<FragmentEntity>>

    @Query("SELECT * FROM fragments WHERE projectId = :projectId ORDER BY sortOrder, id")
    suspend fun getFragments(projectId: Long): List<FragmentEntity>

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

    @Query("SELECT * FROM connections WHERE projectId = :projectId ORDER BY createdAt DESC, id DESC")
    fun observeConnections(projectId: Long): Flow<List<ConnectionEntity>>

    @Insert
    suspend fun insertConnection(connection: ConnectionEntity): Long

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
