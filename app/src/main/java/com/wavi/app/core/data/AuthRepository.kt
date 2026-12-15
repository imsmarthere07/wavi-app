package com.wavi.app.core.data

import com.wavi.app.core.local.LoginHistoryEntity
import com.wavi.app.core.local.UserProfileEntity
import com.wavi.app.core.local.WaviDao
import com.wavi.app.core.security.PasswordHasher
import com.wavi.app.core.security.WaviDeviceIdProvider
import kotlinx.coroutines.flow.Flow
import java.security.SecureRandom
import javax.inject.Inject
import javax.inject.Singleton

sealed interface AuthResult {
    data class Success(val user: UserProfileEntity, val generatedRecoveryCode: String? = null) : AuthResult
    data class Error(val message: String) : AuthResult
}

@Singleton
class AuthRepository @Inject constructor(
    private val dao: WaviDao,
    private val deviceIdProvider: WaviDeviceIdProvider
) {
    fun getDeviceId(): String = deviceIdProvider.getOrCreateDeviceId()

    suspend fun getRestoredUser(): UserProfileEntity? {
        val activeUsername = deviceIdProvider.getActiveSessionUsername() ?: return null
        val user = dao.findUserByUsername(activeUsername) ?: return null
        return if (user.rememberMe) user else null
    }

    suspend fun register(
        usernameRaw: String,
        profileNameRaw: String,
        password: String,
        confirmPassword: String,
        secretQuestion: String,
        secretAnswerRaw: String
    ): AuthResult {
        val username = usernameRaw.trim().lowercase()
        val profileName = profileNameRaw.trim()
        val secretAnswer = secretAnswerRaw.trim().lowercase()

        if (username.length < 3 || !username.matches(Regex("^[a-z0-9_.-]+$"))) {
            return AuthResult.Error("Username must be at least 3 characters (letters, numbers, _, ., -).")
        }
        if (profileName.length < 2) {
            return AuthResult.Error("Please enter a valid profile name.")
        }
        if (password.length < 6) {
            return AuthResult.Error("Password must be at least 6 characters.")
        }
        if (password != confirmPassword) {
            return AuthResult.Error("Passwords do not match.")
        }
        if (secretQuestion.isBlank() || secretAnswer.length < 2) {
            return AuthResult.Error("Please select a secret question and enter an answer.")
        }

        if (dao.findUserByUsername(username) != null) {
            return AuthResult.Error("Username already exists. Please choose another.")
        }

        val deviceId = getDeviceId()
        val recoveryCode = generateRecoveryCode()
        val entity = UserProfileEntity(
            username = username,
            profileName = profileName,
            deviceId = deviceId,
            passwordHash = PasswordHasher.hash(password),
            secretQuestion = secretQuestion.trim(),
            secretAnswerHash = PasswordHasher.hash(secretAnswer),
            recoveryCodeHash = PasswordHasher.hash(recoveryCode),
            rememberMe = true,
            createdAtEpochMs = System.currentTimeMillis()
        )
        dao.insertUser(entity)
        dao.insertLoginHistory(
            LoginHistoryEntity(
                username = username,
                deviceId = deviceId,
                loginAtEpochMs = System.currentTimeMillis(),
                isActive = true
            )
        )
        deviceIdProvider.setActiveSessionUsername(username)
        return AuthResult.Success(entity, generatedRecoveryCode = recoveryCode)
    }

    suspend fun login(usernameRaw: String, password: String, rememberMe: Boolean): AuthResult {
        val username = usernameRaw.trim().lowercase()
        val user = dao.findUserByUsername(username)
            ?: return AuthResult.Error("Invalid username or password.")

        if (!PasswordHasher.verify(password, user.passwordHash)) {
            return AuthResult.Error("Invalid username or password.")
        }

        dao.updateRememberMe(username, rememberMe)
        dao.insertLoginHistory(
            LoginHistoryEntity(
                username = username,
                deviceId = getDeviceId(),
                loginAtEpochMs = System.currentTimeMillis(),
                isActive = true
            )
        )
        deviceIdProvider.setActiveSessionUsername(username)
        return AuthResult.Success(user.copy(rememberMe = rememberMe))
    }

    suspend fun getSecretQuestion(usernameRaw: String): String? =
        dao.findUserByUsername(usernameRaw.trim().lowercase())?.secretQuestion

    suspend fun resetPasswordWithRecovery(
        usernameRaw: String,
        secretAnswerOrCode: String,
        newPassword: String,
        confirmNewPassword: String
    ): AuthResult {
        val username = usernameRaw.trim().lowercase()
        val user = dao.findUserByUsername(username)
            ?: return AuthResult.Error("Account not found.")

        if (newPassword.length < 6) {
            return AuthResult.Error("New password must be at least 6 characters.")
        }
        if (newPassword != confirmNewPassword) {
            return AuthResult.Error("New passwords do not match.")
        }

        val normalizedInput = secretAnswerOrCode.trim()
        val matchesQuestion = PasswordHasher.verify(normalizedInput.lowercase(), user.secretAnswerHash)
        val matchesCode = PasswordHasher.verify(normalizedInput.uppercase(), user.recoveryCodeHash)
        if (!matchesQuestion && !matchesCode) {
            return AuthResult.Error("Secret answer or recovery code is incorrect.")
        }

        val updatedHash = PasswordHasher.hash(newPassword)
        dao.updatePasswordHash(username, updatedHash)
        dao.deactivateAllSessions(username)
        return AuthResult.Success(user.copy(passwordHash = updatedHash))
    }

    fun observeLoginHistory(username: String): Flow<List<LoginHistoryEntity>> =
        dao.observeLoginHistory(username)

    suspend fun logout(allDevices: Boolean) {
        val current = deviceIdProvider.getActiveSessionUsername()
        if (allDevices && current != null) {
            dao.deactivateAllSessions(current)
            dao.updateRememberMe(current, false)
        }
        deviceIdProvider.setActiveSessionUsername(null)
    }

    private fun generateRecoveryCode(): String {
        val alphabet = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        val random = SecureRandom()
        return buildString(10) {
            repeat(10) { idx ->
                if (idx == 5) append('-')
                append(alphabet[random.nextInt(alphabet.length)])
            }
        }
    }
}
