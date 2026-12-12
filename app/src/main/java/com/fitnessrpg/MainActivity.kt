package com.fitnessrpg

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fitnessrpg.data.LocalProgressStore
import com.fitnessrpg.data.MedicalGuidelines
import com.fitnessrpg.data.MissionCatalog
import com.fitnessrpg.engine.AdaptiveFitnessEngine
import com.fitnessrpg.models.*

private val Night = Color(0xFF090D18)
private val Panel = Color(0xFF151D30)
private val Neon = Color(0xFF8B7CFF)
private val Cyan = Color(0xFF49D8E8)
private val Muted = Color(0xFF9AA8C2)
private enum class Tab { HOME, MISSIONS, PROFILE, SOURCES }

class MainActivity : ComponentActivity() {
 override fun onCreate(savedInstanceState: Bundle?) {
  super.onCreate(savedInstanceState)
  setContent { FitnessRpgApp() }
 }
}

@Composable
private fun FitnessRpgApp() {
 val context = LocalContext.current
 val store = remember { LocalProgressStore(context) }
 var ageText by remember { mutableStateOf(store.loadAgeText()) }
 var experience by remember { mutableStateOf(Experience.BEGINNER) }
 var xp by remember { mutableIntStateOf(store.loadXp()) }
 var completed by remember { mutableStateOf(store.loadCompletedMissionIds()) }
 var restrictions by remember { mutableStateOf(false) }
 var symptoms by remember { mutableStateOf(false) }
 var tab by remember { mutableStateOf(Tab.HOME) }
 var reppyCelebrationToken by remember { mutableIntStateOf(0) }
 var language by remember { mutableStateOf(AppLanguage.fromCode(store.loadLanguage())) }

 val decision = AdaptiveFitnessEngine.evaluate(
  FitnessProfile(
   ageYears = ageText.toIntOrNull(),
   experience = experience,
   hasMedicalRestrictions = restrictions,
   hasConcerningSymptoms = symptoms
  )
 )
 val missions = if (decision.status == EngineStatus.READY ||
  decision.status == EngineStatus.GENERAL_GUIDANCE_ONLY) {
  MissionCatalog.missionsFor(decision.ageGroup).filter { it.category in decision.allowedCategories }
 } else emptyList()

 MaterialTheme(colorScheme = darkColorScheme(primary = Neon, secondary = Cyan, background = Night, surface = Panel)) {
  Scaffold(
   containerColor = Night,
   bottomBar = {
    NavigationBar(containerColor = Panel) {
     Tab.values().forEach { item ->
      NavigationBarItem(
       selected = tab == item,
       onClick = { tab = item },
       icon = { Text(when(item) { Tab.HOME -> "⌂"; Tab.MISSIONS -> "✦"; Tab.PROFILE -> "◎"; Tab.SOURCES -> "⌘" }) },
       label = { Text(when(item) { Tab.HOME -> tr(language, "home"); Tab.MISSIONS -> tr(language, "missions"); Tab.PROFILE -> tr(language, "profile"); Tab.SOURCES -> tr(language, "sources") }, fontSize = 10.sp) }
      )
     }
    }
   }
  ) { padding ->
   Column(
    Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(18.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp)
   ) {
    Header(language)
    when(tab) {
     Tab.HOME -> HomeScreen(xp, completed.size, missions.size, decision, reppyCelebrationToken, language)
     Tab.MISSIONS -> MissionsScreen(missions, completed, decision, language) { mission ->
      if (mission.id !in completed) {
       completed = completed + mission.id
       xp += mission.xp
       reppyCelebrationToken++
       store.saveProgress(xp, completed)
      }
     }
     Tab.PROFILE -> ProfileScreen(
      ageText, { value ->
       ageText = value.filter(Char::isDigit).take(3)
       store.saveAgeText(ageText)
      }, experience, { experience = it },
      restrictions, { restrictions = it }, symptoms, { symptoms = it }, decision,
      language, { selected -> language = selected; store.saveLanguage(selected.code) }
     )
     Tab.SOURCES -> SourcesScreen(language)
    }
    Text(
     tr(language, "educational_notice"),
     color = Muted, fontSize = 10.sp
    )
   }
  }
 }
}

@Composable
private fun Header(language: AppLanguage) {
 Row(verticalAlignment = Alignment.CenterVertically) {
  Column(Modifier.weight(1f)) {
   Text("FITNESS RPG", color = Cyan, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 3.sp)
   Text(tr(language, "tagline"), color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
  }
  Surface(color = Panel, shape = RoundedCornerShape(12.dp)) {
   Text("AFE  •  0.2.0", color = Neon, modifier = Modifier.padding(10.dp), fontSize = 11.sp)
  }
 }
}

@Composable
private fun HomeScreen(xp: Int, done: Int, total: Int, decision: EngineDecision, reppyCelebrationToken: Int, language: AppLanguage) {
 val level = xp / 100 + 1
 val fraction = (xp % 100) / 100f
 Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
  ReppyCompanion(xp = xp, celebrationToken = reppyCelebrationToken, language = language)
  Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(22.dp)) {
   Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
    SectionTitle(tr(language, "mission_center"))
    Text(tr(language, "build_habits"), color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.Bold)
    Text(tr(language, "explore"), color = Muted, fontSize = 13.sp)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
     StatChip(tr(language, "level"), level.toString().padStart(2, '0'))
     StatChip("XP", xp.toString())
     StatChip(tr(language, "missions_count"), done.toString() + "/" + total.toString())
    }
    LinearProgressIndicator(progress = fraction, modifier = Modifier.fillMaxWidth().height(7.dp), color = Neon, trackColor = Color(0xFF303A54))
    Text((100 - (xp % 100)).toString() + " " + tr(language, "next_level"), color = Muted, fontSize = 11.sp)
   }
  }
  SectionTitle(tr(language, "engine_status"))
  StatusCard(decision, language)
  Text(tr(language, "open_missions"), color = Muted, fontSize = 12.sp)
 }
}

@Composable
private fun MissionsScreen(
 missions: List<FitnessMission>,
 completed: Set<String>,
 decision: EngineDecision,
 language: AppLanguage,
 onComplete: (FitnessMission) -> Unit
) {
 Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
  SectionTitle(tr(language, "mission_board"))
  if (decision.status != EngineStatus.READY && decision.status != EngineStatus.GENERAL_GUIDANCE_ONLY) {
   StatusCard(decision, language)
  } else if (missions.isEmpty()) {
   Text(tr(language, "no_missions"), color = Muted)
  } else {
   missions.forEach { mission ->
    val isDone = mission.id in completed
    val copy = missionTranslation(mission.id, language)
    Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
     Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Row(verticalAlignment = Alignment.CenterVertically) {
       Text(copy.title, color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
       Text("+" + mission.xp + " XP", color = Cyan, fontWeight = FontWeight.Bold, fontSize = 12.sp)
      }
      Text(copy.description, color = Muted, fontSize = 13.sp)
      Text(copy.duration + " • " + missionCategory(mission.id, language), color = Neon, fontSize = 10.sp)
      Text(tr(language, "safety") + copy.safety, color = Muted, fontSize = 11.sp)
      Button(onClick = { onComplete(mission) }, enabled = !isDone, modifier = Modifier.fillMaxWidth()) {
       Text(if (isDone) tr(language, "completed") else tr(language, "mark_completed"))
      }
     }
    }
   }
  }
 }
}

@Composable
private fun ProfileScreen(
 age: String, onAge: (String) -> Unit,
 experience: Experience, onExperience: (Experience) -> Unit,
 restrictions: Boolean, onRestrictions: (Boolean) -> Unit,
 symptoms: Boolean, onSymptoms: (Boolean) -> Unit,
 decision: EngineDecision,
 language: AppLanguage,
 onLanguage: (AppLanguage) -> Unit
) {
 Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
  SectionTitle(tr(language, "your_profile"))
  Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(20.dp)) {
   Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
    Text(tr(language, "age_optional"), color = Color.White, fontWeight = FontWeight.SemiBold)
    OutlinedTextField(
     value = age, onValueChange = onAge, modifier = Modifier.fillMaxWidth(),
     placeholder = { Text(tr(language, "leave_blank")) }, singleLine = true,
     keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
    )
    Text(tr(language, "experience"), color = Color.White, fontWeight = FontWeight.SemiBold)
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
     FilterChip(selected = experience == Experience.BEGINNER, onClick = { onExperience(Experience.BEGINNER) }, label = { Text(tr(language, "beginner")) })
     FilterChip(selected = experience == Experience.INTERMEDIATE, onClick = { onExperience(Experience.INTERMEDIATE) }, label = { Text(tr(language, "experienced")) })
    }
    Divider(color = Color(0xFF303A54))
    SectionTitle(tr(language, "precautions"))
    Row(verticalAlignment = Alignment.CenterVertically) {
     Checkbox(checked = restrictions, onCheckedChange = onRestrictions)
     Text(tr(language, "restriction"), color = Color.White, fontSize = 12.sp)
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
     Checkbox(checked = symptoms, onCheckedChange = onSymptoms)
     Text(tr(language, "symptoms"), color = Color.White, fontSize = 12.sp)
    }
    Text(tr(language, "privacy_note"), color = Muted, fontSize = 11.sp)
   }
  }
  Divider(color = Color(0xFF303A54))
  SectionTitle(tr(language, "language"))
  Text(tr(language, "language_hint"), color = Muted, fontSize = 12.sp)
  Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
   FilterChip(selected = language == AppLanguage.SPANISH, onClick = { onLanguage(AppLanguage.SPANISH) }, label = { Text("🇲🇽 " + tr(language, "spanish")) })
   FilterChip(selected = language == AppLanguage.ENGLISH, onClick = { onLanguage(AppLanguage.ENGLISH) }, label = { Text("🇺🇸 " + tr(language, "english")) })
  }
  StatusCard(decision, language)
 }
}

@Composable
private fun SourcesScreen(language: AppLanguage) {
 Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
  SectionTitle(tr(language, "evidence_library"))
  Text(tr(language, "evidence_note"), color = Muted, fontSize = 12.sp)
  MedicalGuidelines.entries.forEach { item ->
   Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
    Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
     Text(if (language == AppLanguage.SPANISH) "Organización Mundial de la Salud" else item.source.institution, color = Cyan, fontWeight = FontWeight.Bold)
     Text(item.ageGroup.name.replace('_', ' '), color = Neon, fontSize = 10.sp)
     Text(if (language == AppLanguage.SPANISH) when (item.ageGroup.name) { "CHILD_OR_TEEN" -> "Para edades de 5 a 17 años, la OMS recomienda un promedio de 60 minutos diarios de actividad física moderada a vigorosa, principalmente aeróbica, a lo largo de la semana."; "ADULT" -> "Para adultos, la OMS recomienda entre 150 y 300 minutos semanales de actividad aeróbica moderada, o una cantidad equivalente de actividad vigorosa."; else -> "Las personas mayores pueden seguir las recomendaciones aeróbicas para adultos cuando sea apropiado, junto con actividades variadas de equilibrio funcional y fuerza." } else item.summary, color = Color.White, fontSize = 13.sp)
     Text(if (language == AppLanguage.SPANISH) when (item.ageGroup.name) { "CHILD_OR_TEEN" -> "Orientación poblacional, no una meta diaria personal ni un entrenamiento obligatorio. Las actividades deben ser agradables, variadas y adecuadas a la edad."; "ADULT" -> "Orientación poblacional; no determina qué es apropiado para una persona en particular."; else -> "La capacidad individual, las condiciones de salud y el riesgo de caídas importan; solicita orientación cualificada cuando sea necesario." } else item.notes, color = Muted, fontSize = 11.sp)
     Text(if (language == AppLanguage.SPANISH) "Directrices de la OMS sobre actividad física y comportamiento sedentario" else item.source.document, color = Muted, fontSize = 10.sp)
     Text(item.source.url, color = Cyan, fontSize = 10.sp)
     Text(tr(language, "published") + item.source.publicationYear, color = Muted, fontSize = 10.sp)
    }
   }
  }
  Text(tr(language, "review_sources"), color = Muted, fontSize = 11.sp)
 }
}

@Composable
private fun StatusCard(decision: EngineDecision, language: AppLanguage) {
 val label = when(decision.status) {
  EngineStatus.READY -> tr(language, "available_reference")
  EngineStatus.GENERAL_GUIDANCE_ONLY -> tr(language, "general_mode")
  EngineStatus.PROFESSIONAL_REVIEW_REQUIRED -> tr(language, "safety_pause")
  EngineStatus.NOT_SUPPORTED -> tr(language, "out_of_scope")
 }
 Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
  Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
   SectionTitle(label)
   Text(if (language == AppLanguage.SPANISH) decision.explanation else when (decision.status) { EngineStatus.READY -> "The selected profile can use the reviewed general activity suggestions."; EngineStatus.GENERAL_GUIDANCE_ONLY -> "Only general information is available for this profile."; EngineStatus.PROFESSIONAL_REVIEW_REQUIRED -> "Personalized missions are paused. Please seek guidance from a trusted adult or healthcare professional."; EngineStatus.NOT_SUPPORTED -> "This profile is outside the supported scope of this version." }, color = Color.White, fontSize = 13.sp)
   decision.guideline?.let {
    Text(if (language == AppLanguage.SPANISH) it.summary else "Public-health guidance for the selected age group. This is general information, not an individual exercise prescription.", color = Muted, fontSize = 12.sp)
    Text(tr(language, "source") + it.source.institution + " (" + it.source.publicationYear + ")", color = Cyan, fontSize = 10.sp)
   }
  }
 }
}

@Composable
private fun SectionTitle(value: String) {
 Text(value, color = Cyan, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
}

@Composable
private fun StatChip(label: String, value: String) {
 Surface(color = Color(0xFF202B43), shape = RoundedCornerShape(12.dp)) {
  Column(Modifier.padding(horizontal = 12.dp, vertical = 9.dp)) {
   Text(label, color = Muted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
   Text(value, color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
  }
 }
}
