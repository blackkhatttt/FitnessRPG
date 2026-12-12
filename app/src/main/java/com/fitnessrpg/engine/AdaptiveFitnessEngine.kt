package com.fitnessrpg.engine
import com.fitnessrpg.data.MedicalGuidelines
import com.fitnessrpg.models.*
object AdaptiveFitnessEngine {
 fun classifyAge(age: Int?): AgeGroup {
  if (age == null || age !in 0..120) return AgeGroup.UNKNOWN
  return when (age) { in 0..4 -> AgeGroup.UNDER_FIVE; in 5..17 -> AgeGroup.CHILD_OR_TEEN; in 18..64 -> AgeGroup.ADULT; else -> AgeGroup.OLDER_ADULT }
 }
 fun evaluate(profile: FitnessProfile): EngineDecision {
  val group = classifyAge(profile.ageYears)
  if (profile.hasConcerningSymptoms || profile.hasMedicalRestrictions) return EngineDecision(
   EngineStatus.PROFESSIONAL_REVIEW_REQUIRED,group,null,emptyList(),
   "No personalized workout will be generated. Stop activity if symptoms occur and tell a trusted adult; seek advice from a qualified health professional.")
  if (group == AgeGroup.UNDER_FIVE) return EngineDecision(EngineStatus.NOT_SUPPORTED,group,null,emptyList(),"This app does not generate exercise plans for children under five.")
  if (group == AgeGroup.UNKNOWN) return EngineDecision(EngineStatus.GENERAL_GUIDANCE_ONLY,group,null,listOf("GENERAL_MOVEMENT_INFORMATION"),"Age was not provided. The app can show general educational information, but cannot select an age-specific plan.")
  return EngineDecision(EngineStatus.READY,group,MedicalGuidelines.find(group),
   listOf("WALKING","DANCE","PLAY","GENTLE_MOBILITY","AGE_APPROPRIATE_MOVEMENT"),
   "A public-health reference is available for this age group. It is not an individualized medical prescription.")
 }
}
