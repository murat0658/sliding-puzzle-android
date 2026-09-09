package com.slidingpuzzle.app.ui.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.unit.dp
import com.slidingpuzzle.app.presentation.PuzzleThemes
import com.slidingpuzzle.app.ui.artwork.PuzzleCompleteImage

@Composable
fun ThemePickerRow(
    selectedThemeIndex: Int,
    gallerySelected: Boolean,
    galleryImage: ImageBitmap?,
    onThemeSelected: (Int) -> Unit,
    onClearGallery: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (gallerySelected) {
            FilterChip(
                selected = true,
                onClick = onClearGallery,
                leadingIcon = {
                    if (galleryImage != null) {
                        PuzzleCompleteImage(
                            themeIndex = selectedThemeIndex,
                            galleryImage = galleryImage,
                            modifier = Modifier
                                .size(22.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            cornerRadius = 4.dp,
                        )
                    }
                },
                label = { Text("Your photo · tap to remove") },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                ),
            )
        }
        for (i in 0 until PuzzleThemes.COUNT) {
            FilterChip(
                selected = !gallerySelected && selectedThemeIndex == i,
                onClick = { onThemeSelected(i) },
                leadingIcon = {
                    PuzzleCompleteImage(
                        themeIndex = i,
                        galleryImage = null,
                        modifier = Modifier
                            .size(22.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        cornerRadius = 4.dp,
                    )
                },
                label = { Text(PuzzleThemes.names[i]) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                ),
            )
        }
    }
}
