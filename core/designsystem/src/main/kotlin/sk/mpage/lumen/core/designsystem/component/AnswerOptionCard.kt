package sk.mpage.lumen.core.designsystem.component

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import sk.mpage.lumen.core.designsystem.icon.LumoraIcons
import sk.mpage.lumen.core.designsystem.modifier.pressScale
import sk.mpage.lumen.core.designsystem.modifier.shake
import sk.mpage.lumen.core.designsystem.preview.PreviewSurface
import sk.mpage.lumen.core.designsystem.theme.Lumora

public enum class AnswerState {
    IDLE,
    CORRECT,
    WRONG,
    REVEALED_CORRECT,
    DISABLED,
}

@Composable
public fun AnswerOptionCard(
    letter: String,
    text: String,
    state: AnswerState,
    onClick: () -> Unit,
    description: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    stateDescription: String? = null,
    minHeight: Dp = Lumora.sizes.xl,
    compact: Boolean = false,
) {
    val style = state.style()
    val gap = if (compact) Lumora.spacing.sm else Lumora.spacing.md
    val scheme = MaterialTheme.colorScheme
    val interactionSource = remember { MutableInteractionSource() }
    val pop = remember { Animatable(1f) }
    val motion = Lumora.motion
    LaunchedEffect(state) {
        if (state == AnswerState.CORRECT && !motion.isReduced) {
            pop.snapTo(POP_SCALE)
            pop.animateTo(1f, motion.correctPop())
        }
    }
    val halo = Lumora.colors.success
    val cardShape = MaterialTheme.shapes.medium
    Card(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interactionSource,
        modifier =
            modifier
                .shake(state == AnswerState.WRONG)
                .pressScale(interactionSource)
                .graphicsLayer {
                    scaleX = pop.value
                    scaleY = pop.value
                }.drawBehind {
                    if (state == AnswerState.CORRECT) {
                        val spread = HALO_WIDTH.toPx()
                        val outline =
                            cardShape.createOutline(
                                Size(size.width + spread * 2, size.height + spread * 2),
                                layoutDirection,
                                this,
                            )
                        translate(-spread, -spread) { drawOutline(outline, halo.copy(alpha = HALO_ALPHA)) }
                    }
                }.fillMaxWidth()
                .heightIn(min = minHeight)
                .clearAndSetSemantics {
                    role = Role.RadioButton
                    selected = state == AnswerState.CORRECT || state == AnswerState.WRONG
                    contentDescription = description
                    if (enabled) {
                        onClick {
                            onClick()
                            true
                        }
                    } else {
                        disabled()
                    }
                    stateDescription?.let { this.stateDescription = it }
                },
        shape = cardShape,
        colors =
            CardDefaults.cardColors(
                containerColor = style.container,
                contentColor = style.content,
                disabledContainerColor = style.container,
                disabledContentColor = style.content,
            ),
        border = style.border,
    ) {
        Row(
            modifier = Modifier.fillMaxSize().heightIn(min = minHeight).padding(gap),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(gap),
        ) {
            Surface(
                shape = CircleShape,
                color = if (state == AnswerState.IDLE) scheme.primaryContainer else Color.Transparent,
                contentColor = if (state == AnswerState.IDLE) scheme.onPrimaryContainer else style.content,
                border = if (state == AnswerState.IDLE) null else BorderStroke(1.dp, style.content),
                modifier = Modifier.size(if (compact) Lumora.sizes.xs else Lumora.sizes.sm),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = letter,
                        style =
                            if (compact) MaterialTheme.typography.labelMedium else MaterialTheme.typography.labelLarge,
                    )
                }
            }
            Text(
                text = text,
                style = if (compact) MaterialTheme.typography.bodyMedium else MaterialTheme.typography.bodyLarge,
                modifier = Modifier.weight(1f),
            )
            Box(Modifier.size(Lumora.sizes.xs)) {
                if (style.icon != null) {
                    Icon(
                        painterResource(style.icon),
                        contentDescription = null,
                        modifier = Modifier.size(Lumora.sizes.xs),
                    )
                }
            }
        }
    }
}

private const val POP_SCALE = 1.04f
private const val HALO_ALPHA = 0.25f
private val HALO_WIDTH = 4.dp

private data class AnswerStyle(
    val container: Color,
    val content: Color,
    val border: BorderStroke?,
    @param:DrawableRes val icon: Int?,
)

@Composable
private fun AnswerState.style(): AnswerStyle {
    val scheme = MaterialTheme.colorScheme
    val semantic = Lumora.colors
    val frost = Lumora.glass.frost.tint
    return when (this) {
        AnswerState.IDLE -> {
            AnswerStyle(frost, scheme.onSurface, BorderStroke(1.dp, scheme.outlineVariant), null)
        }

        AnswerState.CORRECT -> {
            AnswerStyle(
                semantic.successContainer,
                semantic.onSuccessContainer,
                BorderStroke(2.dp, semantic.success),
                LumoraIcons.CheckCircle,
            )
        }

        AnswerState.WRONG -> {
            AnswerStyle(
                scheme.errorContainer,
                scheme.onErrorContainer,
                BorderStroke(2.dp, scheme.error),
                LumoraIcons.Cancel,
            )
        }

        AnswerState.REVEALED_CORRECT -> {
            AnswerStyle(
                semantic.successContainer.copy(alpha = 0.6f),
                semantic.onSuccessContainer,
                BorderStroke(1.dp, semantic.success),
                LumoraIcons.CheckCircle,
            )
        }

        AnswerState.DISABLED -> {
            AnswerStyle(frost.copy(alpha = 0.5f), scheme.onSurface.copy(alpha = 0.38f), null, null)
        }
    }
}

@PreviewLightDark
@Composable
private fun AnswerOptionCardPreview() {
    PreviewSurface {
        Column(
            modifier = Modifier.padding(Lumora.spacing.lg),
            verticalArrangement = Arrangement.spacedBy(Lumora.spacing.md),
        ) {
            AnswerState.entries.forEachIndexed { index, state ->
                AnswerOptionCard(
                    letter = ('A' + index).toString(),
                    text = state.name.lowercase().replace('_', ' '),
                    state = state,
                    onClick = {},
                    description = state.name,
                )
            }
        }
    }
}
