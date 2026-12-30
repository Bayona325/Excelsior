package com.excelsior.escritura.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "projects")
data class ProjectEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val type: String,
    val createdAt: Long,
    val updatedAt: Long
)

@Entity(
    tableName = "areas",
    foreignKeys = [
        ForeignKey(
            entity = ProjectEntity::class,
            parentColumns = ["id"],
            childColumns = ["projectId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("projectId")]
)
data class AreaEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val projectId: Long,
    val name: String,
    val sortOrder: Int,
    val isDefault: Boolean
)

@Entity(
    tableName = "fragments",
    foreignKeys = [
        ForeignKey(
            entity = ProjectEntity::class,
            parentColumns = ["id"],
            childColumns = ["projectId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = AreaEntity::class,
            parentColumns = ["id"],
            childColumns = ["areaId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index("projectId"),
        Index("storyId"),
        Index("areaId"),
        Index("mergedIntoFragmentId"),
        Index(value = ["projectId", "contentHash"], unique = true)
    ]
)
data class FragmentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val projectId: Long,
    val areaId: Long?,
    val text: String,
    val sourcePage: Int? = null,
    val sortOrder: Int,
    val updatedAt: Long,
    val contentHash: String? = null,
    val title: String = "",
    val status: String = "IDEA",
    val priority: Int = 0,
    val isFavorite: Boolean = false,
    val customFields: String = "",
    val mergedIntoFragmentId: Long? = null,
    val storyId: Long? = null
)

@Entity(
    tableName = "topics",
    foreignKeys = [
        ForeignKey(
            entity = ProjectEntity::class,
            parentColumns = ["id"],
            childColumns = ["projectId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = AreaEntity::class,
            parentColumns = ["id"],
            childColumns = ["areaId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = TopicEntity::class,
            parentColumns = ["id"],
            childColumns = ["parentTopicId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index("projectId"), Index("areaId"), Index("parentTopicId")]
)
data class TopicEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val projectId: Long,
    val areaId: Long,
    val parentTopicId: Long? = null,
    val name: String,
    val sortOrder: Int
)

@Entity(
    tableName = "fragment_areas",
    foreignKeys = [
        ForeignKey(
            entity = FragmentEntity::class,
            parentColumns = ["id"],
            childColumns = ["fragmentId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = AreaEntity::class,
            parentColumns = ["id"],
            childColumns = ["areaId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("fragmentId"), Index("areaId"), Index(value = ["fragmentId", "areaId"], unique = true)]
)
data class FragmentAreaEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val fragmentId: Long,
    val areaId: Long
)

@Entity(
    tableName = "fragment_topics",
    foreignKeys = [
        ForeignKey(
            entity = FragmentEntity::class,
            parentColumns = ["id"],
            childColumns = ["fragmentId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = TopicEntity::class,
            parentColumns = ["id"],
            childColumns = ["topicId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("fragmentId"), Index("topicId"), Index(value = ["fragmentId", "topicId"], unique = true)]
)
data class FragmentTopicEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val fragmentId: Long,
    val topicId: Long
)

@Entity(
    tableName = "tags",
    foreignKeys = [
        ForeignKey(
            entity = ProjectEntity::class,
            parentColumns = ["id"],
            childColumns = ["projectId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("projectId"), Index(value = ["projectId", "name"], unique = true)]
)
data class TagEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val projectId: Long,
    val name: String,
    val color: String = ""
)

@Entity(
    tableName = "fragment_tags",
    foreignKeys = [
        ForeignKey(
            entity = FragmentEntity::class,
            parentColumns = ["id"],
            childColumns = ["fragmentId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = TagEntity::class,
            parentColumns = ["id"],
            childColumns = ["tagId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("fragmentId"), Index("tagId"), Index(value = ["fragmentId", "tagId"], unique = true)]
)
data class FragmentTagEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val fragmentId: Long,
    val tagId: Long
)

@Entity(
    tableName = "connections",
    foreignKeys = [
        ForeignKey(
            entity = ProjectEntity::class,
            parentColumns = ["id"],
            childColumns = ["projectId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = FragmentEntity::class,
            parentColumns = ["id"],
            childColumns = ["sourceFragmentId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = FragmentEntity::class,
            parentColumns = ["id"],
            childColumns = ["targetFragmentId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index("projectId"),
        Index("sourceFragmentId"),
        Index("targetFragmentId"),
        Index(value = ["projectId", "sourceFragmentId", "targetFragmentId"], unique = true)
    ]
)
data class ConnectionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val projectId: Long,
    val sourceFragmentId: Long,
    val targetFragmentId: Long,
    val label: String,
    val createdAt: Long
)

@Entity(
    tableName = "import_sources",
    foreignKeys = [
        ForeignKey(
            entity = ProjectEntity::class,
            parentColumns = ["id"],
            childColumns = ["projectId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["projectId", "fileHash"], unique = true)]
)
data class ImportSourceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val projectId: Long,
    val fileHash: String,
    val fileName: String,
    val importedAt: Long
)

@Entity(
    tableName = "recommendations",
    foreignKeys = [
        ForeignKey(
            entity = ProjectEntity::class,
            parentColumns = ["id"],
            childColumns = ["projectId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = AreaEntity::class,
            parentColumns = ["id"],
            childColumns = ["areaId"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = FragmentEntity::class,
            parentColumns = ["id"],
            childColumns = ["completedFragmentId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index("projectId"),
        Index("areaId"),
        Index("completedFragmentId"),
        Index(value = ["projectId", "recommendationHash"], unique = true)
    ]
)
data class RecommendationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val projectId: Long,
    val areaId: Long?,
    val whatMissing: String,
    val why: String,
    val status: String,
    val recommendationHash: String,
    val createdAt: Long,
    val completedFragmentId: Long? = null
)

@Entity(
    tableName = "fragment_versions",
    foreignKeys = [
        ForeignKey(
            entity = FragmentEntity::class,
            parentColumns = ["id"],
            childColumns = ["fragmentId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("fragmentId")]
)
data class FragmentVersionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val fragmentId: Long,
    val title: String,
    val text: String,
    val areaId: Long?,
    val sourcePage: Int?,
    val sortOrder: Int,
    val contentHash: String?,
    val status: String,
    val priority: Int,
    val isFavorite: Boolean,
    val customFields: String,
    val assignedAreaIds: String = "",
    val assignedTopicIds: String = "",
    val assignedTagIds: String = "",
    val mergedFragmentIds: String = "",
    val spawnedFragmentIds: String = "",
    val savedAt: Long
)

@Entity(
    tableName = "stories",
    foreignKeys = [
        ForeignKey(entity = ProjectEntity::class, parentColumns = ["id"], childColumns = ["projectId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = StoryEntity::class, parentColumns = ["id"], childColumns = ["basedOnStoryId"], onDelete = ForeignKey.SET_NULL)
    ],
    indices = [Index("projectId"), Index("basedOnStoryId")]
)
data class StoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val projectId: Long,
    val name: String,
    val kind: String = "CANON",
    val basedOnStoryId: Long? = null,
    val description: String = "",
    val sortOrder: Int = 0,
    val createdAt: Long,
    val updatedAt: Long
)

@Entity(
    tableName = "world_entries",
    foreignKeys = [ForeignKey(entity = ProjectEntity::class, parentColumns = ["id"], childColumns = ["projectId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("projectId"), Index("type"), Index("name")]
)
data class WorldEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val projectId: Long,
    val type: String,
    val name: String,
    val summary: String = "",
    val details: String = "",
    val imageUris: String = "",
    val customData: String = "",
    val createdAt: Long,
    val updatedAt: Long
)

@Entity(
    tableName = "story_world_entries",
    primaryKeys = ["storyId", "worldEntryId"],
    foreignKeys = [
        ForeignKey(entity = StoryEntity::class, parentColumns = ["id"], childColumns = ["storyId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = WorldEntryEntity::class, parentColumns = ["id"], childColumns = ["worldEntryId"], onDelete = ForeignKey.CASCADE)
    ],
    indices = [Index("worldEntryId")]
)
data class StoryWorldEntryEntity(val storyId: Long, val worldEntryId: Long)

@Entity(
    tableName = "world_overrides",
    foreignKeys = [
        ForeignKey(entity = StoryEntity::class, parentColumns = ["id"], childColumns = ["storyId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = WorldEntryEntity::class, parentColumns = ["id"], childColumns = ["worldEntryId"], onDelete = ForeignKey.CASCADE)
    ],
    indices = [Index("storyId"), Index("worldEntryId"), Index(value = ["storyId", "worldEntryId", "fieldKey"], unique = true)]
)
data class WorldOverrideEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val storyId: Long,
    val worldEntryId: Long,
    val fieldKey: String,
    val value: String,
    val updatedAt: Long
)

@Entity(
    tableName = "arcs",
    foreignKeys = [ForeignKey(entity = StoryEntity::class, parentColumns = ["id"], childColumns = ["storyId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("storyId")]
)
data class ArcEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val storyId: Long,
    val title: String,
    val summary: String = "",
    val sortOrder: Int,
    val updatedAt: Long
)

@Entity(
    tableName = "chapters",
    foreignKeys = [ForeignKey(entity = ArcEntity::class, parentColumns = ["id"], childColumns = ["arcId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("arcId")]
)
data class ChapterEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val arcId: Long,
    val title: String,
    val content: String = "",
    val sortOrder: Int,
    val dailyWordGoal: Int = 0,
    val updatedAt: Long
)

@Entity(
    tableName = "scenes",
    foreignKeys = [ForeignKey(entity = ChapterEntity::class, parentColumns = ["id"], childColumns = ["chapterId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("chapterId")]
)
data class SceneEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val chapterId: Long,
    val title: String,
    val content: String = "",
    val sortOrder: Int,
    val updatedAt: Long
)

@Entity(
    tableName = "world_relationships",
    foreignKeys = [
        ForeignKey(entity = ProjectEntity::class, parentColumns = ["id"], childColumns = ["projectId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = WorldEntryEntity::class, parentColumns = ["id"], childColumns = ["sourceEntryId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = WorldEntryEntity::class, parentColumns = ["id"], childColumns = ["targetEntryId"], onDelete = ForeignKey.CASCADE)
    ],
    indices = [Index("projectId"), Index("sourceEntryId"), Index("targetEntryId"), Index(value = ["projectId", "sourceEntryId", "targetEntryId", "label"], unique = true)]
)
data class WorldRelationshipEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val projectId: Long,
    val sourceEntryId: Long,
    val targetEntryId: Long,
    val label: String,
    val description: String = "",
    val updatedAt: Long
)
