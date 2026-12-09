package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.firebase.configureAppCheck
import com.example.data.local.LanguagePreferences
import com.example.data.model.AppLanguage
import com.example.ui.AppContent
import com.example.ui.i18n.LocalStrings
import com.example.ui.i18n.stringsFor
import com.example.ui.theme.MobileBazarTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureAppCheck(this, intent)
        enableEdgeToEdge()

        setContent {
            val languagePrefs = remember { LanguagePreferences(applicationContext) }
            val currentLanguage by languagePrefs.languageFlow.collectAsStateWithLifecycle(initialValue = AppLanguage.BN)
            val scope = rememberCoroutineScope()

            CompositionLocalProvider(LocalStrings provides stringsFor(currentLanguage)) {
                MobileBazarTheme {
                    AppContent(
                        currentLanguage = currentLanguage,
                        onSelectLanguage = { newLang ->
                            scope.launch {
                                languagePrefs.setLanguage(newLang)
                            }
                        }
                    )
                }
            }
        }
    }
}
