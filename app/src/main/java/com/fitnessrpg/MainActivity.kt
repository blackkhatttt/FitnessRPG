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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fitnessrpg.engine.AdaptiveFitnessEngine
import com.fitnessrpg.models.FitnessProfile
import com.fitnessrpg.models.Experience
private val Night=Color(0xFF090D18)
private val Panel=Color(0xFF151D30)
private val Neon=Color(0xFF8B7CFF)
private val Cyan=Color(0xFF49D8E8)
private val Muted=Color(0xFF9AA8C2)
class MainActivity: ComponentActivity() {
 override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState); setContent { FitnessRpgApp() } }
}
@Composable private fun FitnessRpgApp() {
 var ageText by remember { mutableStateOf("") }
 var experience by remember { mutableStateOf("Principiante") }
 var result by remember { mutableStateOf<String?>(null) }
 MaterialTheme(colorScheme=darkColorScheme(primary=Neon,secondary=Cyan,background=Night,surface=Panel)) {
  Surface(Modifier.fillMaxSize(),color=Night) {
   Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),verticalArrangement=Arrangement.spacedBy(18.dp)) {
    Row(verticalAlignment=Alignment.CenterVertically) {
     Column(Modifier.weight(1f)) {
      Text("FITNESS RPG",color=Cyan,fontSize=12.sp,fontWeight=FontWeight.Bold,letterSpacing=3.sp)
      Text("Tu aventura empieza aquí",color=Color.White,fontSize=27.sp,fontWeight=FontWeight.Bold)
     }
     Surface(color=Panel,shape=RoundedCornerShape(14.dp)) { Text("AFE • 0.1.0",color=Neon,modifier=Modifier.padding(12.dp),fontSize=11.sp) }
    }
    Card(colors=CardDefaults.cardColors(containerColor=Panel),shape=RoundedCornerShape(22.dp)) {
     Column(Modifier.padding(18.dp),verticalArrangement=Arrangement.spacedBy(10.dp)) {
      Text("CENTRO DE MISIONES",color=Cyan,fontSize=11.sp,fontWeight=FontWeight.Bold,letterSpacing=2.sp)
      Text("Construye hábitos a tu ritmo.",color=Color.White,fontSize=21.sp,fontWeight=FontWeight.Bold)
      Text("Las misiones son actividades amables, no pruebas ni castigos. Descansar también forma parte del progreso.",color=Muted,fontSize=14.sp)
      Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) { StatChip("NIVEL","01"); StatChip("XP","000"); StatChip("RACHA","—") }
     }
    }
    Card(colors=CardDefaults.cardColors(containerColor=Panel),shape=RoundedCornerShape(22.dp)) {
     Column(Modifier.padding(18.dp),verticalArrangement=Arrangement.spacedBy(12.dp)) {
      Text("CONFIGURA TU PERFIL",color=Cyan,fontSize=11.sp,fontWeight=FontWeight.Bold,letterSpacing=2.sp)
      Text("Edad (opcional)",color=Color.White,fontWeight=FontWeight.SemiBold)
      OutlinedTextField(value=ageText,onValueChange={ageText=it.filter(Char::isDigit).take(3)},modifier=Modifier.fillMaxWidth(),placeholder={Text("Puedes dejarlo vacío")},singleLine=true,keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Number))
      Text("Experiencia",color=Color.White,fontWeight=FontWeight.SemiBold)
      Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
       listOf("Principiante","Con experiencia").forEach { item -> FilterChip(selected=experience==item,onClick={experience=item},label={Text(item,fontSize=12.sp)}) }
      }
      Button(onClick={
       val decision=AdaptiveFitnessEngine.evaluate(FitnessProfile(ageYears=ageText.toIntOrNull(),experience=if(experience=="Principiante") Experience.BEGINNER else Experience.INTERMEDIATE))
       result="${decision.status}\n\n${decision.explanation}\n\n"+(decision.guideline?.let { "${it.summary}\n\nFuente: ${it.source.institution} — ${it.source.document}\n${it.source.url}\n\n${it.notes}" } ?: "No hay una recomendación específica por edad en este modo.")
      },modifier=Modifier.fillMaxWidth(),colors=ButtonDefaults.buttonColors(containerColor=Neon)) { Text("CONSULTAR MOTOR AFE",color=Color.White,fontWeight=FontWeight.Bold) }
     }
    }
    result?.let { Card(colors=CardDefaults.cardColors(containerColor=Panel),shape=RoundedCornerShape(22.dp)) {
     Column(Modifier.padding(18.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
      Text("RESULTADO DEL MOTOR",color=Cyan,fontWeight=FontWeight.Bold,letterSpacing=1.sp)
      Text(it,color=Color.White,fontSize=14.sp)
     }
    } }
    Text("Información educativa; no sustituye la orientación de un profesional de salud. Si te sientes mal o tienes dudas, detente y pide ayuda a un adulto de confianza.",color=Muted,fontSize=11.sp)
   }
  }
 }
}
@Composable private fun StatChip(label:String,value:String) {
 Surface(color=Color(0xFF202B43),shape=RoundedCornerShape(12.dp)) {
  Column(Modifier.padding(horizontal=13.dp,vertical=9.dp)) {
   Text(label,color=Muted,fontSize=9.sp,fontWeight=FontWeight.Bold)
   Text(value,color=Color.White,fontSize=17.sp,fontWeight=FontWeight.Bold)
  }
 }
}
