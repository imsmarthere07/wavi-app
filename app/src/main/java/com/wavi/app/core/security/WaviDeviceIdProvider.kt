package com.wavi.app.core.security

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WaviDeviceIdProvider @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val prefs by lazy {
        val masterKey = MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()
        EncryptedSharedPreferences.create(
            context,
            PREFS_NAME,
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    }

    /**
     * Returns a privacy-safe random UUID for this app installation (never IMEI or hardware ID).
     */
    fun getOrCreateDeviceId(): String {
        val existing = prefs.getString(KEY_DEVICE_ID, null)
        if (!existing.isNullOrBlank()) return existing
        val fresh = UUID.randomUUID().toString()
        prefs.edit().putString(KEY_DEVICE_ID, fresh).apply()
        return fresh
    }

    fun getActiveSessionUsername(): String? = prefs.getString(KEY_ACTIVE_USERNAME, null)

    fun setActiveSessionUsername(username: String?) {
        if (username == null) {
            prefs.edit().remove(KEY_ACTIVE_USERNAME).apply()
        } else {
            prefs.edit().putString(KEY_ACTIVE_USERNAME, username).apply()
        }
    }

    private companion object {
        const val PREFS_NAME = "wavi_secure_prefs"
        const val KEY_DEVICE_ID = "wavi_device_uuid"
        const val KEY_ACTIVE_USERNAME = "wavi_active_username"
    }
}
