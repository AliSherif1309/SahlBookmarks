package com.sahl.bookmarks.ui.sheets

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.sahl.bookmarks.R
import com.sahl.bookmarks.data.Tag
import com.sahl.bookmarks.ui.components.TagPickerSection
import com.sahl.bookmarks.ui.theme.DangerRed
import com.sahl.bookmarks.ui.theme.EmeraldBackground
import com.sahl.bookmarks.ui.theme.EmeraldChip
import com.sahl.bookmarks.ui.theme.EmeraldOutline
import com.sahl.bookmarks.ui.theme.EmeraldSurface
import com.sahl.bookmarks.ui.theme.GoldAccent
import com.sahl.bookmarks.ui.theme.TextPrimary
import com.sahl.bookmarks.ui.theme.TextSecondary

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun BulkTagSheet(
    selectedCount: Int,
    availableTags: List<Tag>,
    onDismiss: () -> Unit,
    onAddTags: (List<String>) -> Unit,
    onRemoveTags: (List<Long>) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var tagsToAdd by remember { mutableStateOf(setOf<String>()) }
    var tagIdsToRemove by remember { mutableStateOf(setOf<Long>()) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = EmeraldSurface,
        contentColor = TextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .imePadding()
                .padding(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(R.string.bulk_tags_title, selectedCount),
                    style = MaterialTheme.typography.titleMedium,
                    color = GoldAccent
                )
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.close),
                        tint = TextSecondary
                    )
                }
            }

            TagPickerSection(
                availableTags = availableTags,
                selectedTagNames = tagsToAdd,
                onToggleTag = { name -> tagsToAdd = toggleTagName(tagsToAdd, name) },
                onAddNewTag = { newName -> tagsToAdd = addTagName(tagsToAdd, newName) }
            )

            Button(
                onClick = {
                    if (tagsToAdd.isNotEmpty()) {
                        onAddTags(tagsToAdd.toList())
                        onDismiss()
                    }
                },
                enabled = tagsToAdd.isNotEmpty(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = GoldAccent,
                    contentColor = EmeraldBackground
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
            ) {
                Text(stringResource(R.string.bulk_add_tags))
            }

            if (availableTags.isNotEmpty()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = stringResource(R.string.bulk_remove_tags),
                    style = MaterialTheme.typography.labelLarge,
                    color = TextSecondary
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    availableTags.forEach { tag ->
                        val selected = tag.id in tagIdsToRemove
                        FilterChip(
                            selected = selected,
                            onClick = {
                                tagIdsToRemove = if (selected) {
                                    tagIdsToRemove - tag.id
                                } else {
                                    tagIdsToRemove + tag.id
                                }
                            },
                            label = { Text("#${tag.name}") },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = EmeraldChip,
                                labelColor = TextSecondary,
                                selectedContainerColor = DangerRed.copy(alpha = 0.25f),
                                selectedLabelColor = DangerRed
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = EmeraldOutline,
                                selectedBorderColor = DangerRed
                            )
                        )
                    }
                }

                OutlinedButton(
                    onClick = {
                        if (tagIdsToRemove.isNotEmpty()) {
                            onRemoveTags(tagIdsToRemove.toList())
                            onDismiss()
                        }
                    },
                    enabled = tagIdsToRemove.isNotEmpty(),
                    border = BorderStroke(
                        1.dp,
                        if (tagIdsToRemove.isNotEmpty()) DangerRed else EmeraldOutline
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                ) {
                    Text(
                        text = stringResource(R.string.bulk_remove_tags),
                        color = if (tagIdsToRemove.isNotEmpty()) DangerRed else TextSecondary
                    )
                }
            }
        }
    }
}
