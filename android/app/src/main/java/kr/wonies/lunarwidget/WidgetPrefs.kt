package kr.wonies.lunarwidget

import android.content.Context

/** 홈 화면 위젯 공통 설정 (배경색·양력 표시) */
object WidgetPrefs {
    private const val PREFS = "lunar_widget_prefs"
    private const val KEY_THEME = "widget_theme"
    private const val KEY_SHOW_SOLAR = "widget_show_solar"

    fun theme(context: Context): String =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY_THEME, "white") ?: "white"

    fun setTheme(context: Context, id: String) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString(KEY_THEME, id).apply()
    }

    fun showSolar(context: Context): Boolean =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getBoolean(KEY_SHOW_SOLAR, true)

    fun setShowSolar(context: Context, show: Boolean) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putBoolean(KEY_SHOW_SOLAR, show).apply()
    }
}
