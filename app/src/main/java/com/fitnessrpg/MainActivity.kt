package com.fitnessrpg

import android.os.Bundle
import android.content.Intent
import android.net.Uri
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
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
import java.time.LocalDate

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
 var experience by remember { mutableStateOf(if (store.loadExperience() == "INTERMEDIATE") Experience.INTERMEDIATE else Experience.BEGINNER) }
 var setupCompleted by remember { mutableStateOf(store.loadSetupCompleted()) }
 var xp by remember { mutableIntStateOf(store.loadXp()) }
 var completed by remember { mutableStateOf(store.loadCompletedMissionIds()) }
 var restrictions by remember { mutableStateOf(false) }
 var symptoms by remember { mutableStateOf(false) }
 var tab by remember { mutableStateOf(if (store.loadSetupCompleted() && store.loadWorkoutDays().isNotEmpty()) Tab.HOME else Tab.PROFILE) }
 var reppyCelebrationToken by remember { mutableIntStateOf(0) }
 var language by remember { mutableStateOf(AppLanguage.fromCode(store.loadLanguage())) }
 var workoutPreference by remember { mutableStateOf(store.loadWorkoutPreference()) }
 var workoutLocation by remember { mutableStateOf(store.loadWorkoutLocation()) }
 var workoutEquipment by remember { mutableStateOf(store.loadWorkoutEquipment()) }
 var workoutDays by remember { mutableStateOf(store.loadWorkoutDays()) }
 val today = LocalDate.now()
 val todayKey = today.toString()
 val previousScheduledDay = (1L..7L).map { today.minusDays(it) }
  .firstOrNull { it.dayOfWeek.value in workoutDays }?.toString() ?: today.minusDays(1).toString()
 var streak by remember { mutableIntStateOf(store.loadCurrentStreak(todayKey, previousScheduledDay)) }
 val workoutMoves = WorkoutCatalog.forDay(today.dayOfYear, workoutPreference, workoutLocation, workoutEquipment)
 val workoutTitle = WorkoutCatalog.title(today.dayOfYear, language, workoutPreference)
 var workoutDoneToday by remember { mutableStateOf(store.loadWorkoutCompletedToday(todayKey)) }
 var sessionActive by remember { mutableStateOf(false) }
 var sessionIndex by remember { mutableIntStateOf(0) }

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
     Tab.HOME -> DailyWorkoutScreen(
      xp, completed.size, missions.size, decision, reppyCelebrationToken, language,
      workoutTitle, workoutMoves, streak, workoutDoneToday, sessionActive, sessionIndex,
      onStart = { sessionIndex = 0; sessionActive = true },
      onAdvance = {
       if (sessionIndex >= workoutMoves.lastIndex) {
        streak = store.completeWorkout(todayKey, previousScheduledDay)
        workoutDoneToday = true
        sessionActive = false
        xp += 30
        store.saveProgress(xp, completed)
        reppyCelebrationToken++
        WorkoutStreakWidget.refresh(context)
       } else sessionIndex++
      },
      onFinishEarly = { sessionActive = false },
      location = workoutLocation,
      isScheduledDay = today.dayOfWeek.value in workoutDays,
      workoutDays = workoutDays
     )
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
      }, experience, { experience = it; store.saveExperience(it.name) },
      restrictions, { restrictions = it }, symptoms, { symptoms = it }, decision,
      language, { selected -> language = selected; store.saveLanguage(selected.code) },
      workoutPreference, { selected -> workoutPreference = selected; store.saveWorkoutPreference(selected) },
      workoutLocation, { selected -> workoutLocation = selected; store.saveWorkoutLocation(selected); workoutEquipment = emptySet(); store.saveWorkoutEquipment(emptySet()) },
      workoutEquipment, { selected -> workoutEquipment = selected; store.saveWorkoutEquipment(selected) },
      workoutDays, { selected -> workoutDays = selected; store.saveWorkoutDays(selected) },
      showContinue = !setupCompleted || workoutDays.isEmpty(),
      onContinue = { setupCompleted = true; store.saveSetupCompleted(true); tab = Tab.HOME }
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
 Card(
  modifier = Modifier.fillMaxWidth(),
  colors = CardDefaults.cardColors(containerColor = Color(0xFF17243A)),
  shape = RoundedCornerShape(24.dp),
  elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
 ) {
  Row(
   modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 15.dp),
   verticalAlignment = Alignment.CenterVertically
  ) {
   Surface(color = Color(0xFF263A52), shape = RoundedCornerShape(18.dp)) {
    Text("🐾", modifier = Modifier.padding(12.dp), fontSize = 25.sp)
   }
   Spacer(Modifier.width(13.dp))
   Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
    Text("FITNESS RPG", color = Cyan, fontSize = 11.sp, fontWeight = FontWeight.Black, letterSpacing = 2.5.sp)
    Text(tr(language, "tagline"), color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
    Text(if (language == AppLanguage.SPANISH) "MUÉVETE · JUEGA · DESCANSA" else "MOVE · PLAY · REST", color = Muted, fontSize = 9.sp, letterSpacing = 1.2.sp)
   }
   Surface(color = Color(0xFF292747), shape = RoundedCornerShape(12.dp)) {
    Text("0.3.0", color = Neon, modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp), fontSize = 10.sp, fontWeight = FontWeight.Bold)
   }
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
private fun DailyWorkoutScreen(
 xp: Int, done: Int, total: Int, decision: EngineDecision, celebrationToken: Int,
 language: AppLanguage, workoutTitle: String, moves: List<WorkoutMove>, streak: Int,
 workoutDone: Boolean, sessionActive: Boolean, sessionIndex: Int,
 isScheduledDay: Boolean, workoutDays: Set<Int>,
 onStart: () -> Unit, onAdvance: () -> Unit, onFinishEarly: () -> Unit,
 location: String
) {
 val current = moves.getOrNull(sessionIndex)
 val context = LocalContext.current
 Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
  ReppyCompanion(xp = xp, celebrationToken = celebrationToken, language = language)
  Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(22.dp)) {
   Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
    Row(verticalAlignment = Alignment.CenterVertically) {
     Column(Modifier.weight(1f)) {
      SectionTitle(if (language == AppLanguage.SPANISH) "ENTRENAMIENTO DE HOY" else "TODAY'S WORKOUT")
      Text(workoutTitle, color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.ExtraBold)
     }
     Text("🔥 $streak", color = Color(0xFFFFC46B), fontSize = 20.sp, fontWeight = FontWeight.Bold)
    }
    Text(WorkoutCatalog.description(language, location), color = Muted, fontSize = 13.sp)
    Text(
     (if (language == AppLanguage.SPANISH) "TU SEMANA · " else "YOUR WEEK · ") +
      (if (language == AppLanguage.SPANISH) listOf("L", "M", "X", "J", "V", "S", "D") else listOf("M", "T", "W", "T", "F", "S", "S"))
       .filterIndexed { index, _ -> index + 1 in workoutDays }.joinToString(" · "),
     color = Cyan, fontSize = 11.sp, fontWeight = FontWeight.Bold
    )
    Surface(color = Color(0xFF102B38), shape = RoundedCornerShape(14.dp)) { Text(WorkoutCatalog.warmup(language), color = Cyan, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(12.dp)) }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
     StatChip("XP", xp.toString())
     StatChip(if (language == AppLanguage.SPANISH) "RACHA" else "STREAK", streak.toString())
     StatChip(if (language == AppLanguage.SPANISH) "PASOS" else "MOVES", moves.size.toString())
    }
    if (workoutDone) {
     Text(if (language == AppLanguage.SPANISH) "¡Entrenamiento completado hoy! Descansar también es progreso. 🐱" else "Today's workout is complete! Rest is progress too. 🐱", color = Cyan, fontWeight = FontWeight.SemiBold)
    } else if (!isScheduledDay) {
     Surface(color = Color(0xFF202B43), shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
      Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
       Text(if (language == AppLanguage.SPANISH) "🌿 HOY ES DÍA LIBRE" else "🌿 TODAY IS A REST DAY", color = Cyan, fontWeight = FontWeight.Bold)
       Text(if (language == AppLanguage.SPANISH) "Reppy ha dejado este día libre según tu horario. Descansar, jugar y hacer actividades cotidianas también cuentan." else "Reppy left this day free based on your schedule. Rest, play and everyday activities count too.", color = Color.White, fontSize = 13.sp)
      }
     }
    } else if (sessionActive && current != null) {
     LinearProgressIndicator(
      progress = (sessionIndex + 1).toFloat() / moves.size.coerceAtLeast(1),
      modifier = Modifier.fillMaxWidth().height(7.dp), color = Neon, trackColor = Color(0xFF303A54)
     )
     Text((if (language == AppLanguage.SPANISH) "MOVIMIENTO " else "MOVE ") + "${sessionIndex + 1}/${moves.size}", color = Neon, fontSize = 11.sp, fontWeight = FontWeight.Bold)
     Text(current.name(language), color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
     Text(current.instruction(language), color = Muted, fontSize = 14.sp)
     Text(current.amount(language), color = Cyan, fontWeight = FontWeight.Bold)
     Text((if (language == AppLanguage.SPANISH) "Equipo: " else "Equipment: ") + current.equipment(language), color = Neon, fontSize = 12.sp)
     if (current.videoUrl.isNotBlank()) {
      OutlinedButton(
       onClick = { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(current.videoUrl))) },
       modifier = Modifier.fillMaxWidth()
      ) {
       Text(if (language == AppLanguage.SPANISH) "▶ Ver demostración en vídeo" else "▶ Watch real video demonstration")
      }
      Text(if (language == AppLanguage.SPANISH) "Vídeo educativo de British Heart Foundation. Se abrirá en YouTube." else "Educational video by the British Heart Foundation. It opens in YouTube.", color = Muted, fontSize = 10.sp)
     } else {
      Text(if (language == AppLanguage.SPANISH) "No hay vídeo verificado para este movimiento todavía." else "A verified video is not available for this move yet.", color = Muted, fontSize = 11.sp)
     }
     Text(if (language == AppLanguage.SPANISH) "Pausa entre movimientos: descansa el tiempo que necesites." else "Between moves: rest for as long as you need.", color = Muted, fontSize = 11.sp)
     Button(onClick = onAdvance, modifier = Modifier.fillMaxWidth()) {
      Text(if (sessionIndex == moves.lastIndex) { if (language == AppLanguage.SPANISH) "Terminar entrenamiento · +30 XP" else "Finish workout · +30 XP" } else { if (language == AppLanguage.SPANISH) "Siguiente movimiento" else "Next move" })
     }
     OutlinedButton(onClick = onFinishEarly, modifier = Modifier.fillMaxWidth()) {
      Text(if (language == AppLanguage.SPANISH) "Terminar por ahora" else "Finish for now")
     }
    } else {
     Text(if (language == AppLanguage.SPANISH) "Tu rutina incluye:" else "Your routine includes:", color = Color.White, fontWeight = FontWeight.SemiBold)
     moves.forEachIndexed { index, move ->
      Row(verticalAlignment = Alignment.CenterVertically) {
       Text("${index + 1}.", color = Neon, fontWeight = FontWeight.Bold)
       Spacer(Modifier.width(8.dp))
       Column(Modifier.weight(1f)) {
        Text(move.name(language), color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        Text(move.amount(language) + " · " + move.equipment(language), color = Muted, fontSize = 11.sp)
       }
      }
     }
     Button(onClick = onStart, enabled = !workoutDone && (decision.status == EngineStatus.READY || decision.status == EngineStatus.GENERAL_GUIDANCE_ONLY), modifier = Modifier.fillMaxWidth()) {
      Text(if (language == AppLanguage.SPANISH) "Comenzar entrenamiento" else "Start workout")
     }
    }
   }
  }
  StatusCard(decision, language)
  Surface(color = Color(0xFF102B38), shape = RoundedCornerShape(14.dp)) { Text(WorkoutCatalog.cooldown(language), color = Cyan, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(12.dp)) }
  Text(if (language == AppLanguage.SPANISH) "Puedes omitir cualquier movimiento, adaptar el ritmo o detenerte. Si te sientes mal, no comiences o detente y pide ayuda a un adulto de confianza." else "You can skip any move, adapt the pace, or stop. If you feel unwell, do not start or stop and ask a trusted adult for help.", color = Muted, fontSize = 11.sp)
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
 onLanguage: (AppLanguage) -> Unit,
 workoutPreference: String,
 onWorkoutPreference: (String) -> Unit,
 workoutLocation: String, onWorkoutLocation: (String) -> Unit,
 workoutEquipment: Set<String>, onWorkoutEquipment: (Set<String>) -> Unit,
 workoutDays: Set<Int>, onWorkoutDays: (Set<Int>) -> Unit,
 showContinue: Boolean,
 onContinue: () -> Unit
) {
 Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
  ReppyCompanion(xp = 0, celebrationToken = 0, language = language)
  Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF17243A)), shape = RoundedCornerShape(18.dp)) {
   Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
    Text(if (language == AppLanguage.SPANISH) "🐱 ¡Hola! Soy Reppy." else "🐱 Hi! I'm Reppy.", color = Cyan, fontWeight = FontWeight.Bold, fontSize = 17.sp)
    Text(if (language == AppLanguage.SPANISH) "Antes de preparar tu semana, cuéntame qué días tienes disponibles y si hay algo importante que debamos tener en cuenta. Puedes cambiar tus respuestas después." else "Before I plan your week, tell me which days work for you and whether there's anything important I should keep in mind. You can change your answers later.", color = Color.White, fontSize = 13.sp)
   }
  }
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
    SectionTitle(if (language == AppLanguage.SPANISH) "¿ALGO RELEVANTE?" else "ANYTHING I SHOULD KNOW?")
    Text(if (language == AppLanguage.SPANISH) "Si tienes una lesión, molestia o indicación profesional que pueda afectar tus actividades, marca la opción correspondiente. No necesitas escribir detalles médicos." else "If an injury, discomfort or professional advice may affect your activities, select the relevant option. You do not need to enter medical details.", color = Muted, fontSize = 11.sp)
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
  SectionTitle(if (language == AppLanguage.SPANISH) "¿DÓNDE VAS A ENTRENAR?" else "WHERE WILL YOU TRAIN?")
  Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
   FilterChip(selected = workoutLocation == "home", onClick = { onWorkoutLocation("home") }, label = { Text(if (language == AppLanguage.SPANISH) "En casa" else "At home") })
   FilterChip(selected = workoutLocation == "gym", onClick = { onWorkoutLocation("gym") }, label = { Text(if (language == AppLanguage.SPANISH) "En gimnasio" else "At the gym") })
  }
  Text(if (language == AppLanguage.SPANISH) "Marca solo el equipo que tienes disponible." else "Select only the equipment you have available.", color = Muted, fontSize = 12.sp)
  val equipmentOptions = if (workoutLocation == "gym") listOf("machines", "dumbbells", "bands", "mat") else listOf("chair", "dumbbells", "bands", "mat")
  equipmentOptions.forEach { option ->
   val label = when(option) {
    "machines" -> if (language == AppLanguage.SPANISH) "Máquinas" else "Machines"
    "chair" -> if (language == AppLanguage.SPANISH) "Silla estable" else "Stable chair"
    "dumbbells" -> if (language == AppLanguage.SPANISH) "Mancuernas ligeras" else "Light dumbbells"
    "bands" -> if (language == AppLanguage.SPANISH) "Bandas elásticas" else "Resistance bands"
    else -> if (language == AppLanguage.SPANISH) "Tapete" else "Exercise mat"
   }
   Row(verticalAlignment = Alignment.CenterVertically) {
    Checkbox(checked = option in workoutEquipment, onCheckedChange = { checked ->
     onWorkoutEquipment(if (checked) workoutEquipment + option else workoutEquipment - option)
    })
    Text(label, color = Color.White, fontSize = 12.sp)
   }
  }
  Divider(color = Color(0xFF303A54))
  SectionTitle(if (language == AppLanguage.SPANISH) "¿QUÉ DÍAS TIENES DISPONIBLES?" else "WHICH DAYS ARE YOU AVAILABLE?")
  Text(if (language == AppLanguage.SPANISH) "Elige los días en los que normalmente te viene bien moverte. Los demás quedarán libres; no tienes que entrenar a diario." else "Choose the days that usually work for you. The others will stay free; you do not need to work out every day.", color = Muted, fontSize = 12.sp)
  val dayOptions = if (language == AppLanguage.SPANISH)
   listOf(1 to "Lun", 2 to "Mar", 3 to "Mié", 4 to "Jue", 5 to "Vie", 6 to "Sáb", 7 to "Dom")
  else listOf(1 to "Mon", 2 to "Tue", 3 to "Wed", 4 to "Thu", 5 to "Fri", 6 to "Sat", 7 to "Sun")
  Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
   dayOptions.forEach { (day, label) ->
    FilterChip(selected = day in workoutDays, onClick = {
     onWorkoutDays(if (day in workoutDays) workoutDays - day else workoutDays + day)
    }, label = { Text(label) })
   }
  }
  Text(if (workoutDays.isEmpty()) {
   if (language == AppLanguage.SPANISH) "Selecciona al menos un día para crear tu horario." else "Select at least one day to create your schedule."
  } else {
   if (language == AppLanguage.SPANISH) "Tu horario se puede editar cuando quieras." else "You can edit your schedule anytime."
  }, color = Muted, fontSize = 11.sp)
  Divider(color = Color(0xFF303A54))
  SectionTitle(if (language == AppLanguage.SPANISH) "¿QUÉ ACTIVIDAD PREFIERES?" else "WHICH ACTIVITY DO YOU PREFER?")
  Text(if (language == AppLanguage.SPANISH) "Esto solo ayuda a elegir el estilo de tus entrenamientos. Puedes cambiarlo cuando quieras." else "This only helps choose the style of your workouts. You can change it anytime.", color = Muted, fontSize = 12.sp)
  Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
   FilterChip(selected = workoutPreference == "variety", onClick = { onWorkoutPreference("variety") }, label = { Text(if (language == AppLanguage.SPANISH) "Variado" else "Variety") })
   FilterChip(selected = workoutPreference == "dance", onClick = { onWorkoutPreference("dance") }, label = { Text(if (language == AppLanguage.SPANISH) "Baile" else "Dance") })
   FilterChip(selected = workoutPreference == "walk", onClick = { onWorkoutPreference("walk") }, label = { Text(if (language == AppLanguage.SPANISH) "Caminar" else "Walking") })
  }
  Divider(color = Color(0xFF303A54))
  SectionTitle(tr(language, "language"))
  Text(tr(language, "language_hint"), color = Muted, fontSize = 12.sp)
  Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
   FilterChip(selected = language == AppLanguage.SPANISH, onClick = { onLanguage(AppLanguage.SPANISH) }, label = { Text("🇲🇽 " + tr(language, "spanish")) })
   FilterChip(selected = language == AppLanguage.ENGLISH, onClick = { onLanguage(AppLanguage.ENGLISH) }, label = { Text("🇺🇸 " + tr(language, "english")) })
  }
  StatusCard(decision, language)
  if (showContinue) {
   Button(onClick = onContinue, enabled = workoutDays.isNotEmpty(), modifier = Modifier.fillMaxWidth()) {
    Text(if (language == AppLanguage.SPANISH) "Guardar y comenzar" else "Save and start")
   }
  }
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
