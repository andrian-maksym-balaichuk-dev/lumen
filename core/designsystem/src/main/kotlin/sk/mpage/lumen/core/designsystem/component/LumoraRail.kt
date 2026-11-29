package sk.mpage.lumen.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import sk.mpage.lumen.core.designsystem.icon.LumoraIcons
import sk.mpage.lumen.core.designsystem.preview.PreviewSurface
import sk.mpage.lumen.core.designsystem.theme.Lumora

@Composable
public fun LumoraRail(
    items: List<LumoraDockItem>,
    selectedIndex: Int,
    onItemSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier =
            modifier
                .windowInsetsPadding(
                    WindowInsets.safeDrawing.only(WindowInsetsSides.Vertical + WindowInsetsSides.Start),
                ).padding(Lumora.spacing.md),
        contentAlignment = Alignment.Center,
    ) {
        GlassSurface(shape = MaterialTheme.shapes.extraLarge) {
            Column(
                modifier = Modifier.padding(Lumora.spacing.sm).selectableGroup(),
                verticalArrangement = Arrangement.spacedBy(Lumora.spacing.sm),
            ) {
                items.forEachIndexed { index, item ->
                    NavigationRailItem(
                        selected = index == selectedIndex,
                        onClick = { onItemSelected(index) },
                        colors =
                            NavigationRailItemDefaults.colors(
                                indicatorColor = Color.Transparent,
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                            ),
                        icon = {
                            BadgedBox(
                                badge = {
                                    if (item.badgeDescription != null) {
                                        Badge(
                                            containerColor = Lumora.colors.streakFlame,
                                            modifier =
                                                Modifier.semantics {
                                                    contentDescription = item.badgeDescription
                                                },
                                        )
                                    }
                                },
                            ) {
                                Icon(
                                    painter = painterResource(item.iconRes),
                                    contentDescription = null,
                                    modifier = Modifier.size(Lumora.sizes.xs),
                                )
                            }
                        },
                        label = { Text(item.label) },
                    )
                }
            }
        }
    }
}

@Preview(widthDp = 900, heightDp = 500)
@Composable
private fun LumoraRailPreview() {
    PreviewSurface {
        Box(Modifier.fillMaxSize()) {
            LumoraRail(
                items =
                    listOf(
                        LumoraDockItem("Play", LumoraIcons.Play),
                        LumoraDockItem("History", LumoraIcons.History),
                        LumoraDockItem("Awards", LumoraIcons.Awards, badgeDescription = "Streak at risk"),
                        LumoraDockItem("Profile", LumoraIcons.Profile),
                    ),
                selectedIndex = 0,
                onItemSelected = {},
                modifier = Modifier.align(Alignment.CenterStart),
            )
        }
    }
}
