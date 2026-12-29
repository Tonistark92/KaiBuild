package tech.techouse.kaibuild.core.utils.crypto

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

class CryptoManager : ICryptoManager {

    private val key: SecretKey by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        loadKey()
    }

    override fun encrypt(plain: String): String {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, key)

        val encryptedBytes = cipher.doFinal(plain.toByteArray(Charsets.UTF_8))
        val result = cipher.iv + encryptedBytes

        return Base64.encodeToString(result, Base64.NO_WRAP)
    }

    override fun decrypt(encoded: String): String? = runCatching {
        val bytes = Base64.decode(encoded, Base64.NO_WRAP)

        require(bytes.size > IV_SIZE) {
            "Invalid encrypted data"
        }

        val cipher = Cipher.getInstance(TRANSFORMATION)

        cipher.init(
            Cipher.DECRYPT_MODE,
            key,
            GCMParameterSpec(
                GCM_TAG_SIZE,
                bytes,
                0,
                IV_SIZE,
            ),
        )

        String(
            cipher.doFinal(
                bytes,
                IV_SIZE,
                bytes.size - IV_SIZE,
            ),
            Charsets.UTF_8,
        )
    }.getOrNull()

    private fun loadKey(): SecretKey {
        val keyStore = KeyStore.getInstance(PROVIDER).apply {
            load(null)
        }

        (keyStore.getKey(ALIAS, null) as? SecretKey)?.let {
            return it
        }

        val spec = KeyGenParameterSpec.Builder(
            ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or
                    KeyProperties.PURPOSE_DECRYPT,
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(
                KeyProperties.ENCRYPTION_PADDING_NONE,
            )
            .setKeySize(KEY_SIZE)
            .build()

        return KeyGenerator.getInstance(
            KeyProperties.KEY_ALGORITHM_AES,
            PROVIDER,
        ).apply {
            init(spec)
        }.generateKey()
    }

    private companion object {
        const val PROVIDER = "AndroidKeyStore"
        const val ALIAS = "kaibuild_prefs_key"
        const val TRANSFORMATION = "AES/GCM/NoPadding"

        const val KEY_SIZE = 256
        const val IV_SIZE = 12
        const val GCM_TAG_SIZE = 128
    }
}