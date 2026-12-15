package com.sabityildizlar.app.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.sabityildizlar.app.domain.AboutContent
import com.sabityildizlar.app.ui.theme.NeonCyan
import com.sabityildizlar.app.ui.theme.NeonMint
import com.sabityildizlar.app.ui.theme.SpaceBrush
import com.sabityildizlar.app.ui.theme.TextMuted
import com.sabityildizlar.app.ui.theme.TextPrimary

@Composable
fun AboutScreen(about: AboutContent, onBack: () -> Unit) {
    val context = LocalContext.current
    Column(modifier = Modifier.fillMaxSize().background(SpaceBrush).padding(16.dp).verticalScroll(rememberScrollState())) {
        TextButton(onClick = onBack) { Text("← Ana ekran", color = NeonCyan) }
        Text("Sabit Yıldızlar Hakkında", color = TextPrimary)
        about.sections.forEach { section ->
            Text(section.title, color = NeonCyan, modifier = Modifier.padding(top = 16.dp))
            section.paragraphs.forEach { p ->
                Text(p, color = TextPrimary, modifier = Modifier.padding(top = 6.dp))
            }
        }
        Text("Eserler, yazarlar, ekoller ve platformlar", color = NeonCyan, modifier = Modifier.padding(top = 20.dp))
        about.authors.forEach { a ->
            Text(a.name, color = TextPrimary, modifier = Modifier.padding(top = 12.dp))
            Text(a.work, color = NeonMint)
            Text("Gelenek: ${a.tradition}", color = TextMuted)
            Text("Kapsam: ${a.approxScope}", color = TextMuted)
            Text("Uygulamada: ${a.appMapping}", color = TextMuted)
            a.url?.let { url ->
                TextButton(onClick = { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }) {
                    Text("Dış bağlantıyı aç", color = NeonCyan)
                }
            }
        }
        about.offlineNote?.let { Text(it, color = TextMuted, modifier = Modifier.padding(top = 16.dp, bottom = 24.dp)) }
    }
}
