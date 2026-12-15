package com.sabityildizlar.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.sabityildizlar.app.R
import com.sabityildizlar.app.data.AppLanguage
import com.sabityildizlar.app.data.SettingsSummary
import com.sabityildizlar.app.ui.theme.CosmoGold
import com.sabityildizlar.app.ui.theme.NeonCyan
import com.sabityildizlar.app.ui.theme.NeonViolet
import com.sabityildizlar.app.ui.theme.SpaceBrush
import com.sabityildizlar.app.ui.theme.TextMuted
import com.sabityildizlar.app.ui.theme.TextPrimary

@Composable
fun SettingsScreen(
    settings: SettingsSummary,
    language: AppLanguage,
    onLanguageChange: (AppLanguage) -> Unit,
    onShowGestureCoach: () -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SpaceBrush)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        TextButton(onClick = onBack) { Text(stringResource(R.string.back_home), color = NeonCyan) }
        Text(stringResource(R.string.settings), color = TextPrimary)

        Text(stringResource(R.string.language_section), color = NeonCyan, modifier = Modifier.padding(top = 16.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(top = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            LanguageChip(stringResource(R.string.language_system), language == AppLanguage.SYSTEM) {
                onLanguageChange(AppLanguage.SYSTEM)
            }
            LanguageChip(stringResource(R.string.language_turkish), language == AppLanguage.TURKISH) {
                onLanguageChange(AppLanguage.TURKISH)
            }
            LanguageChip(stringResource(R.string.language_english), language == AppLanguage.ENGLISH) {
                onLanguageChange(AppLanguage.ENGLISH)
            }
        }

        Text(stringResource(R.string.help_howto), color = NeonCyan, modifier = Modifier.padding(top = 20.dp))
        Button(
            onClick = onShowGestureCoach,
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = CosmoGold.copy(alpha = 0.25f),
                contentColor = TextPrimary
            )
        ) {
            Text(stringResource(R.string.show_gesture_coach))
        }

        Text(
            stringResource(R.string.catalog_version, settings.catalogVersion),
            color = NeonCyan,
            modifier = Modifier.padding(top = 16.dp)
        )
        Text(
            stringResource(R.string.selected_list, settings.listName, settings.listStatus),
            color = TextPrimary,
            modifier = Modifier.padding(top = 8.dp)
        )
        Text(stringResource(R.string.item_count, settings.itemCount), color = TextPrimary)
        Text(
            stringResource(R.string.zodiac_system, settings.zodiacSystem),
            color = TextPrimary,
            modifier = Modifier.padding(top = 8.dp)
        )
        Text(stringResource(R.string.epoch_label, settings.epoch), color = TextPrimary)
        Text(stringResource(R.string.device_date, settings.deviceDate), color = TextMuted)
        Text(stringResource(R.string.timezone, settings.timeZoneId), color = TextMuted)
        Text(
            stringResource(R.string.framework, settings.framework),
            color = TextMuted,
            modifier = Modifier.padding(top = 8.dp)
        )
        Text(settings.scopeNote, color = TextMuted, modifier = Modifier.padding(top = 12.dp))
        Text(settings.disclaimer, color = TextMuted, modifier = Modifier.padding(top = 12.dp, bottom = 24.dp))
    }
}

@Composable
private fun LanguageChip(label: String, selected: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label) },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = NeonViolet.copy(alpha = 0.35f),
            labelColor = TextPrimary
        )
    )
}
