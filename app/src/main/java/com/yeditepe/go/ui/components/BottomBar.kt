package com.yeditepe.go.ui.components

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.yeditepe.go.R
import com.yeditepe.go.ui.theme.Pink
import com.yeditepe.go.ui.theme.White

enum class Tab(@DrawableRes val icon: Int, @StringRes val label: Int, val width: Int, val height: Int) {
    MAP(R.drawable.nav_map, R.string.tab_map, 28, 28),
    CAMERA(R.drawable.nav_camera, R.string.tab_camera, 32, 29),
    COLLECTION(R.drawable.nav_collection, R.string.tab_collection, 30, 28),
}

@Composable
fun BottomBar(
    selected: Tab?,
    onTabClick: (Tab) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .navigationBarsPadding()
            .padding(start = 16.dp, end = 16.dp, bottom = 16.dp)
            .fillMaxWidth()
            .height(64.dp)
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(24.dp)),
    ) {
        Tab.entries.forEach { tab ->
            val isSelected = tab == selected
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clickable { onTabClick(tab) },
            ) {
                if (isSelected) {
                    Box(
                        Modifier
                            .size(width = 84.dp, height = 46.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Pink)
                    )
                }
                Image(
                    painter = painterResource(tab.icon),
                    contentDescription = stringResource(tab.label),
                    colorFilter = ColorFilter.tint(if (isSelected) White else MaterialTheme.colorScheme.onSurface),
                    modifier = Modifier.size(width = tab.width.dp, height = tab.height.dp),
                )
            }
        }
    }
}
