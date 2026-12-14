package tech.techouse.kaibuild.core.presentation.utils.localization

import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat

const val SYSTEM_DEFAULT_CODE = "system"

/**
 * Applies [languageCode], or clears the app-level override entirely when
 * [SYSTEM_DEFAULT_CODE] is passed, falling back to the device's own language.
 */
fun applyLanguage(languageCode: String) {
    val locales = if (languageCode == SYSTEM_DEFAULT_CODE) {
        LocaleListCompat.getEmptyLocaleList()
    } else {
        LocaleListCompat.forLanguageTags(languageCode)
    }
    AppCompatDelegate.setApplicationLocales(locales)
}

