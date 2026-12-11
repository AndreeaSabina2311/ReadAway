package com.example.readaway.data.ai

import com.google.mlkit.common.model.DownloadConditions
import com.google.mlkit.nl.languageid.LanguageIdentification
import com.google.mlkit.nl.translate.Translation
import com.google.mlkit.nl.translate.TranslatorOptions
import kotlinx.coroutines.tasks.await

object TranslationHelper {
    private val languageIdentifier = LanguageIdentification.getClient()

    suspend fun identifyLanguage(text: String): String {
        if (text.isBlank()) return "und"
        return try {
            languageIdentifier.identifyLanguage(text).await()
        } catch (e: Exception) {
            "und"
        }
    }

    suspend fun translate(text: String, sourceLang: String, targetLang: String): String {
        if (text.isBlank() || sourceLang == targetLang || sourceLang == "und" || targetLang == "und") {
            return text
        }
        return try {
            val options = TranslatorOptions.Builder()
                .setSourceLanguage(sourceLang)
                .setTargetLanguage(targetLang)
                .build()
            val translator = Translation.getClient(options)
            val conditions = DownloadConditions.Builder().build()
            translator.downloadModelIfNeeded(conditions).await()
            translator.translate(text).await()
        } catch (e: Exception) {
            e.printStackTrace()
            text
        }
    }
}
