package com.example.videa.ai

import android.content.Context
import androidx.core.content.edit

/** Trwałe ustawienia aktywnego dostawcy i modelu. Sekrety przechowuje APIKeyManager. */
class AISettings(context: Context) {
    private val prefs = context.applicationContext
        .getSharedPreferences("videa_ai_provider_settings", Context.MODE_PRIVATE)

    fun getProvider(): AIProviderId {
        val saved = prefs.getString(KEY_PROVIDER, AIProviderId.OPENAI.name)
        return runCatching { AIProviderId.valueOf(saved ?: AIProviderId.GEMINI.name) }
            .getOrDefault(AIProviderId.GEMINI)
    }

    fun setProvider(provider: AIProviderId) {
        prefs.edit { putString(KEY_PROVIDER, provider.name) }
    }

    fun getModel(provider: AIProviderId): String? =
        prefs.getString(modelKey(provider), null)?.takeIf(String::isNotBlank)

    fun setModel(provider: AIProviderId, model: String) {
        require(model.isNotBlank()) { "Nazwa modelu nie może być pusta." }
        prefs.edit { putString(modelKey(provider), model.trim()) }
    }

    fun getConfig(): AIProviderConfig {
        val provider = getProvider()
        val defaults = AIProviderFactory.defaultConfig(provider)
        return defaults.copy(model = getModel(provider) ?: defaults.model)
    }

    private fun modelKey(provider: AIProviderId) = "model_${provider.name.lowercase()}"

    companion object {
        private const val KEY_PROVIDER = "active_provider"
    }
}