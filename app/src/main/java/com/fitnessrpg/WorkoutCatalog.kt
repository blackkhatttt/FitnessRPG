package com.fitnessrpg

data class WorkoutMove(
    val nameEs: String, val nameEn: String,
    val instructionEs: String, val instructionEn: String,
    val amountEs: String, val amountEn: String,
    val equipmentEs: String = "Ninguno", val equipmentEn: String = "None",
    val videoUrl: String = ""
) {
    fun name(language: AppLanguage) = if (language == AppLanguage.SPANISH) nameEs else nameEn
    fun instruction(language: AppLanguage) = if (language == AppLanguage.SPANISH) instructionEs else instructionEn
    fun amount(language: AppLanguage) = if (language == AppLanguage.SPANISH) amountEs else amountEn
    fun equipment(language: AppLanguage) = if (language == AppLanguage.SPANISH) equipmentEs else equipmentEn
}

/** General movement guidance, not a medical or individualized exercise prescription. */
object WorkoutCatalog {
    private val bodyweight = listOf(
        WorkoutMove("Elevación alternada de rodillas", "Alternating knee lifts", "De pie, eleva una rodilla a la vez a una altura cómoda. Mantén el equilibrio y hazlo despacio.", "Standing, lift one knee at a time to a comfortable height. Keep your balance and move slowly.", "6 por lado", "6 per side"),
        WorkoutMove("Empujes en pared", "Wall push-ups", "Coloca las manos en la pared a la altura del pecho. Flexiona los codos acercando el cuerpo y empuja para volver. Mantén el cuerpo alineado.", "Place hands on a wall at chest height. Bend elbows to bring your body closer, then push back. Keep your body aligned.", "6 repeticiones", "6 repetitions", videoUrl = "https://www.youtube.com/watch?v=NkHMLUmckUI&t=320s"),
        WorkoutMove("Puente de glúteos", "Glute bridge", "Túmbate boca arriba en una superficie cómoda, rodillas flexionadas. Eleva suavemente la cadera sin arquear la espalda y baja despacio.", "Lie on your back on a comfortable surface, knees bent. Gently lift hips without arching your back, then lower slowly.", "6 repeticiones", "6 repetitions", "Tapete opcional", "Mat optional", "https://www.youtube.com/watch?v=NkHMLUmckUI&t=274s"),
        WorkoutMove("Elevación de talones", "Calf raises", "De pie detrás de una silla estable, sujétate y eleva los talones lentamente. Baja con control.", "Stand behind a stable chair, hold it for support, and slowly raise your heels. Lower with control.", "8 repeticiones", "8 repetitions", "Silla estable", "Stable chair", "https://www.youtube.com/watch?v=NkHMLUmckUI&t=42s")
    )
    private val bandMove = WorkoutMove("Remo con banda", "Resistance-band row", "Usa únicamente un anclaje diseñado para bandas. Tira llevando los codos atrás, sin encoger los hombros. Si no hay anclaje seguro, omite el ejercicio.", "Use only an anchor designed for resistance bands. Pull elbows back without shrugging. Skip if there is no safe anchor.", "6 repeticiones suaves", "6 gentle repetitions", "Banda y anclaje seguro", "Band and secure anchor")
    private val dumbbellMove = WorkoutMove("Remo apoyado con mancuerna ligera", "Supported light dumbbell row", "Apoya una mano en un banco estable y mantén la espalda cómoda. Lleva la mancuerna ligera hacia la cadera sin girar el tronco. Pide que revisen tu técnica.", "Support one hand on a stable bench and keep your back comfortable. Bring a light dumbbell toward your hip without twisting. Ask someone to check your form.", "6 por lado, con supervisión", "6 per side, supervised", "Mancuerna ligera y banco", "Light dumbbell and bench")
    private val machineMove = WorkoutMove("Remo sentado en máquina", "Seated machine row", "Pide a un instructor que ajuste el asiento. Usa la resistencia mínima cómoda y tira sin balancearte. No fuerces el recorrido.", "Ask an instructor to adjust the seat. Use the lowest comfortable resistance and pull without rocking. Do not force the range.", "6–8 repeticiones fáciles, supervisadas", "6–8 easy supervised repetitions", "Máquina ajustada por instructor", "Machine adjusted by instructor")

    fun forDay(dayOfYear: Int, preference: String = "variety", location: String = "home", equipment: Set<String> = emptySet()): List<WorkoutMove> {
        if (preference == "walk") return listOf(
            WorkoutMove("Caminata cómoda", "Comfortable walk", "Camina por una ruta segura a un ritmo que permita conversar. Puedes parar cuando quieras.", "Walk on a safe route at a conversational pace. Stop whenever you like.", "5–10 minutos opcionales", "5–10 optional minutes"),
            WorkoutMove("Movilidad de hombros", "Shoulder mobility", "Haz círculos pequeños y lentos, sin forzar.", "Make small, slow circles without forcing.", "6 círculos", "6 circles")
        )
        if (preference == "dance") return listOf(
            WorkoutMove("Baile libre", "Free dance", "Elige música y muévete como te resulte agradable. También puedes hacerlo sentado.", "Choose music and move in a way that feels comfortable. You can also do it seated.", "Una canción corta", "One short song"),
            WorkoutMove("Pasos laterales", "Side steps", "Da pasos pequeños de lado a lado, con espacio libre alrededor.", "Take small side steps with clear space around you.", "30 segundos opcionales", "30 optional seconds")
        )
        val result = mutableListOf<WorkoutMove>()
        if (location == "gym" && "machines" in equipment) result += machineMove
        if ("bands" in equipment) result += bandMove
        if ("dumbbells" in equipment) result += dumbbellMove
        result += bodyweight.take(if (result.isEmpty()) 3 else 2)
        if (location == "home" && "chair" in equipment && result.size < 4) result += bodyweight.last()
        return result.take(4)
    }

    fun warmup(language: AppLanguage) = if (language == AppLanguage.SPANISH)
        "CALENTAMIENTO · 3–5 min: camina suavemente, mueve hombros y brazos y haz pasos laterales pequeños. Empieza fácil; no debe doler."
    else "WARM-UP · 3–5 min: walk gently, move shoulders and arms, and take small side steps. Start easy; nothing should hurt."

    fun cooldown(language: AppLanguage) = if (language == AppLanguage.SPANISH)
        "VUELTA A LA CALMA · 2–3 min: camina despacio, respira con normalidad y mueve suavemente las zonas trabajadas. No fuerces estiramientos."
    else "COOL-DOWN · 2–3 min: walk slowly, breathe normally, and gently move the areas you used. Do not force stretches."

    fun title(dayOfYear: Int, language: AppLanguage, preference: String = "variety"): String = when (preference) {
        "dance" -> if (language == AppLanguage.SPANISH) "Ritmo y diversión" else "Rhythm and fun"
        "walk" -> if (language == AppLanguage.SPANISH) "Paseo y reinicio" else "Walk and reset"
        else -> if (language == AppLanguage.SPANISH) "Fuerza básica y movilidad" else "Basic strength and mobility"
    }
    fun description(language: AppLanguage, location: String = "home") = if (language == AppLanguage.SPANISH)
        "Plan general adaptable para " + (if (location == "gym") "gimnasio" else "casa") + ". Usa solo equipo disponible; no entrenes al límite."
    else "Adaptable general plan for " + (if (location == "gym") "the gym" else "home") + ". Use available equipment; do not train to your limit."
}
