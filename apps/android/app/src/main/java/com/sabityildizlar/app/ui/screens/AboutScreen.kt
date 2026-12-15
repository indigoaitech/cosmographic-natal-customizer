package com.sabityildizlar.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.sabityildizlar.app.R
import com.sabityildizlar.app.domain.AboutContent
import com.sabityildizlar.app.ui.theme.NeonCyan
import com.sabityildizlar.app.ui.theme.SpaceBrush
import com.sabityildizlar.app.ui.theme.TextMuted
import com.sabityildizlar.app.ui.theme.TextPrimary

@Composable
fun AboutScreen(about: AboutContent, onBack: () -> Unit) {
    val section = about.sections.firstOrNull()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SpaceBrush)
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        TextButton(onClick = onBack) { Text(stringResource(R.string.back_home), color = NeonCyan) }
        Text(stringResource(R.string.about_short_title), color = TextPrimary)
        if (section != null) {
            Text(section.title, color = NeonCyan, modifier = Modifier.padding(top = 16.dp))
            section.paragraphs.take(2).forEach { p ->
                Text(p, color = TextPrimary, modifier = Modifier.padding(top = 6.dp))
            }
        } else {
            Text(stringResource(R.string.about_fallback), color = TextPrimary, modifier = Modifier.padding(top = 16.dp))
        }
        about.offlineNote?.let {
            Text(it, color = TextMuted, modifier = Modifier.padding(top = 16.dp, bottom = 24.dp))
        }
    }
}
