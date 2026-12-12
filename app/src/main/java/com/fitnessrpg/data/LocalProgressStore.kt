package com.fitnessrpg.data

import android.content.Context

/**
 * Local-only progress storage. No profile or health information is uploaded.
 * SharedPreferences keeps this first version dependency-light.
 */
class LocalProgressStore(context: Context) {
    private val preferences = context.getSharedPreferences("fitness_rpg_local", Context.MODE_PRIVATE)

    fun loadXp(): Int = preferences.getInt(KEY_XP, 0).coerceAtLeast(0)

    fun loadCompletedMissionIds(): Set<String> =
        preferences.getStringSet(KEY_COMPLETED, emptySet())?.toSet() ?: emptySet()

    fun saveProgress(xp: Int, completedIds: Set<String>) {
        preferences.edit()
            .putInt(KEY_XP, xp.coerceAtLeast(0))
            .putStringSet(KEY_COMPLETED, completedIds.toSet())
            .apply()
    }

    fun loadAgeText(): String = preferences.getString(KEY_AGE, "").orEmpty()

    fun loadLanguage(): String = preferences.getString(KEY_LANGUAGE, "es").orEmpty()

    fun saveLanguage(value: String) {
        preferences.edit().putString(KEY_LANGUAGE, value).apply()
    }

    fun saveAgeText(value: String) {
        preferences.edit().putString(KEY_AGE, value).apply()
    }

    private companion object {
        const val KEY_XP = "xp"
        const val KEY_COMPLETED = "completed_missions"
        const val KEY_AGE = "age_text"
        const val KEY_LANGUAGE = "language"
    }
}
