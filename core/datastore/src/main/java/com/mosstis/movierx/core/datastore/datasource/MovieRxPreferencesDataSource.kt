package com.mosstis.movierx.core.datastore.datasource

import androidx.datastore.core.DataStore
import androidx.datastore.core.IOException
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringSetPreferencesKey
import com.mosstis.movierx.core.datastore.model.UserPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class MovieRxPreferencesDataSource @Inject constructor(
    private val dataStore : DataStore<Preferences>
) {
    val userPreferences : Flow<UserPreferences> = dataStore.data
        .catch {
            if(it is IOException) emit(emptyPreferences()) else throw it
        }
        .map { p ->
            UserPreferences(
                selectedProvidersIds = p[Keys.SELECTED_PROVIDERS].orEmpty(),
                isOttSelectCompleted = p[Keys.OTT_SELECT_DONE] ?: false
            )
        }

    /** 사용자 OTT 정보 dataStore에 저장 **/
    suspend fun saveSelectedProviders(ids: Set<String>) {
        dataStore.edit {
            it[Keys.SELECTED_PROVIDERS] = ids
            it[Keys.OTT_SELECT_DONE] = true
        }
    }

    suspend fun getSelectedProviders() = userPreferences.first().selectedProvidersIds


    /** OTT 선택 여부 가져오기 **/
    suspend fun isOttSelectCompleted() = userPreferences.first().isOttSelectCompleted

    private object Keys {
        val SELECTED_PROVIDERS = stringSetPreferencesKey("selected_provider_ids")
        val OTT_SELECT_DONE = booleanPreferencesKey("ott_select_completed")
    }
}