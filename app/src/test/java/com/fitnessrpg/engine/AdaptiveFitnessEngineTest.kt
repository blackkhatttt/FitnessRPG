package com.fitnessrpg.engine

import com.fitnessrpg.models.*
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AdaptiveFitnessEngineTest {
    @Test fun classifiesAgeGroups() {
        assertEquals(AgeGroup.CHILD_OR_TEEN, AdaptiveFitnessEngine.classifyAge(13))
        assertEquals(AgeGroup.ADULT, AdaptiveFitnessEngine.classifyAge(30))
        assertEquals(AgeGroup.OLDER_ADULT, AdaptiveFitnessEngine.classifyAge(70))
        assertEquals(AgeGroup.UNKNOWN, AdaptiveFitnessEngine.classifyAge(null))
    }

    @Test fun missingAgeDoesNotInferAnAgeGroup() {
        val result = AdaptiveFitnessEngine.evaluate(FitnessProfile())
        assertEquals(EngineStatus.GENERAL_GUIDANCE_ONLY, result.status)
        assertEquals(AgeGroup.UNKNOWN, result.ageGroup)
        assertEquals(null, result.guideline)
    }

    @Test fun restrictionsBlockPersonalizedActivities() {
        val result = AdaptiveFitnessEngine.evaluate(
            FitnessProfile(ageYears = 25, hasMedicalRestrictions = true)
        )
        assertEquals(EngineStatus.PROFESSIONAL_REVIEW_REQUIRED, result.status)
        assertTrue(result.allowedCategories.isEmpty())
    }

    @Test fun concerningSymptomsBlockPersonalizedActivities() {
        val result = AdaptiveFitnessEngine.evaluate(
            FitnessProfile(ageYears = 25, hasConcerningSymptoms = true)
        )
        assertEquals(EngineStatus.PROFESSIONAL_REVIEW_REQUIRED, result.status)
        assertTrue(result.allowedCategories.isEmpty())
    }

    @Test fun underFiveIsNotSupportedByThisApp() {
        val result = AdaptiveFitnessEngine.evaluate(FitnessProfile(ageYears = 3))
        assertEquals(EngineStatus.NOT_SUPPORTED, result.status)
    }
}
