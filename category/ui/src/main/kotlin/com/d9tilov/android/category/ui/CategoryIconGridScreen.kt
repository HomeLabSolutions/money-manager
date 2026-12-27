package com.d9tilov.android.category.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.d9tilov.android.category.ui.vm.CategoryIconGridUiState
import com.d9tilov.android.category.ui.vm.CategoryIconGridViewModel
import com.d9tilov.android.category.ui.vm.CategorySharedViewModel
import com.d9tilov.android.designsystem.MmTopAppBar
import com.d9tilov.android.designsystem.component.CategoryButton
import com.d9tilov.android.designsystem.component.CategoryGlassBadge
import com.d9tilov.android.designsystem.theme.MoneyManagerTheme
import dev.zacsweers.metrox.viewmodel.metroViewModel

private const val ICON_GRID_COLUMN_COUNT = 4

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
    CategoryButton(
        modifier =
            Modifier
                .size(dimensionResource(R.dimen.category_grid_item_size))
                .semantics { contentDescription = "Icon" },
        onClick = onClick,
    ) {
        CategoryGlassBadge(
            iconRes = iconRes,
            accentColor = MaterialTheme.colorScheme.primary,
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
