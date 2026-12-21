package kr.wonies.lunarwidget

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context

/** 배치된 모든 홈 화면 위젯을 즉시 다시 그린다 */
object WidgetUpdater {
    fun updateAll(context: Context) {
        val manager = AppWidgetManager.getInstance(context)
        val monthIds = manager.getAppWidgetIds(
            ComponentName(context, LunarMonthWidgetProvider::class.java)
        )
        for (id in monthIds) {
            LunarMonthWidgetProvider.updateWidget(context, manager, id)
        }
        val todayIds = manager.getAppWidgetIds(
            ComponentName(context, LunarTodayWidgetProvider::class.java)
        )
        for (id in todayIds) {
            LunarTodayWidgetProvider.updateWidget(context, manager, id)
        }
    }
}
