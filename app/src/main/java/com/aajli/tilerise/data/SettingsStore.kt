// Tilerise — © 2026 AAJLI Abdallah <ingenieur.aajli@gmail.com> · github.com/aajli-Abdallah · aajli.com · All rights reserved.
package com.aajli.tilerise.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** App settings in SharedPreferences, exposed as StateFlows. themeMode: 0 system, 1 light, 2 dark. */
class SettingsStore(context: Context) {
    private val sp = context.getSharedPreferences("tilerise_prefs", Context.MODE_PRIVATE)

    private val _theme = MutableStateFlow(sp.getInt("theme", 0))
    private val _dynamic = MutableStateFlow(sp.getBoolean("dynamic", true))
    private val _haptics = MutableStateFlow(sp.getBoolean("haptics", true))
    private val _welcomeSeen = MutableStateFlow(sp.getBoolean("welcome_seen", false))

    private val _skin = MutableStateFlow(sp.getInt("skin", 0))
    private val _large = MutableStateFlow(sp.getBoolean("large_text", false))
    // Reduce motion defaults to the system "remove animations" setting.
    private val _reduce = MutableStateFlow(
        sp.getBoolean(
            "reduce_motion",
            android.provider.Settings.Global.getFloat(context.contentResolver, android.provider.Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
        )
    )

    val tileSkin: StateFlow<Int> = _skin.asStateFlow()
    val largeText: StateFlow<Boolean> = _large.asStateFlow()
    val reduceMotion: StateFlow<Boolean> = _reduce.asStateFlow()
    val themeMode: StateFlow<Int> = _theme.asStateFlow()
    val dynamicColor: StateFlow<Boolean> = _dynamic.asStateFlow()
    val haptics: StateFlow<Boolean> = _haptics.asStateFlow()
    val welcomeSeen: StateFlow<Boolean> = _welcomeSeen.asStateFlow()

    fun setThemeMode(v: Int) { sp.edit().putInt("theme", v).apply(); _theme.value = v }
    fun setDynamicColor(v: Boolean) { sp.edit().putBoolean("dynamic", v).apply(); _dynamic.value = v }
    fun setHaptics(v: Boolean) { sp.edit().putBoolean("haptics", v).apply(); _haptics.value = v }
    fun setTileSkin(v: Int) { sp.edit().putInt("skin", v).apply(); _skin.value = v }
    fun setLargeText(v: Boolean) { sp.edit().putBoolean("large_text", v).apply(); _large.value = v }
    fun setReduceMotion(v: Boolean) { sp.edit().putBoolean("reduce_motion", v).apply(); _reduce.value = v }
    fun setWelcomeSeen(v: Boolean) { sp.edit().putBoolean("welcome_seen", v).apply(); _welcomeSeen.value = v }
}
