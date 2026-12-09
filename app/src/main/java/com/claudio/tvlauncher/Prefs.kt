package com.claudio.tvlauncher

import android.content.Context
import android.graphics.Color

/** Thin wrapper over SharedPreferences for all launcher settings. */
class Prefs(context: Context) {

    private val sp = context.applicationContext
        .getSharedPreferences("tvlauncher", Context.MODE_PRIVATE)

    var themeMode: Int
        get() = sp.getInt(KEY_THEME, THEME_SYSTEM)
        set(v) = sp.edit().putInt(KEY_THEME, v).apply()

    var accentColor: Int
        get() = sp.getInt(KEY_ACCENT, DEFAULT_ACCENT)
        set(v) = sp.edit().putInt(KEY_ACCENT, v).apply()

    var wallpaperUri: String?
        get() = sp.getString(KEY_WALLPAPER, null)
        set(v) = sp.edit().putString(KEY_WALLPAPER, v).apply()

    var layoutMode: Int
        get() = sp.getInt(KEY_LAYOUT, LAYOUT_GRID)
        set(v) = sp.edit().putInt(KEY_LAYOUT, v).apply()

    /** getStringSet must not be mutated in place, so we return a copy. */
    var favorites: MutableSet<String>
        get() = sp.getStringSet(KEY_FAV, emptySet())!!.toMutableSet()
        set(v) = sp.edit().putStringSet(KEY_FAV, v).apply()

    var hidden: MutableSet<String>
        get() = sp.getStringSet(KEY_HIDDEN, emptySet())!!.toMutableSet()
        set(v) = sp.edit().putStringSet(KEY_HIDDEN, v).apply()

    /** Explicit app order (package names), newline-joined. */
    var order: List<String>
        get() = sp.getString(KEY_ORDER, "")!!.split("\n").filter { it.isNotEmpty() }
        set(v) = sp.edit().putString(KEY_ORDER, v.joinToString("\n")).apply()

    companion object {
        const val THEME_SYSTEM = 0
        const val THEME_LIGHT = 1
        const val THEME_DARK = 2

        const val LAYOUT_GRID = 0
        const val LAYOUT_ROW = 1

        val DEFAULT_ACCENT = Color.parseColor("#4FC3F7")

        private const val KEY_THEME = "theme"
        private const val KEY_ACCENT = "accent"
        private const val KEY_WALLPAPER = "wallpaper"
        private const val KEY_LAYOUT = "layout"
        private const val KEY_FAV = "favorites"
        private const val KEY_HIDDEN = "hidden"
        private const val KEY_ORDER = "order"
    }
}
