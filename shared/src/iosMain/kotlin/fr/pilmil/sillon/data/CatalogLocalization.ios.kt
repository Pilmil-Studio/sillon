package fr.pilmil.sillon.data

import platform.Foundation.NSLocale
import platform.Foundation.preferredLanguages

actual fun currentLanguageCode(): String {
    val first = NSLocale.preferredLanguages.firstOrNull() as? String ?: return "en"
    return first.substringBefore('-').substringBefore('_').ifBlank { "en" }
}
