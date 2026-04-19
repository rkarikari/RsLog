package com.radiosport.hamlog.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import com.google.gson.Gson
import com.radiosport.hamlog.data.model.StationSettings
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "hamlog_prefs")

@Singleton
class PrefsManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val gson = Gson()

    companion object {
        val KEY_SESSION_CALL   = stringPreferencesKey("session_call")
        val KEY_SESSION_ROLE   = stringPreferencesKey("session_role")
        val KEY_SESSION_NAME   = stringPreferencesKey("session_name")
        val KEY_REMEMBER_ME    = booleanPreferencesKey("remember_me")
        val KEY_FIRST_RUN      = booleanPreferencesKey("first_run")
        val KEY_SETTINGS_PREFIX = "settings_"   // + callsign
        val KEY_LAST_PUSH_PREFIX= "last_push_"
        val KEY_LAST_PULL_PREFIX= "last_pull_"
        val KEY_AUTO_SYNC_PREFIX= "auto_sync_"
        val KEY_GOOGLE_CLIENT_ID= stringPreferencesKey("google_client_id")
        val KEY_QRZ_SESSION     = stringPreferencesKey("qrz_session_key")
    }

    val sessionCallFlow: Flow<String?> = context.dataStore.data.map { it[KEY_SESSION_CALL] }
    val sessionRoleFlow: Flow<String?> = context.dataStore.data.map { it[KEY_SESSION_ROLE] }
    val sessionNameFlow: Flow<String?> = context.dataStore.data.map { it[KEY_SESSION_NAME] }
    val isFirstRunFlow:  Flow<Boolean> = context.dataStore.data.map { it[KEY_FIRST_RUN] ?: true }

    suspend fun setSession(call: String, role: String, name: String, remember: Boolean) {
        context.dataStore.edit {
            it[KEY_SESSION_CALL] = call
            it[KEY_SESSION_ROLE] = role
            it[KEY_SESSION_NAME] = name
            it[KEY_REMEMBER_ME]  = remember
        }
    }

    suspend fun clearSession() {
        context.dataStore.edit {
            it.remove(KEY_SESSION_CALL)
            it.remove(KEY_SESSION_ROLE)
            it.remove(KEY_SESSION_NAME)
            it.remove(KEY_REMEMBER_ME)
        }
    }

    suspend fun setFirstRunDone() {
        context.dataStore.edit { it[KEY_FIRST_RUN] = false }
    }

    fun getSettingsFlow(callsign: String): Flow<StationSettings> {
        val key = stringPreferencesKey("${KEY_SETTINGS_PREFIX}$callsign")
        return context.dataStore.data.map { prefs ->
            prefs[key]?.let { json ->
                try { gson.fromJson(json, StationSettings::class.java) }
                catch (e: Exception) { StationSettings(myCall = callsign) }
            } ?: StationSettings(myCall = callsign)
        }
    }

    suspend fun saveSettings(callsign: String, settings: StationSettings) {
        val key = stringPreferencesKey("${KEY_SETTINGS_PREFIX}$callsign")
        context.dataStore.edit { it[key] = gson.toJson(settings) }
    }

    suspend fun setLastPush(callsign: String, time: String) {
        val key = stringPreferencesKey("${KEY_LAST_PUSH_PREFIX}$callsign")
        context.dataStore.edit { it[key] = time }
    }

    suspend fun setLastPull(callsign: String, time: String) {
        val key = stringPreferencesKey("${KEY_LAST_PULL_PREFIX}$callsign")
        context.dataStore.edit { it[key] = time }
    }

    fun getLastPushFlow(callsign: String): Flow<String> {
        val key = stringPreferencesKey("${KEY_LAST_PUSH_PREFIX}$callsign")
        return context.dataStore.data.map { it[key] ?: "Never" }
    }

    fun getLastPullFlow(callsign: String): Flow<String> {
        val key = stringPreferencesKey("${KEY_LAST_PULL_PREFIX}$callsign")
        return context.dataStore.data.map { it[key] ?: "Never" }
    }

    suspend fun setAutoSync(callsign: String, enabled: Boolean) {
        val key = booleanPreferencesKey("${KEY_AUTO_SYNC_PREFIX}$callsign")
        context.dataStore.edit { it[key] = enabled }
    }

    fun getAutoSyncFlow(callsign: String): Flow<Boolean> {
        val key = booleanPreferencesKey("${KEY_AUTO_SYNC_PREFIX}$callsign")
        return context.dataStore.data.map { it[key] ?: false }
    }

    suspend fun setGoogleClientId(id: String) {
        context.dataStore.edit { it[KEY_GOOGLE_CLIENT_ID] = id }
    }

    val googleClientIdFlow: Flow<String> =
        context.dataStore.data.map { it[KEY_GOOGLE_CLIENT_ID] ?: "" }

    suspend fun setQrzSessionKey(key: String) {
        context.dataStore.edit { it[KEY_QRZ_SESSION] = key }
    }

    val qrzSessionKeyFlow: Flow<String> =
        context.dataStore.data.map { it[KEY_QRZ_SESSION] ?: "" }
}
