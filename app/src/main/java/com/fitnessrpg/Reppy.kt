package com.fitnessrpg

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.random.Random

private val ReppyOrange = Color(0xFFFFA34D)
private val ReppyDark = Color(0xFFB95E32)
private val ReppyScarf = Color(0xFF42D5D0)
private val ReppyInk = Color(0xFF263047)
private val ReppyCream = Color(0xFFFFE7C5)

/** Mascota original dibujada en Compose: no necesita imágenes ni conexión. */
@Composable
fun ReppyCompanion(xp: Int, celebrationToken: Int, language: AppLanguage) {
    var exercising by remember { mutableStateOf(false) }
    var celebrating by remember { mutableStateOf(false) }
    var greeting by remember { mutableStateOf(tr(language, "reppy_hello")) }

    LaunchedEffect(language) {
        exercising = false
        greeting = tr(language, "reppy_hello")
        while (true) {
            delay(Random.nextLong(14000L, 24000L))
            exercising = true
            greeting = tr(language, "reppy_small_set")
            delay(3600L)
            exercising = false
            greeting = tr(language, "reppy_rest")
        }
    }
    LaunchedEffect(celebrationToken) {
        if (celebrationToken > 0) {
            celebrating = true
            greeting = tr(language, "reppy_done")
            delay(2200L)
            celebrating = false
            greeting = tr(language, "reppy_next")
        }
    }

    val transition = rememberInfiniteTransition(label = "reppy")
    val bob by transition.animateFloat(
        initialValue = 0f, targetValue = 5f,
        animationSpec = infiniteRepeatable(tween(900, easing = LinearEasing), RepeatMode.Reverse),
        label = "bob"
    )
    val lift by transition.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(650), RepeatMode.Reverse),
        label = "lift"
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF18253A)),
        elevation = CardDefaults.cardElevation(defaultElevation = 5.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Canvas(Modifier.size(width = 142.dp, height = 142.dp)) {
                val scale = minOf(size.width / 240f, size.height / 220f)
                val left = (size.width - 240f * scale) / 2f
                val top = (size.height - 220f * scale) / 2f
                withTransform({
                    translate(left, top + if (celebrating) -bob else bob)
                    scale(scale, scale, Offset.Zero)
                }) {
                    val tail = Path().apply {
                        moveTo(158f, 157f)
                        cubicTo(218f, 175f, 207f, 112f, 183f, 120f)
                    }
                    drawPath(tail, ReppyOrange, style = Stroke(width = 13f, cap = StrokeCap.Round))
                    drawOval(ReppyOrange, topLeft = Offset(69f, 112f), size = Size(105f, 86f))
                    drawRoundRect(ReppyDark, Offset(84f, 169f), Size(31f, 25f), androidx.compose.ui.geometry.CornerRadius(12f))
                    drawRoundRect(ReppyDark, Offset(133f, 169f), Size(31f, 25f), androidx.compose.ui.geometry.CornerRadius(12f))
                    val ears = Path().apply {
                        moveTo(66f, 61f); lineTo(72f, 13f); lineTo(111f, 47f); close()
                        moveTo(130f, 47f); lineTo(169f, 13f); lineTo(176f, 65f); close()
                    }
                    drawPath(ears, ReppyOrange)
                    val innerEars = Path().apply {
                        moveTo(77f, 48f); lineTo(80f, 27f); lineTo(101f, 48f); close()
                        moveTo(141f, 48f); lineTo(163f, 27f); lineTo(165f, 51f); close()
                    }
                    drawPath(innerEars, ReppyDark)
                    drawCircle(ReppyOrange, 62f, Offset(121f, 76f))
                    drawCircle(ReppyCream, 8f, Offset(78f, 54f))
                    drawCircle(ReppyCream, 8f, Offset(162f, 54f))
                    drawCircle(Color.White, 7f, Offset(101f, 77f))
                    drawCircle(Color.White, 7f, Offset(140f, 77f))
                    drawCircle(ReppyInk, 3.8f, Offset(103f, 78f))
                    drawCircle(ReppyInk, 3.8f, Offset(138f, 78f))
                    drawCircle(Color.White, 2.2f, Offset(104f, 75f))
                    drawCircle(Color.White, 2.2f, Offset(139f, 75f))
                    drawCircle(Color(0xFFFFC2A5), 6f, Offset(88f, 91f))
                    drawCircle(Color(0xFFFFC2A5), 6f, Offset(154f, 91f))
                    drawCircle(ReppyInk, 4f, Offset(121f, 94f))
                    drawLine(ReppyInk, Offset(73f, 98f), Offset(49f, 94f), 1.8f, cap = StrokeCap.Round)
                    drawLine(ReppyInk, Offset(74f, 105f), Offset(51f, 109f), 1.8f, cap = StrokeCap.Round)
                    drawLine(ReppyInk, Offset(169f, 98f), Offset(193f, 94f), 1.8f, cap = StrokeCap.Round)
                    drawLine(ReppyInk, Offset(168f, 105f), Offset(191f, 109f), 1.8f, cap = StrokeCap.Round)
                    drawLine(ReppyInk, Offset(121f, 97f), Offset(114f, 103f), 2.5f, cap = StrokeCap.Round)
                    drawLine(ReppyInk, Offset(121f, 97f), Offset(128f, 103f), 2.5f, cap = StrokeCap.Round)
                    drawOval(ReppyCream.copy(alpha = .55f), Offset(96f, 137f), Size(51f, 45f))
                    drawCircle(ReppyOrange, 7f, Offset(84f, 188f))
                    drawCircle(ReppyOrange, 7f, Offset(155f, 188f))
                    drawRoundRect(ReppyScarf, Offset(77f, 112f), Size(91f, 18f), androidx.compose.ui.geometry.CornerRadius(8f))
                    drawRoundRect(ReppyScarf, Offset(145f, 119f), Size(18f, 48f), androidx.compose.ui.geometry.CornerRadius(7f))
                    drawCircle(Color(0xFFB5FFF0), 3f, Offset(90f, 121f))
                    drawLine(ReppyDark, Offset(78f, 137f), Offset(57f, 154f), 12f, cap = StrokeCap.Round)
                    if (exercising) {
                        val y = 142f - 20f * lift
                        drawLine(ReppyDark, Offset(164f, 137f), Offset(190f, y), 11f, cap = StrokeCap.Round)
                        rotate(-12f + 24f * lift, Offset(193f, y)) {
                            drawRoundRect(Color(0xFF9BA9C8), Offset(184f, y - 5f), Size(27f, 10f), androidx.compose.ui.geometry.CornerRadius(4f))
                            drawRoundRect(Color(0xFF647493), Offset(179f, y - 11f), Size(7f, 22f), androidx.compose.ui.geometry.CornerRadius(3f))
                            drawRoundRect(Color(0xFF647493), Offset(209f, y - 11f), Size(7f, 22f), androidx.compose.ui.geometry.CornerRadius(3f))
                        }
                    } else {
                        drawLine(ReppyDark, Offset(164f, 137f), Offset(183f, 153f), 12f, cap = StrokeCap.Round)
                    }
                    if (celebrating) {
                        drawCircle(Color(0xFFFFD166), 7f, Offset(45f, 42f))
                        drawCircle(Color(0xFFFFD166), 5f, Offset(193f, 51f))
                    }
                }
            }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text("REPPY", color = ReppyScarf, fontSize = 11.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
                Text(
                    when {
                        celebrating -> tr(language, "reppy_success")
                        exercising -> tr(language, "reppy_set")
                        else -> greeting
                    },
                    color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold
                )
                Text(
                    if (exercising) tr(language, "reppy_working") else tr(language, "reppy_companion") + (xp / 100 + 1),
                    color = Color(0xFFA9B8D0), fontSize = 11.sp
                )
            }
        }
    }
}
