package com.yeditepe.go.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.yeditepe.go.model.Avatar

@Composable
fun AvatarImage(
    avatar: Avatar,
    size: Dp,
    modifier: Modifier = Modifier,
    ring: Dp = 6.dp,
    borderColor: Color? = null,
) {
    Box(
        modifier = modifier
            .size(size)
            .background(MaterialTheme.colorScheme.surface, CircleShape)
            .then(if (borderColor != null) Modifier.border(1.5.dp, borderColor, CircleShape) else Modifier)
            .padding(ring),
    ) {
        Image(
            painter = painterResource(avatar.image),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape),
        )
    }
}
