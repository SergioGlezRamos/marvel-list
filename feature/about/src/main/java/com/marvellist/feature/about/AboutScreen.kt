package com.marvellist.feature.about

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marvellist.core.ui.comic.BurstShape
import com.marvellist.core.ui.comic.ComicText
import com.marvellist.core.ui.comic.comicPanel
import com.marvellist.core.ui.comic.halftone
import com.marvellist.core.ui.common.MarvelTopBar
import com.marvellist.core.ui.theme.MarvelListTheme

@Composable
internal fun AboutScreen(onBackClick: () -> Unit) {
    Scaffold(
        topBar = {
            MarvelTopBar(
                title = { Text(text = stringResource(R.string.about_title)) },
                onBackClick = onBackClick
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .halftone()
                .verticalScroll(rememberScrollState())
                .padding(innerPadding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(width = 300.dp, height = 210.dp)
                    .comicPanel(color = MaterialTheme.colorScheme.primary, shape = BurstShape())
            ) {
                ComicText(text = stringResource(R.string.about_logo), style = MaterialTheme.typography.displaySmall)
            }
            Text(
                text = stringResource(R.string.about_text),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier
                    .fillMaxWidth()
                    .comicPanel()
                    .padding(20.dp)
            )
        }
    }
}

@Preview
@Composable
private fun AboutScreenPreview() {
    MarvelListTheme {
        AboutScreen(onBackClick = {})
    }
}
