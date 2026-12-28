package fr.pilmil.sillon.data

import java.util.Locale

actual fun currentLanguageCode(): String = Locale.getDefault().language.ifBlank { "en" }
