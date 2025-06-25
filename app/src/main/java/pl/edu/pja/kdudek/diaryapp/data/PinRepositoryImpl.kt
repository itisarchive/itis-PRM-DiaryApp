package pl.edu.pja.kdudek.diaryapp.data

import android.content.Context
import android.content.SharedPreferences
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import androidx.core.content.edit
import dagger.hilt.android.qualifiers.ApplicationContext
import pl.edu.pja.kdudek.diaryapp.util.LogHelper
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PinRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context
) : PinRepository {

    private companion object {
        const val TAG = "PinRepositoryImpl"
        private const val KEY_ALIAS = "DiaryAppPinKey"
        private const val PREF_NAME = "pin_prefs"
        private const val PREF_KEY_ENCRYPTED_PIN = "encrypted_pin"
        private const val PREF_KEY_IV = "pin_iv"
    }

    private val prefs: SharedPreferences by lazy {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    }

    private fun getSecretKey(): SecretKey {
        val keyStore = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        if (!keyStore.containsAlias(KEY_ALIAS)) {
            val keyGenerator =
                KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
            val keyGenSpec = KeyGenParameterSpec.Builder(
                KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build()
            keyGenerator.init(keyGenSpec)
            keyGenerator.generateKey()
        }
        val secretKeyEntry = keyStore.getEntry(KEY_ALIAS, null) as KeyStore.SecretKeyEntry
        return secretKeyEntry.secretKey
    }

    private fun getPin(): String? {
        val encryptedBase64 = prefs.getString(PREF_KEY_ENCRYPTED_PIN, null)
        val ivBase64 = prefs.getString(PREF_KEY_IV, null)
        if (encryptedBase64.isNullOrEmpty() || ivBase64.isNullOrEmpty()) {
            return null
        }
        return try {
            val secretKey = getSecretKey()
            val encryptedBytes = Base64.decode(encryptedBase64, Base64.DEFAULT)
            val ivBytes = Base64.decode(ivBase64, Base64.DEFAULT)
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            val spec = GCMParameterSpec(128, ivBytes)
            cipher.init(Cipher.DECRYPT_MODE, secretKey, spec)
            val decryptedBytes = cipher.doFinal(encryptedBytes)
            String(decryptedBytes, Charsets.UTF_8)
        } catch (e: Exception) {
            LogHelper.e(TAG, "Failed to decrypt stored pin", e)
            null
        }
    }

    override fun isPinSet(): Boolean {
        return prefs.contains(PREF_KEY_ENCRYPTED_PIN) && prefs.contains(PREF_KEY_IV) && getPin() != null
    }

    override fun verifyPin(pin: String): Boolean {
        val actualPin = getPin() ?: return false
        return pin == actualPin
    }

    override fun savePin(pin: String) {
        val secretKey = getSecretKey()
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, secretKey)
        val ivBytes = cipher.iv
        val encryptedBytes = cipher.doFinal(pin.toByteArray(Charsets.UTF_8))

        val encryptedBase64 = Base64.encodeToString(encryptedBytes, Base64.DEFAULT)
        val ivBase64 = Base64.encodeToString(ivBytes, Base64.DEFAULT)

        prefs.edit {
            putString(PREF_KEY_ENCRYPTED_PIN, encryptedBase64)
                .putString(PREF_KEY_IV, ivBase64)
        }
    }

    override fun clearPin() {
        prefs.edit {
            remove(PREF_KEY_ENCRYPTED_PIN)
            remove(PREF_KEY_IV)
        }
    }
}
