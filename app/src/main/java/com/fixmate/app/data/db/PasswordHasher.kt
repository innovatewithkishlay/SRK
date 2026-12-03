package com.fixmate.app.data.db

import java.security.MessageDigest
import java.security.SecureRandom

/** Salted, iterated SHA-256. Plain passwords are never stored or logged. */
object PasswordHasher {
    private const val ITERATIONS = 10_000

    fun newSalt(): String {
        val bytes = ByteArray(16)
        SecureRandom().nextBytes(bytes)
        return bytes.toHex()
    }

    fun hash(password: String, salt: String): String {
        val md = MessageDigest.getInstance("SHA-256")
        var digest = md.digest((salt + password).toByteArray(Charsets.UTF_8))
        repeat(ITERATIONS) { digest = md.digest(digest + salt.toByteArray(Charsets.UTF_8)) }
        return digest.toHex()
    }

    fun verify(password: String, salt: String, expected: String): Boolean =
        MessageDigest.isEqual(hash(password, salt).toByteArray(), expected.toByteArray())

    private fun ByteArray.toHex() = joinToString("") { "%02x".format(it) }
}
