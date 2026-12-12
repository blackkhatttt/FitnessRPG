package com.fitnessrpg.models

data class FitnessMission(
    val id: String,
    val title: String,
    val description: String,
    val category: String,
    val durationLabel: String,
    val xp: Int,
    val safetyNote: String
)
