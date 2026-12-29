package com.excelsior.escritura.data.repository

import androidx.room.withTransaction
import com.excelsior.escritura.data.importer.PdfImportResult
import com.excelsior.escritura.data.importer.TextSegmenter
import com.excelsior.escritura.data.local.AppDatabase
import com.excelsior.escritura.data.local.AreaEntity
import com.excelsior.escritura.data.local.ConnectionEntity
import com.excelsior.escritura.data.local.FragmentEntity
import com.excelsior.escritura.data.local.FragmentAreaEntity
import com.excelsior.escritura.data.local.FragmentTagEntity
import com.excelsior.escritura.data.local.FragmentTopicEntity
import com.excelsior.escritura.data.local.FragmentVersionEntity
import com.excelsior.escritura.data.local.ImportSourceEntity
import com.excelsior.escritura.data.local.ProjectEntity
import com.excelsior.escritura.data.local.RecommendationEntity
import com.excelsior.escritura.data.local.TagEntity
import com.excelsior.escritura.data.local.TopicEntity
import com.excelsior.escritura.domain.model.ProjectType
import com.excelsior.escritura.domain.model.ClassificationProposal
import com.excelsior.escritura.domain.model.RecommendationStatus
import com.excelsior.escritura.data.remote.RecommendationDraft
import com.excelsior.escritura.domain.model.suggestedAreas
import com.excelsior.escritura.domain.model.standardWorldAreas
import kotlinx.coroutines.flow.Flow
import java.security.MessageDigest
import java.util.Locale

class ProjectRepository(private val database: AppDatabase) {
    private val dao = database.projectDao()

    fun observeProjects(): Flow<List<ProjectEntity>> = dao.observeProjects()

    fun observeAreas(projectId: Long): Flow<List<AreaEntity>> = dao.observeAreas(projectId)

    fun observeFragments(projectId: Long): Flow<List<FragmentEntity>> =
        dao.observeFragments(projectId)

    fun observeRecommendations(projectId: Long): Flow<List<RecommendationEntity>> =
        dao.observeRecommendations(projectId)

    fun observeConnections(projectId: Long): Flow<List<ConnectionEntity>> =
        dao.observeConnections(projectId)

    fun observeTopics(projectId: Long): Flow<List<TopicEntity>> = dao.observeTopics(projectId)

    fun observeFragmentAreas(projectId: Long): Flow<List<FragmentAreaEntity>> =
        dao.observeFragmentAreas(projectId)

    fun observeFragmentTopics(projectId: Long): Flow<List<FragmentTopicEntity>> =
        dao.observeFragmentTopics(projectId)

    fun observeTags(projectId: Long): Flow<List<TagEntity>> = dao.observeTags(projectId)

    fun observeFragmentTags(projectId: Long): Flow<List<FragmentTagEntity>> =
        dao.observeFragmentTags(projectId)

    fun observeFragmentVersions(fragmentId: Long): Flow<List<FragmentVersionEntity>> =
        dao.observeFragmentVersions(fragmentId)

    suspend fun getExportData(projectId: Long): ProjectExportData = database.withTransaction {
        val project = requireNotNull(dao.getProject(projectId)) {
            "No se encontró el proyecto que quieres exportar."
        }
        ProjectExportData(
            project,
            dao.getAreas(projectId),
            dao.getFragments(projectId),
            dao.getFragmentAreas(projectId)
        )
    }

    suspend fun createProject(name: String, type: ProjectType, templateAreas: List<String>? = null) {
        val now = System.currentTimeMillis()
        database.withTransaction {
            val projectId = dao.insertProject(
                ProjectEntity(name = name.trim(), type = type.name, createdAt = now, updatedAt = now)
            )
            val initialAreas = templateAreas?.takeIf { it.isNotEmpty() } ?: (suggestedAreas(type) + standardWorldAreas)
            initialAreas.distinct().forEachIndexed { index, areaName ->
                dao.insertArea(
                    AreaEntity(
                        projectId = projectId,
                        name = areaName,
                        sortOrder = index,
                        isDefault = true
                    )
                )
            }
        }
    }

    suspend fun ensureStandardAreas(projectId: Long) = database.withTransaction {
        val existingNames = dao.getAreas(projectId).map { it.name }.toSet()
        var nextOrder = (dao.getLastArea(projectId)?.sortOrder ?: -1) + 1
        standardWorldAreas.filterNot { it in existingNames }.forEach { areaName ->
            dao.insertArea(
                AreaEntity(
                    projectId = projectId,
                    name = areaName,
                    sortOrder = nextOrder++,
                    isDefault = true
                )
            )
        }
    }

    suspend fun renameProject(project: ProjectEntity, name: String) {
        dao.updateProject(project.copy(name = name.trim(), updatedAt = System.currentTimeMillis()))
    }

    suspend fun deleteProject(project: ProjectEntity) = dao.deleteProject(project)

    suspend fun createArea(projectId: Long, name: String) {
        val nextOrder = (dao.getLastArea(projectId)?.sortOrder ?: -1) + 1
        dao.insertArea(AreaEntity(projectId = projectId, name = name.trim(), sortOrder = nextOrder, isDefault = false))
        touchProject(projectId)
    }

    suspend fun renameArea(area: AreaEntity, name: String) {
        dao.updateArea(area.copy(name = name.trim()))
        touchProject(area.projectId)
    }

    suspend fun deleteArea(area: AreaEntity) {
        dao.deleteArea(area)
        touchProject(area.projectId)
    }

    suspend fun createTopic(projectId: Long, areaId: Long, parentTopicId: Long?, name: String) {
        require(dao.getArea(areaId)?.projectId == projectId) {
            "El área seleccionada no pertenece a este proyecto."
        }
        dao.insertTopic(
            TopicEntity(
                projectId = projectId,
                areaId = areaId,
                parentTopicId = parentTopicId,
                name = name.trim(),
                sortOrder = 0
            )
        )
        touchProject(projectId)
    }

    suspend fun renameTopic(topic: TopicEntity, name: String) {
        dao.updateTopic(topic.copy(name = name.trim()))
        touchProject(topic.projectId)
    }

    suspend fun deleteTopic(topic: TopicEntity) {
        dao.deleteTopic(topic)
        touchProject(topic.projectId)
    }

    suspend fun assignFragmentToArea(fragmentId: Long, areaId: Long) {
        val fragment = requireNotNull(dao.getFragment(fragmentId))
        require(dao.getArea(areaId)?.projectId == fragment.projectId) {
            "El área seleccionada no pertenece a este proyecto."
        }
        if (areaId !in dao.getAssignedAreaIds(fragmentId)) {
            saveFragmentVersion(fragment)
            dao.insertFragmentArea(FragmentAreaEntity(fragmentId = fragmentId, areaId = areaId))
        }
        touchProject(fragment.projectId)
    }

    suspend fun removeFragmentFromArea(fragmentId: Long, areaId: Long) {
        val fragment = requireNotNull(dao.getFragment(fragmentId))
        if (areaId in dao.getAssignedAreaIds(fragmentId)) {
            saveFragmentVersion(fragment)
            dao.deleteFragmentArea(fragmentId, areaId)
        }
        touchProject(fragment.projectId)
    }

    suspend fun assignFragmentToTopic(fragmentId: Long, topicId: Long) {
        val fragment = requireNotNull(dao.getFragment(fragmentId))
        val topic = requireNotNull(dao.getTopic(topicId))
        require(topic.projectId == fragment.projectId) {
            "El tema seleccionado no pertenece a este proyecto."
        }
        if (topicId !in dao.getAssignedTopicIds(fragmentId)) {
            saveFragmentVersion(fragment)
            dao.insertFragmentTopic(FragmentTopicEntity(fragmentId = fragmentId, topicId = topicId))
        }
        touchProject(fragment.projectId)
    }

    suspend fun removeFragmentFromTopic(fragmentId: Long, topicId: Long) {
        val fragment = requireNotNull(dao.getFragment(fragmentId))
        if (topicId in dao.getAssignedTopicIds(fragmentId)) {
            saveFragmentVersion(fragment)
            dao.deleteFragmentTopic(fragmentId, topicId)
        }
        touchProject(fragment.projectId)
    }

    suspend fun createTag(projectId: Long, name: String): TagEntity? {
        val normalized = name.trim()
        require(normalized.isNotBlank()) { "Escribe el nombre de la etiqueta." }
        val existing = dao.findTag(projectId, normalized)
        if (existing != null) return existing
        val id = dao.insertTag(TagEntity(projectId = projectId, name = normalized))
        return dao.findTag(projectId, normalized)?.takeIf { id != -1L }
    }

    suspend fun assignTag(fragmentId: Long, tagId: Long) {
        val fragment = requireNotNull(dao.getFragment(fragmentId))
        if (tagId !in dao.getAssignedTagIds(fragmentId)) {
            saveFragmentVersion(fragment)
            dao.insertFragmentTag(FragmentTagEntity(fragmentId = fragmentId, tagId = tagId))
        }
        touchProject(fragment.projectId)
    }

    suspend fun removeTag(fragmentId: Long, tagId: Long) {
        val fragment = requireNotNull(dao.getFragment(fragmentId))
        if (tagId in dao.getAssignedTagIds(fragmentId)) {
            saveFragmentVersion(fragment)
            dao.deleteFragmentTag(fragmentId, tagId)
        }
        touchProject(fragment.projectId)
    }

    suspend fun saveFragment(fragment: FragmentEntity) = database.withTransaction {
        if (fragment.id == 0L) {
            val nextOrder = (dao.getLastFragmentOrder(fragment.projectId) ?: -1) + 1
            dao.insertFragment(fragment.copy(sortOrder = nextOrder, updatedAt = System.currentTimeMillis()))
        } else {
            dao.getFragment(fragment.id)?.let { existing ->
                if (existing.versionedContent() != fragment.versionedContent()) {
                    dao.insertFragmentVersion(existing.toVersion())
                    trimFragmentHistory(existing.id)
                }
            }
            dao.updateFragment(fragment.copy(updatedAt = System.currentTimeMillis()))
        }
        touchProject(fragment.projectId)
    }

    suspend fun restoreFragmentVersion(versionId: Long) = database.withTransaction {
        val version = requireNotNull(dao.getFragmentVersion(versionId)) { "No se encontró la versión seleccionada." }
        val current = requireNotNull(dao.getFragment(version.fragmentId)) { "El fragmento ya no existe." }
        dao.insertFragmentVersion(current.toVersion())
        dao.updateFragment(
            current.copy(
                title = version.title,
                text = version.text,
                areaId = version.areaId,
                sourcePage = version.sourcePage,
                sortOrder = version.sortOrder,
                contentHash = version.contentHash,
                status = version.status,
                priority = version.priority,
                isFavorite = version.isFavorite,
                customFields = version.customFields,
                updatedAt = System.currentTimeMillis()
            )
        )
        dao.deleteFragmentAreas(current.id)
        dao.deleteFragmentTopics(current.id)
        dao.deleteFragmentTags(current.id)
        version.assignedAreaIds.toLongIdList().forEach { areaId ->
            dao.insertFragmentArea(FragmentAreaEntity(fragmentId = current.id, areaId = areaId))
        }
        version.assignedTopicIds.toLongIdList().forEach { topicId ->
            dao.insertFragmentTopic(FragmentTopicEntity(fragmentId = current.id, topicId = topicId))
        }
        version.assignedTagIds.toLongIdList().forEach { tagId ->
            dao.insertFragmentTag(FragmentTagEntity(fragmentId = current.id, tagId = tagId))
        }
        version.spawnedFragmentIds.toLongIdList().forEach { spawnedId ->
            dao.getFragment(spawnedId)?.let { dao.deleteFragment(it) }
        }
        val mergedFragmentIds = version.mergedFragmentIds.toLongIdList().toSet()
        dao.getAllProjectFragments(current.projectId)
            .filter { it.mergedIntoFragmentId == current.id || it.id in mergedFragmentIds }
            .forEach { child ->
                dao.updateFragment(child.copy(mergedIntoFragmentId = child.id.takeIf { it in mergedFragmentIds }))
            }
        dao.deleteFragmentVersion(version)
        trimFragmentHistory(current.id)
        touchProject(current.projectId)
    }

    private suspend fun trimFragmentHistory(fragmentId: Long) {
        dao.getFragmentVersions(fragmentId).drop(MAX_FRAGMENT_VERSIONS).forEach { dao.deleteFragmentVersion(it) }
    }

    private suspend fun saveFragmentVersion(fragment: FragmentEntity): Long {
        val versionId = dao.insertFragmentVersion(fragment.toVersion())
        trimFragmentHistory(fragment.id)
        return versionId
    }

    private suspend fun FragmentEntity.toVersion() = FragmentVersionEntity(
        fragmentId = id,
        title = title,
        text = text,
        areaId = areaId,
        sourcePage = sourcePage,
        sortOrder = sortOrder,
        contentHash = contentHash,
        status = status,
        priority = priority,
        isFavorite = isFavorite,
        customFields = customFields,
        assignedAreaIds = dao.getAssignedAreaIds(id).joinToString(","),
        assignedTopicIds = dao.getAssignedTopicIds(id).joinToString(","),
        assignedTagIds = dao.getAssignedTagIds(id).joinToString(","),
        mergedFragmentIds = dao.getMergedFragments(id).joinToString(",") { it.id.toString() },
        spawnedFragmentIds = "",
        savedAt = System.currentTimeMillis()
    )

    private fun String.toLongIdList(): List<Long> = split(',').mapNotNull { it.toLongOrNull() }

    private fun FragmentEntity.versionedContent() = listOf(
        title, text, areaId, sourcePage, contentHash, status, priority, isFavorite, customFields
    )

    suspend fun splitFragment(fragmentId: Long, firstText: String, secondText: String): Long =
        database.withTransaction {
            require(firstText.isNotBlank() && secondText.isNotBlank()) {
                "Las dos partes del fragmento deben contener texto."
            }
            val original = requireNotNull(dao.getFragment(fragmentId)) {
                "No se encontró el fragmento que quieres dividir."
            }
            val versionId = saveFragmentVersion(original)
            dao.updateFragment(original.copy(text = firstText.trim(), contentHash = null, updatedAt = System.currentTimeMillis()))
            val nextOrder = (dao.getLastFragmentOrder(original.projectId) ?: original.sortOrder) + 1
            val newId = dao.insertFragment(
                original.copy(
                    id = 0,
                    title = original.title.takeIf { it.isNotBlank() }?.let { "$it · continuación" } ?: "Continuación",
                    text = secondText.trim(),
                    sortOrder = nextOrder,
                    updatedAt = System.currentTimeMillis(),
                    contentHash = null
                )
            )
            dao.getFragmentVersion(versionId)?.let { dao.updateFragmentVersion(it.copy(spawnedFragmentIds = newId.toString())) }
            dao.getAssignedAreaIds(fragmentId).forEach { areaId ->
                dao.insertFragmentArea(FragmentAreaEntity(fragmentId = newId, areaId = areaId))
            }
            dao.getAssignedTopicIds(fragmentId).forEach { topicId ->
                dao.insertFragmentTopic(FragmentTopicEntity(fragmentId = newId, topicId = topicId))
            }
            dao.getAssignedTagIds(fragmentId).forEach { tagId ->
                dao.insertFragmentTag(FragmentTagEntity(fragmentId = newId, tagId = tagId))
            }
            touchProject(original.projectId)
            newId
        }

    suspend fun mergeFragments(primaryId: Long, secondaryId: Long) = database.withTransaction {
        require(primaryId != secondaryId) { "Elige dos fragmentos distintos." }
        val primary = requireNotNull(dao.getFragment(primaryId)) { "No se encontró el primer fragmento." }
        val secondary = requireNotNull(dao.getFragment(secondaryId)) { "No se encontró el segundo fragmento." }
        require(primary.projectId == secondary.projectId) { "Los fragmentos deben pertenecer al mismo proyecto." }
        require(secondary.mergedIntoFragmentId == null) { "Ese fragmento ya está unido a otro." }
        saveFragmentVersion(primary)
        val mergedText = listOf(primary.text.trim(), secondary.text.trim()).filter { it.isNotBlank() }.joinToString("\n\n")
        dao.updateFragment(
            primary.copy(
                title = primary.title.ifBlank { secondary.title },
                text = mergedText,
                priority = maxOf(primary.priority, secondary.priority),
                isFavorite = primary.isFavorite || secondary.isFavorite,
                customFields = listOf(primary.customFields, secondary.customFields)
                    .filter { it.isNotBlank() }.distinct().joinToString("\n"),
                contentHash = null,
                updatedAt = System.currentTimeMillis()
            )
        )
        secondary.areaId?.takeIf { it != primary.areaId }?.let { areaId ->
            dao.insertFragmentArea(FragmentAreaEntity(fragmentId = primaryId, areaId = areaId))
        }
        dao.getAssignedAreaIds(secondaryId).forEach { areaId ->
            dao.insertFragmentArea(FragmentAreaEntity(fragmentId = primaryId, areaId = areaId))
        }
        dao.getAssignedTopicIds(secondaryId).forEach { topicId ->
            dao.insertFragmentTopic(FragmentTopicEntity(fragmentId = primaryId, topicId = topicId))
        }
        dao.getAssignedTagIds(secondaryId).forEach { tagId ->
            dao.insertFragmentTag(FragmentTagEntity(fragmentId = primaryId, tagId = tagId))
        }
        dao.updateFragment(secondary.copy(mergedIntoFragmentId = primaryId))
        touchProject(primary.projectId)
    }

    suspend fun previewPdfImport(
        projectId: Long,
        fileName: String,
        result: PdfImportResult
    ): PdfImportPreview {
        val duplicateFile = dao.findImportSource(projectId, result.fileHash) != null
        val existing = dao.getFragments(projectId)
        val candidates = mutableListOf<PdfImportCandidate>()
        val seenInDocument = mutableMapOf<String, String>()
        var index = 0
        result.pages.forEach { page ->
            TextSegmenter.split(page.text).forEach { rawText ->
                val text = rawText.trim()
                if (text.isNotBlank()) {
                    val hash = normalizedContentHash(text)
                    val exact = existing.firstOrNull { fragment ->
                        normalizedContentHash(fragment.text) == hash
                    }?.text ?: seenInDocument[hash]
                    val possibleConflict = if (exact == null && !duplicateFile) {
                        existing.firstNotNullOfOrNull { fragment ->
                            fragment.text.takeIf { looksContradictory(it, text) }
                        }
                    } else null
                    val kind = when {
                        duplicateFile || exact != null -> PdfCandidateKind.DUPLICATE
                        possibleConflict != null -> PdfCandidateKind.POSSIBLE_CONTRADICTION
                        else -> PdfCandidateKind.NEW
                    }
                    candidates += PdfImportCandidate(index++, page.pageNumber, text, kind, possibleConflict ?: exact)
                    seenInDocument.putIfAbsent(hash, text)
                }
            }
        }
        return PdfImportPreview(fileName, duplicateFile, candidates, result.totalPages)
    }

    suspend fun saveImportedPdf(
        projectId: Long,
        fileName: String,
        result: PdfImportResult,
        selectedIndexes: Set<Int>? = null
    ): PdfImportSummary = database.withTransaction {
        if (dao.findImportSource(projectId, result.fileHash) != null) {
            return@withTransaction PdfImportSummary(duplicateFile = true, importedFragments = 0)
        }
        if (result.pages.isEmpty() || selectedIndexes?.isEmpty() == true) {
            return@withTransaction PdfImportSummary(duplicateFile = false, importedFragments = 0)
        }

        dao.insertImportSource(
            ImportSourceEntity(
                projectId = projectId,
                fileHash = result.fileHash,
                fileName = fileName,
                importedAt = System.currentTimeMillis()
            )
        )
        var nextOrder = (dao.getLastFragmentOrder(projectId) ?: -1) + 1
        var importedFragments = 0
        var candidateIndex = 0
        result.pages.forEach { page ->
            TextSegmenter.split(page.text).forEach { content ->
                if (content.isNotBlank()) {
                    val currentIndex = candidateIndex++
                    if (selectedIndexes == null || currentIndex in selectedIndexes) {
                        val normalizedContent = content.trim()
                        val insertedId = dao.insertImportedFragment(
                            FragmentEntity(
                                projectId = projectId,
                                areaId = null,
                                text = content,
                                sourcePage = page.pageNumber,
                                sortOrder = nextOrder++,
                                updatedAt = System.currentTimeMillis(),
                                contentHash = normalizedContentHash(normalizedContent)
                            )
                        )
                        if (insertedId != -1L) importedFragments++
                    }
                }
            }
        }
        touchProject(projectId)
        PdfImportSummary(duplicateFile = false, importedFragments = importedFragments)
    }

    private fun looksContradictory(first: String, second: String): Boolean {
        val firstWords = meaningfulWords(first)
        val secondWords = meaningfulWords(second)
        if (firstWords.isEmpty() || secondWords.isEmpty()) return false
        val union = firstWords union secondWords
        val overlap = (firstWords intersect secondWords).size.toDouble() / union.size
        return overlap >= 0.72 && containsNegation(first) != containsNegation(second)
    }

    private fun meaningfulWords(text: String): Set<String> = text.lowercase(Locale.ROOT)
        .split(Regex("[^\\p{L}\\p{N}]+"))
        .filter { it.length > 2 && it !in IMPORT_STOP_WORDS }
        .toSet()

    private fun containsNegation(text: String): Boolean =
        Regex("\\b(no|nunca|jamás|jamas|sin|tampoco)\\b", RegexOption.IGNORE_CASE).containsMatchIn(text)

    suspend fun applyClassifications(
        projectId: Long,
        originalFragments: List<FragmentEntity>,
        proposals: List<ClassificationProposal>
    ) = database.withTransaction {
        val originalById = originalFragments.associateBy { it.id }
        val groupedProposals = proposals.groupBy { it.sourceFragmentId }
        require(groupedProposals.keys == originalById.keys) {
            "La propuesta no incluye todos los fragmentos originales."
        }
        groupedProposals.forEach { (fragmentId, segments) ->
            val original = originalById.getValue(fragmentId)
            val orderedSegments = segments.sortedBy { it.segmentOrder }
            require(orderedSegments.joinToString("") { it.text } == original.text) {
                "La propuesta alteró o perdió texto original."
            }
            require(orderedSegments.map { it.segmentOrder }.distinct().size == orderedSegments.size) {
                "La propuesta contiene segmentos duplicados."
            }
            orderedSegments.forEach { segment ->
                segment.areaId?.let { areaId ->
                    require(dao.getArea(areaId)?.projectId == projectId) {
                        "La propuesta contiene un área que no pertenece al proyecto."
                    }
                }
            }
        }

        var nextOrder = 0
        originalFragments.sortedBy { it.sortOrder }.forEach { original ->
            val segments = groupedProposals.getValue(original.id).sortedBy { it.segmentOrder }
            val versionId = saveFragmentVersion(original)
            if (segments.size == 1 && segments.single().text == original.text) {
                dao.updateFragment(
                    original.copy(
                        areaId = segments.single().areaId,
                        sortOrder = nextOrder++,
                        updatedAt = System.currentTimeMillis()
                    )
                )
            } else {
                val areaIds = dao.getAssignedAreaIds(original.id)
                val topicIds = dao.getAssignedTopicIds(original.id)
                val tagIds = dao.getAssignedTagIds(original.id)
                val first = segments.first()
                dao.updateFragment(original.copy(
                    areaId = first.areaId,
                    text = first.text,
                    sortOrder = nextOrder++,
                    updatedAt = System.currentTimeMillis(),
                    contentHash = null
                ))
                val spawnedIds = segments.drop(1).map { segment ->
                    val spawnedId = dao.insertFragment(original.copy(
                        id = 0,
                        areaId = segment.areaId,
                        text = segment.text,
                        sourcePage = original.sourcePage,
                        sortOrder = nextOrder++,
                        updatedAt = System.currentTimeMillis(),
                        contentHash = null
                    ))
                    areaIds.forEach { dao.insertFragmentArea(FragmentAreaEntity(fragmentId = spawnedId, areaId = it)) }
                    topicIds.forEach { dao.insertFragmentTopic(FragmentTopicEntity(fragmentId = spawnedId, topicId = it)) }
                    tagIds.forEach { dao.insertFragmentTag(FragmentTagEntity(fragmentId = spawnedId, tagId = it)) }
                    spawnedId
                }
                dao.getFragmentVersion(versionId)?.let {
                    dao.updateFragmentVersion(it.copy(spawnedFragmentIds = spawnedIds.joinToString(",")))
                }
            }
        }
        touchProject(projectId)
    }

    suspend fun saveRecommendations(
        projectId: Long,
        drafts: List<RecommendationDraft>
    ): Int = database.withTransaction {
        var savedCount = 0
        drafts.forEach { draft ->
            val insertedId = dao.insertRecommendation(
                RecommendationEntity(
                    projectId = projectId,
                    areaId = draft.areaId,
                    whatMissing = draft.whatMissing,
                    why = draft.why,
                    status = RecommendationStatus.PENDING.name,
                    recommendationHash = recommendationHash(draft),
                    createdAt = System.currentTimeMillis()
                )
            )
            if (insertedId != -1L) savedCount++
        }
        touchProject(projectId)
        savedCount
    }

    suspend fun updateRecommendationStatus(
        recommendation: RecommendationEntity,
        status: RecommendationStatus
    ) {
        dao.updateRecommendation(recommendation.copy(status = status.name))
        touchProject(recommendation.projectId)
    }

    suspend fun updateRecommendationStatuses(
        recommendations: List<RecommendationEntity>,
        status: RecommendationStatus
    ) = database.withTransaction {
        recommendations.forEach { recommendation ->
            dao.updateRecommendation(recommendation.copy(status = status.name))
        }
        recommendations.firstOrNull()?.let { touchProject(it.projectId) }
    }

    suspend fun completeRecommendation(
        recommendation: RecommendationEntity,
        areaId: Long?,
        text: String
    ) = database.withTransaction {
        require(text.isNotBlank()) { "Escribe el texto que quieres guardar." }
        require(recommendation.status != RecommendationStatus.COMPLETED.name) {
            "Esta recomendación ya está completada."
        }
        areaId?.let {
            require(dao.getArea(it)?.projectId == recommendation.projectId) {
                "El área seleccionada no pertenece a este proyecto."
            }
        }
        val nextOrder = (dao.getLastFragmentOrder(recommendation.projectId) ?: -1) + 1
        val fragmentId = dao.insertFragment(
            FragmentEntity(
                projectId = recommendation.projectId,
                areaId = areaId,
                text = text.trim(),
                sourcePage = null,
                sortOrder = nextOrder,
                updatedAt = System.currentTimeMillis()
            )
        )
        dao.updateRecommendation(
            recommendation.copy(
                areaId = areaId,
                status = RecommendationStatus.COMPLETED.name,
                completedFragmentId = fragmentId
            )
        )
        touchProject(recommendation.projectId)
    }

    suspend fun deleteFragment(fragment: FragmentEntity) {
        dao.deleteFragment(fragment)
        touchProject(fragment.projectId)
    }

    suspend fun createConnection(
        projectId: Long,
        sourceFragmentId: Long,
        targetFragmentId: Long,
        label: String
    ) = database.withTransaction {
        require(sourceFragmentId != targetFragmentId) {
            "Elige dos fragmentos distintos para crear una conexión."
        }
        val source = requireNotNull(dao.getFragment(sourceFragmentId)) {
            "No se encontró el primer fragmento."
        }
        val target = requireNotNull(dao.getFragment(targetFragmentId)) {
            "No se encontró el segundo fragmento."
        }
        require(source.projectId == projectId && target.projectId == projectId) {
            "Solo se pueden conectar fragmentos del mismo proyecto."
        }
        require(label.length <= MAX_CONNECTION_LABEL_LENGTH) {
            "La etiqueta de conexión no puede superar $MAX_CONNECTION_LABEL_LENGTH caracteres."
        }
        dao.insertConnection(
            ConnectionEntity(
                projectId = projectId,
                sourceFragmentId = sourceFragmentId,
                targetFragmentId = targetFragmentId,
                label = label.trim(),
                createdAt = System.currentTimeMillis()
            )
        )
        touchProject(projectId)
    }

    suspend fun deleteConnection(connection: ConnectionEntity) = database.withTransaction {
        dao.deleteConnection(connection)
        touchProject(connection.projectId)
    }

    suspend fun updateConnectionLabel(connection: ConnectionEntity, label: String) {
        require(label.length <= MAX_CONNECTION_LABEL_LENGTH) {
            "La etiqueta de conexión no puede superar $MAX_CONNECTION_LABEL_LENGTH caracteres."
        }
        dao.updateConnection(connection.copy(label = label.trim()))
        touchProject(connection.projectId)
    }

    private suspend fun touchProject(projectId: Long) {
        dao.getProject(projectId)?.let {
            dao.updateProject(it.copy(updatedAt = System.currentTimeMillis()))
        }
    }

    private fun normalizedContentHash(text: String): String {
        val normalized = text.trim().replace(Regex("\\s+"), " ").lowercase(Locale.ROOT)
        val hash = MessageDigest.getInstance("SHA-256").digest(normalized.toByteArray(Charsets.UTF_8))
        return hash.joinToString("") { byte -> "%02x".format(byte.toInt() and 0xff) }
    }

    private fun recommendationHash(draft: RecommendationDraft): String {
        val normalized = "${draft.areaId}|${draft.whatMissing.trim()}|${draft.why.trim()}"
            .replace(Regex("\\s+"), " ")
            .lowercase(Locale.ROOT)
        val hash = MessageDigest.getInstance("SHA-256").digest(normalized.toByteArray(Charsets.UTF_8))
        return hash.joinToString("") { byte -> "%02x".format(byte.toInt() and 0xff) }
    }

    private companion object {
        const val MAX_CONNECTION_LABEL_LENGTH = 80
        const val MAX_FRAGMENT_VERSIONS = 30
        val IMPORT_STOP_WORDS = setOf(
            "para", "con", "por", "una", "uno", "unos", "unas", "que", "del", "las", "los",
            "como", "desde", "hasta", "sobre", "entre", "este", "esta", "estos", "estas",
            "ella", "ellas", "ellos", "ella", "tiene", "tienen", "había", "habian", "será", "sera"
        )
    }
}

data class PdfImportSummary(val duplicateFile: Boolean, val importedFragments: Int)

enum class PdfCandidateKind { NEW, DUPLICATE, POSSIBLE_CONTRADICTION }

data class PdfImportCandidate(
    val index: Int,
    val pageNumber: Int,
    val text: String,
    val kind: PdfCandidateKind,
    val matchedText: String? = null
)

data class PdfImportPreview(
    val fileName: String,
    val duplicateFile: Boolean,
    val candidates: List<PdfImportCandidate>,
    val totalPages: Int = 0
)

data class ProjectExportData(
    val project: ProjectEntity,
    val areas: List<AreaEntity>,
    val fragments: List<FragmentEntity>,
    val fragmentAreas: List<FragmentAreaEntity>
)
