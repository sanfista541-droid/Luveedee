package com.example.auth

import com.example.data.local.ActiveLocalSessionEntity
import com.example.data.local.LocalAuthDao
import com.example.data.local.LocalUserEntity
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.UUID
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

data class LocalUserSession(
    val userId: String,
    val displayName: String
)

class LocalAuthManager(
    private val authDao: LocalAuthDao
) {
    fun observeActiveSession(): Flow<LocalUserSession?> =
        authDao.observeActiveSession().map { entity ->
            entity?.let { LocalUserSession(userId = it.userId, displayName = it.displayName) }
        }

    suspend fun signUp(
        firstName: String,
        surname: String,
        password: String
    ): Result<LocalUserSession> {
        return try {
            val cleanFirst = firstName.trim()
            val cleanSurname = surname.trim()
            if (cleanFirst.length !in 1..40) {
                return Result.failure(IllegalArgumentException("Please enter your first name (1–40 characters)."))
            }
            if (cleanSurname.length !in 1..40) {
                return Result.failure(IllegalArgumentException("Please enter your surname (1–40 characters)."))
            }
            if (password.length < 6 || password.length > 128 || password.isBlank()) {
                return Result.failure(IllegalArgumentException("Password must be at least 6 characters."))
            }

            val accountKey = buildAccountKey(cleanFirst, cleanSurname)
            val existing = authDao.findUserByAccountKey(accountKey)
            if (existing != null) {
                return Result.failure(
                    IllegalStateException("An account for $cleanFirst $cleanSurname already exists. Please switch to Sign In.")
                )
            }

            val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
            val hash = withContext(Dispatchers.Default) {
                hashPassword(password, salt)
            }

            val uid = "local_${UUID.randomUUID().toString().replace("-", "")}"
            val fullName = "$cleanFirst $cleanSurname"
            val now = System.currentTimeMillis()
            authDao.insertUser(
                LocalUserEntity(
                    userId = uid,
                    firstName = cleanFirst,
                    surname = cleanSurname,
                    accountKey = accountKey,
                    saltHex = salt.toHex(),
                    passwordHashHex = hash.toHex(),
                    createdAtEpochMs = now
                )
            )
            authDao.setActiveSession(
                ActiveLocalSessionEntity(
                    slotId = 1,
                    userId = uid,
                    displayName = fullName
                )
            )
            Result.success(LocalUserSession(userId = uid, displayName = fullName))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(IllegalStateException(e.localizedMessage ?: "Could not create account."))
        }
    }

    suspend fun signIn(
        firstName: String,
        surname: String,
        password: String
    ): Result<LocalUserSession> {
        return try {
            val cleanFirst = firstName.trim()
            val cleanSurname = surname.trim()
            if (cleanFirst.isEmpty() || cleanSurname.isEmpty() || password.isEmpty()) {
                return Result.failure(IllegalArgumentException("Enter your name, surname, and password."))
            }

            val accountKey = buildAccountKey(cleanFirst, cleanSurname)
            val user = authDao.findUserByAccountKey(accountKey)
                ?: return Result.failure(IllegalArgumentException("Invalid name, surname, or password."))

            val salt = user.saltHex.fromHex()
            val expectedHash = user.passwordHashHex.fromHex()
            val actualHash = withContext(Dispatchers.Default) {
                hashPassword(password, salt)
            }

            if (!MessageDigest.isEqual(actualHash, expectedHash)) {
                return Result.failure(IllegalArgumentException("Invalid name, surname, or password."))
            }

            val fullName = "${user.firstName} ${user.surname}"
            authDao.setActiveSession(
                ActiveLocalSessionEntity(
                    slotId = 1,
                    userId = user.userId,
                    displayName = fullName
                )
            )
            Result.success(LocalUserSession(userId = user.userId, displayName = fullName))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(IllegalStateException(e.localizedMessage ?: "Sign in failed."))
        }
    }

    suspend fun signOut() {
        authDao.clearActiveSession()
    }

    private fun buildAccountKey(firstName: String, surname: String): String =
        "${firstName.lowercase()}|${surname.lowercase()}"

    private fun hashPassword(password: String, salt: ByteArray): ByteArray {
        val spec = PBEKeySpec(password.toCharArray(), salt, PBKDF2_ITERATIONS, KEY_LENGTH_BITS)
        return try {
            val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
            factory.generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
        }
    }

    private fun ByteArray.toHex(): String = joinToString("") { "%02x".format(it) }

    private fun String.fromHex(): ByteArray {
        val len = length
        val out = ByteArray(len / 2)
        var i = 0
        while (i < len) {
            out[i / 2] = ((Character.digit(this[i], 16) shl 4) + Character.digit(this[i + 1], 16)).toByte()
            i += 2
        }
        return out
    }

    private companion object {
        const val PBKDF2_ITERATIONS = 65536
        const val KEY_LENGTH_BITS = 256
    }
}
