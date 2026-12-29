/*
 * Copyright 2022 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.d9tilov.android.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import com.d9tilov.android.designsystem.MoneyManagerIcons
import com.d9tilov.android.designsystem.R
import com.d9tilov.android.designsystem.theme.MoneyManagerTheme

@ThemePreviews
@Composable
fun MmNavigationPreview() {
    val items = listOf("Transactions", "Chart", "Insights", "Profile")
    val icons =
        listOf(
            MoneyManagerIcons.FormatList,
            MoneyManagerIcons.Chart,
            MoneyManagerIcons.Insights,
            MoneyManagerIcons.Profile,
        )
    var selectedIndex by remember { mutableIntStateOf(0) }
    val backdrop = rememberMmNavigationBackdrop()

    MoneyManagerTheme(dynamicColor = false) {
        val colors = MaterialTheme.colorScheme
        Box(contentAlignment = Alignment.BottomCenter) {
            Surface(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(dimensionResource(R.dimen.empty_placeholder_icon_size))
                        .mmNavigationBackdropSource(backdrop),
                color = colors.background,
            ) {
                Box(
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors =
                                        listOf(
                                            colors.primaryContainer,
                                            colors.tertiaryContainer,
                                            colors.secondaryContainer,
                                        ),
                                ),
                            ),
                )
            }
            MmNavigationBar(
                selectedItemIndex = selectedIndex,
                itemCount = items.size,
                backdrop = backdrop,
            ) {
                items.forEachIndexed { index, item ->
                    MmNavigationBarItem(
                        selected = index == selectedIndex,
                        onClick = { selectedIndex = index },
                        icon = {
                            Icon(
                                imageVector = icons[index],
                                contentDescription = item,
                            )
                        },
                        selectedIcon = {
                            Icon(
                                imageVector = icons[index],
                                contentDescription = item,
                            )
                        },
                        label = {
                            Text(
                                text = item,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        },
                        alwaysShowLabel = false,
                    )
                }
            }
        }
    }
}
