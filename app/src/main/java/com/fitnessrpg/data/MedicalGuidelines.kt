package com.fitnessrpg.data
import com.fitnessrpg.models.*
/** Curated public-health summaries, not an individualized medical prescription. */
object MedicalGuidelines {
 private val who = MedicalSource("World Health Organization","WHO Guidelines on Physical Activity and Sedentary Behaviour","https://www.who.int/publications/i/item/9789240015128",2020)
 val entries = listOf(
  FitnessGuideline(AgeGroup.CHILD_OR_TEEN,
   "For ages 5–17, WHO recommends an average of 60 minutes per day of moderate-to-vigorous, mostly aerobic physical activity across the week.",
   who,"Population-level guidance, not a personal daily target or required workout. Activities should be enjoyable, varied and age-appropriate."),
  FitnessGuideline(AgeGroup.ADULT,
   "For adults, WHO recommends 150–300 minutes of moderate-intensity aerobic activity per week, or an equivalent amount of vigorous activity.",
   who,"Population guidance only; it does not determine what is appropriate for an individual."),
  FitnessGuideline(AgeGroup.OLDER_ADULT,
   "Older adults should follow adult aerobic guidance where appropriate, with varied multicomponent activity emphasizing functional balance and strength.",
   who,"Individual ability, health conditions and fall risk matter; seek qualified guidance when needed.")
 )
 fun find(group: AgeGroup): FitnessGuideline? = entries.firstOrNull { it.ageGroup == group }
}
