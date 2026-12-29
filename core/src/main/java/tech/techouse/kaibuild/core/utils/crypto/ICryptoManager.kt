package tech.techouse.kaibuild.core.utils.crypto


interface ICryptoManager {

    fun encrypt(plain: String): String

    /**
     * Returns null if the value cannot be decrypted.
     */
    fun decrypt(encoded: String): String?
}