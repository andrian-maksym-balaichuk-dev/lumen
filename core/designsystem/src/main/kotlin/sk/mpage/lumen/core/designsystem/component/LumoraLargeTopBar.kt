package sk.mpage.lumen.core.designsystem.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.ZeroCornerSize
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import sk.mpage.lumen.core.designsystem.layout.LumoraWindow
import sk.mpage.lumen.core.designsystem.preview.LumoraPreviews
import sk.mpage.lumen.core.designsystem.preview.PreviewSurface
import sk.mpage.lumen.core.designsystem.theme.Lumora
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
public fun LumoraLargeTopBar(
    title: String,
    scrollBehavior: TopAppBarScrollBehavior,
    modifier: Modifier = Modifier,
    navigationIcon: @Composable () -> Unit = {},
    actions: @Composable RowScope.() -> Unit = {},
) {
    val state = scrollBehavior.state
    val hasLargeTitle = !LumoraWindow.isCompactHeight
    val largeTitleHeight = if (hasLargeTitle) Lumora.sizes.lg else 0.dp
    val limit = with(LocalDensity.current) { -largeTitleHeight.toPx() }
    SideEffect { if (state.heightOffsetLimit != limit) state.heightOffsetLimit = limit }
    val collapsed = { if (hasLargeTitle) state.collapsedFraction else 1f }
    val shape = MaterialTheme.shapes.extraLarge.copy(topStart = ZeroCornerSize, topEnd = ZeroCornerSize)
    val color = MaterialTheme.colorScheme.onBackground

    Box(modifier.fillMaxWidth()) {
        GlassSurface(
            modifier =
                Modifier
                    .matchParentSize()
                    .graphicsLayer { alpha = maxOf(state.collapsedFraction, state.overlappedFraction) },
            material = if (LocalHazeState.current != null) Lumora.glass.thin else Lumora.glass.thick,
            shape = shape,
        ) {}
        CompositionLocalProvider(LocalContentColor provides color) {
            Column(Modifier.windowInsetsPadding(TopAppBarDefaults.windowInsets)) {
                Box(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .height(Lumora.sizes.md)
                            .padding(horizontal = Lumora.spacing.xs),
                ) {
                    Box(Modifier.align(Alignment.CenterStart)) { navigationIcon() }
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier =
                            Modifier
                                .align(Alignment.Center)
                                .padding(horizontal = Lumora.sizes.xxxl)
                                .graphicsLayer { alpha = collapsed() }
                                .then(
                                    if (hasLargeTitle) {
                                        Modifier.clearAndSetSemantics {}
                                    } else {
                                        Modifier.semantics { heading() }
                                    },
                                ),
                    )
                    Row(
                        modifier = Modifier.align(Alignment.CenterEnd),
                        verticalAlignment = Alignment.CenterVertically,
                        content = actions,
                    )
                }
                if (hasLargeTitle) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.headlineLarge,
                        autoSize =
                            TextAutoSize.StepBased(
                                minFontSize = MaterialTheme.typography.headlineSmall.fontSize,
                                maxFontSize = MaterialTheme.typography.headlineLarge.fontSize,
                            ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .clipToBounds()
                                .layout { measurable, constraints ->
                                    val full = largeTitleHeight.roundToPx()
                                    val visible = (full + state.heightOffset).roundToInt().coerceIn(0, full)
                                    val placeable = measurable.measure(constraints.copy(minHeight = 0))
                                    layout(placeable.width, visible) {
                                        placeable.place(0, visible - (full + placeable.height) / 2)
                                    }
                                }.graphicsLayer { alpha = 1f - state.collapsedFraction }
                                .padding(horizontal = Lumora.spacing.gutterCompact)
                                .semantics { heading() },
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@LumoraPreviews
@Composable
private fun LumoraLargeTopBarPreview() {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    PreviewSurface {
        Scaffold(
            modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
            containerColor = Color.Transparent,
            topBar = {
                LumoraLargeTopBar(
                    title = "Good evening, Ada",
                    scrollBehavior = scrollBehavior,
                    actions = {
                        IconButton(
                            onClick = {},
                        ) { AvatarImage(presetRes = null, contentDescription = null, size = Lumora.sizes.sm) }
                    },
                )
            },
        ) { padding ->
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(padding)) {
                repeat(30) { Text("Row ${it + 1}", Modifier.padding(Lumora.spacing.lg)) }
            }
        }
    }
}
