package pl.velvet.recipes

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin

/** Miękka krzywa łagodzenia (jak w VelvetHome). */
val SoftEasing = CubicBezierEasing(0.37f, 0f, 0.63f, 1f)

/** Wspólne tło aplikacji: ciepły pomarańczowy gradient (odpowiednik aksamitnego tła VelvetHome). */
val AppBackground = Brush.verticalGradient(listOf(Color(0xFFE8791F), Color(0xFF8A3305)))

private val Gold = Color(0xFFFFC96B)
private val Cream = Color(0xFFFFF7E6)

/** Napis pod nazwą aplikacji na splashu. */
const val SPLASH_TAGLINE = "przepisy z Twojej kuchni"

@Composable
fun SplashScreen() {
    val appear = remember { Animatable(0f) }   // przezroczystość całości
    val scale = remember { Animatable(0.85f) } // sprężyste osadzenie
    val steam = remember { Animatable(0f) }    // pojawianie się pary

    LaunchedEffect(Unit) {
        launch { appear.animateTo(1f, tween(1800, easing = SoftEasing)) }
        launch {
            scale.animateTo(
                1f,
                spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow)
            )
        }
        launch {
            steam.animateTo(
                1f,
                tween(durationMillis = 1200, delayMillis = 2000, easing = FastOutSlowInEasing)
            )
        }
    }

    // Delikatne falowanie pary, gdy już się pojawi
    val sway by rememberInfiniteTransition(label = "sway").animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(3200, easing = LinearEasing)),
        label = "sway"
    )

    Box(
        modifier = Modifier.fillMaxSize().background(AppBackground),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.graphicsLayer {
                alpha = appear.value
                scaleX = scale.value
                scaleY = scale.value
            }
        ) {
            Canvas(modifier = Modifier.size(160.dp)) { drawPot(steam.value, sway) }
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = "Velvet Recipes",
                fontSize = 34.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.5.sp,
                maxLines = 1,
                color = Cream
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = SPLASH_TAGLINE,
                fontSize = 14.sp,
                letterSpacing = 1.sp,
                color = Gold.copy(alpha = 0.95f)
            )
        }
    }
}

/** Garnek rysowany w układzie współrzędnych 108×108 – te same kształty co ikona aplikacji. */
private fun DrawScope.drawPot(steam: Float, sway: Float) {
    val s = size.width / 108f
    withTransform({
        scale(s, s, Offset.Zero)
        translate(0f, 4f)
        scale(0.9f, 0.9f, Offset(54f, 54f))
    }) {
        // Korpus
        val body = Path().apply {
            moveTo(32f, 52f)
            lineTo(76f, 52f)
            lineTo(76f, 68f)
            cubicTo(76f, 75.73f, 69.73f, 82f, 62f, 82f)
            lineTo(46f, 82f)
            cubicTo(38.27f, 82f, 32f, 75.73f, 32f, 68f)
            close()
        }
        drawPath(
            path = body,
            brush = Brush.verticalGradient(
                listOf(Color(0xFF7A2C04), Color(0xFF3E1502)),
                startY = 52f, endY = 82f
            )
        )
        // Złoty pasek na korpusie
        drawLine(Gold.copy(alpha = 0.55f), Offset(32f, 66f), Offset(76f, 66f), strokeWidth = 1.2f)
        // Złota obręcz
        drawRoundRect(
            color = Gold,
            topLeft = Offset(30f, 48f),
            size = Size(48f, 5f),
            cornerRadius = CornerRadius(2.5f)
        )
        // Uchwyty
        val handleStyle = Stroke(width = 2.2f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        val left = Path().apply {
            moveTo(32f, 56f); lineTo(26f, 56f)
            cubicTo(22.5f, 56f, 22.5f, 62f, 26f, 62f)
            lineTo(32f, 62f)
        }
        val right = Path().apply {
            moveTo(76f, 56f); lineTo(82f, 56f)
            cubicTo(85.5f, 56f, 85.5f, 62f, 82f, 62f)
            lineTo(76f, 62f)
        }
        drawPath(left, Gold, style = handleStyle)
        drawPath(right, Gold, style = handleStyle)

        // Para – trzy smugi pojawiają się kolejno i lekko się kołyszą
        val strands = listOf(
            Path().apply {
                moveTo(45f, 45f); cubicTo(41f, 40f, 49f, 36f, 45f, 31f); cubicTo(42f, 27f, 47f, 24f, 45f, 21f)
            },
            Path().apply {
                moveTo(54f, 45f); cubicTo(50f, 39f, 58f, 35f, 54f, 29f); cubicTo(51f, 24f, 56f, 21f, 54f, 16f)
            },
            Path().apply {
                moveTo(63f, 45f); cubicTo(59f, 40f, 67f, 36f, 63f, 31f); cubicTo(60f, 27f, 65f, 24f, 63f, 21f)
            }
        )
        val steamStyle = Stroke(width = 2.4f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        strands.forEachIndexed { i, p ->
            val a = (steam * 1.6f - i * 0.3f).coerceIn(0f, 1f)
            val dx = sin(sway + i * 1.7f) * 1.4f * steam
            translate(dx, (1f - a) * 6f) {
                drawPath(p, Cream.copy(alpha = 0.92f * a), style = steamStyle)
            }
        }
    }
}
