package com.excelsior.escritura

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import com.excelsior.escritura.ui.AppViewModel
import com.excelsior.escritura.ui.AppViewModelFactory
import com.excelsior.escritura.ui.EscrituraApp
import com.excelsior.escritura.ui.theme.EscrituraTheme
import androidx.lifecycle.compose.collectAsStateWithLifecycle

class MainActivity : ComponentActivity() {
    private val viewModel: AppViewModel by viewModels {
        val app = application as EscrituraApplication
        AppViewModelFactory(
            app.repository,
            app.pdfImporter,
            app.preferences,
            app.classifyFragments,
            app.analyzeWritingGaps,
            app.projectExporter
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setTheme(R.style.Theme_Excelsior_App)
        setContent {
            val theme by viewModel.theme.collectAsStateWithLifecycle()
            val fontScale by viewModel.fontScale.collectAsStateWithLifecycle()
            EscrituraTheme(theme, fontScale) {
                Surface(color = MaterialTheme.colorScheme.background) {
                    EscrituraApp(viewModel)
                }
            }
        }
    }
}
