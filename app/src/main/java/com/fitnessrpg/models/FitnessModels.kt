package com.fitnessrpg.models
enum class AgeGroup { UNDER_FIVE, CHILD_OR_TEEN, ADULT, OLDER_ADULT, UNKNOWN }
enum class Experience { BEGINNER, INTERMEDIATE, EXPERIENCED, UNKNOWN }
enum class EngineStatus { READY, GENERAL_GUIDANCE_ONLY, PROFESSIONAL_REVIEW_REQUIRED, NOT_SUPPORTED }
data class FitnessProfile(
 val ageYears: Int? = null,
 val experience: Experience = Experience.UNKNOWN,
 val availableMinutes: Int? = null,
 val hasMedicalRestrictions: Boolean = false,
 val hasConcerningSymptoms: Boolean = false
)
data class MedicalSource(val institution: String, val document: String, val url: String, val publicationYear: Int)
data class FitnessGuideline(val ageGroup: AgeGroup, val summary: String, val source: MedicalSource, val notes: String)
data class EngineDecision(
 val status: EngineStatus,
 val ageGroup: AgeGroup,
 val guideline: FitnessGuideline?,
 val allowedCategories: List<String>,
 val explanation: String
)
