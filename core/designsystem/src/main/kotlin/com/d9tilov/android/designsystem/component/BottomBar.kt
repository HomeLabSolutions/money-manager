package com.d9tilov.android.designsystem.component

import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

private const val BOTTOM_BAR_FADE_DURATION_MS = 200

/**
 * Extra bottom clearance (above system navigation bars) occupied by the floating bottom bar
 * on root tab screens. Defaults to `0.dp` when no floating bottom bar is present.
 */
val LocalBottomBarPadding = compositionLocalOf { 0.dp }

/** Bottom space for content that scrolls behind both the floating bar and system navigation. */
@Composable
fun bottomBarContentPadding(): Dp =
    WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + LocalBottomBarPadding.current

/**
 * Describes a single destination of [MmBottomBar].
 */
@Stable
data class MmBottomBarItem(
    val icon: ImageVector,
    val selectedIcon: ImageVector,
    @param:StringRes val labelRes: Int,
)

/**
 * Floating liquid-glass bottom bar that slides in/out depending on [visible].
 *
 * @param selectedIndex index of the selected item, or a negative value when none of the items is
 * selected (e.g. a nested screen is opened); the last valid selection is kept in that case.
 */
@Composable
fun MmFloatingBottomBar(
    visible: Boolean,
    items: List<MmBottomBarItem>,
    selectedIndex: Int,
    onItemClick: (index: Int) -> Unit,
    backdrop: MmNavigationBackdrop,
    modifier: Modifier = Modifier,
    barModifier: Modifier = Modifier,
) {
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter =
            slideInVertically(
                initialOffsetY = { fullHeight -> fullHeight },
                animationSpec =
                    spring(
                        dampingRatio = Spring.DampingRatioNoBouncy,
                        stiffness = Spring.StiffnessMediumLow,
                    ),
            ) + fadeIn(animationSpec = tween(durationMillis = BOTTOM_BAR_FADE_DURATION_MS)),
        exit =
            slideOutVertically(
                targetOffsetY = { fullHeight -> fullHeight },
                animationSpec = tween(durationMillis = BOTTOM_BAR_FADE_DURATION_MS),
            ) + fadeOut(animationSpec = tween(durationMillis = BOTTOM_BAR_FADE_DURATION_MS)),
        content = {
            MmBottomBar(
                items = items,
                selectedIndex = selectedIndex,
                onItemClick = onItemClick,
                backdrop = backdrop,
                modifier = barModifier,
            )
        },
    )
}

@Composable
fun MmBottomBar(
    items: List<MmBottomBarItem>,
    selectedIndex: Int,
    onItemClick: (index: Int) -> Unit,
    backdrop: MmNavigationBackdrop,
    modifier: Modifier = Modifier,
) {
    var lastSelectedIndex by remember { mutableIntStateOf(selectedIndex.coerceAtLeast(0)) }
    if (selectedIndex >= 0) {
        lastSelectedIndex = selectedIndex
    }
    MmNavigationBar(
        modifier = modifier,
        selectedItemIndex = lastSelectedIndex,
        itemCount = items.size,
        backdrop = backdrop,
        content = {
            items.forEachIndexed { index, item ->
                MmNavigationBarItem(
                    selected = index == lastSelectedIndex,
                    onClick = { onItemClick(index) },
                    icon = {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = null,
                        )
                    },
                    selectedIcon = {
                        Icon(
                            imageVector = item.selectedIcon,
                            contentDescription = null,
                        )
                    },
                    label = {
                        Text(
                            text = stringResource(item.labelRes),
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                    alwaysShowLabel = false,
                    modifier = Modifier,
                )
            }
        },
    )
}
