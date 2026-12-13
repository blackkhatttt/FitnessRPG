package com.fitnessrpg

data class WorkoutMove(
    val nameEs: String,
    val nameEn: String,
    val instructionEs: String,
    val instructionEn: String,
    val amountEs: String,
    val amountEn: String,
    val restSeconds: Int = 20
) {
    fun name(language: AppLanguage) = if (language == AppLanguage.SPANISH) nameEs else nameEn
    fun instruction(language: AppLanguage) = if (language == AppLanguage.SPANISH) instructionEs else instructionEn
    fun amount(language: AppLanguage) = if (language == AppLanguage.SPANISH) amountEs else amountEn
}

/** Gentle, equipment-free activity ideas. This is not a medical or individualized prescription. */
object WorkoutCatalog {
    private val mobility = listOf(
        WorkoutMove("Marcha suave", "Easy march", "Camina en el mismo sitio a un ritmo cómodo. Puedes sujetarte a una silla.", "Walk in place at a comfortable pace. You may hold a chair.", "45 segundos", "45 seconds"),
        WorkoutMove("Círculos de hombros", "Shoulder circles", "Haz círculos pequeños y lentos con los hombros, sin forzar.", "Make small, slow shoulder circles without forcing the movement.", "8 círculos", "8 circles"),
        WorkoutMove("Sentarse y levantarse", "Chair sit-to-stand", "Desde una silla estable, levántate y vuelve a sentarte con control. Omite si no te resulta cómodo.", "From a stable chair, stand up and sit down with control. Skip if it feels uncomfortable.", "4–6 repeticiones", "4–6 repetitions"),
        WorkoutMove("Empujes en pared", "Wall presses", "Apoya las manos en una pared y acerca suavemente el pecho; vuelve sin bloquear los codos.", "Place your hands on a wall, gently bring your chest closer, then return without locking your elbows.", "4–6 repeticiones", "4–6 repetitions"),
        WorkoutMove("Estiramiento cómodo", "Comfortable stretch", "Mueve brazos y piernas suavemente dentro de un rango cómodo. No rebotes.", "Gently move your arms and legs within a comfortable range. Do not bounce.", "30 segundos", "30 seconds")
    )
    private val rhythm = listOf(
        WorkoutMove("Marcha con música", "March to music", "Pon música y marcha suavemente en el sitio, o mueve los brazos sentado.", "Play music and gently march in place, or move your arms while seated.", "Una canción corta", "One short song"),
        WorkoutMove("Paso lateral", "Side steps", "Da pasos pequeños de lado a lado, con espacio libre alrededor.", "Take small side steps with clear space around you.", "30 segundos", "30 seconds"),
        WorkoutMove("Brazos al ritmo", "Arms to the beat", "Mueve los brazos al ritmo que te resulte agradable.", "Move your arms to a rhythm that feels comfortable.", "30 segundos", "30 seconds"),
        WorkoutMove("Pausa y respiración", "Pause and breathe", "Descansa y respira con normalidad. Puedes terminar aquí.", "Rest and breathe normally. You can finish here.", "30 segundos", "30 seconds")
    )
    private val reset = listOf(
        WorkoutMove("Caminar cómodamente", "Comfortable walk", "Camina por un lugar seguro a tu propio ritmo. También puedes marchar suavemente en casa.", "Walk somewhere safe at your own pace. You can also gently march indoors.", "2–5 minutos, opcional", "2–5 minutes, optional"),
        WorkoutMove("Movilidad de brazos", "Arm mobility", "Sube y baja los brazos solo hasta donde sea cómodo.", "Raise and lower your arms only as far as is comfortable.", "6 repeticiones", "6 repetitions"),
        WorkoutMove("Talones arriba", "Heel raises", "Sujétate a una silla estable y eleva suavemente los talones; omite si no te sientes estable.", "Hold a stable chair and gently lift your heels; skip if you do not feel steady.", "5 repeticiones", "5 repetitions"),
        WorkoutMove("Vuelta a la calma", "Cool down", "Quédate quieto o siéntate un momento. No necesitas completar todos los pasos.", "Stand still or sit for a moment. You do not need to complete every step.", "30 segundos", "30 seconds")
    )

    fun forDay(dayOfYear: Int, preference: String = "variety"): List<WorkoutMove> = when (preference) {
        "dance" -> rhythm
        "walk" -> reset
        else -> when (dayOfYear % 3) {
            0 -> mobility
            1 -> rhythm
            else -> reset
        }
    }

    fun title(dayOfYear: Int, language: AppLanguage, preference: String = "variety"): String = when (preference) {
        "dance" -> if (language == AppLanguage.SPANISH) "Ritmo y diversión" else "Rhythm and fun"
        "walk" -> if (language == AppLanguage.SPANISH) "Paseo y reinicio" else "Walk and reset"
        else -> when (dayOfYear % 3) {
        0 -> if (language == AppLanguage.SPANISH) "Movimiento equilibrado" else "Balanced movement"
        1 -> if (language == AppLanguage.SPANISH) "Ritmo y diversión" else "Rhythm and fun"
        else -> if (language == AppLanguage.SPANISH) "Paseo y reinicio" else "Walk and reset"
        }
    }

    fun description(language: AppLanguage): String =
        if (language == AppLanguage.SPANISH) "Una rutina breve y adaptable. Haz pausas, omite cualquier movimiento y termina cuando quieras."
        else "A short, adaptable routine. Take breaks, skip any movement, and finish whenever you like."
}
