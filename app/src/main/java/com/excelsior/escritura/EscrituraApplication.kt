package com.excelsior.escritura

import android.app.Application
import com.excelsior.escritura.data.importer.PdfImporter
import com.excelsior.escritura.data.export.ProjectExporter
import com.excelsior.escritura.data.remote.AiClassificationClient
import com.excelsior.escritura.data.local.AppDatabase
import com.excelsior.escritura.data.repository.ProjectRepository
import com.excelsior.escritura.data.settings.UserPreferencesRepository
import com.excelsior.escritura.domain.usecase.ClassifyFragments
import com.excelsior.escritura.domain.usecase.AnalyzeWritingGaps

class EscrituraApplication : Application() {
    val pdfImporter: PdfImporter by lazy { PdfImporter(this) }
    val preferences: UserPreferencesRepository by lazy { UserPreferencesRepository(this) }
    val classifyFragments: ClassifyFragments by lazy { ClassifyFragments(AiClassificationClient()) }
    val analyzeWritingGaps: AnalyzeWritingGaps by lazy { AnalyzeWritingGaps(AiClassificationClient()) }

    val repository: ProjectRepository by lazy {
        ProjectRepository(AppDatabase.getInstance(this))
    }
    val projectExporter: ProjectExporter by lazy { ProjectExporter(repository, contentResolver) }
}
