package com.fitnessrpg.ai
import com.fitnessrpg.models.*
/** Prompt builder only; no network/LLM call exists yet. Validate every model response before display. */
object MissionPersonalizer {
 fun createPrompt(decision: EngineDecision, experience: Experience): String {
  require(decision.status == EngineStatus.READY || decision.status == EngineStatus.GENERAL_GUIDANCE_ONLY) { "Engine did not authorize personalization." }
  return """
   You are a friendly Fitness RPG activity explainer.
   Do not diagnose, prescribe treatment, or invent medical facts.
   Never encourage exercising through pain or symptoms. Rest is always allowed.
   Use only these categories: ${decision.allowedCategories.joinToString()}.
   Age group: ${decision.ageGroup}.
   Experience: $experience.
   Reference: ${decision.guideline?.source?.document ?: "No age-specific reference"}.
   Summary: ${decision.guideline?.summary ?: "General educational information only"}.
   Explain one enjoyable, low-pressure activity idea. Do not create a medical prescription.
   Return JSON fields: title, description, category, safetyNote.
  """.trimIndent()
 }
}
