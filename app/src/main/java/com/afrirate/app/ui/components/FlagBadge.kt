package com.afrirate.app.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.afrirate.app.data.catalog.CountryCurrency

@Composable
fun FlagBadge(
    country: CountryCurrency,
    modifier: Modifier = Modifier,
    size: Dp = 36.dp,
    roundedRect: Boolean = false
) {
    val shape = if (roundedRect) RoundedCornerShape(6.dp) else CircleShape
    val width = if (roundedRect) size * 1.4f else size
    val height = size

    Box(
        modifier = modifier
            .size(width = width, height = height)
            .clip(shape)
            .border(
                width = 0.75.dp,
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.65f),
                shape = shape
            )
    ) {
        Image(
            painter = painterResource(id = country.flagResId),
            contentDescription = "${country.countryName} flag",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
    }
}
