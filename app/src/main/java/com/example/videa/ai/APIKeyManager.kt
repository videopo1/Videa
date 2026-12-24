package com.example.videa.ai

import android.content.Context
import android.util.Base64
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import androidx.core.content.edit
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/** Przechowuje oddzielny klucz dla każdego dostawcy, szyfrowany kluczem Android Keystore. */
class APIKeyManager(context: Context) {
	private val appContext = context.applicationContext
	private val prefs = appContext.getSharedPreferences("videa_ai_provider_keys", Context.MODE_PRIVATE)

	fun save(provider: AIProviderId, apiKey: String): Boolean = runCatching {
		require(apiKey.isNotBlank()) { "Klucz API jest pusty." }
		val cipher = Cipher.getInstance("AES/GCM/NoPadding")
		cipher.init(Cipher.ENCRYPT_MODE, getOrCreateSecretKey())
		val encrypted = cipher.doFinal(apiKey.trim().toByteArray(Charsets.UTF_8))
		val prefix = provider.name.lowercase()
		var isSaved = false
		prefs.edit(commit = true) {
			putString("${prefix}_iv", Base64.encodeToString(cipher.iv, Base64.NO_WRAP))
			putString("${prefix}_data", Base64.encodeToString(encrypted, Base64.NO_WRAP))
			isSaved = true
		}
		check(isSaved) { "Nie udało się zapisać klucza." }
		true
	}.getOrDefault(defaultValue = false)

	fun load(provider: AIProviderId): String? = runCatching {
		val prefix = provider.name.lowercase()
		val ivText = prefs.getString("${prefix}_iv", null) ?: return null
		val dataText = prefs.getString("${prefix}_data", null) ?: return null
		val cipher = Cipher.getInstance("AES/GCM/NoPadding")
		cipher.init(
			Cipher.DECRYPT_MODE,
			getOrCreateSecretKey(),
			GCMParameterSpec(128, Base64.decode(ivText, Base64.NO_WRAP)),
		)
		String(cipher.doFinal(Base64.decode(dataText, Base64.NO_WRAP)), Charsets.UTF_8)
			.takeIf(String::isNotBlank)
	}.getOrNull()

	fun delete(provider: AIProviderId) {
		val prefix = provider.name.lowercase()
		prefs.edit { remove("${prefix}_iv").remove("${prefix}_data") }
	}

	private fun getOrCreateSecretKey(): SecretKey {
		val store = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
		(store.getKey(KEY_ALIAS, null) as? SecretKey)?.let { return it }
		val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
		generator.init(
			KeyGenParameterSpec.Builder(
				KEY_ALIAS,
				KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT,
			)
				.setBlockModes(KeyProperties.BLOCK_MODE_GCM)
				.setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
				.setRandomizedEncryptionRequired(true)
				.build(),
		)
		return generator.generateKey()
	}

	companion object {
		private const val KEY_ALIAS = "VideaAIProviderKeysV1"
	}
}