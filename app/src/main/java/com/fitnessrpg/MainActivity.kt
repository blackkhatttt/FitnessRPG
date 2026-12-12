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
       label = { Text(when(item) { Tab.HOME -> "Inicio"; Tab.MISSIONS -> "Misiones"; Tab.PROFILE -> "Perfil"; Tab.SOURCES -> "Fuentes" }, fontSize = 10.sp) }
      )
     }
    }
   }
  ) { padding ->
   Column(
    Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(18.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp)
   ) {
    Header()
    when(tab) {
     Tab.HOME -> HomeScreen(xp, completed.size, missions.size, decision, reppyCelebrationToken)
     Tab.MISSIONS -> MissionsScreen(missions, completed, decision) { mission ->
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
      restrictions, { restrictions = it }, symptoms, { symptoms = it }, decision
     )
     Tab.SOURCES -> SourcesScreen()
    }
    Text(
     "Información educativa, no atención médica. No hagas ejercicio si te encuentras mal; detente y pide ayuda a un adulto de confianza o a un profesional sanitario si lo necesitas.",
     color = Muted, fontSize = 10.sp
    )
   }
  }
 }
}

@Composable
private fun Header() {
 Row(verticalAlignment = Alignment.CenterVertically) {
  Column(Modifier.weight(1f)) {
   Text("FITNESS RPG", color = Cyan, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 3.sp)
   Text("Tu aventura empieza aquí", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
  }
  Surface(color = Panel, shape = RoundedCornerShape(12.dp)) {
   Text("AFE  •  0.2.0", color = Neon, modifier = Modifier.padding(10.dp), fontSize = 11.sp)
  }
 }
}

@Composable
private fun HomeScreen(xp: Int, done: Int, total: Int, decision: EngineDecision, reppyCelebrationToken: Int) {
 val level = xp / 100 + 1
 val fraction = (xp % 100) / 100f
 Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
  ReppyCompanion(xp = xp, celebrationToken = reppyCelebrationToken)
  Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(22.dp)) {
   Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
    SectionTitle("CENTRO DE MISIONES")
    Text("Construye hábitos a tu ritmo.", color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.Bold)
    Text("Explora actividades agradables. Descansar también forma parte del progreso.", color = Muted, fontSize = 13.sp)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
     StatChip("NIVEL", level.toString().padStart(2, '0'))
     StatChip("XP", xp.toString())
     StatChip("MISIONES", done.toString() + "/" + total.toString())
    }
    LinearProgressIndicator(progress = fraction, modifier = Modifier.fillMaxWidth().height(7.dp), color = Neon, trackColor = Color(0xFF303A54))
    Text((100 - (xp % 100)).toString() + " XP para el siguiente nivel", color = Muted, fontSize = 11.sp)
   }
  }
  SectionTitle("ESTADO DEL MOTOR AFE")
  StatusCard(decision)
  Text("Abre Misiones para explorar actividades disponibles. La XP no mide tu salud ni tu condición física.", color = Muted, fontSize = 12.sp)
 }
}

@Composable
private fun MissionsScreen(
 missions: List<FitnessMission>,
 completed: Set<String>,
 decision: EngineDecision,
 onComplete: (FitnessMission) -> Unit
) {
 Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
  SectionTitle("TABLERO DE MISIONES")
  if (decision.status != EngineStatus.READY && decision.status != EngineStatus.GENERAL_GUIDANCE_ONLY) {
   StatusCard(decision)
  } else if (missions.isEmpty()) {
   Text("No hay misiones disponibles para este perfil.", color = Muted)
  } else {
   missions.forEach { mission ->
    val isDone = mission.id in completed
    Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
     Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Row(verticalAlignment = Alignment.CenterVertically) {
       Text(mission.title, color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
       Text("+" + mission.xp + " XP", color = Cyan, fontWeight = FontWeight.Bold, fontSize = 12.sp)
      }
      Text(mission.description, color = Muted, fontSize = 13.sp)
      Text(mission.durationLabel + " • " + mission.category.replace('_', ' '), color = Neon, fontSize = 10.sp)
      Text("Seguridad: " + mission.safetyNote, color = Muted, fontSize = 11.sp)
      Button(onClick = { onComplete(mission) }, enabled = !isDone, modifier = Modifier.fillMaxWidth()) {
       Text(if (isDone) "COMPLETADA" else "MARCAR COMO COMPLETADA")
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
 decision: EngineDecision
) {
 Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
  SectionTitle("TU PERFIL")
  Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(20.dp)) {
   Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
    Text("Edad (opcional)", color = Color.White, fontWeight = FontWeight.SemiBold)
    OutlinedTextField(
     value = age, onValueChange = onAge, modifier = Modifier.fillMaxWidth(),
     placeholder = { Text("Puedes dejarlo vacío") }, singleLine = true,
     keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
    )
    Text("Experiencia", color = Color.White, fontWeight = FontWeight.SemiBold)
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
     FilterChip(selected = experience == Experience.BEGINNER, onClick = { onExperience(Experience.BEGINNER) }, label = { Text("Principiante") })
     FilterChip(selected = experience == Experience.INTERMEDIATE, onClick = { onExperience(Experience.INTERMEDIATE) }, label = { Text("Con experiencia") })
    }
    Divider(color = Color(0xFF303A54))
    SectionTitle("PRECAUCIONES · NO SE GUARDAN")
    Row(verticalAlignment = Alignment.CenterVertically) {
     Checkbox(checked = restrictions, onCheckedChange = onRestrictions)
     Text("Tengo una limitación o indicación médica relevante", color = Color.White, fontSize = 12.sp)
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
     Checkbox(checked = symptoms, onCheckedChange = onSymptoms)
     Text("Ahora mismo me siento mal o tengo síntomas preocupantes", color = Color.White, fontSize = 12.sp)
    }
    Text("No compartas diagnósticos ni detalles. Si marcas una precaución, el motor pausa las misiones personalizadas.", color = Muted, fontSize = 11.sp)
   }
  }
  StatusCard(decision)
 }
}

@Composable
private fun SourcesScreen() {
 Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
  SectionTitle("BIBLIOTECA DE EVIDENCIA")
  Text("Son referencias de salud pública, no recetas médicas individuales.", color = Muted, fontSize = 12.sp)
  MedicalGuidelines.entries.forEach { item ->
   Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
    Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
     Text(item.source.institution, color = Cyan, fontWeight = FontWeight.Bold)
     Text(item.ageGroup.name.replace('_', ' '), color = Neon, fontSize = 10.sp)
     Text(item.summary, color = Color.White, fontSize = 13.sp)
     Text(item.notes, color = Muted, fontSize = 11.sp)
     Text(item.source.document, color = Muted, fontSize = 10.sp)
     Text(item.source.url, color = Cyan, fontSize = 10.sp)
     Text("Publicación: " + item.source.publicationYear, color = Muted, fontSize = 10.sp)
    }
   }
  }
  Text("Las fuentes deben revisarse antes de cada publicación.", color = Muted, fontSize = 11.sp)
 }
}

@Composable
private fun StatusCard(decision: EngineDecision) {
 val label = when(decision.status) {
  EngineStatus.READY -> "REFERENCIA DISPONIBLE"
  EngineStatus.GENERAL_GUIDANCE_ONLY -> "MODO GENERAL"
  EngineStatus.PROFESSIONAL_REVIEW_REQUIRED -> "PAUSA DE SEGURIDAD"
  EngineStatus.NOT_SUPPORTED -> "FUERA DEL ALCANCE DE ESTA APP"
 }
 Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
  Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
   SectionTitle(label)
   Text(decision.explanation, color = Color.White, fontSize = 13.sp)
   decision.guideline?.let {
    Text(it.summary, color = Muted, fontSize = 12.sp)
    Text("Fuente: " + it.source.institution + " (" + it.source.publicationYear + ")", color = Cyan, fontSize = 10.sp)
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
