package com.bankmirror.app.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.math.BigDecimal

private val Context.bankMirrorDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "bankmirror_local_prefs"
)

data class PersistedAppPreferences(
    val language: AppLanguage = AppLanguage.EN,
    val sandboxBalance: BigDecimal = BigDecimal(SandboxScenarios.INITIAL_MOCK_BALANCE),
    val sandboxScore: Int = 0,
    val scenarioOutcomes: Map<SandboxScenarioId, ScenarioOutcome> = SandboxScenarioId.entries.associateWith {
        ScenarioOutcome.UNPLAYED
    }
)

/**
 * 100% local DataStore persistence for language preference (EN | HI | KN)
 * and Practice Bank sandbox balance & scores.
 */
class PreferencesRepository(private val context: Context) {

    private object Keys {
        val LANGUAGE = stringPreferencesKey("app_language")
        val SANDBOX_BALANCE = stringPreferencesKey("sandbox_mock_balance")
        val SANDBOX_SCORE = intPreferencesKey("sandbox_score")
        fun scenarioKey(id: SandboxScenarioId) = stringPreferencesKey("scenario_outcome_${id.name}")
    }

    val preferencesFlow: Flow<PersistedAppPreferences> = context.bankMirrorDataStore.data.map { prefs ->
        val lang = AppLanguage.fromCode(prefs[Keys.LANGUAGE] ?: AppLanguage.EN.code)
        val balance = prefs[Keys.SANDBOX_BALANCE]?.toBigDecimalOrNull()
            ?: BigDecimal(SandboxScenarios.INITIAL_MOCK_BALANCE)
        val score = prefs[Keys.SANDBOX_SCORE] ?: 0
        val outcomes = SandboxScenarioId.entries.associateWith { id ->
            val stored = prefs[Keys.scenarioKey(id)]
            ScenarioOutcome.entries.firstOrNull { it.name == stored } ?: ScenarioOutcome.UNPLAYED
        }
        PersistedAppPreferences(
            language = lang,
            sandboxBalance = balance,
            sandboxScore = score,
            scenarioOutcomes = outcomes
        )
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.bankMirrorDataStore.edit { prefs ->
            prefs[Keys.LANGUAGE] = language.code
        }
    }

    suspend fun saveSandboxProgress(
        balance: BigDecimal,
        score: Int,
        outcomes: Map<SandboxScenarioId, ScenarioOutcome>
    ) {
        context.bankMirrorDataStore.edit { prefs ->
            prefs[Keys.SANDBOX_BALANCE] = balance.toPlainString()
            prefs[Keys.SANDBOX_SCORE] = score
            outcomes.forEach { (id, outcome) ->
                prefs[Keys.scenarioKey(id)] = outcome.name
            }
        }
    }

    suspend fun resetSandbox() {
        context.bankMirrorDataStore.edit { prefs ->
            prefs[Keys.SANDBOX_BALANCE] = SandboxScenarios.INITIAL_MOCK_BALANCE
            prefs[Keys.SANDBOX_SCORE] = 0
            SandboxScenarioId.entries.forEach { id ->
                prefs[Keys.scenarioKey(id)] = ScenarioOutcome.UNPLAYED.name
            }
        }
    }
}
