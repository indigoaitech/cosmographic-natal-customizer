package com.sabityildizlar.app.data

import android.content.Context
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import java.util.Locale

/**
 * Language preference. English is the default product language;
 * Turkish remains fully supported with in-app switching.
 * Star Latin/scientific spellings live on records as nameLatin.
 */
enum class AppLanguage(val prefValue: String) {
    SYSTEM("system"),
    TURKISH("tr"),
    ENGLISH("en");

    companion object {
        fun fromPref(value: String?): AppLanguage =
            entries.find { it.prefValue == value } ?: SYSTEM

        /** Effective content/UI language: English default for unsupported system locales. */
        fun effectiveCode(pref: AppLanguage, context: Context): String {
            return when (pref) {
                TURKISH -> "tr"
                ENGLISH -> "en"
                SYSTEM -> {
                    val sys = context.resources.configuration.locales[0]?.language ?: "en"
                    when (sys) {
                        "tr" -> "tr"
                        "en" -> "en"
                        else -> "en"
                    }
                }
            }
        }

        fun applyAppLocales(pref: AppLanguage) {
            val tags = when (pref) {
                SYSTEM -> ""
                TURKISH -> "tr"
                ENGLISH -> "en"
            }
            AppCompatDelegate.setApplicationLocales(
                if (tags.isEmpty()) LocaleListCompat.getEmptyLocaleList()
                else LocaleListCompat.forLanguageTags(tags)
            )
        }

        fun ttsLocale(effectiveCode: String): Locale =
            if (effectiveCode == "en") Locale.US else Locale("tr", "TR")
    }
}
