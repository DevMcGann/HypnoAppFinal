package com.gsoft.hypnosoft.data

import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import com.gsoft.hypnosoft.Phase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

val Context.dataStore by preferencesDataStore("phases_prefs")

class DataStoreHelper(private val context: Context) {

    private val PHASES_KEY = stringPreferencesKey("phases_json")

    suspend fun savePhases(phases: List<Phase>) {
        val json = phases.joinToString(";") { "${it.intervalSec},${it.durationSeconds ?: -1}" }
        context.dataStore.edit { prefs ->
            prefs[PHASES_KEY] = json
        }
    }

    suspend fun loadPhases(): List<Phase> {
        val json = context.dataStore.data.map { it[PHASES_KEY] ?: "" }.first()
        if (json.isEmpty()) return emptyList()
        return json.split(";").mapNotNull {
            val parts = it.split(",")
            if (parts.size == 2) {
                val interval = parts[0].toLongOrNull() ?: return@mapNotNull null
                val duration = parts[1].toIntOrNull()
                Phase(interval, if (duration == -1) null else duration)
            } else null
        }
    }
}
