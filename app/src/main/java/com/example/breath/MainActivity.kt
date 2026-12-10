package com.example.breath

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val SkyBackground = Color(0xFFE3F4FD)
private val SkyLight = Color(0xFFB3E5FC)
private val SkyMid = Color(0xFF81D4FA)
private val SkyDeep = Color(0xFF0288D1)
private val TextDark = Color(0xFF01579B)

enum class PhaseType(val label: String) {
    INHALE("Вдих"),
    HOLD_FULL("Затримка"),
    EXHALE("Видих"),
    HOLD_EMPTY("Затримка")
}

data class Phase(val type: PhaseType, val seconds: Int)

data class Technique(
    val name: String,
    val description: String,
    val phases: List<Phase>
)

val techniques = listOf(
    Technique(
        name = "Квадратне дихання",
        description = "Вдих, затримка, видих і затримка по 4 секунди. Допомагає зосередитись і заспокоїтись.",
        phases = listOf(
            Phase(PhaseType.INHALE, 4),
            Phase(PhaseType.HOLD_FULL, 4),
            Phase(PhaseType.EXHALE, 4),
            Phase(PhaseType.HOLD_EMPTY, 4)
        )
    ),
    Technique(
        name = "4-7-8",
        description = "Вдих 4 с, затримка 7 с, повільний видих 8 с. Добре підходить перед сном.",
        phases = listOf(
            Phase(PhaseType.INHALE, 4),
            Phase(PhaseType.HOLD_FULL, 7),
            Phase(PhaseType.EXHALE, 8)
        )
    ),
    Technique(
        name = "Рівне дихання",
        description = "Вдих і видих по 5 секунд без затримок. Простий ритм для розслаблення.",
        phases = listOf(
            Phase(PhaseType.INHALE, 5),
            Phase(PhaseType.EXHALE, 5)
        )
    ),
    Technique(
        name = "Довгий видих",
        description = "Вдих 4 с, видих 6 с. Подовжений видих знижує напруження.",
        phases = listOf(
            Phase(PhaseType.INHALE, 4),
            Phase(PhaseType.EXHALE, 6)
        )
    ),
    Technique(
        name = "Релакс 4-2-6",
        description = "Вдих 4 с, коротка пауза 2 с, видих 6 с. М'який ритм для відпочинку.",
        phases = listOf(
            Phase(PhaseType.INHALE, 4),
            Phase(PhaseType.HOLD_FULL, 2),
            Phase(PhaseType.EXHALE, 6)
        )
    )
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = lightColorScheme(
                    primary = SkyDeep,
                    background = SkyBackground,
                    surface = Color.White,
                    onBackground = TextDark
                )
            ) {
                BreathingScreen()
            }
        }
    }
}

private const val MIN_SCALE = 0.45f
private const val MAX_SCALE = 1f

@Composable
fun BreathingScreen() {
    var selected by remember { mutableStateOf(techniques.first()) }
    var running by remember { mutableStateOf(false) }
    var phaseText by remember { mutableStateOf("Готові?") }
    var secondsLeft by remember { mutableIntStateOf(0) }
    var cycles by remember { mutableIntStateOf(0) }
    val scale = remember { Animatable(MIN_SCALE) }

    LaunchedEffect(running, selected) {
        if (!running) {
            phaseText = "Готові?"
            secondsLeft = 0
            scale.animateTo(MIN_SCALE, tween(600, easing = FastOutSlowInEasing))
            return@LaunchedEffect
        }
        cycles = 0
        while (true) {
            for (phase in selected.phases) {
                phaseText = phase.type.label
                val durationMs = phase.seconds * 1000
                coroutineScope {
                    launch {
                        when (phase.type) {
                            PhaseType.INHALE ->
                                scale.animateTo(MAX_SCALE, tween(durationMs, easing = FastOutSlowInEasing))
                            PhaseType.EXHALE ->
                                scale.animateTo(MIN_SCALE, tween(durationMs, easing = FastOutSlowInEasing))
                            else -> delay(durationMs.toLong())
                        }
                    }
                    launch {
                        for (s in phase.seconds downTo 1) {
                            secondsLeft = s
                            delay(1000)
                        }
                    }
                }
            }
            cycles++
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(SkyBackground, Color(0xFFF5FBFF))))
            .systemBarsPadding()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Дихання",
            fontSize = 28.sp,
            fontWeight = FontWeight.SemiBold,
            color = TextDark
        )

        Spacer(Modifier.height(16.dp))

        // Вибір техніки (випадаючий список)
        var expanded by remember { mutableStateOf(false) }
        Box(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color.White)
                    .border(1.dp, SkyMid, RoundedCornerShape(20.dp))
                    .clickable { expanded = true }
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = selected.name,
                    color = TextDark,
                    fontWeight = FontWeight.Medium,
                    fontSize = 18.sp
                )
                Text(text = "▼", color = SkyDeep, fontSize = 14.sp)
            }
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier.background(Color.White)
            ) {
                techniques.forEach { t ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = t.name,
                                color = TextDark,
                                fontSize = 17.sp,
                                fontWeight = if (t == selected) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        onClick = {
                            running = false
                            selected = t
                            expanded = false
                        }
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        Text(
            text = selected.description,
            color = TextDark.copy(alpha = 0.75f),
            fontSize = 14.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        // Коло
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(300.dp)) {
                val maxRadius = size.minDimension / 2f
                val center = Offset(size.width / 2f, size.height / 2f)
                drawCircle(
                    color = SkyMid.copy(alpha = 0.5f),
                    radius = maxRadius,
                    center = center,
                    style = Stroke(width = 3.dp.toPx())
                )
                drawCircle(
                    color = SkyLight.copy(alpha = 0.5f),
                    radius = maxRadius * scale.value * 1.08f,
                    center = center
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFFE1F5FE), SkyMid),
                        center = center,
                        radius = maxRadius * scale.value
                    ),
                    radius = maxRadius * scale.value,
                    center = center
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = phaseText,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Medium,
                    color = TextDark
                )
                if (running && secondsLeft > 0) {
                    Text(
                        text = secondsLeft.toString(),
                        fontSize = 56.sp,
                        fontWeight = FontWeight.Light,
                        color = TextDark
                    )
                }
            }
        }

        Text(
            text = if (running) "Циклів завершено: $cycles" else " ",
            color = TextDark.copy(alpha = 0.7f)
        )

        Spacer(Modifier.height(12.dp))

        Button(
            onClick = { running = !running },
            colors = ButtonDefaults.buttonColors(containerColor = SkyDeep),
            shape = RoundedCornerShape(28.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
        ) {
            Text(
                text = if (running) "Зупинити" else "Почати",
                fontSize = 18.sp,
                color = Color.White
            )
        }
    }
}