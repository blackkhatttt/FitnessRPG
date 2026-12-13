package com.fitnessrpg

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Small offline animated movement cue; intentionally schematic, not a substitute for coaching. */
@Composable
fun ExerciseDemo(move: WorkoutMove, language: AppLanguage) {
    val transition = rememberInfiniteTransition(label = "exercise_demo")
    val phase by transition.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1100), RepeatMode.Reverse),
        label = "movement_phase"
    )
    val title = if (language == AppLanguage.SPANISH) "GUÍA VISUAL · MOVIMIENTO ORIENTATIVO" else "VISUAL GUIDE · MOVEMENT CUE"
    Surface(color = Color(0xFF101A2B), shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title, color = Color(0xFF49D8E8), fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
            Canvas(Modifier.fillMaxWidth().height(150.dp)) {
                val w = size.width
                val h = size.height
                val cx = w * .48f
                val floor = h * .84f
                val orange = Color(0xFFFFA34D)
                val cream = Color(0xFFFFE7C5)
                val cyan = Color(0xFF49D8E8)
                val ink = Color(0xFFB9C8DF)
                val t = phase
                drawLine(Color(0xFF34445E), Offset(w*.08f, floor), Offset(w*.92f, floor), 3f, cap = StrokeCap.Round)
                val n = move.nameEs.lowercase()
                if (n.contains("puente")) {
                    val hipY = h * (.65f - .20f*t)
                    drawCircle(cream, 13f, Offset(w*.19f, h*.59f))
                    drawLine(orange, Offset(w*.23f,h*.62f), Offset(w*.48f,hipY), 13f, cap=StrokeCap.Round)
                    drawLine(orange, Offset(w*.48f,hipY), Offset(w*.68f,h*.68f), 12f, cap=StrokeCap.Round)
                    drawLine(ink, Offset(w*.68f,h*.68f), Offset(w*.82f,floor), 9f, cap=StrokeCap.Round)
                    drawLine(ink, Offset(w*.68f,h*.68f), Offset(w*.76f,floor), 9f, cap=StrokeCap.Round)
                } else {
                    val head = Offset(cx, h*.22f)
                    drawCircle(cream, 14f, head)
                    drawLine(orange, Offset(cx,h*.32f), Offset(cx,h*.61f), 13f, cap=StrokeCap.Round)
                    val shoulder = Offset(cx,h*.39f)
                    val hip = Offset(cx,h*.61f)
                    when {
                        n.contains("pared") || n.contains("wall") -> {
                            val wallX = w*.82f
                            drawLine(Color(0xFF526783), Offset(wallX,h*.12f), Offset(wallX,floor), 6f)
                            val reach = w*(.20f + .035f*t)
                            drawLine(orange, shoulder, Offset(cx+reach,h*.43f), 9f, cap=StrokeCap.Round)
                            drawLine(orange, Offset(cx+reach,h*.43f), Offset(wallX,h*.43f), 8f, cap=StrokeCap.Round)
                            drawLine(orange, shoulder, Offset(cx-w*.13f,h*.52f), 9f, cap=StrokeCap.Round)
                        }
                        n.contains("rodilla") || n.contains("knee") -> {
                            drawLine(orange, shoulder, Offset(cx-w*.17f,h*.48f), 9f, cap=StrokeCap.Round)
                            drawLine(orange, shoulder, Offset(cx+w*.17f,h*.48f), 9f, cap=StrokeCap.Round)
                            drawLine(ink, hip, Offset(cx-w*.10f,floor), 10f, cap=StrokeCap.Round)
                            val kneeY = h*(.72f-.20f*t)
                            drawLine(ink, hip, Offset(cx+w*.13f,kneeY), 10f, cap=StrokeCap.Round)
                            drawLine(ink, Offset(cx+w*.13f,kneeY), Offset(cx+w*.24f,kneeY), 9f, cap=StrokeCap.Round)
                        }
                        n.contains("talones") || n.contains("calf") -> {
                            val lift = 10f*t
                            drawLine(orange, shoulder, Offset(cx-w*.15f,h*.50f), 9f, cap=StrokeCap.Round)
                            drawLine(orange, shoulder, Offset(cx+w*.15f,h*.50f), 9f, cap=StrokeCap.Round)
                            drawLine(ink, hip, Offset(cx-w*.10f,floor-lift), 10f, cap=StrokeCap.Round)
                            drawLine(ink, hip, Offset(cx+w*.10f,floor-lift), 10f, cap=StrokeCap.Round)
                        }
                        else -> {
                            val elbowX = cx + w*(.12f-.06f*t)
                            val elbowY = h*.51f
                            drawLine(orange, shoulder, Offset(elbowX,elbowY), 9f, cap=StrokeCap.Round)
                            drawLine(orange, Offset(elbowX,elbowY), Offset(cx+w*(.22f-.10f*t),h*.40f), 9f, cap=StrokeCap.Round)
                            drawLine(orange, shoulder, Offset(cx-w*.16f,h*.50f), 9f, cap=StrokeCap.Round)
                            drawLine(ink, hip, Offset(cx-w*.12f,floor), 10f, cap=StrokeCap.Round)
                            drawLine(ink, hip, Offset(cx+w*.12f,floor), 10f, cap=StrokeCap.Round)
                        }
                    }
                }
                val arrow = Path().apply {
                    moveTo(w*.70f,h*.16f); cubicTo(w*.78f,h*.08f,w*.88f,h*.12f,w*.88f,h*.22f)
                    lineTo(w*.84f,h*.18f); moveTo(w*.88f,h*.22f); lineTo(w*.92f,h*.17f)
                }
                drawPath(arrow, cyan, style=androidx.compose.ui.graphics.drawscope.Stroke(width=3f, cap=StrokeCap.Round))
            }
            Text(if (language == AppLanguage.SPANISH) "Observa el movimiento y hazlo despacio, dentro de un rango cómodo." else "Watch the movement and go slowly, within a comfortable range.", color = Color(0xFFA9B8D0), fontSize = 10.sp)
        }
    }
}
