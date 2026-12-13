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

    fun loadSetupCompleted(): Boolean = preferences.getBoolean(KEY_SETUP_COMPLETED, false)
    fun saveSetupCompleted(value: Boolean) { preferences.edit().putBoolean(KEY_SETUP_COMPLETED, value).apply() }
    fun loadExperience(): String = preferences.getString(KEY_EXPERIENCE, "BEGINNER").orEmpty()
    fun saveExperience(value: String) { preferences.edit().putString(KEY_EXPERIENCE, value).apply() }
    fun loadWorkoutPreference(): String = preferences.getString(KEY_WORKOUT_PREFERENCE, "variety").orEmpty()
    fun saveWorkoutPreference(value: String) { preferences.edit().putString(KEY_WORKOUT_PREFERENCE, value).apply() }
    fun loadWorkoutLocation(): String = preferences.getString(KEY_WORKOUT_LOCATION, "home").orEmpty()
    fun saveWorkoutLocation(value: String) { preferences.edit().putString(KEY_WORKOUT_LOCATION, value).apply() }
    fun loadWorkoutEquipment(): Set<String> = preferences.getStringSet(KEY_WORKOUT_EQUIPMENT, emptySet())?.toSet() ?: emptySet()
    fun saveWorkoutEquipment(value: Set<String>) { preferences.edit().putStringSet(KEY_WORKOUT_EQUIPMENT, value.toSet()).apply() }
    fun loadWorkoutDays(): Set<Int> =
        preferences.getStringSet(KEY_WORKOUT_DAYS, emptySet())?.mapNotNull { it.toIntOrNull() }?.filter { it in 1..7 }?.toSet() ?: emptySet()
    fun saveWorkoutDays(value: Set<Int>) {
        preferences.edit().putStringSet(KEY_WORKOUT_DAYS, value.filter { it in 1..7 }.map { it.toString() }.toSet()).apply()
    }

    fun loadStreak(): Int = preferences.getInt(KEY_STREAK, 0).coerceAtLeast(0)
    fun loadCurrentStreak(today: String, yesterday: String): Int =
        if (loadLastWorkoutDate() == today || loadLastWorkoutDate() == yesterday) loadStreak() else 0
    fun loadLastWorkoutDate(): String = preferences.getString(KEY_LAST_WORKOUT, "").orEmpty()
    fun loadWorkoutCompletedToday(today: String): Boolean = loadLastWorkoutDate() == today

    fun completeWorkout(today: String, yesterday: String): Int {
        val last = loadLastWorkoutDate()
        val current = when {
            last == today -> loadStreak()
            last == yesterday -> loadStreak() + 1
            else -> 1
        }
        preferences.edit()
            .putInt(KEY_STREAK, current)
            .putString(KEY_LAST_WORKOUT, today)
            .apply()
        return current
    }

    private companion object {
        const val KEY_XP = "xp"
        const val KEY_COMPLETED = "completed_missions"
        const val KEY_AGE = "age_text"
        const val KEY_LANGUAGE = "language"
        const val KEY_SETUP_COMPLETED = "setup_completed"
        const val KEY_EXPERIENCE = "experience"
        const val KEY_WORKOUT_PREFERENCE = "workout_preference"
        const val KEY_WORKOUT_LOCATION = "workout_location"
        const val KEY_WORKOUT_EQUIPMENT = "workout_equipment"
        const val KEY_WORKOUT_DAYS = "workout_days"
        const val KEY_STREAK = "workout_streak"
        const val KEY_LAST_WORKOUT = "last_workout_date"
    }
}
