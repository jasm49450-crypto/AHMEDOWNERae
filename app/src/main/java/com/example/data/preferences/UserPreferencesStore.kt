package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AppLanguage
import com.example.data.model.ThemePreference
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.baytnaDataStore: DataStore<Preferences> by preferencesDataStore(name = "baytna_prefs")

class UserPreferencesStore(private val context: Context) {
    private val languageKey = stringPreferencesKey("app_language")
    private val themeKey = stringPreferencesKey("theme_preference")
    private val activeFamilyIdKey = stringPreferencesKey("active_family_id")
    private val activeMemberIdKey = stringPreferencesKey("active_member_id")

    val languageFlow: Flow<AppLanguage> = context.baytnaDataStore.data.map { prefs ->
        AppLanguage.fromCode(prefs[languageKey])
    }

    val themeFlow: Flow<ThemePreference> = context.baytnaDataStore.data.map { prefs ->
        ThemePreference.fromKey(prefs[themeKey])
    }

    val activeFamilyIdFlow: Flow<String?> = context.baytnaDataStore.data.map { prefs ->
        prefs[activeFamilyIdKey]
    }

    val activeMemberIdFlow: Flow<String?> = context.baytnaDataStore.data.map { prefs ->
        prefs[activeMemberIdKey]
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.baytnaDataStore.edit { prefs ->
            prefs[languageKey] = language.code
        }
    }

    suspend fun setTheme(theme: ThemePreference) {
        context.baytnaDataStore.edit { prefs ->
            prefs[themeKey] = theme.key
        }
    }

    suspend fun setActiveFamilyId(familyId: String) {
        context.baytnaDataStore.edit { prefs ->
            prefs[activeFamilyIdKey] = familyId
        }
    }

    suspend fun setActiveMemberId(memberId: String) {
        context.baytnaDataStore.edit { prefs ->
            prefs[activeMemberIdKey] = memberId
        }
    }
}
