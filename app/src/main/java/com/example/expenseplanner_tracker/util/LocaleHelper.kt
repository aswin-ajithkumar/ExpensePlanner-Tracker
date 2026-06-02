package com.example.expenseplanner_tracker.util

import android.content.Context
import android.content.res.Configuration
import android.os.LocaleList
import java.util.Locale

object LocaleHelper {
    fun wrap(context: Context, languageCode: String): Context {
        val targetLocale = if (languageCode == "SYSTEM") {
            android.content.res.Resources.getSystem().configuration.locales[0]
        } else {
            Locale(languageCode)
        }
        Locale.setDefault(targetLocale)
        
        val configuration = Configuration(context.resources.configuration)
        val localeList = LocaleList(targetLocale)
        LocaleList.setDefault(localeList)
        configuration.setLocales(localeList)
        
        return context.createConfigurationContext(configuration)
    }
}
