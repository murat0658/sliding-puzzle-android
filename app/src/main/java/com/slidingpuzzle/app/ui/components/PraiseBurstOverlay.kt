package com.slidingpuzzle.app.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.slidingpuzzle.app.presentation.PraiseEvent
import com.slidingpuzzle.app.presentation.PraiseKind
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
    val scale = remember { Animatable(0.92f) }
    val alpha = remember { Animatable(0f) }

    LaunchedEffect(event?.id) {
        val next = event ?: return@LaunchedEffect
        displayed = next
        drift.snapTo(8f)
        scale.snapTo(0.92f)
        alpha.snapTo(0f)
        alpha.animateTo(1f, tween(160, easing = FastOutSlowInEasing))
        scale.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioNoBouncy,
                stiffness = Spring.StiffnessMediumLow,
            ),
        )
        drift.animateTo(
            targetValue = -28f,
            animationSpec = tween(durationMillis = 980, easing = FastOutSlowInEasing),
        )
        alpha.animateTo(0f, tween(240, easing = FastOutSlowInEasing))
        displayed = null
        onFinished()
    }

    val current = displayed ?: return

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Box(
            modifier = Modifier
                .padding(top = 108.dp)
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
                    secondary = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.size(200.dp),
                )
            }
            val chipColor = when (current.kind) {
                PraiseKind.Win, PraiseKind.Brilliant -> MaterialTheme.colorScheme.secondaryContainer
                PraiseKind.Excellent -> MaterialTheme.colorScheme.tertiaryContainer
                PraiseKind.Awesome -> MaterialTheme.colorScheme.primaryContainer
            }
            val textColor = when (current.kind) {
                PraiseKind.Win, PraiseKind.Brilliant -> MaterialTheme.colorScheme.onSecondaryContainer
                PraiseKind.Excellent -> MaterialTheme.colorScheme.onTertiaryContainer
                PraiseKind.Awesome -> MaterialTheme.colorScheme.onPrimaryContainer
            }
            Text(
                text = current.label,
                modifier = Modifier
                    .background(
                        brush = Brush.verticalGradient(
                            listOf(
                                chipColor.copy(alpha = 0.95f),
                                chipColor.copy(alpha = 0.82f),
                            ),
                        ),
                        shape = RoundedCornerShape(999.dp),
                    )
                    .padding(horizontal = 18.dp, vertical = 10.dp),
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = when (current.kind) {
                        PraiseKind.Win -> 22.sp
                        PraiseKind.Brilliant -> 20.sp
                        else -> 18.sp
                    },
                ),
                color = textColor,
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
        List(14) {
            SparkSeed(
                angle = Random.nextFloat() * Math.PI.toFloat() * 2f,
                distance = 36f + Random.nextFloat() * 70f,
                radius = 2.5f + Random.nextFloat() * 3f,
                useSecondary = Random.nextBoolean(),
            )
        }
    }

    LaunchedEffect(Unit) {
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 780, easing = LinearEasing),
        )
    }

    Canvas(modifier = modifier) {
        val t = progress.value
        val cx = size.width / 2f
        val cy = size.height / 2f
        seeds.forEach { spark ->
            val ease = FastOutSlowInEasing.transform(t)
            val reach = spark.distance * ease
            val x = cx + cos(spark.angle) * reach
            val y = cy + sin(spark.angle) * reach
            val a = (1f - t).coerceIn(0f, 1f) * 0.85f
            drawCircle(
                color = (if (spark.useSecondary) secondary else accent).copy(alpha = a),
                radius = spark.radius * (1.1f - t * 0.45f),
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
