package sk.mpage.lumen.feature.profile.component

import android.app.LocaleManager
import android.os.LocaleList
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import sk.mpage.lumen.core.designsystem.component.LumoraSegmented
import sk.mpage.lumen.core.designsystem.theme.Lumora
import sk.mpage.lumen.feature.profile.R

internal enum class AppLanguage(
    val tag: String?,
) {
    SYSTEM(null),
    ENGLISH("en"),
    SLOVAK("sk"),
}

@Composable
internal fun LanguageSetting(modifier: Modifier = Modifier) {
    val localeManager = LocalContext.current.getSystemService(LocaleManager::class.java)
    val scope = rememberCoroutineScope()
    var selected by remember(localeManager) {
        val tag = localeManager?.applicationLocales?.get(0)?.language
        mutableStateOf(AppLanguage.entries.firstOrNull { it.tag == tag } ?: AppLanguage.SYSTEM)
    }
    Column(
        modifier = modifier.padding(horizontal = Lumora.spacing.lg, vertical = Lumora.spacing.sm),
        verticalArrangement = Arrangement.spacedBy(Lumora.spacing.sm),
    ) {
        Text(
            text = stringResource(R.string.profile_language),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
        LumoraSegmented(
            options = AppLanguage.entries,
            selected = selected,
            onSelect = { language ->
                selected = language
                val locales = language.tag?.let(LocaleList::forLanguageTags) ?: LocaleList.getEmptyLocaleList()
                scope.launch(Dispatchers.IO) { localeManager?.applicationLocales = locales }
            },
            label = {
                when (it) {
                    AppLanguage.SYSTEM -> stringResource(R.string.profile_language_system)
                    AppLanguage.ENGLISH -> "English"
                    AppLanguage.SLOVAK -> "Slovenčina"
                }
            },
        )
    }
}
