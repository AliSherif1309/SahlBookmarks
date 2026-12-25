package com.sahl.bookmarks.ui.sheets

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.sahl.bookmarks.R
import com.sahl.bookmarks.data.ItemType
import com.sahl.bookmarks.data.SortOrder
import com.sahl.bookmarks.ui.FilterState
import com.sahl.bookmarks.ui.components.SahlPillToggle
import com.sahl.bookmarks.ui.theme.EmeraldChip
import com.sahl.bookmarks.ui.theme.EmeraldOutline
import com.sahl.bookmarks.ui.theme.EmeraldSecondary
import com.sahl.bookmarks.ui.theme.EmeraldSurface
import com.sahl.bookmarks.ui.theme.EmeraldSurfaceElevated
import com.sahl.bookmarks.ui.theme.GoldAccent
import com.sahl.bookmarks.ui.theme.TextPrimary
import com.sahl.bookmarks.ui.theme.TextSecondary

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun FilterSortSheet(
    filter: FilterState,
    onSelectSortOrder: (SortOrder) -> Unit,
    onSelectType: (ItemType?) -> Unit,
    onToggleStarredOnly: (Boolean) -> Unit,
    onResetFilters: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val hasActiveFilters = filter.sortOrder != SortOrder.NEWEST ||
        filter.starredOnly ||
        filter.type != null ||
        filter.tagId != null

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = EmeraldSurface,
        contentColor = TextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(R.string.filter_and_sort),
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary
                )
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.close),
                        tint = TextSecondary
                    )
                }
            }

            // Sort order section
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = EmeraldSurfaceElevated,
                border = BorderStroke(1.dp, EmeraldOutline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = stringResource(R.string.sort_label),
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary
                    )
                    val sortOptions = listOf(
                        SortOrder.NEWEST to R.string.sort_newest,
                        SortOrder.OLDEST to R.string.sort_oldest,
                        SortOrder.TITLE to R.string.sort_title,
                        SortOrder.DOMAIN to R.string.sort_domain
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        sortOptions.forEach { (order, labelRes) ->
                            val selected = filter.sortOrder == order
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectSortOrder(order) },
                                leadingIcon = if (selected) {
                                    {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                } else null,
                                label = { Text(stringResource(labelRes)) },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = EmeraldChip,
                                    labelColor = TextSecondary,
                                    selectedContainerColor = EmeraldSecondary,
                                    selectedLabelColor = Color.White
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    borderColor = EmeraldOutline,
                                    selectedBorderColor = EmeraldSecondary
                                )
                            )
                        }
                    }
                }
            }

            // Category & Starred section
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = EmeraldSurfaceElevated,
                border = BorderStroke(1.dp, EmeraldOutline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = stringResource(R.string.filter_category_label),
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary
                    )
                    val typeOptions = listOf(
                        null to R.string.filter_all,
                        ItemType.YOUTUBE to R.string.filter_youtube,
                        ItemType.LINK to R.string.filter_links,
                        ItemType.SNIPPET to R.string.filter_snippets
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        typeOptions.forEach { (type, labelRes) ->
                            val selected = filter.type == type
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectType(type) },
                                label = { Text(stringResource(labelRes)) },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = EmeraldChip,
                                    labelColor = TextSecondary,
                                    selectedContainerColor = EmeraldSecondary,
                                    selectedLabelColor = Color.White
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    borderColor = EmeraldOutline,
                                    selectedBorderColor = EmeraldSecondary
                                )
                            )
                        }
                    }

                    HorizontalDivider(color = EmeraldOutline.copy(alpha = 0.5f))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onToggleStarredOnly(!filter.starredOnly) }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = null,
                                tint = GoldAccent,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = stringResource(R.string.filter_starred_only),
                                style = MaterialTheme.typography.titleSmall,
                                color = TextPrimary
                            )
                        }
                        SahlPillToggle(
                            checked = filter.starredOnly,
                            onCheckedChange = onToggleStarredOnly
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(2.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (hasActiveFilters) {
                    OutlinedButton(
                        onClick = onResetFilters,
                        border = BorderStroke(1.dp, EmeraldOutline),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = stringResource(R.string.reset_filters),
                            color = TextSecondary
                        )
                    }
                }
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmeraldSecondary,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(text = stringResource(R.string.done))
                }
            }
        }
    }
}
