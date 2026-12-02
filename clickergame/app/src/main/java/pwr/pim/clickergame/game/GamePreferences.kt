package pwr.pim.clickergame.game

import android.content.Context
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore by preferencesDataStore(name = "game_preferences")

class GamePreferences(private val context: Context) {
    object Keys {
        val SCORE = doublePreferencesKey("score")
        val COINS = intPreferencesKey("coins")
        val UPGRADE_LEVELS = stringPreferencesKey("upgrade_levels")
        val UNLOCKED_CLOTHES = stringPreferencesKey("unlocked_clothes")
        val CHARACTER_SPRITES = stringPreferencesKey("character_sprites")
    }

    val scoreFlow: Flow<Double> = context.dataStore.data.map {prefs -> prefs[Keys.SCORE] ?: 0.0}

    val coinsFlow: Flow<Int> = context.dataStore.data.map {prefs -> prefs[Keys.COINS] ?: 0}

    val upgradeLevelsFlow: Flow<Map<String, Int>> = context.dataStore.data.map { prefs ->
        val raw = prefs[Keys.UPGRADE_LEVELS] ?: ""
        parseMap(raw)
    }

    val unlockedClothesFlow: Flow<List<String>> = context.dataStore.data.map { prefs ->
        val raw = prefs[Keys.UNLOCKED_CLOTHES] ?: "hair1,hoodie1,pants1,shoes1,glasses1,eyes1"
        raw.split(",").filter { it.isNotBlank() }
    }

    val characterSpritesFlow: Flow<Map<String, Int?>> = context.dataStore.data.map { prefs ->
        val raw = prefs[Keys.CHARACTER_SPRITES] ?: ""
        parseNullableIntMap(raw)
    }

    suspend fun saveScore(score: Double) {context.dataStore.edit {prefs -> prefs[Keys.SCORE] = score}}
    suspend fun saveCoins(coins: Int) {context.dataStore.edit {prefs -> prefs[Keys.COINS] = coins}}

    suspend fun saveUpgradeLevels(levels: Map<String, Int>) {
        val raw = levels.entries.joinToString(";") { "${it.key}:${it.value}" }
        context.dataStore.edit {prefs -> prefs[Keys.UPGRADE_LEVELS] = raw}
    }

    suspend fun saveUnlockedClothes(unlocked: List<String>) {
        val raw = unlocked.joinToString(",")
        context.dataStore.edit {prefs -> prefs[Keys.UNLOCKED_CLOTHES] = raw}
    }

    suspend fun saveCharacterSprites(sprites: Map<String, Int?>) {
        val raw = sprites.entries.joinToString(";") { "${it.key}:${it.value ?: -1}" }
        context.dataStore.edit {prefs -> prefs[Keys.CHARACTER_SPRITES] = raw}
    }

    private fun parseMap(raw: String): Map<String, Int> {
        if (raw.isBlank()) return emptyMap()
        return raw.split(";").mapNotNull { entry ->
            val parts = entry.split(":")
            if (parts.size == 2) {
                parts[0] to (parts[1].toIntOrNull() ?: 0)
            } else null
        }.toMap()
    }

    private fun parseNullableIntMap(raw: String): Map<String, Int?> {
        if (raw.isBlank()) return emptyMap()
        return raw.split(";").mapNotNull { entry ->
            val parts = entry.split(":")
            if (parts.size == 2) {
                val value = parts[1].toIntOrNull()
                // buh???? what is this syntax even
                parts[0] to if (value == null || value == -1) null else value
            } else null
        }.toMap()
    }
}
