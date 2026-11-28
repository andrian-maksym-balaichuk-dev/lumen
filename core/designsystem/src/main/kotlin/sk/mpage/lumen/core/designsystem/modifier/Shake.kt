package sk.mpage.lumen.core.designsystem.modifier

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.keyframes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import sk.mpage.lumen.core.designsystem.theme.Lumora

@Composable
public fun Modifier.shake(active: Boolean): Modifier {
    val reduced = Lumora.motion.isReduced
    val offset = remember { Animatable(0f) }
    LaunchedEffect(active) {
        if (!active || reduced) {
            offset.snapTo(0f)
            return@LaunchedEffect
        }
        offset.animateTo(
            targetValue = 0f,
            animationSpec =
                keyframes {
                    durationMillis = SHAKE_MS
                    -1f at 60
                    1f at 120
                    -0.7f at 180
                    0.7f at 240
                    -0.3f at 300
                },
        )
    }
    return graphicsLayer { translationX = offset.value * SHAKE_DISTANCE.toPx() }
}

private const val SHAKE_MS = 360
private val SHAKE_DISTANCE = 8.dp
