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
import androidx.compose.ui.unit.dp
import com.sabityildizlar.app.data.SettingsSummary
import com.sabityildizlar.app.ui.theme.NeonCyan
import com.sabityildizlar.app.ui.theme.SpaceBrush
import com.sabityildizlar.app.ui.theme.TextMuted
import com.sabityildizlar.app.ui.theme.TextPrimary

@Composable
fun SettingsScreen(settings: SettingsSummary, onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SpaceBrush)
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        TextButton(onClick = onBack) { Text("← Ana ekran", color = NeonCyan) }
        Text("Ayarlar ve kapsam", color = TextPrimary)
        Text("Çerçeve: ${settings.framework}", color = NeonCyan, modifier = Modifier.padding(top = 12.dp))
        Text("Zodyak sistemi: ${settings.zodiacSystem}", color = TextPrimary, modifier = Modifier.padding(top = 8.dp))
        Text("Referans epoch/tarih: ${settings.epoch}", color = TextPrimary)
        Text("Cihaz tarihi: ${settings.deviceDate}", color = TextMuted)
        Text("Saat dilimi: ${settings.timeZoneId}", color = TextMuted)
        Text("Çekirdek yıldız sayısı: ${settings.coreCount}", color = TextPrimary, modifier = Modifier.padding(top = 8.dp))
        Text(settings.scopeNote, color = TextMuted, modifier = Modifier.padding(top = 12.dp))
        Text(settings.disclaimer, color = TextMuted, modifier = Modifier.padding(top = 12.dp))
        Text(
            "Burç dereceleri referans tarihle değişebilir; sabit/tarihsiz gibi gösterilmez.",
            color = TextMuted,
            modifier = Modifier.padding(top = 12.dp, bottom = 24.dp)
        )
    }
}
