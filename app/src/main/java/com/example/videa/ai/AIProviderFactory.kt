package com.example.videa.ai

object AIProviderFactory {
    fun create(config: AIProviderConfig): AIProvider = when (config.provider) {
        AIProviderId.OPENAI -> OpenAIProvider(config)
        AIProviderId.GEMINI -> GeminiProvider(config)
        AIProviderId.ANTHROPIC -> AnthropicProvider(config)
    }

    fun defaultConfig(provider: AIProviderId): AIProviderConfig = when (provider) {
        AIProviderId.OPENAI -> AIProviderConfig(provider, "gpt-4.1-mini")
        AIProviderId.GEMINI -> AIProviderConfig(provider, "gemini-2.5-flash")
        AIProviderId.ANTHROPIC -> AIProviderConfig(provider, "claude-3-5-haiku-latest")
    }
}