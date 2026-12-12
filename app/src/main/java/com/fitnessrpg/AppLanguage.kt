package com.fitnessrpg

enum class AppLanguage(val code: String) {
    SPANISH("es"), ENGLISH("en");

    companion object {
        fun fromCode(code: String): AppLanguage =
            if (code == "en") ENGLISH else SPANISH
    }
}

private val translations = mapOf(
    "en" to mapOf(
        "tagline" to "Your adventure starts here",
        "home" to "Home", "missions" to "Missions", "profile" to "Profile", "sources" to "Sources",
        "mission_center" to "MISSION HUB", "build_habits" to "Build habits at your own pace.",
        "explore" to "Explore enjoyable activities. Rest is part of progress too.",
        "level" to "LEVEL", "xp" to "XP", "missions_count" to "MISSIONS",
        "next_level" to "XP to next level", "engine_status" to "AFE ENGINE STATUS",
        "open_missions" to "Open Missions to explore available activities. XP does not measure your health or fitness.",
        "mission_board" to "MISSION BOARD", "no_missions" to "No missions are available for this profile.",
        "completed" to "COMPLETED", "mark_completed" to "MARK AS COMPLETED",
        "safety" to "Safety: ", "your_profile" to "YOUR PROFILE", "age_optional" to "Age (optional)",
        "leave_blank" to "You can leave this blank", "experience" to "Experience",
        "beginner" to "Beginner", "experienced" to "Experienced",
        "precautions" to "PRECAUTIONS · NOT SAVED", "restriction" to "I have a relevant limitation or medical advice",
        "symptoms" to "I feel unwell or have concerning symptoms right now",
        "privacy_note" to "Do not share diagnoses or details. If you select a precaution, the engine pauses personalized missions.",
        "evidence_library" to "EVIDENCE LIBRARY",
        "evidence_note" to "These are public-health references, not individual medical prescriptions.",
        "review_sources" to "Sources should be reviewed before each release.",
        "available_reference" to "REFERENCE AVAILABLE", "general_mode" to "GENERAL MODE",
        "safety_pause" to "SAFETY PAUSE", "out_of_scope" to "OUTSIDE THIS APP'S SCOPE",
        "source" to "Source: ", "published" to "Published: ",
        "educational_notice" to "Educational information, not medical care. Do not exercise if you feel unwell; stop and ask a trusted adult or healthcare professional for help if needed.",
        "language" to "LANGUAGE", "spanish" to "Español", "english" to "English",
        "language_hint" to "Choose the language used throughout the app.",
        "walk_title" to "Easy exploration",
        "walk_desc" to "If you feel like it, take a comfortable walk somewhere safe. You can stop whenever you want.",
        "walk_duration" to "At your own pace",
        "walk_safety" to "Choose a safe, comfortable route; you do not need to reach a distance.",
        "dance_title" to "Free rhythm",
        "dance_desc" to "Play a song you like and move in a way that feels enjoyable.",
        "dance_duration" to "One song",
        "dance_safety" to "Keep some clear space around you and adapt movements to your comfort.",
        "mobility_title" to "Gentle reset",
        "mobility_desc" to "Take a break to change posture and gently move your shoulders, arms and legs, without forcing anything.",
        "mobility_duration" to "Short break",
        "mobility_safety" to "Do not bounce or force your range of motion. Stop if anything feels uncomfortable.",
        "play_title" to "Play mode",
        "play_desc" to "Choose an active, enjoyable game that suits your space and abilities.",
        "play_duration" to "Whenever you like",
        "play_safety" to "Choose a clear, safe space; resting counts too.",
        "comfort_title" to "Move your way",
        "comfort_desc" to "Explore a comfortable everyday way to move. There is no time or intensity goal.",
        "comfort_duration" to "No limit",
        "comfort_safety" to "This is not an age-specific plan. You can skip it or rest.",
        "reppy_hello" to "Hi! I'm Reppy.",
        "reppy_small_set" to "A little set, then we keep going!",
        "reppy_rest" to "Nice work! Rest time matters too.",
        "reppy_done" to "Mission complete! Well done!",
        "reppy_next" to "What's our next adventure?",
        "reppy_success" to "You did it!",
        "reppy_set" to "A little set!",
        "reppy_working" to "Reppy is doing a few reps.",
        "reppy_companion" to "Your adventure companion · Level ",
        "category_walk" to "Walking", "category_dance" to "Dance", "category_mobility" to "Gentle mobility", "category_play" to "Play", "category_general" to "General movement"
    ),
    "es" to mapOf(
        "tagline" to "Tu aventura empieza aquí",
        "home" to "Inicio", "missions" to "Misiones", "profile" to "Perfil", "sources" to "Fuentes",
        "mission_center" to "CENTRO DE MISIONES", "build_habits" to "Construye hábitos a tu ritmo.",
        "explore" to "Explora actividades agradables. Descansar también forma parte del progreso.",
        "level" to "NIVEL", "xp" to "XP", "missions_count" to "MISIONES",
        "next_level" to "XP para el siguiente nivel", "engine_status" to "ESTADO DEL MOTOR AFE",
        "open_missions" to "Abre Misiones para explorar actividades disponibles. La XP no mide tu salud ni tu condición física.",
        "mission_board" to "TABLERO DE MISIONES", "no_missions" to "No hay misiones disponibles para este perfil.",
        "completed" to "COMPLETADA", "mark_completed" to "MARCAR COMO COMPLETADA",
        "safety" to "Seguridad: ", "your_profile" to "TU PERFIL", "age_optional" to "Edad (opcional)",
        "leave_blank" to "Puedes dejarlo vacío", "experience" to "Experiencia",
        "beginner" to "Principiante", "experienced" to "Con experiencia",
        "precautions" to "PRECAUCIONES · NO SE GUARDAN", "restriction" to "Tengo una limitación o indicación médica relevante",
        "symptoms" to "Ahora mismo me siento mal o tengo síntomas preocupantes",
        "privacy_note" to "No compartas diagnósticos ni detalles. Si marcas una precaución, el motor pausa las misiones personalizadas.",
        "evidence_library" to "BIBLIOTECA DE EVIDENCIA",
        "evidence_note" to "Son referencias de salud pública, no recetas médicas individuales.",
        "review_sources" to "Las fuentes deben revisarse antes de cada publicación.",
        "available_reference" to "REFERENCIA DISPONIBLE", "general_mode" to "MODO GENERAL",
        "safety_pause" to "PAUSA DE SEGURIDAD", "out_of_scope" to "FUERA DEL ALCANCE DE ESTA APP",
        "source" to "Fuente: ", "published" to "Publicación: ",
        "educational_notice" to "Información educativa, no atención médica. No hagas ejercicio si te encuentras mal; detente y pide ayuda a un adulto de confianza o a un profesional sanitario si lo necesitas.",
        "language" to "IDIOMA", "spanish" to "Español", "english" to "English",
        "language_hint" to "Elige el idioma que se usará en toda la app.",
        "walk_title" to "Exploración tranquila",
        "walk_desc" to "Si te apetece, da un paseo cómodo por un lugar seguro. Puedes parar cuando quieras.",
        "walk_duration" to "A tu ritmo",
        "walk_safety" to "Elige una ruta segura y cómoda; no necesitas alcanzar una distancia.",
        "dance_title" to "Ritmo libre",
        "dance_desc" to "Pon una canción que te guste y muévete como te resulte agradable.",
        "dance_duration" to "Una canción",
        "dance_safety" to "Mantén espacio libre alrededor y adapta los movimientos a tu comodidad.",
        "mobility_title" to "Reinicio suave",
        "mobility_desc" to "Haz una pausa para cambiar de postura y mover suavemente hombros, brazos y piernas, sin forzar.",
        "mobility_duration" to "Pausa breve",
        "mobility_safety" to "No rebotes ni fuerces el rango de movimiento. Detente si algo molesta.",
        "play_title" to "Modo juego",
        "play_desc" to "Elige un juego activo y agradable, adaptado al espacio y a tus posibilidades.",
        "play_duration" to "Cuando quieras",
        "play_safety" to "Prioriza un espacio despejado y seguro; descansar también cuenta.",
        "comfort_title" to "Movimiento a tu manera",
        "comfort_desc" to "Explora una forma cotidiana y cómoda de moverte. No hay objetivo de tiempo ni intensidad.",
        "comfort_duration" to "Sin límite",
        "comfort_safety" to "Esta sugerencia no es un plan específico por edad. Puedes omitirla o descansar.",
        "reppy_hello" to "¡Hola! Soy Reppy.",
        "reppy_small_set" to "¡Una pequeña serie y seguimos!",
        "reppy_rest" to "¡Buen trabajo! También toca descansar.",
        "reppy_done" to "¡Misión completada! ¡Bien hecho!",
        "reppy_next" to "¿Qué aventura sigue?",
        "reppy_success" to "¡Lo lograste!",
        "reppy_set" to "¡Una serie pequeña!",
        "reppy_working" to "Reppy está haciendo sus repeticiones.",
        "reppy_companion" to "Tu compañero de aventura · Nivel ",
        "category_walk" to "Paseo", "category_dance" to "Baile", "category_mobility" to "Movilidad suave", "category_play" to "Juego activo", "category_general" to "Movimiento general"
    )
)

fun tr(language: AppLanguage, key: String): String =
    translations[language.code]?.get(key) ?: translations["es"]?.get(key) ?: key

data class MissionTranslation(val title: String, val description: String, val duration: String, val safety: String)

fun missionTranslation(id: String, language: AppLanguage): MissionTranslation {
    val prefix = when (id) {
        "easy_walk" -> "walk"
        "free_dance" -> "dance"
        "mobility_break" -> "mobility"
        "play_break" -> "play"
        else -> "comfort"
    }
    return MissionTranslation(
        tr(language, "${prefix}_title"),
        tr(language, "${prefix}_desc"),
        tr(language, "${prefix}_duration"),
        tr(language, "${prefix}_safety")
    )
}

fun missionCategory(id: String, language: AppLanguage): String {
    val key = when (id) {
        "easy_walk" -> "category_walk"
        "free_dance" -> "category_dance"
        "mobility_break" -> "category_mobility"
        "play_break" -> "category_play"
        else -> "category_general"
    }
    return tr(language, key)
}
