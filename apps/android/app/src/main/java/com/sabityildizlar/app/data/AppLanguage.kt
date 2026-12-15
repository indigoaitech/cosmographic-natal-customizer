package com.sabityildizlar.app.data

import android.content.Context
import android.content.res.Configuration
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import java.util.Locale

/**
 * Language preference. Extensible later (e.g. "la") without a full Latin UI pack in v2.1.
 * Star Latin/scientific spellings already live on records as nameLatin.
 */
enum class AppLanguage(val prefValue: String) {
    SYSTEM("system"),
    TURKISH("tr"),
    ENGLISH("en");

    companion object {
        fun fromPref(value: String?): AppLanguage =
            entries.find { it.prefValue == value } ?: SYSTEM

        /** Effective content/UI language: tr default for unsupported system locales. */
        fun effectiveCode(pref: AppLanguage, context: Context): String {
            return when (pref) {
                TURKISH -> "tr"
                ENGLISH -> "en"
                SYSTEM -> {
                    val sys = context.resources.configuration.locales[0]?.language ?: "tr"
                    if (sys == "en") "en" else "tr"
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
