package com.excelsior.escritura.ui

import android.database.sqlite.SQLiteException
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.excelsior.escritura.data.local.AreaEntity
import com.excelsior.escritura.data.local.ConnectionEntity
import com.excelsior.escritura.data.local.FragmentEntity
import com.excelsior.escritura.data.local.FragmentAreaEntity
import com.excelsior.escritura.data.local.FragmentTagEntity
import com.excelsior.escritura.data.local.FragmentTopicEntity
import com.excelsior.escritura.data.local.FragmentVersionEntity
import com.excelsior.escritura.data.local.ProjectEntity
import com.excelsior.escritura.data.local.RecommendationEntity
import com.excelsior.escritura.data.local.TagEntity
import com.excelsior.escritura.data.local.TopicEntity
import com.excelsior.escritura.data.local.StoryEntity
import com.excelsior.escritura.data.local.WorldEntryEntity
import com.excelsior.escritura.data.local.StoryWorldEntryEntity
import com.excelsior.escritura.data.local.WorldOverrideEntity
import com.excelsior.escritura.data.local.ArcEntity
import com.excelsior.escritura.data.local.ChapterEntity
import com.excelsior.escritura.data.local.SceneEntity
import com.excelsior.escritura.data.local.WorldRelationshipEntity
import com.excelsior.escritura.data.importer.PdfImporter
import com.excelsior.escritura.data.importer.PdfImportResult
import com.excelsior.escritura.data.export.ExportFormat
import com.excelsior.escritura.data.export.ProjectExporter
import com.excelsior.escritura.data.settings.ThemePreference
import com.excelsior.escritura.data.settings.UserPreferencesRepository
import com.excelsior.escritura.data.repository.ProjectRepository
import com.excelsior.escritura.data.repository.PdfImportPreview
import com.excelsior.escritura.domain.model.ClassificationProposal
import com.excelsior.escritura.domain.model.ProjectType
import com.excelsior.escritura.domain.model.RecommendationStatus
import com.excelsior.escritura.domain.usecase.ClassifyFragments
import com.excelsior.escritura.domain.usecase.AnalyzeWritingGaps
import com.google.mlkit.common.MlKitException
import org.json.JSONException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.IOException

class AppViewModel(
    private val repository: ProjectRepository,
    private val pdfImporter: PdfImporter,
    private val preferences: UserPreferencesRepository,
    private val classifyFragments: ClassifyFragments,
    private val analyzeWritingGaps: AnalyzeWritingGaps,
    private val projectExporter: ProjectExporter
) : ViewModel() {
    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage
    private val _pdfImportState = MutableStateFlow(PdfImportUiState())
    private var pendingPdfImport: PendingPdfImport? = null
    val pdfImportState: StateFlow<PdfImportUiState> = _pdfImportState
    private val _classificationState = MutableStateFlow(ClassificationUiState())
    val classificationState: StateFlow<ClassificationUiState> = _classificationState.asStateFlow()
    private val _recommendationAnalysisState = MutableStateFlow(RecommendationAnalysisUiState())
    val recommendationAnalysisState: StateFlow<RecommendationAnalysisUiState> =
        _recommendationAnalysisState.asStateFlow()

    val backendUrl: StateFlow<String> = preferences.backendUrl
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), "")
    val theme: StateFlow<ThemePreference> = preferences.theme
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ThemePreference.SYSTEM)
    val fontScale: StateFlow<Float> = preferences.fontScale
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 1f)
    private val selectedProjectType = MutableStateFlow<ProjectType?>(null)
    @OptIn(ExperimentalCoroutinesApi::class)
    val projectTemplateFields: StateFlow<List<String>> = selectedProjectType
        .flatMapLatest { type -> if (type == null) flowOf(emptyList()) else preferences.projectTemplateFields(type) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val projects: StateFlow<List<ProjectEntity>> = repository.observeProjects()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val selectedProjectId = MutableStateFlow<Long?>(null)
    private val selectedStoryId = MutableStateFlow<Long?>(null)
    private val selectedHistoryFragmentId = MutableStateFlow<Long?>(null)

    @OptIn(ExperimentalCoroutinesApi::class)
    val areas: StateFlow<List<AreaEntity>> = selectedProjectId
        .flatMapLatest { projectId ->
            if (projectId == null) flowOf(emptyList()) else repository.observeAreas(projectId)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val stories: StateFlow<List<StoryEntity>> = selectedProjectId
        .flatMapLatest { projectId -> if (projectId == null) flowOf(emptyList()) else repository.observeStories(projectId) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val worldEntries: StateFlow<List<WorldEntryEntity>> = selectedProjectId
        .flatMapLatest { projectId -> if (projectId == null) flowOf(emptyList()) else repository.observeWorldEntries(projectId) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val storyWorldEntries: StateFlow<List<StoryWorldEntryEntity>> = selectedProjectId
        .flatMapLatest { projectId -> if (projectId == null) flowOf(emptyList()) else repository.observeStoryWorldEntries(projectId) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val worldOverrides: StateFlow<List<WorldOverrideEntity>> = selectedProjectId
        .flatMapLatest { projectId -> if (projectId == null) flowOf(emptyList()) else repository.observeWorldOverrides(projectId) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val worldRelationships: StateFlow<List<WorldRelationshipEntity>> = selectedProjectId
        .flatMapLatest { projectId -> if (projectId == null) flowOf(emptyList()) else repository.observeWorldRelationships(projectId) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val arcs: StateFlow<List<ArcEntity>> = selectedStoryId
        .flatMapLatest { storyId -> if (storyId == null) flowOf(emptyList()) else repository.observeArcs(storyId) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val chapters: StateFlow<List<ChapterEntity>> = selectedStoryId
        .flatMapLatest { storyId -> if (storyId == null) flowOf(emptyList()) else repository.observeChapters(storyId) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val scenes: StateFlow<List<SceneEntity>> = selectedStoryId
        .flatMapLatest { storyId -> if (storyId == null) flowOf(emptyList()) else repository.observeScenes(storyId) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val fragments: StateFlow<List<FragmentEntity>> = selectedProjectId
        .flatMapLatest { projectId ->
            if (projectId == null) flowOf(emptyList()) else repository.observeFragments(projectId)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val recommendations: StateFlow<List<RecommendationEntity>> = selectedProjectId
        .flatMapLatest { projectId ->
            if (projectId == null) flowOf(emptyList()) else repository.observeRecommendations(projectId)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val connections: StateFlow<List<ConnectionEntity>> = selectedProjectId
        .flatMapLatest { projectId ->
            if (projectId == null) flowOf(emptyList()) else repository.observeConnections(projectId)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val topics: StateFlow<List<TopicEntity>> = selectedProjectId
        .flatMapLatest { projectId ->
            if (projectId == null) flowOf(emptyList()) else repository.observeTopics(projectId)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val fragmentAreas: StateFlow<List<FragmentAreaEntity>> = selectedProjectId
        .flatMapLatest { projectId ->
            if (projectId == null) flowOf(emptyList()) else repository.observeFragmentAreas(projectId)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val fragmentTopics: StateFlow<List<FragmentTopicEntity>> = selectedProjectId
        .flatMapLatest { projectId ->
            if (projectId == null) flowOf(emptyList()) else repository.observeFragmentTopics(projectId)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val tags: StateFlow<List<TagEntity>> = selectedProjectId
        .flatMapLatest { projectId ->
            if (projectId == null) flowOf(emptyList()) else repository.observeTags(projectId)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val fragmentTags: StateFlow<List<FragmentTagEntity>> = selectedProjectId
        .flatMapLatest { projectId ->
            if (projectId == null) flowOf(emptyList()) else repository.observeFragmentTags(projectId)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val fragmentVersions: StateFlow<List<FragmentVersionEntity>> = selectedHistoryFragmentId
        .flatMapLatest { fragmentId ->
            if (fragmentId == null) flowOf(emptyList()) else repository.observeFragmentVersions(fragmentId)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun openProject(project: ProjectEntity) {
        selectedProjectId.value = project.id
        selectedProjectType.value = ProjectType.fromStoredValue(project.type)
        runDatabaseAction { repository.ensureStandardAreas(project.id) }
        runDatabaseAction { repository.ensureStories(project.id) }
    }

    fun closeProject() {
        selectedProjectId.value = null
        selectedProjectType.value = null
        selectedStoryId.value = null
        selectedHistoryFragmentId.value = null
    }

    fun selectStory(storyId: Long) { selectedStoryId.value = storyId }
    fun createStory(projectId: Long, name: String, isAu: Boolean, baseStoryId: Long?) =
        runDatabaseAction { repository.createStory(projectId, name, isAu, baseStoryId) }
    fun createWorldEntry(projectId: Long, storyId: Long, type: String, name: String, summary: String, details: String, imageUris: String) =
        runDatabaseAction { repository.createWorldEntry(projectId, storyId, type, name, summary, details, imageUris) }
    fun saveWorldOverride(storyId: Long, entryId: Long, fieldKey: String, value: String) =
        runDatabaseAction { repository.saveWorldOverride(storyId, entryId, fieldKey, value) }
    fun saveWorldEntry(entry: WorldEntryEntity, name: String, summary: String, details: String, imageUris: String) =
        runDatabaseAction { repository.saveWorldEntry(entry, name, summary, details, imageUris) }
    fun createWorldRelationship(projectId: Long, sourceEntryId: Long, targetEntryId: Long, label: String, description: String) =
        runDatabaseAction { repository.createWorldRelationship(projectId, sourceEntryId, targetEntryId, label, description) }
    fun createArc(storyId: Long, title: String) = runDatabaseAction { repository.createArc(storyId, title) }
    fun createChapter(arcId: Long, title: String) = runDatabaseAction { repository.createChapter(arcId, title) }
    fun saveChapter(chapter: ChapterEntity, title: String, content: String) =
        runDatabaseAction { repository.saveChapter(chapter, title, content) }
    fun createScene(chapterId: Long, title: String) = runDatabaseAction { repository.createScene(chapterId, title) }

    fun openFragmentHistory(fragmentId: Long) {
        selectedHistoryFragmentId.value = fragmentId
    }

    fun restoreFragmentVersion(version: FragmentVersionEntity) =
        runDatabaseAction { repository.restoreFragmentVersion(version.id) }

    fun clearError() {
        _errorMessage.value = null
    }

    fun clearPdfImportMessage() {
        _pdfImportState.value = _pdfImportState.value.copy(message = null)
    }

    fun cancelPdfImportPreview() {
        pendingPdfImport = null
        _pdfImportState.value = PdfImportUiState()
    }

    fun applyPdfImportPreview(selectedIndexes: Set<Int>, areaAssignments: Map<Int, Long?>) = viewModelScope.launch {
        val pending = pendingPdfImport ?: return@launch
        try {
            val summary = repository.saveImportedPdf(
                pending.projectId,
                pending.fileName,
                pending.result,
                selectedIndexes,
                areaAssignments,
                pending.storyId
            )
            val message = when {
                summary.duplicateFile -> "Este PDF ya se había importado en este proyecto."
                summary.importedFragments == 0 -> "No se añadieron fragmentos."
                else -> "Se importaron ${summary.importedFragments} fragmentos."
            }
            pendingPdfImport = null
            _pdfImportState.value = PdfImportUiState(message = message)
        } catch (error: SQLiteException) {
            _pdfImportState.value = PdfImportUiState(
                message = error.localizedMessage ?: "No se pudo guardar el contenido seleccionado."
            )
        } catch (error: IllegalArgumentException) {
            _pdfImportState.value = PdfImportUiState(message = error.localizedMessage ?: "La selección no es válida.")
        }
    }

    fun clearClassificationMessage() {
        _classificationState.value = _classificationState.value.copy(message = null)
    }

    fun discardClassification() {
        _classificationState.value = ClassificationUiState()
    }

    fun updateClassificationArea(blockId: String, areaId: Long?) {
        val state = _classificationState.value
        _classificationState.value = state.copy(
            proposals = state.proposals.map { proposal ->
                if (proposal.blockId == blockId) proposal.copy(areaId = areaId) else proposal
            }
        )
    }

    fun saveBackendUrl(value: String) = viewModelScope.launch {
        try {
            preferences.saveBackendUrl(value)
        } catch (error: IOException) {
            _errorMessage.value = error.localizedMessage ?: "No se pudo guardar la URL del backend."
        }
    }

    fun saveTheme(value: ThemePreference) = viewModelScope.launch {
        try {
            preferences.saveTheme(value)
        } catch (error: IOException) {
            _errorMessage.value = error.localizedMessage ?: "No se pudo guardar el tema."
        }
    }

    fun saveFontScale(value: Float) = viewModelScope.launch {
        try {
            preferences.saveFontScale(value)
        } catch (error: IOException) {
            _errorMessage.value = error.localizedMessage ?: "No se pudo guardar el tamaño de texto."
        }
    }

    fun saveProjectTemplate(type: ProjectType, areaNames: List<String>, fieldNames: List<String>) = viewModelScope.launch {
        try {
            preferences.saveProjectTemplate(type, areaNames, fieldNames)
        } catch (error: IOException) {
            _errorMessage.value = error.localizedMessage ?: "No se pudo guardar la plantilla."
        }
    }

    fun classify(project: ProjectEntity, fragments: List<FragmentEntity>, areas: List<AreaEntity>) =
        viewModelScope.launch {
            val endpoint = backendUrl.value
            if (endpoint.isBlank()) {
                _classificationState.value = ClassificationUiState(
                    message = "Configura primero la URL HTTPS del backend en Ajustes."
                )
                return@launch
            }
            _classificationState.value = ClassificationUiState(isRunning = true)
            try {
                val proposals = classifyFragments(
                    endpoint = endpoint,
                    projectType = ProjectType.fromStoredValue(project.type),
                    fragments = fragments,
                    areas = areas
                ) { completed, total ->
                    _classificationState.value = ClassificationUiState(
                        isRunning = true,
                        completedBatches = completed,
                        totalBatches = total
                    )
                }
                _classificationState.value = ClassificationUiState(proposals = proposals)
            } catch (error: IOException) {
                _classificationState.value = ClassificationUiState(
                    message = error.localizedMessage ?: "No se pudo conectar con el backend."
                )
            } catch (error: IllegalArgumentException) {
                _classificationState.value = ClassificationUiState(
                    message = error.localizedMessage ?: "La respuesta del backend no es válida."
                )
            } catch (error: JSONException) {
                _classificationState.value = ClassificationUiState(
                    message = "El backend devolvió JSON incompleto o mal formado."
                )
            }
        }

    fun applyClassification(projectId: Long, originalFragments: List<FragmentEntity>) =
        runDatabaseAction {
            val proposals = _classificationState.value.proposals
            repository.applyClassifications(projectId, originalFragments, proposals)
            _classificationState.value = ClassificationUiState()
        }

    fun clearRecommendationAnalysisMessage() {
        _recommendationAnalysisState.value =
            _recommendationAnalysisState.value.copy(message = null)
    }

    fun analyzeRecommendationsLocally(projectId: Long) = viewModelScope.launch {
        _recommendationAnalysisState.value = RecommendationAnalysisUiState(isRunning = true, completedBatches = 0, totalBatches = 1)
        try {
            val added = repository.analyzeLocalRecommendations(projectId)
            _recommendationAnalysisState.value = RecommendationAnalysisUiState(
                message = if (added == 0) "El análisis local no encontró pendientes nuevos." else "Análisis local: $added recomendaciones nuevas."
            )
        } catch (error: SQLiteException) {
            _recommendationAnalysisState.value = RecommendationAnalysisUiState(message = error.localizedMessage ?: "No se pudo analizar el proyecto localmente.")
        }
    }

    fun analyzeRecommendations(
        project: ProjectEntity,
        fragments: List<FragmentEntity>,
        areas: List<AreaEntity>
    ) = viewModelScope.launch {
        val endpoint = backendUrl.value
        if (endpoint.isBlank()) {
            _recommendationAnalysisState.value = RecommendationAnalysisUiState(
                message = "Configura primero la URL HTTPS del backend en Ajustes."
            )
            return@launch
        }
        _recommendationAnalysisState.value = RecommendationAnalysisUiState(isRunning = true)
        try {
            val drafts = analyzeWritingGaps(
                endpoint = endpoint,
                projectType = ProjectType.fromStoredValue(project.type),
                fragments = fragments,
                areas = areas
            ) { completed, total ->
                _recommendationAnalysisState.value = RecommendationAnalysisUiState(
                    isRunning = true,
                    completedBatches = completed,
                    totalBatches = total
                )
            }
            val added = repository.saveRecommendations(project.id, drafts)
            _recommendationAnalysisState.value = RecommendationAnalysisUiState(
                message = if (added == 0) {
                    "No se encontraron recomendaciones nuevas."
                } else {
                    "Se añadieron $added recomendaciones para que las revises."
                }
            )
        } catch (error: IOException) {
            _recommendationAnalysisState.value = RecommendationAnalysisUiState(
                message = error.localizedMessage ?: "No se pudo conectar con el backend."
            )
        } catch (error: IllegalArgumentException) {
            _recommendationAnalysisState.value = RecommendationAnalysisUiState(
                message = error.localizedMessage ?: "La respuesta del backend no es válida."
            )
        } catch (error: JSONException) {
            _recommendationAnalysisState.value = RecommendationAnalysisUiState(
                message = "El backend devolvió JSON incompleto o mal formado."
            )
        } catch (error: SQLiteException) {
            _recommendationAnalysisState.value = RecommendationAnalysisUiState(
                message = error.localizedMessage ?: "No se pudieron guardar las recomendaciones."
            )
        }
    }

    fun updateRecommendationsStatus(
        recommendations: List<RecommendationEntity>,
        status: RecommendationStatus
    ) = runDatabaseAction {
        repository.updateRecommendationStatuses(recommendations, status)
    }

    fun completeRecommendation(
        recommendation: RecommendationEntity,
        areaId: Long?,
        text: String
    ) = runDatabaseAction {
        repository.completeRecommendation(recommendation, areaId, text)
    }

    fun exportProject(projectId: Long, destination: Uri, format: ExportFormat) =
        viewModelScope.launch {
            try {
                projectExporter.export(projectId, destination, format)
            } catch (error: IOException) {
                _errorMessage.value = error.localizedMessage ?: "No se pudo crear el archivo exportado."
            } catch (error: IllegalArgumentException) {
                _errorMessage.value = error.localizedMessage ?: "No se pudo preparar la exportación."
            } catch (error: SecurityException) {
                _errorMessage.value = error.localizedMessage ?: "No se pudo escribir en el destino elegido."
            }
        }

    private fun runDatabaseAction(action: suspend () -> Unit) = viewModelScope.launch {
        try {
            action()
        } catch (error: SQLiteException) {
            _errorMessage.value = error.localizedMessage ?: "Comprueba el almacenamiento del dispositivo e inténtalo de nuevo."
        } catch (error: IllegalArgumentException) {
            _errorMessage.value = error.localizedMessage ?: "Los datos no son válidos y no se guardaron."
        }
    }

    fun createProject(name: String, type: ProjectType) = viewModelScope.launch {
        try {
            val template = preferences.getProjectTemplate(type)
            repository.createProject(name, type, template)
        } catch (error: IOException) {
            _errorMessage.value = error.localizedMessage ?: "No se pudo crear el proyecto."
        } catch (error: SQLiteException) {
            _errorMessage.value = error.localizedMessage ?: "No se pudo guardar el proyecto."
        } catch (error: IllegalArgumentException) {
            _errorMessage.value = error.localizedMessage ?: "Los datos del proyecto no son válidos."
        }
    }

    fun renameProject(project: ProjectEntity, name: String) =
        runDatabaseAction { repository.renameProject(project, name) }

    fun deleteProject(project: ProjectEntity) =
        runDatabaseAction { repository.deleteProject(project) }

    fun createArea(projectId: Long, name: String) =
        runDatabaseAction { repository.createArea(projectId, name) }

    fun saveFragment(
        projectId: Long,
        fragmentId: Long,
        areaId: Long?,
        text: String,
        sourcePage: Int?,
        contentHash: String?,
        title: String,
        status: String,
        priority: Int,
        isFavorite: Boolean,
        customFields: String = ""
    ) =
        runDatabaseAction {
            repository.saveFragment(
                FragmentEntity(
                    id = fragmentId,
                    projectId = projectId,
                    areaId = areaId,
                    text = text.trim(),
                    sourcePage = sourcePage,
                    sortOrder = 0,
                    updatedAt = System.currentTimeMillis(),
                    contentHash = contentHash,
                    title = title,
                    status = status,
                    priority = priority,
                    isFavorite = isFavorite,
                    customFields = customFields
                )
            )
        }

    fun splitFragment(fragmentId: Long, firstText: String, secondText: String) =
        runDatabaseAction { repository.splitFragment(fragmentId, firstText, secondText) }

    fun mergeFragments(primaryId: Long, secondaryId: Long) =
        runDatabaseAction { repository.mergeFragments(primaryId, secondaryId) }

    fun renameArea(area: AreaEntity, name: String) =
        runDatabaseAction { repository.renameArea(area, name) }

    fun deleteArea(area: AreaEntity) =
        runDatabaseAction { repository.deleteArea(area) }

    fun createTopic(projectId: Long, areaId: Long, parentTopicId: Long?, name: String) =
        runDatabaseAction { repository.createTopic(projectId, areaId, parentTopicId, name) }

    fun renameTopic(topic: TopicEntity, name: String) =
        runDatabaseAction { repository.renameTopic(topic, name) }

    fun deleteTopic(topic: TopicEntity) =
        runDatabaseAction { repository.deleteTopic(topic) }

    fun assignFragmentToArea(fragmentId: Long, areaId: Long) =
        runDatabaseAction { repository.assignFragmentToArea(fragmentId, areaId) }

    fun removeFragmentFromArea(fragmentId: Long, areaId: Long) =
        runDatabaseAction { repository.removeFragmentFromArea(fragmentId, areaId) }

    fun assignFragmentToTopic(fragmentId: Long, topicId: Long) =
        runDatabaseAction { repository.assignFragmentToTopic(fragmentId, topicId) }

    fun removeFragmentFromTopic(fragmentId: Long, topicId: Long) =
        runDatabaseAction { repository.removeFragmentFromTopic(fragmentId, topicId) }

    fun createTag(projectId: Long, name: String) =
        runDatabaseAction { repository.createTag(projectId, name) }

    fun assignTag(fragmentId: Long, tagId: Long) =
        runDatabaseAction { repository.assignTag(fragmentId, tagId) }

    fun removeTag(fragmentId: Long, tagId: Long) =
        runDatabaseAction { repository.removeTag(fragmentId, tagId) }

    fun deleteFragment(fragment: FragmentEntity) =
        runDatabaseAction { repository.deleteFragment(fragment) }

    fun createConnection(projectId: Long, sourceFragmentId: Long, targetFragmentId: Long, label: String) =
        runDatabaseAction {
            repository.createConnection(projectId, sourceFragmentId, targetFragmentId, label)
        }

    fun deleteConnection(connection: ConnectionEntity) =
        runDatabaseAction { repository.deleteConnection(connection) }

    fun updateConnectionLabel(connection: ConnectionEntity, label: String) =
        runDatabaseAction { repository.updateConnectionLabel(connection, label) }

    fun importPdf(projectId: Long, storyId: Long?, uri: Uri) = viewModelScope.launch {
        _pdfImportState.value = PdfImportUiState(isImporting = true, status = "Abriendo documento…")
        try {
            val fileName = pdfImporter.displayName(uri)
            val result = pdfImporter.extract(uri) { page, total, usingOcr ->
                _pdfImportState.value = PdfImportUiState(
                    isImporting = true,
                    currentPage = page,
                    totalPages = total,
                    status = if (usingOcr) "Aplicando OCR en la página $page…" else "Extrayendo texto de la página $page…"
                )
            }
            if (result.pages.isEmpty()) {
                _pdfImportState.value = PdfImportUiState(
                    message = "No se encontró texto legible en el PDF; no se importó contenido."
                )
                return@launch
            }
            val preview = repository.previewPdfImport(projectId, fileName, result, storyId)
            pendingPdfImport = PendingPdfImport(projectId, storyId, fileName, result)
            _pdfImportState.value = PdfImportUiState(preview = preview)
        } catch (error: IOException) {
            _pdfImportState.value = PdfImportUiState(
                message = error.localizedMessage ?: "No se pudo leer el PDF seleccionado."
            )
        } catch (error: SQLiteException) {
            _pdfImportState.value = PdfImportUiState(
                message = error.localizedMessage ?: "No se pudo guardar el contenido en el dispositivo."
            )
        } catch (error: MlKitException) {
            _pdfImportState.value = PdfImportUiState(
                message = error.localizedMessage ?: "El OCR no pudo procesar una página del documento."
            )
        } catch (error: SecurityException) {
            _pdfImportState.value = PdfImportUiState(
                message = error.localizedMessage ?: "No se pudo acceder al PDF. Selecciónalo de nuevo."
            )
        } catch (error: IllegalArgumentException) {
            _pdfImportState.value = PdfImportUiState(
                message = error.localizedMessage ?: "El archivo no es un PDF válido."
            )
        }
    }
}

data class PdfImportUiState(
    val isImporting: Boolean = false,
    val currentPage: Int = 0,
    val totalPages: Int = 0,
    val status: String = "",
    val message: String? = null,
    val preview: PdfImportPreview? = null
)

private data class PendingPdfImport(
    val projectId: Long,
    val storyId: Long?,
    val fileName: String,
    val result: PdfImportResult
)

data class ClassificationUiState(
    val isRunning: Boolean = false,
    val completedBatches: Int = 0,
    val totalBatches: Int = 0,
    val proposals: List<ClassificationProposal> = emptyList(),
    val message: String? = null
)

data class RecommendationAnalysisUiState(
    val isRunning: Boolean = false,
    val completedBatches: Int = 0,
    val totalBatches: Int = 0,
    val message: String? = null
)

class AppViewModelFactory(
    private val repository: ProjectRepository,
    private val pdfImporter: PdfImporter,
    private val preferences: UserPreferencesRepository,
    private val classifyFragments: ClassifyFragments,
    private val analyzeWritingGaps: AnalyzeWritingGaps,
    private val projectExporter: ProjectExporter
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AppViewModel::class.java)) {
            return AppViewModel(
                repository,
                pdfImporter,
                preferences,
                classifyFragments,
                analyzeWritingGaps,
                projectExporter
            ) as T
        }
        throw IllegalArgumentException("Tipo de ViewModel desconocido: ${modelClass.name}")
    }
}
