// Tilerise — © 2026 AAJLI Abdallah <ingenieur.aajli@gmail.com> · github.com/aajli-Abdallah · aajli.com · All rights reserved.
package com.aajli.tilerise.ui

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.aajli.tilerise.BuildConfig
import com.aajli.tilerise.R
import com.aajli.tilerise.data.SettingsStore

@Composable
fun SettingsScreen(s: SettingsStore, onBack: () -> Unit, onStats: () -> Unit) {
    val themeMode by s.themeMode.collectAsState()
    val dynamic by s.dynamicColor.collectAsState()
    val haptics by s.haptics.collectAsState()
    val skin by s.tileSkin.collectAsState()
    val large by s.largeText.collectAsState()
    val reduce by s.reduceMotion.collectAsState()
    val uri = LocalUriHandler.current
    val email = stringResource(R.string.link_email)
    val github = stringResource(R.string.link_github)
    val website = stringResource(R.string.link_website)

    Column(
        Modifier.fillMaxSize().artBackground().systemBarsPadding().padding(16.dp).verticalScroll(rememberScrollState())
    ) {
        TextButton(onClick = onBack) { Text(stringResource(R.string.back)) }
        Text(stringResource(R.string.settings_title), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Black)
        Spacer(Modifier.height(16.dp))
        FilledTonalButton(
            onClick = onStats,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().height(54.dp)
        ) { Text(stringResource(R.string.stats_open)) }
        Spacer(Modifier.height(16.dp))

        SectionCard(stringResource(R.string.theme_title)) {
            RadioRow(stringResource(R.string.theme_system), themeMode == 0) { s.setThemeMode(0) }
            RadioRow(stringResource(R.string.theme_light), themeMode == 1) { s.setThemeMode(1) }
            RadioRow(stringResource(R.string.theme_dark), themeMode == 2) { s.setThemeMode(2) }
            RadioRow(stringResource(R.string.theme_amoled), themeMode == 3) { s.setThemeMode(3) }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                SwitchRow(stringResource(R.string.dynamic_color), dynamic) { s.setDynamicColor(it) }
            }
        }

        SectionCard(stringResource(R.string.skin_title)) {
            listOf(R.string.skin_auto, R.string.skin_ember, R.string.skin_ocean, R.string.skin_forest, R.string.skin_cb)
                .forEachIndexed { i, res -> SkinRow(stringResource(res), i, skin == i) { s.setTileSkin(i) } }
        }

        SectionCard(stringResource(R.string.play_title)) {
            SwitchRow(stringResource(R.string.haptics), haptics) { s.setHaptics(it) }
            SwitchRow(stringResource(R.string.large_text), large) { s.setLargeText(it) }
            SwitchRow(stringResource(R.string.reduce_motion), reduce) { s.setReduceMotion(it) }
        }

        SectionCard(stringResource(R.string.about_title)) {
            BrandTitle(stringResource(R.string.app_name), 26)
            Text(stringResource(R.string.version_fmt, BuildConfig.VERSION_NAME), color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(stringResource(R.string.copyright), color = MaterialTheme.colorScheme.onSurfaceVariant)
            TextButton(onClick = { runCatching { uri.openUri("mailto:$email") } }) { Text(email) }
            TextButton(onClick = { runCatching { uri.openUri("https://$github") } }) { Text(github) }
            TextButton(onClick = { runCatching { uri.openUri("https://$website") } }) { Text(website) }
        }
    }
}

@Composable
private fun SectionCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            content()
        }
    }
}

@Composable
private fun RadioRow(label: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(selected = selected, onClick = null)
        Spacer(Modifier.width(12.dp))
        Text(label)
    }
}

/** Radio row with a live swatch of the tile style (tiles 2, 8, 32, 128, 512). */
@Composable
private fun SkinRow(label: String, index: Int, selected: Boolean, onClick: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(selected = selected, onClick = null)
        Spacer(Modifier.width(12.dp))
        Text(label, Modifier.weight(1f))
        for (v in listOf(2, 8, 32, 128, 512)) {
            val bg = tileColors(v, scheme, 0, index).first
            Box(Modifier.padding(start = 4.dp).size(22.dp).clip(RoundedCornerShape(6.dp)).background(bg))
        }
    }
}

@Composable
private fun SwitchRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onChange)
    }
}
