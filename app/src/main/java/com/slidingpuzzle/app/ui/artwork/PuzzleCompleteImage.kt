package com.slidingpuzzle.app.ui.artwork

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.slidingpuzzle.app.R
import com.slidingpuzzle.app.presentation.PuzzleThemes

@Composable
fun PuzzleCompleteImage(
    themeIndex: Int,
    galleryImage: ImageBitmap?,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 8.dp,
    contentDescription: String? = null,
) {
    Box(modifier = modifier.clip(RoundedCornerShape(cornerRadius))) {
        when {
            galleryImage != null -> {
                Image(
                    bitmap = galleryImage,
                    contentDescription = contentDescription,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                )
            }
            themeIndex == 0 -> {
                Image(
                    painter = painterResource(id = R.drawable.puzzle_cappadocia),
                    contentDescription = contentDescription,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                )
            }
            themeIndex == 1 -> {
                Image(
                    painter = painterResource(id = R.drawable.puzzle_machu_picchu),
                    contentDescription = contentDescription,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                )
            }
            themeIndex == 2 -> {
                Image(
                    painter = painterResource(id = R.drawable.puzzle_einstein),
                    contentDescription = contentDescription,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                )
            }
            else -> {
                PuzzleArtwork(
                    themeIndex = PuzzleThemes.proceduralIndex(themeIndex),
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
    }
}
