package com.marvellist.core.ui.common

import androidx.compose.foundation.layout.RowScope
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.marvellist.core.ui.R
import com.marvellist.core.ui.comic.InkWidth
import com.marvellist.core.ui.theme.White

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MarvelTopBar(
    title: @Composable () -> Unit,
    onBackClick: (() -> Unit)? = null,
    backDescription: String = stringResource(R.string.navigate_up),
    actions: @Composable RowScope.() -> Unit = {}
) {
    val red = MaterialTheme.colorScheme.primary
    val ink = MaterialTheme.colorScheme.outline

    TopAppBar(
        title = title,
        navigationIcon = {
            if (onBackClick != null) {
                IconButton(onClick = onBackClick) {
                    Icon(
                        painter = painterResource(R.drawable.ic_arrow_back),
                        contentDescription = backDescription
                    )
                }
            }
        },
        actions = actions,
        modifier = Modifier.drawBehind {
            drawRect(color = red)
            val height = InkWidth.toPx()
            drawRect(color = ink, topLeft = Offset(0f, size.height - height), size = Size(size.width, height))
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color.Transparent,
            navigationIconContentColor = White,
            titleContentColor = White,
            actionIconContentColor = White
        )
    )
}
