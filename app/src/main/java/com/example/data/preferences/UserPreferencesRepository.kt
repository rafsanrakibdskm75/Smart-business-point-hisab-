package com.example.data.preferences

import android.content.Context
import android.util.Base64
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.model.AccountSettings
import com.example.domain.model.AppLanguage
import com.example.domain.model.AppThemeSkin
import com.example.domain.model.CurrencyOption
import com.example.domain.model.ThemeMode
import com.example.domain.util.DateUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import java.security.MessageDigest
import java.security.SecureRandom

private val Context.hisabDataStore: DataStore<Preferences> by preferencesDataStore(name = "hisab_prefs")

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val BUSINESS_NAME = stringPreferencesKey("business_name")
        val STARTING_BALANCE_MINOR = longPreferencesKey("starting_balance_minor")
        val STARTING_DATE_EPOCH_DAY = longPreferencesKey("starting_date_epoch_day")
        val HAS_STARTING_CONFIGURED = booleanPreferencesKey("has_starting_configured")
        val CURRENCY_CODE = stringPreferencesKey("currency_code")
        val LANGUAGE_CODE = stringPreferencesKey("language_code")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val THEME_SKIN_ID = stringPreferencesKey("theme_skin_id")
        val CUSTOM_TAGS_JSON = stringPreferencesKey("custom_tags_json")
        val PIN_ENABLED = booleanPreferencesKey("pin_enabled")
        val PIN_SALT = stringPreferencesKey("pin_salt")
        val PIN_HASH = stringPreferencesKey("pin_hash")
    }

    val settingsFlow: Flow<AccountSettings> = context.hisabDataStore.data.map { prefs ->
        AccountSettings(
            businessName = prefs[Keys.BUSINESS_NAME] ?: "",
            startingBalanceMinor = prefs[Keys.STARTING_BALANCE_MINOR] ?: 0L,
            startingDateEpochDay = prefs[Keys.STARTING_DATE_EPOCH_DAY] ?: DateUtils.todayEpochDay(),
            currency = CurrencyOption.fromCode(prefs[Keys.CURRENCY_CODE]),
            language = AppLanguage.fromCode(prefs[Keys.LANGUAGE_CODE]),
            themeMode = runCatching {
                ThemeMode.valueOf(prefs[Keys.THEME_MODE] ?: ThemeMode.SYSTEM.name)
            }.getOrDefault(ThemeMode.SYSTEM),
            themeSkin = AppThemeSkin.fromId(prefs[Keys.THEME_SKIN_ID]),
            customTags = decodeTagsJson(prefs[Keys.CUSTOM_TAGS_JSON]),
            pinEnabled = prefs[Keys.PIN_ENABLED] ?: false,
            hasStartingBalanceConfigured = prefs[Keys.HAS_STARTING_CONFIGURED] ?: false
        )
    }

    suspend fun getSettingsOnce(): AccountSettings = settingsFlow.first()

    suspend fun updateBusinessName(name: String) {
        context.hisabDataStore.edit { prefs ->
            prefs[Keys.BUSINESS_NAME] = name.trim()
        }
    }

    suspend fun updateStartingBalance(balanceMinor: Long, startingDateEpochDay: Long) {
        context.hisabDataStore.edit { prefs ->
            prefs[Keys.STARTING_BALANCE_MINOR] = balanceMinor
            prefs[Keys.STARTING_DATE_EPOCH_DAY] = startingDateEpochDay
            prefs[Keys.HAS_STARTING_CONFIGURED] = true
        }
    }

    suspend fun updateCurrency(currency: CurrencyOption) {
        context.hisabDataStore.edit { prefs ->
            prefs[Keys.CURRENCY_CODE] = currency.code
        }
    }

    suspend fun updateLanguage(language: AppLanguage) {
        context.hisabDataStore.edit { prefs ->
            prefs[Keys.LANGUAGE_CODE] = language.code
        }
    }

    suspend fun updateThemeMode(themeMode: ThemeMode) {
        context.hisabDataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = themeMode.name
        }
    }

    suspend fun updateThemeSkin(skin: AppThemeSkin) {
        context.hisabDataStore.edit { prefs ->
            prefs[Keys.THEME_SKIN_ID] = skin.id
        }
    }

    suspend fun addCustomTag(tag: String) {
        val clean = tag.trim().removePrefix("#").trim()
        if (clean.isEmpty()) return
        context.hisabDataStore.edit { prefs ->
            val current = decodeTagsJson(prefs[Keys.CUSTOM_TAGS_JSON]).toMutableList()
            if (current.none { it.equals(clean, ignoreCase = true) }) {
                current.add(clean)
                prefs[Keys.CUSTOM_TAGS_JSON] = encodeTagsJson(current)
            }
        }
    }

    suspend fun setCustomTags(tags: List<String>) {
        context.hisabDataStore.edit { prefs ->
            prefs[Keys.CUSTOM_TAGS_JSON] = encodeTagsJson(tags)
        }
    }

    suspend fun setPin(pin: String) {
        val salt = PinSecurity.generateSalt()
        val hash = PinSecurity.hashPin(pin, salt)
        context.hisabDataStore.edit { prefs ->
            prefs[Keys.PIN_SALT] = salt
            prefs[Keys.PIN_HASH] = hash
            prefs[Keys.PIN_ENABLED] = true
        }
    }

    suspend fun disablePin() {
        context.hisabDataStore.edit { prefs ->
            prefs[Keys.PIN_ENABLED] = false
            prefs.remove(Keys.PIN_SALT)
            prefs.remove(Keys.PIN_HASH)
        }
    }

    suspend fun verifyPin(pin: String): Boolean {
        val prefs = context.hisabDataStore.data.first()
        val enabled = prefs[Keys.PIN_ENABLED] ?: false
        if (!enabled) return true
        val salt = prefs[Keys.PIN_SALT] ?: return false
        val expectedHash = prefs[Keys.PIN_HASH] ?: return false
        return PinSecurity.hashPin(pin, salt) == expectedHash
    }

    suspend fun resetAccountingSettings() {
        context.hisabDataStore.edit { prefs ->
            prefs[Keys.STARTING_BALANCE_MINOR] = 0L
            prefs[Keys.STARTING_DATE_EPOCH_DAY] = DateUtils.todayEpochDay()
            prefs[Keys.HAS_STARTING_CONFIGURED] = false
            prefs.remove(Keys.CUSTOM_TAGS_JSON)
            prefs.remove(Keys.BUSINESS_NAME)
        }
    }

    private fun encodeTagsJson(tags: List<String>): String =
        JSONArray().apply { tags.forEach { put(it) } }.toString()

    private fun decodeTagsJson(raw: String?): List<String> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val v = arr.optString(i).trim()
                    if (v.isNotEmpty()) add(v)
                }
            }
        }.getOrDefault(emptyList())
    }
}

object PinSecurity {
    fun generateSalt(): String {
        val bytes = ByteArray(16)
        SecureRandom().nextBytes(bytes)
        return Base64.encodeToString(bytes, Base64.NO_WRAP)
    }

    fun hashPin(pin: String, salt: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val input = "$salt:$pin".toByteArray(Charsets.UTF_8)
        val hashed = digest.digest(input)
        return Base64.encodeToString(hashed, Base64.NO_WRAP)
    }
}
