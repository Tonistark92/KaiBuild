
package tech.techouse.kaibuild.core.utils.crypto

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyPermanentlyInvalidatedException
import android.security.keystore.KeyProperties
import android.util.Base64
import tech.techouse.kaibuild.core.domain.model.error.AppException
import java.security.GeneralSecurityException
import java.security.KeyStore
import java.security.UnrecoverableKeyException
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

class CryptoManager : ICryptoManager {

    private val key: SecretKey by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        loadKey()
    }

    override fun encrypt(plain: String): String {
        return try {
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.ENCRYPT_MODE, key)

            val encrypted = cipher.doFinal(
                plain.toByteArray(Charsets.UTF_8),
            )

            Base64.encodeToString(
                cipher.iv + encrypted,
                Base64.NO_WRAP,
            )
        } catch (exception: KeyPermanentlyInvalidatedException) {
            throw AppException.Security.KeyInvalidated(exception)
        } catch (exception: UnrecoverableKeyException) {
            throw AppException.Security.KeyUnavailable(exception)
        } catch (exception: GeneralSecurityException) {
            throw AppException.Security.EncryptionFailed(exception)
        } catch (exception: IllegalStateException) {
            throw AppException.Security.EncryptionFailed(exception)
        }
    }

    override fun decrypt(encoded: String): String? {
        return try {
            val bytes = Base64.decode(encoded, Base64.NO_WRAP)

            if (bytes.size <= IV_SIZE) {
                throw AppException.Security.DecryptionFailed()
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
        } catch (exception: AppException.Security) {
            throw exception
        } catch (exception: KeyPermanentlyInvalidatedException) {
            throw AppException.Security.KeyInvalidated(exception)
        } catch (exception: UnrecoverableKeyException) {
            throw AppException.Security.KeyUnavailable(exception)
        } catch (exception: GeneralSecurityException) {
            throw AppException.Security.DecryptionFailed(exception)
        } catch (exception: IllegalArgumentException) {
            throw AppException.Security.DecryptionFailed(exception)
        }
    }

    private fun loadKey(): SecretKey {
        try {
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

        } catch (exception: KeyPermanentlyInvalidatedException) {
            throw AppException.Security.KeyInvalidated(exception)
        } catch (exception: UnrecoverableKeyException) {
            throw AppException.Security.KeyUnavailable(exception)
        } catch (exception: GeneralSecurityException) {
            throw AppException.Security.KeyGenerationFailed(exception)
        } catch (exception: IllegalStateException) {
            throw AppException.Security.KeyGenerationFailed(exception)
        }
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
