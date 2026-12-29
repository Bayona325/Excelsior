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
    val mergedIntoFragmentId: Long? = null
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
