package bd.digitalfortress.app

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.nio.charset.StandardCharsets
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

class SecureVault(context: Context) {

    private val preferences = context.getSharedPreferences(
        "digital_fortress_vault",
        Context.MODE_PRIVATE
    )

    private val alias = "DigitalFortressVaultKey"

    private fun getKey(): SecretKey {
        val keyStore = java.security.KeyStore.getInstance("AndroidKeyStore")
        keyStore.load(null)

        val existing = keyStore.getKey(alias, null) as? SecretKey
        if (existing != null) return existing

        val generator = KeyGenerator.getInstance(
            KeyProperties.KEY_ALGORITHM_AES,
            "AndroidKeyStore"
        )

        generator.init(
            KeyGenParameterSpec.Builder(
                alias,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setRandomizedEncryptionRequired(true)
                .build()
        )

        return generator.generateKey()
    }

    fun saveNote(note: String): Boolean {
        return try {
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.ENCRYPT_MODE, getKey())

            val encrypted = cipher.doFinal(
                note.toByteArray(StandardCharsets.UTF_8)
            )

            val iv = Base64.encodeToString(cipher.iv, Base64.NO_WRAP)
            val data = Base64.encodeToString(encrypted, Base64.NO_WRAP)

            preferences.edit()
                .putString("note_iv", iv)
                .putString("note_data", data)
                .apply()

            true
        } catch (e: Exception) {
            false
        }
    }

    fun readNote(): String? {
        return try {
            val iv = Base64.decode(
                preferences.getString("note_iv", null),
                Base64.NO_WRAP
            )
            val data = Base64.decode(
                preferences.getString("note_data", null),
                Base64.NO_WRAP
            )

            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(
                Cipher.DECRYPT_MODE,
                getKey(),
                GCMParameterSpec(128, iv)
            )

            String(cipher.doFinal(data), StandardCharsets.UTF_8)
        } catch (e: Exception) {
            null
        }
    }

    fun deleteNote() {
        preferences.edit()
            .remove("note_iv")
            .remove("note_data")
            .apply()
    }
}
