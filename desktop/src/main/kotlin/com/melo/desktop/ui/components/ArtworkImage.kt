package com.melo.desktop.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.melo.desktop.ui.theme.SquircleShape
import org.jetbrains.skia.Image
import java.io.File

@Composable
fun ArtworkImage(path: String?, size: Dp = 44.dp, modifier: Modifier = Modifier) {
    val bitmap = remember(path) {
        path?.let {
            runCatching {
                Image.makeFromEncoded(File(it).readBytes()).toComposeImageBitmap()
            }.getOrNull()
        }
    }
    val imageModifier = modifier.size(size).clip(SquircleShape)
    if (bitmap != null) {
        Image(bitmap = bitmap, contentDescription = null, modifier = imageModifier, contentScale = ContentScale.Crop)
    } else {
        Box(imageModifier.background(MaterialTheme.colorScheme.surfaceContainerHigh), contentAlignment = Alignment.Center) {
            MeloIcon(MeloIconName.Songs)
        }
    }
}
