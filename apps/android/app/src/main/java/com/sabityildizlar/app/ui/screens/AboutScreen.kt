package com.sabityildizlar.app.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.sabityildizlar.app.R
import com.sabityildizlar.app.domain.AboutContent
import com.sabityildizlar.app.ui.theme.NeonCyan
import com.sabityildizlar.app.ui.theme.NeonMint
import com.sabityildizlar.app.ui.theme.SpaceBrush
import com.sabityildizlar.app.ui.theme.TextMuted
import com.sabityildizlar.app.ui.theme.TextPrimary

private const val INDIGO_GITHUB = "https://github.com/indigoaitech"

@Composable
fun AboutScreen(about: AboutContent, onBack: () -> Unit) {
    val context = LocalContext.current
    BackHandler(onBack = onBack)
    val brand = about.sections.firstOrNull { it.id == "brand" } ?: about.sections.firstOrNull()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SpaceBrush)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        TextButton(onClick = onBack) {
            Text(stringResource(R.string.back_to_card), color = NeonCyan)
        }
        Text(stringResource(R.string.about_short_title), color = TextPrimary)
        if (brand != null) {
            Text(brand.title, color = NeonCyan, modifier = Modifier.padding(top = 16.dp))
            brand.paragraphs.forEach { p ->
                Text(p, color = TextPrimary, modifier = Modifier.padding(top = 8.dp))
            }
        } else {
            Text(
                stringResource(R.string.about_fallback),
                color = TextPrimary,
                modifier = Modifier.padding(top = 16.dp)
            )
        }
        TextButton(
            onClick = {
                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(INDIGO_GITHUB)))
            },
            modifier = Modifier.padding(top = 12.dp)
        ) {
            Text(stringResource(R.string.about_github), color = NeonMint)
        }
        val buyCoffeeUrl = stringResource(R.string.buy_coffee_url)
        TextButton(
            onClick = {
                runCatching {
                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(buyCoffeeUrl)))
                }
            }
        ) {
            Text(stringResource(R.string.buy_coffee), color = NeonMint)
        }
        about.offlineNote?.let {
            Text(it, color = TextMuted, modifier = Modifier.padding(top = 16.dp, bottom = 24.dp))
        }
    }
}
