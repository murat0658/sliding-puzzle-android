package com.slidingpuzzle.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameSettingsSheet(
    gridSize: Int,
    difficulty: Int,
    themeIndex: Int,
    gallerySelected: Boolean,
    galleryImage: ImageBitmap?,
    showTileNumbers: Boolean,
    showMoveHints: Boolean,
    soundEnabled: Boolean,
    onDismiss: () -> Unit,
    onSelect3: () -> Unit,
    onSelect4: () -> Unit,
    onEasy: () -> Unit,
    onNormal: () -> Unit,
    onHard: () -> Unit,
    onThemeSelected: (Int) -> Unit,
    onPickImageClick: () -> Unit,
    onClearGalleryClick: () -> Unit,
    onShowNumbersChange: (Boolean) -> Unit,
    onShowMoveHintsChange: (Boolean) -> Unit,
    onSoundEnabledChange: (Boolean) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .padding(bottom = 28.dp),
        ) {
            Text("Puzzle", style = MaterialTheme.typography.headlineSmall)
            Text(
                text = "Changes to size or difficulty start a new shuffle.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f),
                modifier = Modifier.padding(top = 4.dp, bottom = 16.dp),
            )

            Text(
                text = "Size",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
            )
            Spacer(modifier = Modifier.height(8.dp))
            GridSizeSection(
                selectedSize = gridSize,
                onSelect3 = onSelect3,
                onSelect4 = onSelect4,
            )

            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = "Difficulty",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
            )
            Text(
                text = "Shuffle depth — Hard scores higher when you clear it yourself.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
            )
            Spacer(modifier = Modifier.height(8.dp))
            DifficultySection(
                difficulty = difficulty,
                onEasy = onEasy,
                onNormal = onNormal,
                onHard = onHard,
                showCaption = true,
            )

            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = "Picture",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
            )
            Spacer(modifier = Modifier.height(8.dp))
            ThemePickerRow(
                selectedThemeIndex = themeIndex,
                gallerySelected = gallerySelected,
                galleryImage = galleryImage,
                onThemeSelected = onThemeSelected,
                onClearGallery = onClearGalleryClick,
            )
            Spacer(modifier = Modifier.height(12.dp))
            Button(onClick = onPickImageClick, modifier = Modifier.fillMaxWidth()) {
                Icon(imageVector = Icons.Rounded.PhotoLibrary, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(if (gallerySelected) "Change photo" else "Pick a photo")
            }

            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = "Help",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
            )
            Spacer(modifier = Modifier.height(8.dp))
            SettingToggle(
                title = "Tile numbers",
                subtitle = "Helps match pieces to the picture",
                checked = showTileNumbers,
                onCheckedChange = onShowNumbersChange,
            )
            Spacer(modifier = Modifier.height(12.dp))
            SettingToggle(
                title = "Move hints",
                subtitle = "Glow and arrow on the next useful slide",
                checked = showMoveHints,
                onCheckedChange = onShowMoveHintsChange,
            )
            Spacer(modifier = Modifier.height(12.dp))
            SettingToggle(
                title = "Praise sounds",
                subtitle = "Spoken Awesome / Excellent / Brilliant as you progress",
                checked = soundEnabled,
                onCheckedChange = onSoundEnabledChange,
            )
        }
    }
}

@Composable
private fun SettingToggle(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f),
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
        )
    }
}
