package com.sm.blockchainlearning.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.userPrefsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "nova_user_prefs"
)

@Singleton
class UserPreferences @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private object Keys {
        val LAST_PHONE = stringPreferencesKey("last_phone")
        val LAST_COUNTRY_CODE = stringPreferencesKey("last_country_code")
        val UID = stringPreferencesKey("uid")
    }

    val lastPhone: Flow<String?> = context.userPrefsDataStore.data.map { it[Keys.LAST_PHONE] }

    val lastCountryCode: Flow<String?> =
        context.userPrefsDataStore.data.map { it[Keys.LAST_COUNTRY_CODE] }

    suspend fun saveSession(uid: String, phoneE164: String, countryCode: String) {
        context.userPrefsDataStore.edit { prefs ->
            prefs[Keys.UID] = uid
            prefs[Keys.LAST_PHONE] = phoneE164
            prefs[Keys.LAST_COUNTRY_CODE] = countryCode
        }
    }

    suspend fun savePhoneDraft(countryCode: String, nationalNumber: String) {
        context.userPrefsDataStore.edit { prefs ->
            prefs[Keys.LAST_COUNTRY_CODE] = countryCode
            prefs[Keys.LAST_PHONE] = nationalNumber
        }
    }

    suspend fun clearSession() {
        context.userPrefsDataStore.edit { prefs ->
            prefs.remove(Keys.UID)
        }
    }
}
