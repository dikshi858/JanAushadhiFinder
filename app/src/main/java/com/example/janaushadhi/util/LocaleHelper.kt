package com.example.janaushadhi.util

import android.content.Context
import android.content.res.Configuration
import android.os.Build
import android.os.LocaleList
import java.util.*

object LocaleHelper {

    fun onAttach(context: Context): Context {
        val lang = LanguageManager.getSavedLanguage(context)
        return updateResources(context, lang)
    }

    fun updateResources(context: Context, language: String): Context {
        val locale = Locale(language)
        Locale.setDefault(locale)

        val res = context.resources
        val config = Configuration(res.configuration)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            config.setLocale(locale)
            val localeList = LocaleList(locale)
            LocaleList.setDefault(localeList)
            config.setLocales(localeList)
            return context.createConfigurationContext(config)
        } else {
            config.setLocale(locale)
            res.updateConfiguration(config, res.displayMetrics)
            return context
        }
    }
}
