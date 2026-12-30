package com.excelsior.escritura.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.Canvas
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Slider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import coil.compose.AsyncImage
import android.content.Intent
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.excelsior.escritura.data.local.AreaEntity
import com.excelsior.escritura.data.local.ConnectionEntity
import com.excelsior.escritura.data.local.FragmentEntity
import com.excelsior.escritura.data.local.FragmentAreaEntity
import com.excelsior.escritura.data.local.FragmentTopicEntity
import com.excelsior.escritura.data.local.FragmentTagEntity
import com.excelsior.escritura.data.local.TagEntity
import com.excelsior.escritura.data.local.TopicEntity
import com.excelsior.escritura.data.local.FragmentVersionEntity
import com.excelsior.escritura.data.repository.PdfImportPreview
import com.excelsior.escritura.data.repository.PdfCandidateKind
import com.excelsior.escritura.data.local.ProjectEntity
import com.excelsior.escritura.data.local.RecommendationEntity
import com.excelsior.escritura.data.local.StoryEntity
import com.excelsior.escritura.data.local.WorldEntryEntity
import com.excelsior.escritura.data.local.StoryWorldEntryEntity
import com.excelsior.escritura.data.local.WorldOverrideEntity
import com.excelsior.escritura.data.local.ArcEntity
import com.excelsior.escritura.data.local.ChapterEntity
import com.excelsior.escritura.data.local.SceneEntity
import com.excelsior.escritura.data.local.WorldRelationshipEntity
import com.excelsior.escritura.data.export.ExportFormat
import com.excelsior.escritura.data.settings.ThemePreference
import com.excelsior.escritura.domain.model.ClassificationProposal
import com.excelsior.escritura.domain.model.ProjectType
import com.excelsior.escritura.domain.model.RecommendationStatus
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.delay

@Composable
fun EscrituraApp(viewModel: AppViewModel) {
    val projects by viewModel.projects.collectAsStateWithLifecycle()
    val stories by viewModel.stories.collectAsStateWithLifecycle()
    val worldEntries by viewModel.worldEntries.collectAsStateWithLifecycle()
    val storyWorldEntries by viewModel.storyWorldEntries.collectAsStateWithLifecycle()
    val worldOverrides by viewModel.worldOverrides.collectAsStateWithLifecycle()
    val worldRelationships by viewModel.worldRelationships.collectAsStateWithLifecycle()
    val arcs by viewModel.arcs.collectAsStateWithLifecycle()
    val chapters by viewModel.chapters.collectAsStateWithLifecycle()
    val scenes by viewModel.scenes.collectAsStateWithLifecycle()
    val areas by viewModel.areas.collectAsStateWithLifecycle()
    val fragments by viewModel.fragments.collectAsStateWithLifecycle()
    val recommendations by viewModel.recommendations.collectAsStateWithLifecycle()
    val connections by viewModel.connections.collectAsStateWithLifecycle()
    val topics by viewModel.topics.collectAsStateWithLifecycle()
    val fragmentAreas by viewModel.fragmentAreas.collectAsStateWithLifecycle()
    val fragmentTopics by viewModel.fragmentTopics.collectAsStateWithLifecycle()
    val tags by viewModel.tags.collectAsStateWithLifecycle()
    val fragmentTags by viewModel.fragmentTags.collectAsStateWithLifecycle()
    val fragmentVersions by viewModel.fragmentVersions.collectAsStateWithLifecycle()
    val errorMessage by viewModel.errorMessage.collectAsStateWithLifecycle()
    val pdfImportState by viewModel.pdfImportState.collectAsStateWithLifecycle()
    val classificationState by viewModel.classificationState.collectAsStateWithLifecycle()
    val recommendationAnalysisState by viewModel.recommendationAnalysisState.collectAsStateWithLifecycle()
    val backendUrl by viewModel.backendUrl.collectAsStateWithLifecycle()
    val theme by viewModel.theme.collectAsStateWithLifecycle()
    val fontScale by viewModel.fontScale.collectAsStateWithLifecycle()
    val projectTemplateFields by viewModel.projectTemplateFields.collectAsStateWithLifecycle()
    var activeProject by remember { mutableStateOf<ProjectEntity?>(null) }
    var importTargetStoryId by remember { mutableStateOf<Long?>(null) }
    val pdfPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        val projectId = activeProject?.id
        if (uri != null && projectId != null) viewModel.importPdf(projectId, importTargetStoryId, uri)
    }
    val pdfExportPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument(ExportFormat.PDF.mimeType)
    ) { uri ->
        val projectId = activeProject?.id
        if (uri != null && projectId != null) viewModel.exportProject(projectId, uri, ExportFormat.PDF)
    }
    val docxExportPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument(ExportFormat.DOCX.mimeType)
    ) { uri ->
        val projectId = activeProject?.id
        if (uri != null && projectId != null) viewModel.exportProject(projectId, uri, ExportFormat.DOCX)
    }
    val htmlExportPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument(ExportFormat.HTML.mimeType)
    ) { uri ->
        val projectId = activeProject?.id
        if (uri != null && projectId != null) viewModel.exportProject(projectId, uri, ExportFormat.HTML)
    }

    if (errorMessage != null) {
        AlertDialog(
            onDismissRequest = viewModel::clearError,
            title = { Text("No se pudo completar la operación") },
            text = { Text(errorMessage.orEmpty()) },
            confirmButton = {
                TextButton(onClick = viewModel::clearError) { Text("Aceptar") }
            }
        )
    }
    pdfImportState.message?.let { message ->
        AlertDialog(
            onDismissRequest = viewModel::clearPdfImportMessage,
            title = { Text("Importación de documento") },
            text = { Text(message) },
            confirmButton = {
                TextButton(onClick = viewModel::clearPdfImportMessage) { Text("Aceptar") }
            }
        )
    }
    pdfImportState.preview?.let { preview ->
        PdfImportPreviewDialog(
            preview = preview,
            areas = areas,
            onDismiss = viewModel::cancelPdfImportPreview,
            onApply = viewModel::applyPdfImportPreview
        )
    }

    if (activeProject == null) {
        ProjectsScreen(
            projects = projects,
            onOpen = {
                activeProject = it
                viewModel.openProject(it)
            },
            onCreate = viewModel::createProject,
            onRename = viewModel::renameProject,
            onDelete = viewModel::deleteProject,
            backendUrl = backendUrl,
            theme = theme,
            fontScale = fontScale,
            onSaveBackendUrl = viewModel::saveBackendUrl,
            onSaveTheme = viewModel::saveTheme,
            onSaveFontScale = viewModel::saveFontScale
        )
    } else {
        ProjectEditorScreen(
            project = activeProject!!,
            stories = stories,
            worldEntries = worldEntries,
            storyWorldEntries = storyWorldEntries,
            worldOverrides = worldOverrides,
            worldRelationships = worldRelationships,
            arcs = arcs,
            chapters = chapters,
            scenes = scenes,
            areas = areas,
            fragments = fragments,
            importState = pdfImportState,
            classificationState = classificationState,
            recommendationAnalysisState = recommendationAnalysisState,
            recommendations = recommendations,
            connections = connections,
            topics = topics,
            fragmentAreas = fragmentAreas,
            fragmentTopics = fragmentTopics,
            tags = tags,
            fragmentTags = fragmentTags,
            fragmentVersions = fragmentVersions,
            templateFields = projectTemplateFields,
            onSelectStory = viewModel::selectStory,
            onCreateStory = viewModel::createStory,
            onCreateWorldEntry = viewModel::createWorldEntry,
            onSaveWorldEntry = viewModel::saveWorldEntry,
            onSaveWorldOverride = viewModel::saveWorldOverride,
            onCreateWorldRelationship = viewModel::createWorldRelationship,
            onCreateArc = viewModel::createArc,
            onCreateChapter = viewModel::createChapter,
            onSaveChapter = viewModel::saveChapter,
            onCreateScene = viewModel::createScene,
            backendUrl = backendUrl,
            onBack = {
                activeProject = null
                viewModel.closeProject()
            },
            onRenameProject = { name ->
                activeProject = activeProject!!.copy(name = name)
                viewModel.renameProject(activeProject!!, name)
            },
            onCreateArea = { viewModel.createArea(activeProject!!.id, it) },
            onSaveTemplate = viewModel::saveProjectTemplate,
            onCreateTopic = { areaId, parentId, name ->
                viewModel.createTopic(activeProject!!.id, areaId, parentId, name)
            },
            onCreateTag = { viewModel.createTag(activeProject!!.id, it) },
            onAssignFragmentArea = viewModel::assignFragmentToArea,
            onRemoveFragmentArea = viewModel::removeFragmentFromArea,
            onAssignFragmentTopic = viewModel::assignFragmentToTopic,
            onRemoveFragmentTopic = viewModel::removeFragmentFromTopic,
            onAssignTag = viewModel::assignTag,
            onRemoveTag = viewModel::removeTag,
            onOpenFragmentHistory = viewModel::openFragmentHistory,
            onRestoreFragmentVersion = viewModel::restoreFragmentVersion,
            onRenameArea = viewModel::renameArea,
            onDeleteArea = viewModel::deleteArea,
            onSaveFragment = { id, areaId, text, sourcePage, contentHash, title, status, priority, favorite, customFields ->
                viewModel.saveFragment(
                    activeProject!!.id,
                    id,
                    areaId,
                    text,
                    sourcePage,
                    contentHash,
                    title,
                    status,
                    priority,
                    favorite,
                    customFields
                )
            },
            onPickPdf = { storyId ->
                importTargetStoryId = storyId
                pdfPicker.launch(
                    arrayOf(
                        "application/pdf",
                        "text/plain",
                        "text/markdown",
                        "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
                    )
                )
            },
            onClassify = { viewModel.classify(activeProject!!, fragments, areas) },
            onUpdateClassification = viewModel::updateClassificationArea,
            onApplyClassification = {
                viewModel.applyClassification(activeProject!!.id, fragments)
            },
            onDiscardClassification = viewModel::discardClassification,
            onClearClassificationMessage = viewModel::clearClassificationMessage,
            onAnalyzeRecommendations = {
                viewModel.analyzeRecommendations(activeProject!!, fragments, areas)
            },
            onAnalyzeRecommendationsLocally = { viewModel.analyzeRecommendationsLocally(activeProject!!.id) },
            onClearRecommendationAnalysisMessage = viewModel::clearRecommendationAnalysisMessage,
            onUpdateRecommendationStatus = viewModel::updateRecommendationsStatus,
            onCompleteRecommendation = viewModel::completeRecommendation,
            onExport = { format ->
                val baseName = activeProject!!.name
                    .replace(Regex("[^A-Za-z0-9._-]+"), "_")
                    .trim('_')
                    .ifBlank { "proyecto" }
                val filename = "$baseName.${format.extension}"
                when (format) {
                    ExportFormat.PDF -> pdfExportPicker.launch(filename)
                    ExportFormat.DOCX -> docxExportPicker.launch(filename)
                    ExportFormat.HTML -> htmlExportPicker.launch(filename)
                }
            },
            onDeleteFragment = viewModel::deleteFragment,
            onSplitFragment = viewModel::splitFragment,
            onMergeFragments = viewModel::mergeFragments,
            onCreateConnection = { sourceId, targetId, label ->
                viewModel.createConnection(activeProject!!.id, sourceId, targetId, label)
            },
            onDeleteConnection = viewModel::deleteConnection,
            onUpdateConnectionLabel = viewModel::updateConnectionLabel
        )
    }
}

@Composable
private fun ProjectsScreen(
    projects: List<ProjectEntity>,
    onOpen: (ProjectEntity) -> Unit,
    onCreate: (String, ProjectType) -> Unit,
    onRename: (ProjectEntity, String) -> Unit,
    onDelete: (ProjectEntity) -> Unit,
    backendUrl: String,
    theme: ThemePreference,
    fontScale: Float,
    onSaveBackendUrl: (String) -> Unit,
    onSaveTheme: (ThemePreference) -> Unit,
    onSaveFontScale: (Float) -> Unit
) {
    var showCreate by remember { mutableStateOf(false) }
    var projectToEdit by remember { mutableStateOf<ProjectEntity?>(null) }
    var projectToDelete by remember { mutableStateOf<ProjectEntity?>(null) }
    var showSettings by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    val filteredProjects = projects.filter { it.name.contains(searchQuery, ignoreCase = true) }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = { showCreate = true }) {
                Icon(Icons.Default.Add, contentDescription = "Crear proyecto")
            }
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 20.dp)) {
            Spacer(Modifier.height(28.dp))
            Card(Modifier.fillMaxWidth().height(190.dp)) {
                Image(
                    painter = painterResource(com.excelsior.escritura.R.drawable.emblema_excelsior),
                    contentDescription = "Emblema Excelsior: organización y escritura",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Spacer(Modifier.height(18.dp))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Excelsior", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                    Text("Tu espacio para ordenar historias e ideas", style = MaterialTheme.typography.bodyLarge)
                }
                IconButton(onClick = { showSettings = true }) {
                    Icon(Icons.Default.Settings, contentDescription = "Ajustes")
                }
            }
            Spacer(Modifier.height(20.dp))
            if (projects.isNotEmpty()) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    label = { Text("Buscar proyectos") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(12.dp))
            }
            if (projects.isEmpty()) {
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(20.dp)) {
                        Text("Aún no tienes proyectos", style = MaterialTheme.typography.titleMedium)
                        Text("Crea uno para empezar a reunir tus notas y borradores.")
                        Spacer(Modifier.height(12.dp))
                        Button(onClick = { showCreate = true }) { Text("Crear proyecto") }
                    }
                }
            } else {
                if (filteredProjects.isEmpty()) {
                    Text("No se encontraron proyectos con ese nombre.")
                }
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(filteredProjects, key = { it.id }) { project ->
                        Card(
                            onClick = { onOpen(project) },
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors()
                        ) {
                            Row(
                                Modifier.fillMaxWidth().padding(start = 16.dp, top = 14.dp, bottom = 14.dp, end = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text(project.name, style = MaterialTheme.typography.titleMedium)
                                    Text(ProjectType.fromStoredValue(project.type).label, style = MaterialTheme.typography.bodyMedium)
                                }
                                IconButton(onClick = { projectToEdit = project }) {
                                    Icon(Icons.Default.Edit, contentDescription = "Renombrar proyecto")
                                }
                                IconButton(onClick = { projectToDelete = project }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Eliminar proyecto")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreate) {
        ProjectDialog(
            title = "Nuevo proyecto",
            onDismiss = { showCreate = false },
            onSave = { name, type ->
                onCreate(name, type)
                showCreate = false
            }
        )
    }
    projectToEdit?.let { project ->
        TextEntryDialog(
            title = "Renombrar proyecto",
            initialValue = project.name,
            onDismiss = { projectToEdit = null },
            onSave = { onRename(project, it); projectToEdit = null }
        )
    }
    projectToDelete?.let { project ->
        ConfirmDialog(
            title = "Eliminar proyecto",
            message = "Se eliminarán “${project.name}” y todo su contenido. Esta acción no se puede deshacer.",
            onDismiss = { projectToDelete = null },
            onConfirm = { onDelete(project); projectToDelete = null }
        )
    }
    if (showSettings) {
        SettingsDialog(
            backendUrl = backendUrl,
            theme = theme,
            fontScale = fontScale,
            onDismiss = { showSettings = false },
            onSaveBackendUrl = onSaveBackendUrl,
            onSaveTheme = onSaveTheme,
            onSaveFontScale = onSaveFontScale
        )
    }
}

@Composable
private fun ProjectTemplateDialog(
    projectType: ProjectType,
    initialAreas: List<String>,
    initialFieldNames: List<String>,
    onDismiss: () -> Unit,
    onSave: (List<String>, List<String>) -> Unit
) {
    var text by remember(projectType, initialAreas) { mutableStateOf(initialAreas.joinToString("\n")) }
    var fieldText by remember(projectType, initialFieldNames) { mutableStateOf(initialFieldNames.joinToString("\n")) }
    val names = text.lines().map { it.trim() }.filter { it.isNotBlank() }.distinct()
    val fields = fieldText.lines().map { it.trim() }.filter { it.isNotBlank() }.distinct()
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Plantilla · ${projectType.label}") },
        text = {
            Column(
                Modifier.heightIn(max = 560.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Edita una área por línea. Se usará al crear proyectos nuevos de este tipo.")
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    label = { Text("Áreas de la plantilla") },
                    modifier = Modifier.fillMaxWidth().height(240.dp),
                    minLines = 8
                )
                Text("Campos personalizados sugeridos en cada ficha nueva")
                OutlinedTextField(
                    value = fieldText,
                    onValueChange = { fieldText = it },
                    label = { Text("Un nombre de campo por línea") },
                    placeholder = { Text("Motivación\nDescripción\nObjetivo") },
                    modifier = Modifier.fillMaxWidth().height(140.dp),
                    minLines = 4
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(names, fields) }, enabled = names.isNotEmpty()) { Text("Guardar plantilla") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}

@Composable
private fun ProjectDialog(
    title: String,
    onDismiss: () -> Unit,
    onSave: (String, ProjectType) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var type by remember { mutableStateOf(ProjectType.NOVELA) }
    var expanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nombre del proyecto") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences)
                )
                Box {
                    androidx.compose.material3.OutlinedButton(onClick = { expanded = true }) {
                        Text("Tipo: ${type.label}")
                    }
                    DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        ProjectType.entries.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option.label) },
                                onClick = { type = option; expanded = false }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(name.trim(), type) }, enabled = name.isNotBlank()) { Text("Crear") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}

@Composable
private fun ProjectEditorScreen(
    project: ProjectEntity,
    stories: List<StoryEntity>,
    worldEntries: List<WorldEntryEntity>,
    storyWorldEntries: List<StoryWorldEntryEntity>,
    worldOverrides: List<WorldOverrideEntity>,
    worldRelationships: List<WorldRelationshipEntity>,
    arcs: List<ArcEntity>,
    chapters: List<ChapterEntity>,
    scenes: List<SceneEntity>,
    areas: List<AreaEntity>,
    fragments: List<FragmentEntity>,
    importState: PdfImportUiState,
    classificationState: ClassificationUiState,
    recommendationAnalysisState: RecommendationAnalysisUiState,
    recommendations: List<RecommendationEntity>,
    connections: List<ConnectionEntity>,
    topics: List<TopicEntity>,
    fragmentAreas: List<FragmentAreaEntity>,
    fragmentTopics: List<FragmentTopicEntity>,
    tags: List<TagEntity>,
    fragmentTags: List<FragmentTagEntity>,
    fragmentVersions: List<FragmentVersionEntity>,
    templateFields: List<String>,
    onSelectStory: (Long) -> Unit,
    onCreateStory: (Long, String, Boolean, Long?) -> Unit,
    onCreateWorldEntry: (Long, Long, String, String, String, String, String) -> Unit,
    onSaveWorldEntry: (WorldEntryEntity, String, String, String, String) -> Unit,
    onSaveWorldOverride: (Long, Long, String, String) -> Unit,
    onCreateWorldRelationship: (Long, Long, Long, String, String) -> Unit,
    onCreateArc: (Long, String) -> Unit,
    onCreateChapter: (Long, String) -> Unit,
    onSaveChapter: (ChapterEntity, String, String) -> Unit,
    onCreateScene: (Long, String) -> Unit,
    backendUrl: String,
    onBack: () -> Unit,
    onRenameProject: (String) -> Unit,
    onCreateArea: (String) -> Unit,
    onSaveTemplate: (ProjectType, List<String>, List<String>) -> Unit,
    onCreateTopic: (Long, Long?, String) -> Unit,
    onCreateTag: (String) -> Unit,
    onAssignFragmentArea: (Long, Long) -> Unit,
    onRemoveFragmentArea: (Long, Long) -> Unit,
    onAssignFragmentTopic: (Long, Long) -> Unit,
    onRemoveFragmentTopic: (Long, Long) -> Unit,
    onAssignTag: (Long, Long) -> Unit,
    onRemoveTag: (Long, Long) -> Unit,
    onOpenFragmentHistory: (Long) -> Unit,
    onRestoreFragmentVersion: (FragmentVersionEntity) -> Unit,
    onRenameArea: (AreaEntity, String) -> Unit,
    onDeleteArea: (AreaEntity) -> Unit,
    onSaveFragment: (Long, Long?, String, Int?, String?, String, String, Int, Boolean, String) -> Unit,
    onPickPdf: (Long?) -> Unit,
    onClassify: () -> Unit,
    onUpdateClassification: (String, Long?) -> Unit,
    onApplyClassification: () -> Unit,
    onDiscardClassification: () -> Unit,
    onClearClassificationMessage: () -> Unit,
    onAnalyzeRecommendations: () -> Unit,
    onAnalyzeRecommendationsLocally: () -> Unit,
    onClearRecommendationAnalysisMessage: () -> Unit,
    onUpdateRecommendationStatus: (List<RecommendationEntity>, RecommendationStatus) -> Unit,
    onCompleteRecommendation: (RecommendationEntity, Long?, String) -> Unit,
    onExport: (ExportFormat) -> Unit,
    onDeleteFragment: (FragmentEntity) -> Unit,
    onSplitFragment: (Long, String, String) -> Unit,
    onMergeFragments: (Long, Long) -> Unit,
    onCreateConnection: (Long, Long, String) -> Unit,
    onDeleteConnection: (ConnectionEntity) -> Unit,
    onUpdateConnectionLabel: (ConnectionEntity, String) -> Unit
) {
    var selectedAreaId by remember(project.id) { mutableStateOf<Long?>(null) }
    var selectedArea by remember { mutableStateOf<AreaEntity?>(null) }
    var fragmentToEdit by remember { mutableStateOf<FragmentEntity?>(null) }
    var showNewFragment by remember { mutableStateOf(false) }
    var showNewArea by remember { mutableStateOf(false) }
    var showNewTopic by remember { mutableStateOf(false) }
    var showNewTag by remember { mutableStateOf(false) }
    var showTagFolders by remember(project.id) { mutableStateOf(false) }
    var showTemplateEditor by remember { mutableStateOf(false) }
    var showRenameArea by remember { mutableStateOf(false) }
    var showDeleteArea by remember { mutableStateOf(false) }
    var showRenameProject by remember { mutableStateOf(false) }
    var showExportDialog by remember { mutableStateOf(false) }
    var showClassificationConsent by remember { mutableStateOf(false) }
    var showRecommendationConsent by remember { mutableStateOf(false) }
    var showNewConnection by remember { mutableStateOf(false) }
    var connectionToDelete by remember { mutableStateOf<ConnectionEntity?>(null) }
    var connectionToEdit by remember { mutableStateOf<ConnectionEntity?>(null) }
    var selectedTab by remember(project.id) { mutableStateOf(3) }
    var organizeMode by remember(project.id) { mutableStateOf("LIST") }
    var workspaceStoryId by remember(project.id) { mutableStateOf<Long?>(null) }
    LaunchedEffect(stories, workspaceStoryId) {
        if (workspaceStoryId == null || stories.none { it.id == workspaceStoryId }) {
            workspaceStoryId = stories.firstOrNull()?.id
        }
        workspaceStoryId?.let(onSelectStory)
    }
    var selectedTopicId by remember(project.id) { mutableStateOf<Long?>(null) }
    var selectedTagId by remember(project.id) { mutableStateOf<Long?>(null) }
    var selectedStatus by remember(project.id) { mutableStateOf("TODOS") }
    var selectedFragmentId by remember(project.id) { mutableStateOf<Long?>(null) }
    var favoritesOnly by remember(project.id) { mutableStateOf(false) }
    var highPriorityOnly by remember(project.id) { mutableStateOf(false) }
    var charactersWithoutDescription by remember(project.id) { mutableStateOf(false) }
    var organizationQuery by remember(project.id) { mutableStateOf("") }
    var globalQuery by remember(project.id) { mutableStateOf("") }
    var fragmentToDelete by remember { mutableStateOf<FragmentEntity?>(null) }
    var fragmentToSplit by remember { mutableStateOf<FragmentEntity?>(null) }
    var fragmentToMerge by remember { mutableStateOf<FragmentEntity?>(null) }
    var showFragmentHistory by remember { mutableStateOf(false) }
    val currentArea = areas.firstOrNull { it.id == selectedAreaId }
    val isExpandedLayout = LocalConfiguration.current.screenWidthDp >= 840
    val selectedTopicScope = selectedTopicId?.let { topicId -> topicAndDescendants(topicId, topics) }.orEmpty()
    val visibleFragments = fragments.filter { fragment ->
        val inArea = if (selectedAreaId == null) {
            fragment.areaId == null
        } else {
            fragment.areaId == selectedAreaId || fragmentAreas.any {
                it.fragmentId == fragment.id && it.areaId == selectedAreaId
            }
        }
        val inTopic = selectedTopicId == null || fragmentTopics.any {
            it.fragmentId == fragment.id && it.topicId in selectedTopicScope
        }
        val inTag = selectedTagId == null || fragmentTags.any {
            it.fragmentId == fragment.id && it.tagId == selectedTagId
        }
        val inStatus = selectedStatus == "TODOS" || fragment.status == selectedStatus
        val inFavorite = !favoritesOnly || fragment.isFavorite
        val inPriority = !highPriorityOnly || fragment.priority >= 2
        val inSearch = organizationQuery.isBlank() || fragment.title.contains(organizationQuery, true) ||
            fragment.text.contains(organizationQuery, true) || fragment.customFields.contains(organizationQuery, true)
        val characterAreaIds = areas.filter { it.name.contains("Personajes", ignoreCase = true) }.map { it.id }.toSet()
        val isCharacter = fragment.areaId?.let { it in characterAreaIds } == true || fragmentAreas.any {
            it.fragmentId == fragment.id && it.areaId in characterAreaIds
        }
        val hasDescriptionField = fragment.customFields.lineSequence().any { line ->
            val fieldName = line.substringBefore(':', missingDelimiterValue = "").trim()
            val hasValue = line.substringAfter(':', "").isNotBlank()
            hasValue && (fieldName.equals("descripción", ignoreCase = true) || fieldName.equals("descripcion", ignoreCase = true))
        }
        val inSmartCollection = !charactersWithoutDescription || (isCharacter && !hasDescriptionField)
        inArea && inTopic && inTag && inStatus && inFavorite && inPriority && inSearch && inSmartCollection
    }

    Scaffold(
        bottomBar = {
            if (!isExpandedLayout) {
                NavigationBar {
                    listOf("Inicio", "Organizar", "Recomendaciones", "Buscar").forEachIndexed { index, label ->
                        val destination = listOf(3, 0, 1, 4)[index]
                        NavigationBarItem(
                            selected = selectedTab == destination,
                            onClick = { selectedTab = destination },
                            icon = { Text(listOf("⌂", "▤", "✦", "⌕")[index], style = MaterialTheme.typography.titleMedium) },
                            label = { Text(label) }
                        )
                    }
                }
            }
        },
        floatingActionButton = {
            when (selectedTab) {
                0 -> FloatingActionButton(onClick = { showNewFragment = true }) {
                    Icon(Icons.Default.Add, contentDescription = "Añadir fragmento")
                }
                2 -> FloatingActionButton(onClick = { showNewConnection = true }) {
                    Icon(Icons.Default.Add, contentDescription = "Crear conexión")
                }
            }
        },
        topBar = {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                }
                Column(Modifier.weight(1f)) {
                    Text(project.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                    Text(ProjectType.fromStoredValue(project.type).label, style = MaterialTheme.typography.bodySmall)
                }
                IconButton(onClick = { onPickPdf(workspaceStoryId) }, enabled = !importState.isImporting) {
                    Icon(Icons.Default.PictureAsPdf, contentDescription = "Importar documento")
                }
                IconButton(onClick = { showExportDialog = true }) {
                    Icon(Icons.Default.FileDownload, contentDescription = "Exportar proyecto")
                }
                IconButton(onClick = { showRenameProject = true }) {
                    Icon(Icons.Default.Edit, contentDescription = "Renombrar proyecto")
                }
            }
        }
    ) { padding ->
        Row(Modifier.fillMaxSize().padding(padding)) {
            if (isExpandedLayout) {
                NavigationRail {
                    listOf("Inicio", "Organizar", "Recomendaciones", "Buscar").forEachIndexed { index, label ->
                        val destination = listOf(3, 0, 1, 4)[index]
                        NavigationRailItem(
                            selected = selectedTab == destination,
                            onClick = { selectedTab = destination },
                            icon = { Text(listOf("⌂", "▤", "✦", "⌕")[index]) },
                            label = { Text(label) },
                            alwaysShowLabel = true
                        )
                    }
                }
            }
            Column(Modifier.weight(1f).fillMaxHeight().padding(horizontal = 16.dp).animateContentSize()) {
            if (importState.isImporting) {
                LinearProgressIndicator(
                    progress = {
                        if (importState.totalPages == 0) 0f
                        else (importState.currentPage.toFloat() / importState.totalPages).coerceIn(0f, 1f)
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    if (importState.totalPages == 0) importState.status
                    else "${importState.status} (${importState.currentPage}/${importState.totalPages})",
                    style = MaterialTheme.typography.bodySmall
                )
            }
            if (classificationState.isRunning) {
                LinearProgressIndicator(
                    progress = {
                        if (classificationState.totalBatches == 0) 0f
                        else (classificationState.completedBatches.toFloat() /
                            classificationState.totalBatches).coerceIn(0f, 1f)
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    "Clasificando bloque ${classificationState.completedBatches} de " +
                        "${classificationState.totalBatches}…",
                    style = MaterialTheme.typography.bodySmall
                )
            }
            if (selectedTab == 0 && showTagFolders) {
                Column(Modifier.weight(1f)) {
                    Row(
                        Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { showTagFolders = false }) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver a organizar")
                            }
                            Column {
                                Text("Carpetas de etiquetas", style = MaterialTheme.typography.titleLarge)
                                Text("Abre una carpeta para ver sus fragmentos", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        androidx.compose.material3.OutlinedButton(onClick = { showNewTag = true }) {
                            Icon(Icons.Default.Add, contentDescription = null)
                            Spacer(Modifier.width(4.dp))
                            Text("Nueva")
                        }
                    }
                    if (tags.isEmpty()) {
                        androidx.compose.material3.ElevatedCard(
                            modifier = Modifier.fillMaxWidth().padding(top = 16.dp)
                        ) {
                            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Todavía no hay etiquetas", style = MaterialTheme.typography.titleMedium)
                                Text("Crea una carpeta para agrupar personajes, lugares, reglas o cualquier tema del mundo.")
                                TextButton(onClick = { showNewTag = true }) { Text("Crear primera etiqueta") }
                            }
                        }
                    } else {
                        LazyVerticalGrid(
                            columns = GridCells.Adaptive(minSize = 148.dp),
                            modifier = Modifier.weight(1f),
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(tags, key = { it.id }) { tag ->
                                val fragmentCount = fragmentTags.count { it.tagId == tag.id }
                                Card(
                                    onClick = {
                                        selectedAreaId = null
                                        selectedTopicId = null
                                        selectedTagId = tag.id
                                        showTagFolders = false
                                    },
                                    modifier = Modifier.fillMaxWidth().height(126.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                                    )
                                ) {
                                    Column(
                                        Modifier.fillMaxSize().padding(14.dp),
                                        verticalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Icon(
                                            Icons.Default.Folder,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                        Column {
                                            Text(tag.name, style = MaterialTheme.typography.titleMedium, maxLines = 1)
                                            Text(
                                                "$fragmentCount ${if (fragmentCount == 1) "fragmento" else "fragmentos"}",
                                                style = MaterialTheme.typography.bodySmall
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else if (selectedTab == 0) {
                Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                    Row(
                        Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                                Text("Áreas · Temas", style = MaterialTheme.typography.titleMedium)
                        Row {
                            if (currentArea != null) {
                                IconButton(onClick = { selectedArea = currentArea; showRenameArea = true }) {
                                    Icon(Icons.Default.Edit, contentDescription = "Renombrar área")
                                }
                                IconButton(onClick = { selectedArea = currentArea; showDeleteArea = true }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Eliminar área")
                                }
                            }
                            IconButton(onClick = { showNewArea = true }) {
                                Icon(Icons.Default.Add, contentDescription = "Crear área")
                            }
                            TextButton(onClick = { showNewTopic = true }, enabled = currentArea != null) { Text("Tema +") }
                            TextButton(onClick = { showTemplateEditor = true }) { Text("Plantilla") }
                        }
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp).horizontalScroll(rememberScrollState())
                    ) {
                        androidx.compose.material3.FilterChip(selected = organizeMode == "LIST", onClick = { organizeMode = "LIST" }, label = { Text("Lista") })
                        androidx.compose.material3.FilterChip(selected = organizeMode == "BOARD", onClick = { organizeMode = "BOARD" }, label = { Text("Tablero") })
                        androidx.compose.material3.FilterChip(selected = organizeMode == "TIMELINE", onClick = { organizeMode = "TIMELINE" }, label = { Text("Cronología") })
                        TextButton(onClick = { selectedTab = 2 }) { Text("Mapa") }
                    }
                    androidx.compose.material3.OutlinedButton(
                        onClick = { showTagFolders = true },
                        modifier = Modifier.padding(top = 4.dp)
                    ) {
                        Icon(Icons.Default.Folder, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Carpetas de etiquetas (${tags.size})")
                    }
                    OutlinedTextField(
                        value = organizationQuery,
                        onValueChange = { organizationQuery = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Buscar fragmentos") },
                        singleLine = true
                    )
                    Row(
                        Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("TODOS", "IDEA", "BORRADOR", "REVISION", "TERMINADO").forEach { status ->
                            FilterChip(
                                selected = selectedStatus == status,
                                onClick = { selectedStatus = status },
                                label = { Text(if (status == "TODOS") "Todos los estados" else status.lowercase().replaceFirstChar { it.uppercase() }) }
                            )
                        }
                        FilterChip(
                            selected = favoritesOnly,
                            onClick = { favoritesOnly = !favoritesOnly },
                            label = { Text("★ Favoritos") }
                        )
                        FilterChip(
                            selected = highPriorityOnly,
                            onClick = { highPriorityOnly = !highPriorityOnly },
                            label = { Text("Prioridad alta") }
                        )
                        FilterChip(
                            selected = charactersWithoutDescription,
                            onClick = { charactersWithoutDescription = !charactersWithoutDescription },
                            label = { Text("Personajes sin descripción") }
                        )
                    }
                    Row(
                        Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AssistChip(
                            onClick = { selectedAreaId = null; selectedTopicId = null },
                            label = { Text("Sin clasificar") },
                            leadingIcon = if (selectedAreaId == null) {
                                { Text("✓", fontWeight = FontWeight.Bold) }
                            } else null
                        )
                        areas.forEach { area ->
                            AssistChip(
                                onClick = { selectedAreaId = area.id; selectedTopicId = null },
                                label = { Text(area.name) },
                                leadingIcon = if (selectedAreaId == area.id) {
                                    { Text("✓", fontWeight = FontWeight.Bold) }
                                } else null
                            )
                        }
                    }
                    if (currentArea != null) {
                        val areaTopics = topics.filter { it.areaId == currentArea.id }
                        if (areaTopics.isNotEmpty()) {
                            Row(
                                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                areaTopics.forEach { topic ->
                                    val depth = topicDepth(topic, areaTopics)
                                    FilterChip(
                                        selected = selectedTopicId == topic.id,
                                        onClick = { selectedTopicId = if (selectedTopicId == topic.id) null else topic.id },
                                        label = { Text("${"  ".repeat(depth)}${topic.name}") }
                                    )
                                }
                            }
                        }
                    }
                    Button(
                        onClick = { showClassificationConsent = true },
                        enabled = fragments.isNotEmpty() &&
                            !classificationState.isRunning &&
                            backendUrl.isNotBlank(),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Clasificar con IA")
                    }
                    if (backendUrl.isBlank()) {
                        Text(
                            "Configura una URL HTTPS del backend en Ajustes para habilitar la clasificación.",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    if (selectedTagId != null) {
                        TextButton(onClick = { showTagFolders = true }) {
                            Icon(Icons.Default.Folder, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("Carpeta: ${tags.firstOrNull { it.id == selectedTagId }?.name ?: "Etiqueta"}")
                        }
                    }
                    Text(
                        if (selectedTagId != null) tags.firstOrNull { it.id == selectedTagId }?.name ?: "Etiqueta"
                        else currentArea?.name ?: "Sin clasificar",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(8.dp))
                    if (visibleFragments.isEmpty()) {
                        Text(
                            "Esta área está vacía. Añade un fragmento para guardar una nota o un borrador.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    } else if (organizeMode == "BOARD") {
                        FragmentBoard(
                            fragments = visibleFragments,
                            modifier = Modifier.fillMaxWidth().heightIn(
                                max = LocalConfiguration.current.screenHeightDp.dp * 0.62f
                            ),
                            onEdit = { fragmentToEdit = it },
                            onMove = { fragment, status ->
                                onSaveFragment(fragment.id, fragment.areaId, fragment.text, fragment.sourcePage,
                                    fragment.contentHash, fragment.title, status, fragment.priority, fragment.isFavorite,
                                    fragment.customFields)
                            }
                        )
                    } else if (organizeMode == "TIMELINE") {
                        FragmentTimeline(
                            fragments = visibleFragments,
                            modifier = Modifier.fillMaxWidth().heightIn(
                                max = LocalConfiguration.current.screenHeightDp.dp * 0.62f
                            ),
                            onEdit = { fragmentToEdit = it }
                        )
                    } else if (isExpandedLayout) {
                        val detailFragment = visibleFragments.firstOrNull { it.id == selectedFragmentId }
                            ?: visibleFragments.firstOrNull()
                        Row(
                            Modifier.fillMaxWidth().heightIn(
                                min = 320.dp,
                                max = LocalConfiguration.current.screenHeightDp.dp * 0.62f
                            ),
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            LazyColumn(
                                modifier = Modifier.weight(0.42f).fillMaxHeight(),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(visibleFragments, key = { it.id }) { fragment ->
                                    Card(
                                        onClick = { selectedFragmentId = fragment.id },
                                        modifier = Modifier.fillMaxWidth().animateContentSize(),
                                        colors = CardDefaults.cardColors(
                                            containerColor = if (detailFragment?.id == fragment.id) MaterialTheme.colorScheme.secondaryContainer
                                            else MaterialTheme.colorScheme.surface
                                        )
                                    ) {
                                        Column(Modifier.padding(12.dp)) {
                                            Text(fragment.title.ifBlank { "Fragmento" }, style = MaterialTheme.typography.titleMedium)
                                            Text(fragment.text, maxLines = 3, style = MaterialTheme.typography.bodyMedium)
                                        }
                                    }
                                }
                            }
                            detailFragment?.let { fragment ->
                                FragmentDetailPane(
                                    fragment = fragment,
                                    modifier = Modifier.weight(0.58f).fillMaxHeight(),
                                    areas = areas,
                                    topics = topics,
                                    tags = tags,
                                    fragmentAreas = fragmentAreas,
                                    fragmentTopics = fragmentTopics,
                                    fragmentTags = fragmentTags,
                                    onAssignArea = onAssignFragmentArea,
                                    onRemoveArea = onRemoveFragmentArea,
                                    onAssignTopic = onAssignFragmentTopic,
                                    onRemoveTopic = onRemoveFragmentTopic,
                                    onAssignTag = onAssignTag,
                                    onRemoveTag = onRemoveTag,
                                    onEdit = { fragmentToEdit = fragment },
                                    onSplit = { fragmentToSplit = fragment },
                                    onMerge = { fragmentToMerge = fragment },
                                    onDelete = { fragmentToDelete = fragment }
                                )
                            }
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxWidth().heightIn(
                                max = LocalConfiguration.current.screenHeightDp.dp * 0.62f
                            ),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(visibleFragments, key = { it.id }) { fragment ->
                                Card(Modifier.fillMaxWidth()) {
                                    Column(Modifier.padding(14.dp)) {
                                        if (fragment.title.isNotBlank()) {
                                            Text(fragment.title, style = MaterialTheme.typography.titleMedium)
                                        }
                                        Text(fragment.text, style = MaterialTheme.typography.bodyLarge, maxLines = 6)
                                        if (fragment.customFields.isNotBlank()) {
                                            Text(fragment.customFields, style = MaterialTheme.typography.bodySmall)
                                        }
                                        Spacer(Modifier.height(6.dp))
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            AssistChip(
                                                onClick = {},
                                                label = { Text(fragment.status.lowercase().replaceFirstChar { it.uppercase() }) }
                                            )
                                            if (fragment.priority > 0) {
                                                AssistChip(onClick = {}, label = { Text("Prioridad ${fragment.priority}") })
                                            }
                                            if (fragment.isFavorite) {
                                                AssistChip(onClick = {}, label = { Text("★ Favorito") })
                                            }
                                        }
                                        FragmentAssignments(
                                            fragment = fragment,
                                            areas = areas,
                                            topics = topics,
                                            tags = tags,
                                            fragmentAreas = fragmentAreas,
                                            fragmentTopics = fragmentTopics,
                                            fragmentTags = fragmentTags,
                                            onAssignArea = onAssignFragmentArea,
                                            onRemoveArea = onRemoveFragmentArea,
                                            onAssignTopic = onAssignFragmentTopic,
                                            onRemoveTopic = onRemoveFragmentTopic,
                                            onAssignTag = onAssignTag,
                                            onRemoveTag = onRemoveTag
                                        )
                                        fragment.sourcePage?.let {
                                            Spacer(Modifier.height(6.dp))
                                            Text("Página de origen: $it", style = MaterialTheme.typography.labelSmall)
                                        }
                                        Row(Modifier.align(Alignment.End)) {
                                            TextButton(onClick = { fragmentToEdit = fragment }) {
                                                Icon(Icons.Default.Edit, contentDescription = null)
                                                Spacer(Modifier.width(4.dp))
                                                Text("Editar o mover")
                                            }
                                            TextButton(onClick = { fragmentToSplit = fragment }) { Text("Dividir") }
                                            TextButton(onClick = { fragmentToMerge = fragment }) { Text("Unir") }
                                            TextButton(onClick = { fragmentToDelete = fragment }) {
                                                Icon(Icons.Default.Delete, contentDescription = null)
                                                Spacer(Modifier.width(4.dp))
                                                Text("Eliminar")
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else if (selectedTab == 1) {
                RecommendationsContent(
                    modifier = Modifier.weight(1f),
                    recommendations = recommendations,
                    areas = areas,
                    analysisState = recommendationAnalysisState,
                    backendConfigured = backendUrl.isNotBlank(),
                    onAnalyze = { showRecommendationConsent = true },
                    onAnalyzeLocal = onAnalyzeRecommendationsLocally,
                    onClearMessage = onClearRecommendationAnalysisMessage,
                    onUpdateStatus = onUpdateRecommendationStatus,
                    onComplete = onCompleteRecommendation
                )
            } else if (selectedTab == 2) {
                ConnectionsContent(
                    modifier = Modifier.weight(1f),
                    connections = connections,
                    fragments = fragments,
                    areas = areas,
                    onEdit = { connectionToEdit = it },
                    onDelete = { connectionToDelete = it }
                )
            } else if (selectedTab == 3) {
                HomeOverview(
                    project = project,
                    areas = areas,
                    fragments = fragments,
                    fragmentAreas = fragmentAreas,
                    pendingRecommendations = recommendations.count { RecommendationStatus.fromStoredValue(it.status) == RecommendationStatus.PENDING },
                    onContinue = { selectedTab = 0 },
                    onRecommendations = { selectedTab = 1 },
                    onStoriesAndWorld = { selectedTab = 5 }
                )
            } else if (selectedTab == 5) {
                StoryWorkspace(
                    project = project,
                    stories = stories,
                    selectedStoryId = workspaceStoryId,
                    worldEntries = worldEntries,
                    storyWorldEntries = storyWorldEntries,
                    worldOverrides = worldOverrides,
                    worldRelationships = worldRelationships,
                    arcs = arcs,
                    chapters = chapters,
                    scenes = scenes,
                    onBack = { selectedTab = 3 },
                    onSelectStory = { storyId -> workspaceStoryId = storyId; onSelectStory(storyId) },
                    onCreateStory = onCreateStory,
                    onCreateWorldEntry = onCreateWorldEntry,
                    onSaveWorldEntry = onSaveWorldEntry,
                    onSaveWorldOverride = onSaveWorldOverride,
                    onCreateWorldRelationship = { sourceId, targetId, label, description ->
                        onCreateWorldRelationship(project.id, sourceId, targetId, label, description)
                    },
                    onCreateArc = onCreateArc,
                    onCreateChapter = onCreateChapter,
                    onSaveChapter = onSaveChapter,
                    onCreateScene = onCreateScene
                )
            } else {
                Column(Modifier.weight(1f).fillMaxWidth()) {
                    OutlinedTextField(
                        value = globalQuery,
                        onValueChange = { globalQuery = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Buscar en el proyecto") },
                        singleLine = true
                    )
                    val results = fragments.filter {
                        globalQuery.isNotBlank() && (
                            it.title.contains(globalQuery, true) ||
                                it.text.contains(globalQuery, true) ||
                                it.customFields.contains(globalQuery, true) ||
                                areas.firstOrNull { area -> area.id == it.areaId }?.name?.contains(globalQuery, true) == true ||
                                fragmentTags.filter { tagRow -> tagRow.fragmentId == it.id }
                                    .any { tagRow -> tags.firstOrNull { tag -> tag.id == tagRow.tagId }?.name?.contains(globalQuery, true) == true } ||
                                fragmentTopics.filter { topicRow -> topicRow.fragmentId == it.id }
                                    .any { topicRow -> topics.firstOrNull { topic -> topic.id == topicRow.topicId }?.name?.contains(globalQuery, true) == true }
                        )
                    }
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(results, key = { it.id }) { fragment ->
                            Card(onClick = { selectedAreaId = fragment.areaId; selectedTab = 0; fragmentToEdit = fragment }, modifier = Modifier.fillMaxWidth()) {
                                Column(Modifier.padding(14.dp)) {
                                    Text(fragment.title.ifBlank { "Fragmento" }, style = MaterialTheme.typography.titleMedium)
                                    Text(fragment.text, maxLines = 3)
                                }
                            }
                        }
                    }
                }
            }
            }
        }
    }

    if (showNewFragment || fragmentToEdit != null) {
        val editing = fragmentToEdit
        FragmentDialog(
            title = if (editing == null) "Nuevo fragmento" else "Editar fragmento",
            initialText = editing?.text.orEmpty(),
            initialAreaId = if (editing != null) editing.areaId else selectedAreaId,
            areas = areas,
            onDismiss = { showNewFragment = false; fragmentToEdit = null },
            initialTitle = editing?.title.orEmpty(),
            initialStatus = editing?.status ?: "IDEA",
            initialPriority = editing?.priority ?: 0,
            initialFavorite = editing?.isFavorite ?: false,
            initialCustomFields = editing?.customFields ?: templateFields.joinToString("\n") { "$it: " },
            historyCount = if (editing == null) 0 else fragmentVersions.size,
            onShowHistory = {
                editing?.let { onOpenFragmentHistory(it.id); showFragmentHistory = true }
            },
            onSave = { areaId, text, title, status, priority, favorite, customFields ->
                onSaveFragment(
                    editing?.id ?: 0L,
                    areaId,
                    text,
                    editing?.sourcePage,
                    editing?.contentHash,
                    title,
                    status,
                    priority,
                    favorite,
                    customFields
                )
                showNewFragment = false
                fragmentToEdit = null
            }
        )
    }
    if (showFragmentHistory) {
        FragmentHistoryDialog(
            versions = fragmentVersions,
            onDismiss = { showFragmentHistory = false },
            onRestore = { version ->
                onRestoreFragmentVersion(version)
                showFragmentHistory = false
                fragmentToEdit = null
            }
        )
    }
    if (showNewArea) {
        TextEntryDialog("Nueva área", "", { showNewArea = false }, {
            onCreateArea(it)
            showNewArea = false
        })
    }
    if (showNewTopic && currentArea != null) {
        TextEntryDialog(
            title = if (selectedTopicId == null) "Nuevo tema" else "Nuevo subtema",
            initialValue = "",
            onDismiss = { showNewTopic = false },
            onSave = { name ->
                onCreateTopic(currentArea.id, selectedTopicId, name)
                showNewTopic = false
            }
        )
    }
    if (showNewTag) {
        TextEntryDialog(
            title = "Nueva etiqueta",
            initialValue = "",
            onDismiss = { showNewTag = false },
            onSave = { name -> onCreateTag(name); showNewTag = false }
        )
    }
    if (showTemplateEditor) {
        ProjectTemplateDialog(
            projectType = ProjectType.fromStoredValue(project.type),
            initialAreas = areas.map { it.name },
            initialFieldNames = templateFields,
            onDismiss = { showTemplateEditor = false },
            onSave = { names, fields ->
                onSaveTemplate(ProjectType.fromStoredValue(project.type), names, fields)
                showTemplateEditor = false
            }
        )
    }
    if (showNewConnection) {
        NewConnectionDialog(
            fragments = fragments,
            areas = areas,
            onDismiss = { showNewConnection = false },
            onCreate = { sourceId, targetId, label ->
                onCreateConnection(sourceId, targetId, label)
                showNewConnection = false
            }
        )
    }
    connectionToDelete?.let { connection ->
        ConfirmDialog(
            title = "Eliminar conexión",
            message = "Se eliminará este vínculo, pero los fragmentos se conservarán.",
            onDismiss = { connectionToDelete = null },
            onConfirm = {
                onDeleteConnection(connection)
                connectionToDelete = null
            }
        )
    }
    connectionToEdit?.let { connection ->
        EditConnectionLabelDialog(
            connection = connection,
            onDismiss = { connectionToEdit = null },
            onSave = { label ->
                onUpdateConnectionLabel(connection, label)
                connectionToEdit = null
            }
        )
    }
    if (showRenameArea && selectedArea != null) {
        TextEntryDialog("Renombrar área", selectedArea!!.name, { showRenameArea = false }, {
            onRenameArea(selectedArea!!, it)
            showRenameArea = false
        })
    }
    if (showDeleteArea && selectedArea != null) {
        ConfirmDialog(
            "Eliminar área",
            "Los fragmentos se conservarán y pasarán a “Sin clasificar”.",
            onDismiss = { showDeleteArea = false },
            onConfirm = {
                onDeleteArea(selectedArea!!)
                selectedAreaId = null
                showDeleteArea = false
            }
        )
    }
    if (showRenameProject) {
        TextEntryDialog(
            "Renombrar proyecto",
            project.name,
            { showRenameProject = false },
            { onRenameProject(it); showRenameProject = false }
        )
    }
    if (showExportDialog) {
        ExportDialog(
            onDismiss = { showExportDialog = false },
            onExport = {
                onExport(it)
                showExportDialog = false
            }
        )
    }
    if (showClassificationConsent) {
        AlertDialog(
            onDismissRequest = { showClassificationConsent = false },
            title = { Text("Consentimiento para enviar texto") },
            text = {
                Text(
                    "Se enviarán ${fragments.size} fragmentos del proyecto y sus páginas de origen " +
                        "al backend configurado para clasificarlos. El backend recibirá el texto original. " +
                        "La IA no puede proponer texto nuevo en esta operación y nada se guardará " +
                        "en las áreas hasta que revises y apruebes las asignaciones."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showClassificationConsent = false
                        onClassify()
                    }
                ) { Text("Enviar y clasificar") }
            },
            dismissButton = {
                TextButton(onClick = { showClassificationConsent = false }) { Text("Cancelar") }
            }
        )
    }
    if (showRecommendationConsent) {
        AlertDialog(
            onDismissRequest = { showRecommendationConsent = false },
            title = { Text("Consentimiento para analizar el proyecto") },
            text = {
                Text(
                    "Se enviarán ${fragments.size} fragmentos de texto original y sus páginas al " +
                        "backend HTTPS para buscar posibles vacíos. La respuesta solo contendrá " +
                        "el área, qué podría faltar y por qué; no redactará ni insertará contenido. " +
                        "¿Autorizas este envío para este análisis?"
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showRecommendationConsent = false
                        onAnalyzeRecommendations()
                    }
                ) { Text("Enviar y analizar") }
            },
            dismissButton = {
                TextButton(onClick = { showRecommendationConsent = false }) { Text("Cancelar") }
            }
        )
    }
    if (classificationState.proposals.isNotEmpty()) {
        ClassificationReviewDialog(
            proposals = classificationState.proposals,
            areas = areas,
            onAreaSelected = onUpdateClassification,
            onApply = onApplyClassification,
            onDismiss = onDiscardClassification
        )
    } else {
        classificationState.message?.let { message ->
            AlertDialog(
                onDismissRequest = onClearClassificationMessage,
                title = { Text("Clasificación") },
                text = { Text(message) },
                confirmButton = {
                    TextButton(onClick = onClearClassificationMessage) { Text("Aceptar") }
                }
            )
        }
    }
    fragmentToDelete?.let { fragment ->
        ConfirmDialog(
            "Eliminar fragmento",
            "¿Quieres eliminar este texto?",
            onDismiss = { fragmentToDelete = null },
            onConfirm = { onDeleteFragment(fragment); fragmentToDelete = null }
        )
    }
    fragmentToSplit?.let { fragment ->
        FragmentSplitDialog(
            fragment = fragment,
            onDismiss = { fragmentToSplit = null },
            onSplit = { first, second ->
                onSplitFragment(fragment.id, first, second)
                fragmentToSplit = null
            }
        )
    }
    fragmentToMerge?.let { primary ->
        FragmentMergeDialog(
            primary = primary,
            candidates = fragments.filter { it.id != primary.id },
            areas = areas,
            onDismiss = { fragmentToMerge = null },
            onMerge = { secondaryId ->
                onMergeFragments(primary.id, secondaryId)
                fragmentToMerge = null
            }
        )
    }
}

@Composable
private fun FragmentSplitDialog(
    fragment: FragmentEntity,
    onDismiss: () -> Unit,
    onSplit: (String, String) -> Unit
) {
    val splitIndex = remember(fragment.id) {
        val middle = fragment.text.length / 2
        fragment.text.indexOf('\n', middle).takeIf { it > 0 } ?: middle
    }
    var first by remember(fragment.id) { mutableStateOf(fragment.text.substring(0, splitIndex).trim()) }
    var second by remember(fragment.id) { mutableStateOf(fragment.text.substring(splitIndex).trim()) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Dividir fragmento") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Revisa las dos partes antes de guardarlas. Las áreas, etiquetas y temas se copiarán a ambas.")
                OutlinedTextField(first, { first = it }, label = { Text("Primera parte") }, minLines = 3)
                OutlinedTextField(second, { second = it }, label = { Text("Segunda parte") }, minLines = 3)
            }
        },
        confirmButton = {
            TextButton(onClick = { onSplit(first, second) }, enabled = first.isNotBlank() && second.isNotBlank()) {
                Text("Dividir y guardar")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}

@Composable
private fun FragmentMergeDialog(
    primary: FragmentEntity,
    candidates: List<FragmentEntity>,
    areas: List<AreaEntity>,
    onDismiss: () -> Unit,
    onMerge: (Long) -> Unit
) {
    var secondaryId by remember(primary.id) { mutableStateOf<Long?>(null) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Unir fragmentos") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("El texto elegido se añadirá al final de «${primary.title.ifBlank { "Fragmento" }}». También se conservarán sus áreas, temas y etiquetas.")
                FragmentPicker(
                    title = "Añadir",
                    fragments = candidates,
                    areas = areas,
                    selectedFragmentId = secondaryId,
                    onSelect = { secondaryId = it }
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { secondaryId?.let(onMerge) }, enabled = secondaryId != null) { Text("Unir") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}

@Composable
private fun PdfImportPreviewDialog(
    preview: PdfImportPreview,
    areas: List<AreaEntity>,
    onDismiss: () -> Unit,
    onApply: (Set<Int>, Map<Int, Long?>) -> Unit
) {
    var selected by remember(preview) {
        mutableStateOf(preview.candidates.filter { it.kind == PdfCandidateKind.NEW }.map { it.index }.toSet())
    }
    var areaAssignments by remember(preview) {
        mutableStateOf(preview.candidates.associate { it.index to it.suggestedAreaId })
    }
    var openAreaMenuFor by remember { mutableStateOf<Int?>(null) }
    val pagesWithText = preview.candidates.map { it.pageNumber }.toSet()
    val pagesWithoutText = if (preview.totalPages > 0) {
        (1..preview.totalPages).filterNot { it in pagesWithText }
    } else emptyList()
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Revisar importación") },
        text = {
            Column(Modifier.heightIn(max = 520.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(preview.fileName, style = MaterialTheme.typography.titleSmall)
                preview.targetStoryName?.let { target ->
                    Text("Historia de destino: $target", style = MaterialTheme.typography.bodySmall)
                }
                if (preview.duplicateFile) {
                    Text("Este archivo ya se importó en este proyecto. No hay contenido para volver a aplicar.")
                } else {
                    Text("${preview.candidates.size} fragmentos detectados. Revisa los repetidos y posibles contradicciones; solo se guardará lo seleccionado.")
                    Text(
                        "Detectado en ${pagesWithText.size} de ${preview.totalPages} p\u00e1ginas.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    if (pagesWithoutText.isNotEmpty()) {
                        Text(
                            "Sin texto legible en las p\u00e1ginas: " +
                                pagesWithoutText.take(12).joinToString(", ") +
                                if (pagesWithoutText.size > 12) " y ${pagesWithoutText.size - 12} m\u00e1s." else ".",
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    LazyColumn(Modifier.weight(1f).heightIn(min = 180.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(preview.candidates, key = { it.index }) { candidate ->
                            val checked = candidate.index in selected
                            Card(Modifier.fillMaxWidth()) {
                                Row(Modifier.fillMaxWidth().padding(8.dp), verticalAlignment = Alignment.Top) {
                                    Checkbox(
                                        checked = checked,
                                        onCheckedChange = { isChecked ->
                                            selected = if (isChecked) selected + candidate.index else selected - candidate.index
                                        }
                                    )
                                    Column(Modifier.weight(1f)) {
                                        val kindLabel = when (candidate.kind) {
                                            PdfCandidateKind.NEW -> "Nuevo"
                                            PdfCandidateKind.DUPLICATE -> "Repetido"
                                            PdfCandidateKind.POSSIBLE_CONTRADICTION -> "Posible contradicción · revisar"
                                        }
                                        Text("$kindLabel · página ${candidate.pageNumber}", style = MaterialTheme.typography.labelMedium)
                                        Text(candidate.text, maxLines = 5, style = MaterialTheme.typography.bodyMedium)
                                        Box {
                                            TextButton(onClick = { openAreaMenuFor = candidate.index }) {
                                                Text("Área sugerida: ${areas.firstOrNull { it.id == areaAssignments[candidate.index] }?.name ?: "Sin clasificar"}")
                                            }
                                            DropdownMenu(
                                                expanded = openAreaMenuFor == candidate.index,
                                                onDismissRequest = { openAreaMenuFor = null }
                                            ) {
                                                DropdownMenuItem(
                                                    text = { Text("Sin clasificar") },
                                                    onClick = { areaAssignments = areaAssignments + (candidate.index to null); openAreaMenuFor = null }
                                                )
                                                areas.forEach { area ->
                                                    DropdownMenuItem(
                                                        text = { Text(area.name) },
                                                        onClick = { areaAssignments = areaAssignments + (candidate.index to area.id); openAreaMenuFor = null }
                                                    )
                                                }
                                            }
                                        }
                                        candidate.matchedText?.let { match ->
                                            Text("Coincide con: ${match.replace(Regex("\\s+"), " ").take(180)}", style = MaterialTheme.typography.bodySmall)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onApply(selected, areaAssignments) },
                enabled = !preview.duplicateFile && selected.isNotEmpty()
            ) { Text("Aplicar selección") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(if (preview.duplicateFile) "Cerrar" else "Cancelar") } }
    )
}

@Composable
private fun StoryWorkspace(
    project: ProjectEntity,
    stories: List<StoryEntity>,
    selectedStoryId: Long?,
    worldEntries: List<WorldEntryEntity>,
    storyWorldEntries: List<StoryWorldEntryEntity>,
    worldOverrides: List<WorldOverrideEntity>,
    worldRelationships: List<WorldRelationshipEntity>,
    arcs: List<ArcEntity>,
    chapters: List<ChapterEntity>,
    scenes: List<SceneEntity>,
    onBack: () -> Unit,
    onSelectStory: (Long) -> Unit,
    onCreateStory: (Long, String, Boolean, Long?) -> Unit,
    onCreateWorldEntry: (Long, Long, String, String, String, String, String) -> Unit,
    onSaveWorldEntry: (WorldEntryEntity, String, String, String, String) -> Unit,
    onSaveWorldOverride: (Long, Long, String, String) -> Unit,
    onCreateWorldRelationship: (Long, Long, String, String) -> Unit,
    onCreateArc: (Long, String) -> Unit,
    onCreateChapter: (Long, String) -> Unit,
    onSaveChapter: (ChapterEntity, String, String) -> Unit,
    onCreateScene: (Long, String) -> Unit
) {
    val story = stories.firstOrNull { it.id == selectedStoryId } ?: stories.firstOrNull()
    val linkedEntryIds = story?.let { selected ->
        storyWorldEntries.filter { link ->
            link.storyId == selected.id || stories.firstOrNull { it.id == link.storyId }?.kind == "CANON"
        }.map { it.worldEntryId }.toSet()
    }.orEmpty()
    val visibleEntries = worldEntries.filter { it.id in linkedEntryIds }
    val visibleEntryIds = visibleEntries.map { it.id }.toSet()
    val visibleRelationships = worldRelationships.filter {
        it.sourceEntryId in visibleEntryIds && it.targetEntryId in visibleEntryIds
    }
    var typeFilter by remember(project.id) { mutableStateOf("TODOS") }
    var showNewStory by remember { mutableStateOf(false) }
    var showNewEntry by remember { mutableStateOf(false) }
    var showNewRelationship by remember { mutableStateOf(false) }
    var showNewArc by remember { mutableStateOf(false) }
    var showNewChapter by remember { mutableStateOf(false) }
    var pendingArcForChapter by remember { mutableStateOf<Long?>(null) }
    var chapterToEdit by remember { mutableStateOf<ChapterEntity?>(null) }
    var chapterToAddScene by remember { mutableStateOf<ChapterEntity?>(null) }
    var entryToEdit by remember { mutableStateOf<WorldEntryEntity?>(null) }
    var dialogImageUris by remember(project.id) { mutableStateOf(emptyList<String>()) }
    val context = LocalContext.current
    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris ->
        uris.forEach { uri ->
            runCatching {
                context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
        }
        dialogImageUris = (dialogImageUris + uris.map { it.toString() }).distinct()
    }
    val visibleTypeEntries = if (typeFilter == "TODOS") visibleEntries else visibleEntries.filter { it.type == typeFilter }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = { if (story != null) { dialogImageUris = emptyList(); showNewEntry = true } }) {
                Icon(Icons.Default.Add, contentDescription = "Crear ficha")
            }
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver al universo")
                }
                Column(Modifier.weight(1f)) {
                    Text(project.name, style = MaterialTheme.typography.titleLarge)
                    Text("Historias y worldbuilding", style = MaterialTheme.typography.bodySmall)
                }
            }
            if (stories.isNotEmpty()) {
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    stories.forEach { item ->
                        FilterChip(
                            selected = item.id == story?.id,
                            onClick = { onSelectStory(item.id) },
                            label = { Text("${if (item.kind == "AU") "AU" else "Canon"} · ${item.name}") }
                        )
                    }
                    TextButton(onClick = { showNewStory = true }) { Text("+ Historia / AU") }
                }
            }
            if (story == null) {
                Text("Preparando el canon del universo…", modifier = Modifier.padding(16.dp))
            } else {
                Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(story.name, style = MaterialTheme.typography.headlineSmall)
                            Text(if (story.kind == "AU") "Universo alternativo · mundo base compartido" else "Historia canon · mundo compartido", style = MaterialTheme.typography.bodyMedium)
                        }
                        TextButton(onClick = { showNewArc = true }) { Text("+ Arco") }
                    }

                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Historias y AU", style = MaterialTheme.typography.titleMedium)
                            Text("Las fichas del canon aparecen aquí como base. Los cambios hechos en un AU quedan guardados para ese AU.", style = MaterialTheme.typography.bodySmall)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                androidx.compose.material3.OutlinedButton(onClick = { showNewStory = true }) { Text("Nueva historia") }
                                androidx.compose.material3.OutlinedButton(onClick = { showNewStory = true }) { Text("Nuevo AU") }
                            }
                        }
                    }

                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text("Worldbuilding", style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
                        TextButton(onClick = { showNewEntry = true }) { Text("+ Ficha") }
                    }
                    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("TODOS", "PERSONAJE", "LUGAR", "ESPECIE", "GRUPO", "PODER", "REGLA", "OBJETO", "EVENTO", "GLOSARIO", "DOCUMENTO", "NOTA").forEach { type ->
                            FilterChip(selected = typeFilter == type, onClick = { typeFilter = type }, label = { Text(type.lowercase().replaceFirstChar { it.uppercase() }) })
                        }
                    }
                    if (visibleTypeEntries.isEmpty()) {
                        Text("Todavía no hay fichas de este tipo para esta historia.", style = MaterialTheme.typography.bodyMedium)
                    } else {
                        visibleTypeEntries.forEach { entry ->
                            val effectiveName = worldOverrides.firstOrNull { it.storyId == story.id && it.worldEntryId == entry.id && it.fieldKey == "name" }?.value ?: entry.name
                            val effectiveSummary = worldOverrides.firstOrNull { it.storyId == story.id && it.worldEntryId == entry.id && it.fieldKey == "summary" }?.value ?: entry.summary
                            Card(onClick = {
                                entryToEdit = entry
                                val imageOverride = worldOverrides.firstOrNull { it.storyId == story.id && it.worldEntryId == entry.id && it.fieldKey == "imageUris" }?.value
                                dialogImageUris = (imageOverride ?: entry.imageUris).split('\n').filter { it.isNotBlank() }
                            }, modifier = Modifier.fillMaxWidth()) {
                                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(entry.type.lowercase().replaceFirstChar { it.uppercase() }, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                                    Text(effectiveName, style = MaterialTheme.typography.titleMedium)
                                    if (effectiveSummary.isNotBlank()) Text(effectiveSummary, style = MaterialTheme.typography.bodyMedium, maxLines = 3)
                                    if (story.kind == "AU" && worldOverrides.any { it.storyId == story.id && it.worldEntryId == entry.id }) {
                                        Text("Con variaciones para este AU", style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }
                    }

                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text("Relaciones y árbol familiar", style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
                        TextButton(onClick = { showNewRelationship = true }, enabled = visibleEntries.size > 1) { Text("+ Relación") }
                    }
                    if (visibleRelationships.isEmpty()) {
                        Text("Conecta fichas para ver parentescos, alianzas, rivalidades y otras relaciones.", style = MaterialTheme.typography.bodySmall)
                    } else {
                        visibleRelationships.forEach { relation ->
                            val source = visibleEntries.firstOrNull { it.id == relation.sourceEntryId }?.name ?: "Ficha"
                            val target = visibleEntries.firstOrNull { it.id == relation.targetEntryId }?.name ?: "Ficha"
                            Card(Modifier.fillMaxWidth()) {
                                Column(Modifier.padding(12.dp)) {
                                    Text("$source → $target", style = MaterialTheme.typography.titleSmall)
                                    Text(relation.label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                                    if (relation.description.isNotBlank()) Text(relation.description, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                        Card(Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(12.dp)) {
                                Text("Mapa de relaciones", style = MaterialTheme.typography.titleMedium)
                                WorldRelationshipMap(visibleEntries, visibleRelationships)
                            }
                        }
                    }

                    val datedEvents = visibleEntries.filter { it.type == "EVENTO" }.mapNotNull { entry ->
                        val year = Regex("\\b(?:[12]\\d{3})\\b").find("${entry.name} ${entry.summary} ${entry.details}")?.value?.toIntOrNull()
                        year?.let { it to entry }
                    }.sortedBy { it.first }
                    if (datedEvents.isNotEmpty()) {
                        Text("Cronología de eventos", style = MaterialTheme.typography.titleLarge)
                        datedEvents.forEach { (year, event) ->
                            Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(year.toString(), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                                Column {
                                    Text(event.name, style = MaterialTheme.typography.titleSmall)
                                    if (event.summary.isNotBlank()) Text(event.summary, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }

                    Text("Arcos y capítulos", style = MaterialTheme.typography.titleLarge)
                    if (arcs.isEmpty()) {
                        Text("Crea un arco para empezar la estructura de esta historia.")
                    }
                    arcs.forEach { arc ->
                        Card(Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(arc.title, style = MaterialTheme.typography.titleMedium)
                                val arcChapters = chapters.filter { it.arcId == arc.id }
                                arcChapters.forEach { chapter ->
                                    TextButton(onClick = { chapterToEdit = chapter }, modifier = Modifier.fillMaxWidth()) {
                                        Column(Modifier.weight(1f)) {
                                            Text(chapter.title, style = MaterialTheme.typography.bodyLarge)
                                            Text("${chapter.content.trim().split(Regex("\\s+")).count { it.isNotBlank() }} palabras", style = MaterialTheme.typography.labelSmall)
                                        }
                                        Text("Editar")
                                    }
                                    val chapterScenes = scenes.filter { it.chapterId == chapter.id }
                                    chapterScenes.forEach { scene ->
                                        Text("• ${scene.title}", modifier = Modifier.padding(start = 14.dp), style = MaterialTheme.typography.bodySmall)
                                    }
                                    TextButton(onClick = { chapterToAddScene = chapter }) { Text("+ Escena") }
                                }
                                TextButton(onClick = { showNewArc = false; pendingArcForChapter = arc.id; showNewChapter = true }) { Text("+ Capítulo") }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showNewStory) {
        StoryCreationDialog(
            canonStories = stories.filter { it.kind == "CANON" },
            onDismiss = { showNewStory = false },
            onSave = { name, isAu, baseId ->
                onCreateStory(project.id, name, isAu, baseId)
                showNewStory = false
            }
        )
    }
    if (showNewEntry && story != null) {
        WorldEntryDialog(
            initialImageUris = dialogImageUris,
            onPickImages = { imagePicker.launch(arrayOf("image/*")) },
            onImagesChanged = { dialogImageUris = it },
            onDismiss = { showNewEntry = false },
            onSave = { type, name, summary, details, images ->
                onCreateWorldEntry(project.id, story.id, type, name, summary, details, images.joinToString("\n"))
                showNewEntry = false
            }
        )
    }
    if (entryToEdit != null && story != null) {
        val entry = entryToEdit!!
        val currentName = worldOverrides.firstOrNull { it.storyId == story.id && it.worldEntryId == entry.id && it.fieldKey == "name" }?.value ?: entry.name
        val currentSummary = worldOverrides.firstOrNull { it.storyId == story.id && it.worldEntryId == entry.id && it.fieldKey == "summary" }?.value ?: entry.summary
        val currentDetails = worldOverrides.firstOrNull { it.storyId == story.id && it.worldEntryId == entry.id && it.fieldKey == "details" }?.value ?: entry.details
        WorldEntryDialog(
            initialType = entry.type,
            initialName = currentName,
            initialSummary = currentSummary,
            initialDetails = currentDetails,
            initialImageUris = dialogImageUris,
            onPickImages = { imagePicker.launch(arrayOf("image/*")) },
            onImagesChanged = { dialogImageUris = it },
            title = if (story.kind == "AU") "Variación de ficha · ${story.name}" else "Editar ficha",
            onDismiss = { entryToEdit = null },
            onSave = { _, name, summary, details, images ->
                if (story.kind == "AU") {
                    onSaveWorldOverride(story.id, entry.id, "name", name)
                    onSaveWorldOverride(story.id, entry.id, "summary", summary)
                    onSaveWorldOverride(story.id, entry.id, "details", details)
                    onSaveWorldOverride(story.id, entry.id, "imageUris", images.joinToString("\n"))
                } else {
                    onSaveWorldEntry(entry, name, summary, details, images.joinToString("\n"))
                }
                entryToEdit = null
            }
        )
    }
    if (showNewRelationship) {
        WorldRelationshipDialog(
            entries = visibleEntries,
            onDismiss = { showNewRelationship = false },
            onSave = { sourceId, targetId, label, description ->
                onCreateWorldRelationship(sourceId, targetId, label, description)
                showNewRelationship = false
            }
        )
    }
    if (showNewArc && story != null) {
        TextEntryDialog("Nuevo arco", "", { showNewArc = false }, { onCreateArc(story.id, it); showNewArc = false })
    }
    if (showNewChapter) {
        TextEntryDialog("Nuevo capítulo", "", { showNewChapter = false }, { title -> pendingArcForChapter?.let { onCreateChapter(it, title) }; showNewChapter = false })
    }
    if (chapterToAddScene != null) {
        TextEntryDialog("Nueva escena", "", { chapterToAddScene = null }, { title -> chapterToAddScene?.let { onCreateScene(it.id, title) }; chapterToAddScene = null })
    }
    chapterToEdit?.let { chapter ->
        ChapterEditorDialog(
            chapter,
            onDismiss = { chapterToEdit = null },
            onAutoSave = { title, content -> onSaveChapter(chapter, title, content) },
            onSave = { title, content ->
                onSaveChapter(chapter, title, content)
                chapterToEdit = null
            }
        )
    }
}

@Composable
private fun WorldRelationshipMap(
    entries: List<WorldEntryEntity>,
    relationships: List<WorldRelationshipEntity>
) {
    val visibleEntries = entries.take(12)
    val primary = MaterialTheme.colorScheme.primary
    val surface = MaterialTheme.colorScheme.surface
    val textColor = MaterialTheme.colorScheme.onSurface
    val textSize = with(androidx.compose.ui.platform.LocalDensity.current) { 11.sp.toPx() }
    Canvas(Modifier.fillMaxWidth().height(270.dp)) {
        if (visibleEntries.isEmpty()) return@Canvas
        val radius = 26.dp.toPx()
        val centerX = size.width / 2f
        val centerY = size.height / 2f
        val ring = minOf(size.width, size.height) * 0.34f
        val positions = visibleEntries.mapIndexed { index, _ ->
            val angle = (2.0 * Math.PI * index / visibleEntries.size) - Math.PI / 2.0
            androidx.compose.ui.geometry.Offset(
                centerX + kotlin.math.cos(angle).toFloat() * ring,
                centerY + kotlin.math.sin(angle).toFloat() * ring
            )
        }
        val positionById = visibleEntries.mapIndexed { index, entry -> entry.id to positions[index] }.toMap()
        relationships.forEach { relation ->
            val start = positionById[relation.sourceEntryId]
            val end = positionById[relation.targetEntryId]
            if (start != null && end != null) drawLine(primary.copy(alpha = 0.55f), start, end, strokeWidth = 2.dp.toPx())
        }
        val labelPaint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
            color = textColor.toArgb()
            this.textSize = textSize
            textAlign = android.graphics.Paint.Align.CENTER
        }
        visibleEntries.forEachIndexed { index, entry ->
            val center = positions[index]
            drawCircle(primary, radius, center)
            drawCircle(surface, radius * 0.78f, center)
            val name = entry.name.take(12)
            drawContext.canvas.nativeCanvas.drawText(name, center.x, center.y + textSize * 0.35f, labelPaint)
        }
    }
}

@Composable
private fun WorldRelationshipDialog(
    entries: List<WorldEntryEntity>,
    onDismiss: () -> Unit,
    onSave: (Long, Long, String, String) -> Unit
) {
    var sourceId by remember(entries) { mutableStateOf(entries.firstOrNull()?.id) }
    var targetId by remember(entries) { mutableStateOf(entries.getOrNull(1)?.id) }
    var label by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var openSource by remember { mutableStateOf(false) }
    var openTarget by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Nueva relación") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Box {
                    androidx.compose.material3.OutlinedButton(onClick = { openSource = true }) {
                        Text("Desde: ${entries.firstOrNull { it.id == sourceId }?.name ?: "Elige una ficha"}")
                    }
                    DropdownMenu(openSource, { openSource = false }) {
                        entries.forEach { entry -> DropdownMenuItem(text = { Text(entry.name) }, onClick = { sourceId = entry.id; openSource = false }) }
                    }
                }
                Box {
                    androidx.compose.material3.OutlinedButton(onClick = { openTarget = true }) {
                        Text("Hacia: ${entries.firstOrNull { it.id == targetId }?.name ?: "Elige una ficha"}")
                    }
                    DropdownMenu(openTarget, { openTarget = false }) {
                        entries.filter { it.id != sourceId }.forEach { entry -> DropdownMenuItem(text = { Text(entry.name) }, onClick = { targetId = entry.id; openTarget = false }) }
                    }
                }
                OutlinedTextField(label, { label = it }, label = { Text("Tipo: familia, amistad, rivalidad…") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(description, { description = it }, label = { Text("Detalles") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
            }
        },
        confirmButton = {
            TextButton(onClick = { sourceId?.let { source -> targetId?.let { target -> onSave(source, target, label, description) } } }, enabled = sourceId != null && targetId != null && sourceId != targetId && label.isNotBlank()) { Text("Guardar") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}

@Composable
private fun StoryCreationDialog(
    canonStories: List<StoryEntity>,
    onDismiss: () -> Unit,
    onSave: (String, Boolean, Long?) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var isAu by remember { mutableStateOf(false) }
    var baseStoryId by remember(canonStories) { mutableStateOf(canonStories.firstOrNull()?.id) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isAu) "Nuevo AU" else "Nueva historia") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text("Nombre") }, singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = !isAu, onClick = { isAu = false }, label = { Text("Historia") })
                    FilterChip(selected = isAu, onClick = { isAu = true }, label = { Text("AU") })
                }
                if (isAu && canonStories.size > 1) {
                    canonStories.forEach { base ->
                        FilterChip(selected = baseStoryId == base.id, onClick = { baseStoryId = base.id }, label = { Text("Base: ${base.name}") })
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = { onSave(name.trim(), isAu, baseStoryId) }, enabled = name.isNotBlank()) { Text("Crear") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}

@Composable
private fun WorldEntryDialog(
    title: String = "Nueva ficha",
    initialType: String = "PERSONAJE",
    initialName: String = "",
    initialSummary: String = "",
    initialDetails: String = "",
    initialImageUris: List<String> = emptyList(),
    onPickImages: () -> Unit,
    onImagesChanged: (List<String>) -> Unit,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, List<String>) -> Unit
) {
    val types = listOf("PERSONAJE", "LUGAR", "ESPECIE", "GRUPO", "PODER", "REGLA", "OBJETO", "EVENTO", "GLOSARIO", "DOCUMENTO", "NOTA")
    var type by remember(initialType) { mutableStateOf(initialType) }
    var name by remember(initialName) { mutableStateOf(initialName) }
    var summary by remember(initialSummary) { mutableStateOf(initialSummary) }
    var details by remember(initialDetails) { mutableStateOf(initialDetails) }
    var images by remember(initialImageUris) { mutableStateOf(initialImageUris) }
    var expanded by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(Modifier.heightIn(max = 480.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Box {
                    androidx.compose.material3.OutlinedButton(onClick = { expanded = true }) { Text(type.lowercase().replaceFirstChar { it.uppercase() }) }
                    DropdownMenu(expanded, { expanded = false }) {
                        types.forEach { candidate -> DropdownMenuItem(text = { Text(candidate.lowercase().replaceFirstChar { it.uppercase() }) }, onClick = { type = candidate; expanded = false }) }
                    }
                }
                OutlinedTextField(name, { name = it }, label = { Text("Nombre") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(summary, { summary = it }, label = { Text("Resumen") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
                OutlinedTextField(details, { details = it }, label = { Text("Detalles y campos") }, modifier = Modifier.fillMaxWidth(), minLines = 5)
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text("Galería", style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                    TextButton(onClick = onPickImages) { Text("Añadir fotos") }
                }
                if (images.isNotEmpty()) {
                    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        images.forEach { imageUri ->
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                AsyncImage(
                                    model = imageUri,
                                    contentDescription = "Imagen de la ficha",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.width(112.dp).height(112.dp)
                                )
                                TextButton(onClick = {
                                    images = images - imageUri
                                    onImagesChanged(images)
                                }) { Text("Quitar") }
                            }
                        }
                    }
                } else {
                    Text("Añade una foto o varias imágenes a la ficha.", style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = { TextButton(onClick = { onSave(type, name, summary, details, images) }, enabled = name.isNotBlank()) { Text("Guardar") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}

@Composable
private fun ChapterEditorDialog(
    chapter: ChapterEntity,
    onDismiss: () -> Unit,
    onAutoSave: (String, String) -> Unit,
    onSave: (String, String) -> Unit
) {
    var title by remember(chapter.id) { mutableStateOf(chapter.title) }
    var content by remember(chapter.id) { mutableStateOf(chapter.content) }
    var lastSavedTitle by remember(chapter.id) { mutableStateOf(chapter.title) }
    var lastSavedContent by remember(chapter.id) { mutableStateOf(chapter.content) }
    LaunchedEffect(title, content) {
        if (title != lastSavedTitle || content != lastSavedContent) {
            delay(900)
            onAutoSave(title, content)
            lastSavedTitle = title
            lastSavedContent = content
        }
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Editor de capítulo") },
        text = {
            Column(Modifier.heightIn(max = 560.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(title, { title = it }, label = { Text("Título") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                Text("${content.trim().split(Regex("\\s+")).count { it.isNotBlank() }} palabras", style = MaterialTheme.typography.labelMedium)
                OutlinedTextField(content, { content = it }, label = { Text("Escribe el capítulo") }, modifier = Modifier.fillMaxWidth().heightIn(min = 300.dp), minLines = 12)
            }
        },
        confirmButton = { TextButton(onClick = { onSave(title, content) }) { Text("Guardar") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cerrar") } }
    )
}

@Composable
private fun HomeOverview(
    project: ProjectEntity,
    areas: List<AreaEntity>,
    fragments: List<FragmentEntity>,
    fragmentAreas: List<FragmentAreaEntity>,
    pendingRecommendations: Int,
    onContinue: () -> Unit,
    onRecommendations: () -> Unit,
    onStoriesAndWorld: () -> Unit
) {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
        item {
            Text("Tu espacio de escritura", style = MaterialTheme.typography.headlineMedium)
            Text(ProjectType.fromStoredValue(project.type).label, style = MaterialTheme.typography.bodyMedium)
        }
        item {
            Card(onClick = onContinue, modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(18.dp)) {
                    Text("CONTINUAR DONDE QUEDASTE", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.height(6.dp))
                    Text(fragments.maxByOrNull { it.updatedAt }?.title?.ifBlank { "Tu último fragmento" } ?: "Empieza a escribir", style = MaterialTheme.typography.titleLarge)
                    Text("${fragments.size} fragmentos · toca para organizar", style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
        item {
            Card(onClick = onStoriesAndWorld, modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(18.dp)) {
                    Text("HISTORIAS Y WORLDBUILDING", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.height(6.dp))
                    Text("Universo, AU, fichas y capítulos", style = MaterialTheme.typography.titleMedium)
                    Text("Construye el canon compartido y escribe cada historia por separado.", style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
        item { Text("Avance por área", style = MaterialTheme.typography.titleLarge) }
        items(areas, key = { it.id }) { area ->
            val areaFragments = fragments.filter { fragment ->
                fragment.areaId == area.id || fragmentAreas.any { it.fragmentId == fragment.id && it.areaId == area.id }
            }
            val completedFields = areaFragments.sumOf { fragment ->
                (if (fragment.title.isNotBlank()) 1 else 0) +
                    (if (fragment.text.isNotBlank()) 1 else 0) +
                    (if (fragment.status != "IDEA") 1 else 0)
            }
            val percent = if (areaFragments.isEmpty()) 0f else completedFields.toFloat() / (areaFragments.size * 3f)
            Column(Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(area.name, style = MaterialTheme.typography.bodyLarge)
                    Text("${(percent * 100).toInt()} %", style = MaterialTheme.typography.labelLarge)
                }
                LinearProgressIndicator(progress = { percent }, modifier = Modifier.fillMaxWidth())
            }
        }
        item {
            Card(onClick = onRecommendations, modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text("Recomendaciones pendientes", style = MaterialTheme.typography.titleMedium)
                        Text("$pendingRecommendations por revisar")
                    }
                    Text("Ver →", color = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}

@Composable
private fun FragmentTimeline(
    fragments: List<FragmentEntity>,
    modifier: Modifier = Modifier,
    onEdit: (FragmentEntity) -> Unit
) {
    val formatter = remember { SimpleDateFormat("d MMM · HH:mm", Locale.getDefault()) }
    LazyColumn(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items(fragments.sortedByDescending { it.updatedAt }, key = { it.id }) { fragment ->
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                Column(Modifier.width(94.dp).padding(top = 12.dp)) {
                    Text(formatter.format(Date(fragment.updatedAt)), style = MaterialTheme.typography.labelSmall)
                    fragment.sourcePage?.let { Text("Página $it", style = MaterialTheme.typography.labelSmall) }
                }
                Text("│", color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp))
                Card(onClick = { onEdit(fragment) }, modifier = Modifier.weight(1f)) {
                    Column(Modifier.padding(12.dp)) {
                        Text(fragment.title.ifBlank { "Fragmento" }, style = MaterialTheme.typography.titleMedium)
                        Text(fragment.text, maxLines = 3, style = MaterialTheme.typography.bodyMedium)
                        Text(fragment.status.lowercase().replaceFirstChar { it.uppercase() }, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
    }
}

@Composable
private fun FragmentBoard(
    fragments: List<FragmentEntity>,
    modifier: Modifier = Modifier,
    onEdit: (FragmentEntity) -> Unit,
    onMove: (FragmentEntity, String) -> Unit
) {
    val statuses = listOf("IDEA", "BORRADOR", "REVISION", "TERMINADO")
    Row(
        modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        statuses.forEachIndexed { statusIndex, status ->
            Column(
                Modifier.width(260.dp).fillMaxHeight()
                    .background(MaterialTheme.colorScheme.surfaceVariant, androidx.compose.foundation.shape.RoundedCornerShape(18.dp))
                    .padding(10.dp)
            ) {
                Text("${status.lowercase().replaceFirstChar { it.uppercase() }} · ${fragments.count { it.status == status }}", style = MaterialTheme.typography.titleMedium)
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(fragments.filter { it.status == status }, key = { it.id }) { fragment ->
                        var dragY by remember(fragment.id) { mutableStateOf(0f) }
                        Card(
                            onClick = { onEdit(fragment) },
                            modifier = Modifier.fillMaxWidth().graphicsLayer { translationY = dragY }
                                .pointerInput(fragment.id, statusIndex) {
                                    detectDragGestures(
                                        onDrag = { change, amount -> change.consume(); dragY += amount.y },
                                        onDragEnd = {
                                            if (kotlin.math.abs(dragY) > 28f) {
                                                val next = (statusIndex + if (dragY < 0) 1 else -1).coerceIn(0, statuses.lastIndex)
                                                if (next != statusIndex) onMove(fragment, statuses[next])
                                            }
                                            dragY = 0f
                                        },
                                        onDragCancel = { dragY = 0f }
                                    )
                                }
                        ) {
                            Column(Modifier.padding(12.dp)) {
                                Text(fragment.title.ifBlank { "Fragmento" }, style = MaterialTheme.typography.titleMedium)
                                Spacer(Modifier.height(4.dp))
                                Text(fragment.text, maxLines = 4, style = MaterialTheme.typography.bodyMedium)
                                if (fragment.isFavorite) Text("★ Favorito", color = MaterialTheme.colorScheme.tertiary)
                                Text("Arrastra ↑/↓ para cambiar estado", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FragmentDetailPane(
    fragment: FragmentEntity,
    modifier: Modifier,
    areas: List<AreaEntity>,
    topics: List<TopicEntity>,
    tags: List<TagEntity>,
    fragmentAreas: List<FragmentAreaEntity>,
    fragmentTopics: List<FragmentTopicEntity>,
    fragmentTags: List<FragmentTagEntity>,
    onAssignArea: (Long, Long) -> Unit,
    onRemoveArea: (Long, Long) -> Unit,
    onAssignTopic: (Long, Long) -> Unit,
    onRemoveTopic: (Long, Long) -> Unit,
    onAssignTag: (Long, Long) -> Unit,
    onRemoveTag: (Long, Long) -> Unit,
    onEdit: () -> Unit,
    onSplit: () -> Unit,
    onMerge: () -> Unit,
    onDelete: () -> Unit
) {
    Column(
        modifier.verticalScroll(rememberScrollState()).padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(fragment.title.ifBlank { "Fragmento" }, style = MaterialTheme.typography.headlineSmall)
        Text(fragment.text, style = MaterialTheme.typography.bodyLarge)
        if (fragment.customFields.isNotBlank()) Text(fragment.customFields, style = MaterialTheme.typography.bodyMedium)
        Text("Estado: ${fragment.status.lowercase().replaceFirstChar { it.uppercase() }} · Prioridad ${fragment.priority}")
        fragment.sourcePage?.let { Text("Página de origen: $it", style = MaterialTheme.typography.labelMedium) }
        FragmentAssignments(
            fragment = fragment,
            areas = areas,
            topics = topics,
            tags = tags,
            fragmentAreas = fragmentAreas,
            fragmentTopics = fragmentTopics,
            fragmentTags = fragmentTags,
            onAssignArea = onAssignArea,
            onRemoveArea = onRemoveArea,
            onAssignTopic = onAssignTopic,
            onRemoveTopic = onRemoveTopic,
            onAssignTag = onAssignTag,
            onRemoveTag = onRemoveTag
        )
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            TextButton(onClick = onEdit) { Text("Editar") }
            TextButton(onClick = onSplit) { Text("Dividir") }
            TextButton(onClick = onMerge) { Text("Unir") }
            TextButton(onClick = onDelete) { Text("Eliminar") }
        }
    }
}

@Composable
private fun FragmentAssignments(
    fragment: FragmentEntity,
    areas: List<AreaEntity>,
    topics: List<TopicEntity>,
    tags: List<TagEntity>,
    fragmentAreas: List<FragmentAreaEntity>,
    fragmentTopics: List<FragmentTopicEntity>,
    fragmentTags: List<FragmentTagEntity>,
    onAssignArea: (Long, Long) -> Unit,
    onRemoveArea: (Long, Long) -> Unit,
    onAssignTopic: (Long, Long) -> Unit,
    onRemoveTopic: (Long, Long) -> Unit,
    onAssignTag: (Long, Long) -> Unit,
    onRemoveTag: (Long, Long) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        if (areas.isNotEmpty()) {
            Text("Áreas vinculadas", style = MaterialTheme.typography.labelMedium)
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                areas.forEach { area ->
                    val assigned = fragment.areaId == area.id || fragmentAreas.any {
                        it.fragmentId == fragment.id && it.areaId == area.id
                    }
                    FilterChip(
                        selected = assigned,
                        onClick = {
                            if (fragment.areaId == area.id) return@FilterChip
                            if (assigned) onRemoveArea(fragment.id, area.id) else onAssignArea(fragment.id, area.id)
                        },
                        label = { Text(area.name) }
                    )
                }
            }
        }
        val assignedTopicIds = fragmentTopics.filter { it.fragmentId == fragment.id }.map { it.topicId }.toSet()
        val relevantTopics = topics.filter { topic ->
            fragment.areaId == topic.areaId || fragmentAreas.any { it.fragmentId == fragment.id && it.areaId == topic.areaId }
        }
        if (relevantTopics.isNotEmpty()) {
            Text("Temas", style = MaterialTheme.typography.labelMedium)
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                relevantTopics.forEach { topic ->
                    val assigned = topic.id in assignedTopicIds
                    FilterChip(
                        selected = assigned,
                        onClick = {
                            if (assigned) onRemoveTopic(fragment.id, topic.id) else onAssignTopic(fragment.id, topic.id)
                        },
                        label = { Text(topic.name) }
                    )
                }
            }
        }
        if (tags.isNotEmpty()) {
            Text("Etiquetas", style = MaterialTheme.typography.labelMedium)
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                tags.forEach { tag ->
                    val assigned = fragmentTags.any { it.fragmentId == fragment.id && it.tagId == tag.id }
                    FilterChip(
                        selected = assigned,
                        onClick = {
                            if (assigned) onRemoveTag(fragment.id, tag.id) else onAssignTag(fragment.id, tag.id)
                        },
                        label = { Text("#${tag.name}") }
                    )
                }
            }
        }
    }
}

private fun topicDepth(topic: TopicEntity, topics: List<TopicEntity>, visited: Set<Long> = emptySet()): Int {
    val parentId = topic.parentTopicId ?: return 0
    if (parentId in visited) return 0
    val parent = topics.firstOrNull { it.id == parentId } ?: return 0
    return 1 + topicDepth(parent, topics, visited + topic.id)
}

private fun topicAndDescendants(topicId: Long, topics: List<TopicEntity>): Set<Long> {
    val result = mutableSetOf(topicId)
    var frontier = setOf(topicId)
    while (frontier.isNotEmpty()) {
        frontier = topics.filter { it.parentTopicId in frontier && it.id !in result }.map { it.id }.toSet()
        result += frontier
    }
    return result
}

@Composable
private fun FragmentHistoryDialog(
    versions: List<FragmentVersionEntity>,
    onDismiss: () -> Unit,
    onRestore: (FragmentVersionEntity) -> Unit
) {
    val formatter = remember { SimpleDateFormat("d MMM yyyy · HH:mm", Locale.getDefault()) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Historial de versiones") },
        text = {
            if (versions.isEmpty()) {
                Text("Todavía no hay cambios guardados en el historial.")
            } else {
                LazyColumn(Modifier.heightIn(max = 480.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(versions, key = { it.id }) { version ->
                        Card(Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Text(formatter.format(Date(version.savedAt)), style = MaterialTheme.typography.labelMedium)
                                Text(version.title.ifBlank { "Sin título" }, style = MaterialTheme.typography.titleSmall)
                                Text(version.text, maxLines = 4, style = MaterialTheme.typography.bodyMedium)
                                TextButton(onClick = { onRestore(version) }, modifier = Modifier.align(Alignment.End)) {
                                    Text("Restaurar esta versión")
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Cerrar") } }
    )
}

@Composable
private fun FragmentDialog(
    title: String,
    initialText: String,
    initialAreaId: Long?,
    initialTitle: String,
    initialStatus: String,
    initialPriority: Int,
    initialFavorite: Boolean,
    initialCustomFields: String,
    historyCount: Int,
    onShowHistory: () -> Unit,
    areas: List<AreaEntity>,
    onDismiss: () -> Unit,
    onSave: (Long?, String, String, String, Int, Boolean, String) -> Unit
) {
    var text by remember(initialText) { mutableStateOf(initialText) }
    var areaId by remember(initialText, initialAreaId) { mutableStateOf(initialAreaId) }
    var title by remember(initialTitle) { mutableStateOf(initialTitle) }
    var status by remember(initialStatus) { mutableStateOf(initialStatus) }
    var priority by remember(initialPriority) { mutableStateOf(initialPriority) }
    var favorite by remember(initialFavorite) { mutableStateOf(initialFavorite) }
    var customFields by remember(initialCustomFields) { mutableStateOf(initialCustomFields) }
    var expanded by remember { mutableStateOf(false) }
    val selectedName = areas.firstOrNull { it.id == areaId }?.name ?: "Sin clasificar"

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Título") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    label = { Text("Texto") },
                    modifier = Modifier.fillMaxWidth().height(180.dp),
                    minLines = 5,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences)
                )
                OutlinedTextField(
                    value = customFields,
                    onValueChange = { customFields = it },
                    label = { Text("Campos personalizados (Nombre: valor)") },
                    placeholder = { Text("Voz: serena\nObjetivo: proteger el archivo") },
                    modifier = Modifier.fillMaxWidth().height(100.dp),
                    minLines = 2
                )
                Box {
                    androidx.compose.material3.OutlinedButton(onClick = { expanded = true }) {
                        Text("Área: $selectedName")
                    }
                    DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        DropdownMenuItem(
                            text = { Text("Sin clasificar") },
                            onClick = { areaId = null; expanded = false }
                        )
                        areas.forEach { area ->
                            DropdownMenuItem(
                                text = { Text(area.name) },
                                onClick = { areaId = area.id; expanded = false }
                            )
                        }
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = favorite, onCheckedChange = { favorite = it })
                    Text("Favorito")
                }
                OutlinedTextField(
                    value = priority.toString(),
                    onValueChange = { priority = it.toIntOrNull()?.coerceIn(0, 3) ?: 0 },
                    label = { Text("Prioridad (0-3)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Estado: ${status.lowercase().replaceFirstChar { it.uppercase() }}")
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf("IDEA", "BORRADOR", "REVISION", "TERMINADO").forEach { option ->
                        TextButton(onClick = { status = option }) {
                            Text(option.lowercase().replaceFirstChar { it.uppercase() })
                        }
                    }
                }
                if (historyCount > 0) {
                    TextButton(onClick = onShowHistory) { Text("Ver historial · $historyCount versiones") }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onSave(areaId, text, title.trim(), status, priority, favorite, customFields.trim()) },
                enabled = text.isNotBlank()
            ) { Text("Guardar") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}

@Composable
private fun TextEntryDialog(
    title: String,
    initialValue: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var value by remember(title, initialValue) { mutableStateOf(initialValue) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            OutlinedTextField(
                value = value,
                onValueChange = { value = it },
                label = { Text("Nombre") },
                singleLine = true
            )
        },
        confirmButton = {
            TextButton(onClick = { onSave(value.trim()) }, enabled = value.isNotBlank()) { Text("Guardar") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}

@Composable
private fun ConfirmDialog(
    title: String,
    message: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Text(message) },
        confirmButton = { TextButton(onClick = onConfirm) { Text("Eliminar") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}

@Composable
private fun SettingsDialog(
    backendUrl: String,
    theme: ThemePreference,
    fontScale: Float,
    onDismiss: () -> Unit,
    onSaveBackendUrl: (String) -> Unit,
    onSaveTheme: (ThemePreference) -> Unit,
    onSaveFontScale: (Float) -> Unit
) {
    var url by remember(backendUrl) { mutableStateOf(backendUrl) }
    var selectedFontScale by remember(fontScale) { mutableStateOf(fontScale) }
    var expanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Ajustes") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = url,
                    onValueChange = { url = it },
                    label = { Text("URL base HTTPS del backend") },
                    placeholder = { Text("https://servidor.example") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Text(
                    "La app añade /v1/classify y /v1/recommendations a esta URL. No guarda claves de IA; " +
                        "configura las credenciales solo en el backend."
                )
                Box {
                    androidx.compose.material3.OutlinedButton(onClick = { expanded = true }) {
                        Text("Tema: ${theme.label}")
                    }
                    DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        ThemePreference.entries.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option.label) },
                                onClick = {
                                    onSaveTheme(option)
                                    expanded = false
                                }
                            )
                        }
                    }
                }
                Text("Tamaño del texto · ${(selectedFontScale * 100).toInt()} %")
                Slider(
                    value = selectedFontScale,
                    onValueChange = { selectedFontScale = it },
                    valueRange = 0.85f..1.3f,
                    steps = 2
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onSaveBackendUrl(url)
                    onSaveFontScale(selectedFontScale)
                    onDismiss()
                }
            ) { Text("Guardar") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cerrar") } }
    )
}

@Composable
private fun ClassificationReviewDialog(
    proposals: List<ClassificationProposal>,
    areas: List<AreaEntity>,
    onAreaSelected: (String, Long?) -> Unit,
    onApply: () -> Unit,
    onDismiss: () -> Unit
) {
    var expandedBlockId by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Revisar clasificación") },
        text = {
            LazyColumn(
                modifier = Modifier.fillMaxWidth().heightIn(max = 480.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(proposals, key = { it.blockId }) { proposal ->
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            proposal.sourcePage?.let { page ->
                                Text("Página $page", style = MaterialTheme.typography.labelSmall)
                            }
                            Text(proposal.text, maxLines = 5, style = MaterialTheme.typography.bodyMedium)
                            Text(
                                "Confianza: ${(proposal.confidence * 100).toInt()}%",
                                style = MaterialTheme.typography.labelSmall
                            )
                            Box {
                                val selectedArea = areas.firstOrNull { it.id == proposal.areaId }?.name
                                    ?: "Sin clasificar"
                                androidx.compose.material3.OutlinedButton(
                                    onClick = {
                                        expandedBlockId =
                                            if (expandedBlockId == proposal.blockId) null else proposal.blockId
                                    }
                                ) {
                                    Text("Área: $selectedArea")
                                }
                                DropdownMenu(
                                    expanded = expandedBlockId == proposal.blockId,
                                    onDismissRequest = { expandedBlockId = null }
                                ) {
                                    DropdownMenuItem(
                                        text = { Text("Sin clasificar") },
                                        onClick = {
                                            onAreaSelected(proposal.blockId, null)
                                            expandedBlockId = null
                                        }
                                    )
                                    areas.forEach { area ->
                                        DropdownMenuItem(
                                            text = { Text(area.name) },
                                            onClick = {
                                                onAreaSelected(proposal.blockId, area.id)
                                                expandedBlockId = null
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onApply) { Text("Aplicar asignaciones") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Descartar propuestas") }
        }
    )
}

@Composable
private fun ConnectionsContent(
    modifier: Modifier,
    connections: List<ConnectionEntity>,
    fragments: List<FragmentEntity>,
    areas: List<AreaEntity>,
    onEdit: (ConnectionEntity) -> Unit,
    onDelete: (ConnectionEntity) -> Unit
) {
    var mapMode by remember { mutableStateOf(false) }
    Column(modifier.padding(top = 12.dp)) {
        Text(
            "Relaciona fragmentos para ver cómo se conectan los elementos de tu historia.",
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            androidx.compose.material3.FilterChip(selected = !mapMode, onClick = { mapMode = false }, label = { Text("Lista") })
            androidx.compose.material3.FilterChip(selected = mapMode, onClick = { mapMode = true }, label = { Text("Mapa de relaciones") })
        }
        if (mapMode && fragments.isNotEmpty()) {
            RelationshipMap(fragments = fragments, connections = connections)
        } else if (mapMode) {
            Text("Añade fragmentos para empezar el mapa de relaciones.", modifier = Modifier.padding(12.dp))
        } else if (connections.isEmpty()) {
            Text(
                "Aún no hay conexiones. Usa el botón + para enlazar dos fragmentos.",
                style = MaterialTheme.typography.bodyLarge
            )
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(connections, key = { it.id }) { connection ->
                    val source = fragments.firstOrNull { it.id == connection.sourceFragmentId }
                    val target = fragments.firstOrNull { it.id == connection.targetFragmentId }
                    if (source != null && target != null) {
                        Card(Modifier.fillMaxWidth()) {
                            Column(
                                Modifier.fillMaxWidth().padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    connection.label.ifBlank { "Conexión" },
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    "${areas.firstOrNull { it.id == source.areaId }?.name ?: "Sin clasificar"} · " +
                                        source.text.replace(Regex("\\s+"), " ").take(90),
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Text("↓", style = MaterialTheme.typography.labelLarge)
                                Text(
                                    "${areas.firstOrNull { it.id == target.areaId }?.name ?: "Sin clasificar"} · " +
                                        target.text.replace(Regex("\\s+"), " ").take(90),
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Row(Modifier.align(Alignment.End)) {
                                    TextButton(onClick = { onEdit(connection) }) { Text("Editar relación") }
                                    TextButton(onClick = { onDelete(connection) }) { Text("Eliminar") }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RelationshipMap(fragments: List<FragmentEntity>, connections: List<ConnectionEntity>) {
    val nodes = fragments.take(14)
    val scheme = MaterialTheme.colorScheme
    Canvas(
        Modifier.fillMaxWidth().height(430.dp)
            .semantics { contentDescription = "Mapa de relaciones de ${nodes.size} fragmentos" }
    ) {
        val centerX = size.width / 2f
        val centerY = size.height / 2f
        val radius = size.minDimension * 0.34f
        val points = nodes.mapIndexed { index, _ ->
            val angle = (2.0 * Math.PI * index / nodes.size) - Math.PI / 2.0
            androidx.compose.ui.geometry.Offset(
                centerX + (kotlin.math.cos(angle) * radius).toFloat(),
                centerY + (kotlin.math.sin(angle) * radius).toFloat()
            )
        }
        val indexById = nodes.mapIndexed { index, fragment -> fragment.id to index }.toMap()
        connections.forEach { link ->
            val start = indexById[link.sourceFragmentId]
            val end = indexById[link.targetFragmentId]
            if (start != null && end != null) {
                drawLine(scheme.primary, points[start], points[end], strokeWidth = 3f)
            }
        }
        points.forEachIndexed { index, point ->
            drawCircle(scheme.tertiary, radius = 11f, center = point)
            val label = nodes[index].title.ifBlank { nodes[index].text }
                .replace(Regex("\\s+"), " ").take(18)
            val paint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                color = scheme.onSurface.toArgb()
                textSize = 30f
                textAlign = android.graphics.Paint.Align.CENTER
            }
            drawContext.canvas.nativeCanvas.drawText(label, point.x, point.y + 36f, paint)
        }
    }
    if (fragments.size > nodes.size) {
        Text("Mostrando ${nodes.size} de ${fragments.size} fragmentos en el mapa.", style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
private fun NewConnectionDialog(
    fragments: List<FragmentEntity>,
    areas: List<AreaEntity>,
    onDismiss: () -> Unit,
    onCreate: (Long, Long, String) -> Unit
) {
    var sourceFragmentId by remember { mutableStateOf<Long?>(null) }
    var targetFragmentId by remember { mutableStateOf<Long?>(null) }
    var label by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Crear conexión") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Elige dos fragmentos. La etiqueta es opcional, por ejemplo: «vive en» o «pertenece a».")
                FragmentPicker(
                    title = "Desde",
                    fragments = fragments,
                    areas = areas,
                    selectedFragmentId = sourceFragmentId,
                    onSelect = { sourceFragmentId = it }
                )
                FragmentPicker(
                    title = "Relacionado con",
                    fragments = fragments,
                    areas = areas,
                    selectedFragmentId = targetFragmentId,
                    onSelect = { targetFragmentId = it }
                )
                OutlinedTextField(
                    value = label,
                    onValueChange = { if (it.length <= 80) label = it },
                    label = { Text("Tipo de relación (opcional)") },
                    supportingText = { Text("${label.length}/80") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (fragments.size < 2) {
                    Text("Necesitas al menos dos fragmentos guardados para crear una conexión.")
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val source = sourceFragmentId
                    val target = targetFragmentId
                    if (source != null && target != null && source != target) {
                        onCreate(source, target, label.trim())
                    }
                },
                enabled = sourceFragmentId != null &&
                    targetFragmentId != null &&
                    sourceFragmentId != targetFragmentId
            ) { Text("Guardar conexión") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}

@Composable
private fun FragmentPicker(
    title: String,
    fragments: List<FragmentEntity>,
    areas: List<AreaEntity>,
    selectedFragmentId: Long?,
    onSelect: (Long) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val selectedFragment = fragments.firstOrNull { it.id == selectedFragmentId }
    val selectedText = selectedFragment?.let { fragment ->
        val areaName = areas.firstOrNull { it.id == fragment.areaId }?.name ?: "Sin clasificar"
        "$areaName · ${fragment.text.replace(Regex("\\s+"), " ").take(42)}"
    } ?: "Selecciona un fragmento"

    Box {
        androidx.compose.material3.OutlinedButton(
            onClick = { expanded = true },
            enabled = fragments.isNotEmpty(),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("$title: $selectedText", maxLines = 2)
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.heightIn(max = 300.dp)
        ) {
            fragments.forEach { fragment ->
                val areaName = areas.firstOrNull { it.id == fragment.areaId }?.name ?: "Sin clasificar"
                DropdownMenuItem(
                    text = {
                        Text(
                            "$areaName · ${fragment.text.replace(Regex("\\s+"), " ").take(72)}",
                            maxLines = 2
                        )
                    },
                    onClick = {
                        onSelect(fragment.id)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
private fun EditConnectionLabelDialog(
    connection: ConnectionEntity,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var label by remember(connection.id) { mutableStateOf(connection.label) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Editar relación") },
        text = {
            OutlinedTextField(
                value = label,
                onValueChange = { if (it.length <= 80) label = it },
                label = { Text("Tipo de relación (opcional)") },
                supportingText = { Text("${label.length}/80") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = { TextButton(onClick = { onSave(label.trim()) }) { Text("Guardar") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}

@Composable
private fun RecommendationsContent(
                                        modifier: Modifier,
                                        recommendations: List<RecommendationEntity>,
                                        areas: List<AreaEntity>,
                                        analysisState: RecommendationAnalysisUiState,
                                        backendConfigured: Boolean,
                                        onAnalyze: () -> Unit,
                                        onAnalyzeLocal: () -> Unit,
                                        onClearMessage: () -> Unit,
                                        onUpdateStatus: (List<RecommendationEntity>, RecommendationStatus) -> Unit,
                                        onComplete: (RecommendationEntity, Long?, String) -> Unit
                                    ) {
                                        var selectedStatus by remember { mutableStateOf(RecommendationStatus.PENDING) }
                                        var selectedIds by remember { mutableStateOf(emptySet<Long>()) }
                                        var recommendationToComplete by remember { mutableStateOf<RecommendationEntity?>(null) }
                                        val visible = recommendations.filter {
                                            RecommendationStatus.fromStoredValue(it.status) == selectedStatus
                                        }
                                        val selected = visible.filter { it.id in selectedIds }

                                        Column(modifier.padding(top = 12.dp)) {
                                            Button(
                                                onClick = onAnalyzeLocal,
                                                enabled = !analysisState.isRunning,
                                                modifier = Modifier.fillMaxWidth()
                                            ) { Text("Analizar sin IA · en el dispositivo") }
                                            androidx.compose.material3.OutlinedButton(
                                                onClick = onAnalyze,
                                                enabled = backendConfigured && !analysisState.isRunning,
                                                modifier = Modifier.fillMaxWidth()
                                            ) { Text("Análisis opcional con IA") }
                                            if (!backendConfigured) {
                                                Text(
                                                    "Configura una URL HTTPS del backend en Ajustes para analizar el proyecto.",
                                                    style = MaterialTheme.typography.bodySmall
                                                )
                                            }
                                            if (analysisState.isRunning) {
                                                LinearProgressIndicator(
                                                    progress = {
                                                        if (analysisState.totalBatches == 0) 0f
                                                        else (analysisState.completedBatches.toFloat() / analysisState.totalBatches)
                                                            .coerceIn(0f, 1f)
                                                    },
                                                    modifier = Modifier.fillMaxWidth()
                                                )
                                                Text(
                                                    "Analizando bloque ${analysisState.completedBatches} de ${analysisState.totalBatches}…",
                                                    style = MaterialTheme.typography.bodySmall
                                                )
                                            }
                                            Row(
                                                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                RecommendationStatus.entries.forEach { status ->
                                                    AssistChip(
                                                        onClick = {
                                                            selectedStatus = status
                                                            selectedIds = emptySet()
                                                        },
                                                        label = {
                                                            val count = recommendations.count {
                                                                RecommendationStatus.fromStoredValue(it.status) == status
                                                            }
                                                            Text("${status.label} ($count)")
                                                        }
                                                    )
                                                }
                                            }
                                            if (selected.isNotEmpty()) {
                                                Row(
                                                    Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    when (selectedStatus) {
                                                        RecommendationStatus.PENDING -> {
                                                            TextButton(onClick = {
                                                                onUpdateStatus(selected, RecommendationStatus.SNOOZED)
                                                                selectedIds = emptySet()
                                                            }) { Text("Posponer seleccionadas") }
                                                            TextButton(onClick = {
                                                                onUpdateStatus(selected, RecommendationStatus.DELETED)
                                                                selectedIds = emptySet()
                                                            }) { Text("Eliminar seleccionadas") }
                                                        }
                                                        RecommendationStatus.SNOOZED -> {
                                                            TextButton(onClick = {
                                                                onUpdateStatus(selected, RecommendationStatus.PENDING)
                                                                selectedIds = emptySet()
                                                            }) { Text("Reactivar seleccionadas") }
                                                            TextButton(onClick = {
                                                                onUpdateStatus(selected, RecommendationStatus.DELETED)
                                                                selectedIds = emptySet()
                                                            }) { Text("Eliminar seleccionadas") }
                                                        }
                                                        RecommendationStatus.DELETED -> {
                                                            TextButton(onClick = {
                                                                onUpdateStatus(selected, RecommendationStatus.PENDING)
                                                                selectedIds = emptySet()
                                                            }) { Text("Recuperar seleccionadas") }
                                                        }
                                                        RecommendationStatus.COMPLETED -> Unit
                                                    }
                                                }
                                            }
                                            if (visible.isEmpty()) {
                                                Text(
                                                    when (selectedStatus) {
                                                        RecommendationStatus.PENDING -> "No hay recomendaciones pendientes."
                                                        RecommendationStatus.SNOOZED -> "No hay recomendaciones pospuestas."
                                                        RecommendationStatus.DELETED -> "No hay recomendaciones eliminadas."
                                                        RecommendationStatus.COMPLETED -> "Aún no has completado recomendaciones."
                                                    },
                                                    modifier = Modifier.padding(top = 16.dp)
                                                )
                                            } else {
                                                LazyColumn(
                                                    modifier = Modifier.weight(1f),
                                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    items(visible, key = { it.id }) { recommendation ->
                                                        Card(Modifier.fillMaxWidth()) {
                                                            Row(
                                                                Modifier.fillMaxWidth().padding(10.dp),
                                                                verticalAlignment = Alignment.Top
                                                            ) {
                                                                Checkbox(
                                                                    checked = recommendation.id in selectedIds,
                                                                    onCheckedChange = { checked ->
                                                                        selectedIds = if (checked) {
                                                                            selectedIds + recommendation.id
                                                                        } else {
                                                                            selectedIds - recommendation.id
                                                                        }
                                                                    }
                                                                )
                                                                Column(
                                                                    Modifier.weight(1f).padding(top = 8.dp),
                                                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                                                ) {
                                                                    Text(
                                                                        areas.firstOrNull { it.id == recommendation.areaId }?.name
                                                                            ?: "Sin clasificar",
                                                                        style = MaterialTheme.typography.labelLarge,
                                                                        fontWeight = FontWeight.SemiBold
                                                                    )
                                                                    Text(recommendation.whatMissing, style = MaterialTheme.typography.titleSmall)
                                                                    Text(recommendation.why, style = MaterialTheme.typography.bodyMedium)
                                                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                                                        when (selectedStatus) {
                                                                            RecommendationStatus.PENDING -> {
                                                                                TextButton(onClick = { recommendationToComplete = recommendation }) {
                                                                                    Text("Completar")
                                                                                }
                                                                                TextButton(onClick = {
                                                                                    onUpdateStatus(listOf(recommendation), RecommendationStatus.SNOOZED)
                                                                                }) { Text("Posponer") }
                                                                                TextButton(onClick = {
                                                                                    onUpdateStatus(listOf(recommendation), RecommendationStatus.DELETED)
                                                                                }) { Text("Eliminar") }
                                                                            }
                                                                            RecommendationStatus.SNOOZED -> {
                                                                                TextButton(onClick = { recommendationToComplete = recommendation }) {
                                                                                    Text("Completar")
                                                                                }
                                                                                TextButton(onClick = {
                                                                                    onUpdateStatus(listOf(recommendation), RecommendationStatus.PENDING)
                                                                                }) { Text("Reactivar") }
                                                                                TextButton(onClick = {
                                                                                    onUpdateStatus(listOf(recommendation), RecommendationStatus.DELETED)
                                                                                }) { Text("Eliminar") }
                                                                            }
                                                                            RecommendationStatus.DELETED -> {
                                                                                TextButton(onClick = {
                                                                                    onUpdateStatus(listOf(recommendation), RecommendationStatus.PENDING)
                                                                                }) { Text("Recuperar") }
                                                                            }
                                                                            RecommendationStatus.COMPLETED -> {
                                                                                Text("Completada", style = MaterialTheme.typography.labelMedium)
                                                                            }
                                                                        }
                                                                    }
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }

                                        analysisState.message?.let { message ->
                                            AlertDialog(
                                                onDismissRequest = onClearMessage,
                                                title = { Text("Análisis de recomendaciones") },
                                                text = { Text(message) },
                                                confirmButton = {
                                                    TextButton(onClick = onClearMessage) { Text("Aceptar") }
                                                }
                                            )
                                        }
                                        recommendationToComplete?.let { recommendation ->
                                            CompleteRecommendationDialog(
                                                recommendation = recommendation,
                                                areas = areas,
                                                onDismiss = { recommendationToComplete = null },
                                                onSave = { areaId, text ->
                                                    onComplete(recommendation, areaId, text)
                                                    recommendationToComplete = null
                                                }
                                            )
                                        }
                                    }

                                    @Composable
                                    private fun CompleteRecommendationDialog(
                                        recommendation: RecommendationEntity,
                                        areas: List<AreaEntity>,
                                        onDismiss: () -> Unit,
                                        onSave: (Long?, String) -> Unit
                                    ) {
                                        var text by remember(recommendation.id) { mutableStateOf("") }
                                        var areaId by remember(recommendation.id) { mutableStateOf(recommendation.areaId) }
                                        var expanded by remember { mutableStateOf(false) }
                                        val selectedArea = areas.firstOrNull { it.id == areaId }?.name ?: "Sin clasificar"

                                        AlertDialog(
                                            onDismissRequest = onDismiss,
                                            title = { Text("Completar recomendación") },
                                            text = {
                                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                                    Text(recommendation.whatMissing)
                                                    Text(
                                                        "Escribe y revisa el contenido que quieres añadir; no se insertará nada automáticamente.",
                                                        style = MaterialTheme.typography.bodySmall
                                                    )
                                                    OutlinedTextField(
                                                        value = text,
                                                        onValueChange = { text = it },
                                                        label = { Text("Texto que quieres guardar") },
                                                        modifier = Modifier.fillMaxWidth().height(170.dp),
                                                        minLines = 4,
                                                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences)
                                                    )
                                                    Box {
                                                        androidx.compose.material3.OutlinedButton(onClick = { expanded = true }) {
                                                            Text("Área: $selectedArea")
                                                        }
                                                        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                                                            DropdownMenuItem(
                                                                text = { Text("Sin clasificar") },
                                                                onClick = { areaId = null; expanded = false }
                                                            )
                                                            areas.forEach { area ->
                                                                DropdownMenuItem(
                                                                    text = { Text(area.name) },
                                                                    onClick = { areaId = area.id; expanded = false }
                                                                )
                                                            }

                                                        }
                                                    }
                                                }
                                            },
                                            confirmButton = {
                                                TextButton(
                                                    onClick = { onSave(areaId, text) },
                                                    enabled = text.isNotBlank()
                                                ) { Text("Guardar en el proyecto") }
                                            },
                                            dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
                                        )
                                    }

@Composable
private fun ExportDialog(
    onDismiss: () -> Unit,
    onExport: (ExportFormat) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Exportar proyecto") },
        text = { Text("Elige el formato. El archivo incluirá todas las áreas y sus fragmentos ordenados.") },
        confirmButton = {
            Row {
                TextButton(onClick = { onExport(ExportFormat.PDF) }) { Text("PDF") }
                TextButton(onClick = { onExport(ExportFormat.DOCX) }) { Text("DOCX") }
                TextButton(onClick = { onExport(ExportFormat.HTML) }) { Text("HTML para AO3") }
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}
