package com.slidingpuzzle.app.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.slidingpuzzle.app.presentation.PraiseEvent
import com.slidingpuzzle.app.presentation.PraiseKind
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun PraiseBurstOverlay(
    event: PraiseEvent?,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var displayed by remember { mutableStateOf<PraiseEvent?>(null) }
    val drift = remember { Animatable(0f) }
    val scale = remember { Animatable(0.55f) }
    val alpha = remember { Animatable(0f) }

    LaunchedEffect(event?.id) {
        val next = event ?: return@LaunchedEffect
        displayed = next
        drift.snapTo(0f)
        scale.snapTo(0.55f)
        alpha.snapTo(0f)
        alpha.animateTo(1f, tween(120))
        scale.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMediumLow,
            ),
        )
        drift.animateTo(
            targetValue = -42f,
            animationSpec = tween(durationMillis = 1_100, easing = FastOutSlowInEasing),
        )
        alpha.animateTo(0f, tween(220))
        displayed = null
        onFinished()
    }

    val current = displayed ?: return

    // Shown only while animating so it never blocks the board when idle.
    // Anchored high so praise doesn't bury the middle of the board.
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Box(
            modifier = Modifier
                .padding(top = 120.dp)
                .offset(y = drift.value.dp)
                .graphicsLayer {
                    this.alpha = alpha.value
                    scaleX = scale.value
                    scaleY = scale.value
                },
            contentAlignment = Alignment.Center,
        ) {
            if (current.kind == PraiseKind.Win || current.kind == PraiseKind.Brilliant) {
                SparkBurst(
                    accent = MaterialTheme.colorScheme.primary,
                    secondary = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(220.dp),
                )
            }
            Text(
                text = current.label,
                modifier = Modifier.padding(horizontal = 16.dp),
                style = MaterialTheme.typography.displaySmall.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = when (current.kind) {
                        PraiseKind.Win -> 42.sp
                        PraiseKind.Brilliant -> 38.sp
                        else -> 34.sp
                    },
                    shadow = Shadow(
                        color = Color.Black.copy(alpha = 0.35f),
                        offset = Offset(0f, 4f),
                        blurRadius = 12f,
                    ),
                ),
                color = when (current.kind) {
                    PraiseKind.Win, PraiseKind.Brilliant -> MaterialTheme.colorScheme.secondary
                    PraiseKind.Excellent -> MaterialTheme.colorScheme.tertiary
                    PraiseKind.Awesome -> MaterialTheme.colorScheme.primary
                },
            )
        }
    }
}

@Composable
private fun SparkBurst(
    accent: Color,
    secondary: Color,
    modifier: Modifier = Modifier,
) {
    val progress = remember { Animatable(0f) }
    val seeds = remember {
        List(18) {
            SparkSeed(
                angle = Random.nextFloat() * Math.PI.toFloat() * 2f,
                distance = 48f + Random.nextFloat() * 90f,
                radius = 3.5f + Random.nextFloat() * 4f,
                useSecondary = Random.nextBoolean(),
            )
        }
    }

    LaunchedEffect(Unit) {
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 900, easing = LinearEasing),
        )
    }

    Canvas(modifier = modifier) {
        val t = progress.value
        val cx = size.width / 2f
        val cy = size.height / 2f
        seeds.forEach { spark ->
            val reach = spark.distance * t
            val x = cx + cos(spark.angle) * reach
            val y = cy + sin(spark.angle) * reach
            val a = (1f - t).coerceIn(0f, 1f)
            drawCircle(
                color = (if (spark.useSecondary) secondary else accent).copy(alpha = a),
                radius = spark.radius * (1.15f - t * 0.4f),
                center = Offset(x, y),
            )
        }
    }
}

private data class SparkSeed(
    val angle: Float,
    val distance: Float,
    val radius: Float,
    val useSecondary: Boolean,
)
