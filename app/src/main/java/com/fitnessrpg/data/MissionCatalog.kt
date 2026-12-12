package com.fitnessrpg.data

import com.fitnessrpg.models.AgeGroup
import com.fitnessrpg.models.FitnessMission

/**
 * Small reviewed catalogue of low-pressure movement ideas.
 * These are game activities, not medical prescriptions or a complete training plan.
 */
object MissionCatalog {
    private val ageAppropriate = listOf(
        FitnessMission(
            id = "easy_walk",
            title = "Exploración tranquila",
            description = "Si te apetece, da un paseo cómodo por un lugar seguro. Puedes parar cuando quieras.",
            category = "WALKING",
            durationLabel = "A tu ritmo",
            xp = 20,
            safetyNote = "Elige una ruta segura y cómoda; no necesitas alcanzar una distancia."
        ),
        FitnessMission(
            id = "free_dance",
            title = "Ritmo libre",
            description = "Pon una canción que te guste y muévete como te resulte agradable.",
            category = "DANCE",
            durationLabel = "Una canción",
            xp = 20,
            safetyNote = "Mantén espacio libre alrededor y adapta los movimientos a tu comodidad."
        ),
        FitnessMission(
            id = "mobility_break",
            title = "Reinicio suave",
            description = "Haz una pausa para cambiar de postura y mover suavemente hombros, brazos y piernas, sin forzar.",
            category = "GENTLE_MOBILITY",
            durationLabel = "Pausa breve",
            xp = 15,
            safetyNote = "No rebotes ni fuerces el rango de movimiento. Detente si algo molesta."
        ),
        FitnessMission(
            id = "play_break",
            title = "Modo juego",
            description = "Elige un juego activo y agradable, adaptado al espacio y a tus posibilidades.",
            category = "PLAY",
            durationLabel = "Cuando quieras",
            xp = 20,
            safetyNote = "Prioriza un espacio despejado y seguro; descansar también cuenta."
        )
    )

    private val generalOnly = listOf(
        FitnessMission(
            id = "comfort_movement",
            title = "Movimiento a tu manera",
            description = "Explora una forma cotidiana y cómoda de moverte. No hay objetivo de tiempo ni intensidad.",
            category = "GENERAL_MOVEMENT_INFORMATION",
            durationLabel = "Sin límite",
            xp = 10,
            safetyNote = "Esta sugerencia no es un plan específico por edad. Puedes omitirla o descansar."
        )
    )

    fun missionsFor(group: AgeGroup): List<FitnessMission> = when (group) {
        AgeGroup.CHILD_OR_TEEN, AgeGroup.ADULT, AgeGroup.OLDER_ADULT -> ageAppropriate
        AgeGroup.UNKNOWN -> generalOnly
        AgeGroup.UNDER_FIVE -> emptyList()
    }
}
