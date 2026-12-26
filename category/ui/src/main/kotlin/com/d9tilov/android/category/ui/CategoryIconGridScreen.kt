package com.d9tilov.android.category.ui

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.d9tilov.android.category.ui.vm.CategoryIconGridUiState
import com.d9tilov.android.category.ui.vm.CategoryIconGridViewModel
import com.d9tilov.android.category.ui.vm.CategorySharedViewModel
import com.d9tilov.android.designsystem.MmTopAppBar
import com.d9tilov.android.designsystem.component.CategoryGlassBadge
import com.d9tilov.android.designsystem.theme.MoneyManagerTheme
import dev.zacsweers.metrox.viewmodel.metroViewModel

private const val ICON_GRID_COLUMN_COUNT = 4
private const val ICON_GRID_PRESSED_SCALE = 0.91f

@Composable
fun CategoryIconGridRoute(
    sharedViewModel: CategorySharedViewModel,
    viewModel: CategoryIconGridViewModel = metroViewModel(),
    onIconClick: (Boolean) -> Unit,
    clickBack: () -> Unit,
) {
    val state: CategoryIconGridUiState by viewModel.uiState.collectAsStateWithLifecycle()
    CategoryIconGridScreen(
        uiState = state,
        onBackClicked = clickBack,
        onIconClicked = { id ->
            sharedViewModel.setId(id)
            onIconClick(viewModel.isPremium.value)
        },
    )
}

@Composable
fun CategoryIconGridScreen(
    uiState: CategoryIconGridUiState,
    onIconClicked: (Int) -> Unit,
    onBackClicked: () -> Unit,
) {
    Scaffold(topBar = {
        MmTopAppBar(
            titleRes = uiState.title,
            onNavigationClick = onBackClicked,
        )
    }) { padding ->
        Column(
            modifier =
                Modifier
                    .padding(top = padding.calculateTopPadding()),
        ) {
            LazyVerticalGrid(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .padding(
                            start = dimensionResource(com.d9tilov.android.designsystem.R.dimen.padding_small),
                            end = dimensionResource(com.d9tilov.android.designsystem.R.dimen.padding_small),
                        ),
                columns = GridCells.Fixed(ICON_GRID_COLUMN_COUNT),
                contentPadding =
                    PaddingValues(
                        top = dimensionResource(com.d9tilov.android.designsystem.R.dimen.padding_medium),
                        bottom = padding.calculateBottomPadding(),
                    ),
                horizontalArrangement = Arrangement.Start,
                verticalArrangement = Arrangement.Top,
                content = {
                    items(uiState.icons, { it }) { id ->
                        CategoryIconGridItem(
                            iconRes = id,
                            onClick = { onIconClicked(id) },
                        )
                    }
                },
            )
        }
    }
}

@Composable
private fun CategoryIconGridItem(
    iconRes: Int,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) ICON_GRID_PRESSED_SCALE else 1f,
        animationSpec =
            spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMedium,
            ),
        label = "icon_grid_item_scale",
    )
    val shape =
        RoundedCornerShape(
            dimensionResource(com.d9tilov.android.designsystem.R.dimen.category_glass_badge_corner_radius),
        )
    Box(
        modifier =
            Modifier
                .size(dimensionResource(id = R.dimen.category_grid_item_size))
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }.clip(shape)
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    role = Role.Button,
                    onClick = onClick,
                ),
        contentAlignment = Alignment.Center,
    ) {
        CategoryGlassBadge(
            iconRes = iconRes,
            accentColor = MaterialTheme.colorScheme.primary,
            isPressed = isPressed,
            contentDescription = "Icon",
        )
    }
}

@Preview(showBackground = true)
@Composable
fun DefaultCategoryIconGridPreview() {
    MoneyManagerTheme {
        CategoryIconGridScreen(
            CategoryIconGridUiState(
                R.string.category_group_free,
                listOf(
                    com.d9tilov.android.category.data.impl.R.drawable.ic_category_electricity,
                    com.d9tilov.android.category.data.impl.R.drawable.ic_category_electricity2,
                    com.d9tilov.android.category.data.impl.R.drawable.ic_category_electricity3,
                    com.d9tilov.android.category.data.impl.R.drawable.ic_category_garbage,
                    com.d9tilov.android.category.data.impl.R.drawable.ic_category_home,
                    com.d9tilov.android.category.data.impl.R.drawable.ic_category_house,
                ),
            ),
            {},
            {},
        )
    }
}
