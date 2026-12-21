package kr.wonies.lunarwidget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.TypedValue
import android.view.View
import android.widget.RemoteViews
import java.time.LocalDate
import kotlin.math.min

/**
 * 오늘 음력 위젯 (2×1 / 2×2)
 * 오늘의 음력 날짜를 크게, 양력 날짜와 명절·손없는 날을 함께 보여준다.
 */
class LunarTodayWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        for (id in appWidgetIds) {
            updateWidget(context, appWidgetManager, id)
        }
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle
    ) {
        updateWidget(context, appWidgetManager, appWidgetId)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        when (intent.action) {
            Intent.ACTION_DATE_CHANGED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED -> WidgetUpdater.updateAll(context)
        }
    }

    companion object {
        private const val LAUNCH_REQUEST = 1002

        fun updateWidget(context: Context, appWidgetManager: AppWidgetManager, widgetId: Int) {
            val views = RemoteViews(context.packageName, R.layout.widget_today)
            val palette = WidgetThemes.byId(WidgetPrefs.theme(context))
            val showSolar = WidgetPrefs.showSolar(context)

            val today = LocalDate.now()
            val lunar = LunarCalendar.lunarFromSolar(today.year, today.monthValue, today.dayOfMonth)
            val holiday = LunarCalendar.holidayOf(today.year, today.monthValue, today.dayOfMonth, lunar)
            val handless = LunarCalendar.isHandless(lunar)

            val options = appWidgetManager.getAppWidgetOptions(widgetId)
            val rawWidth = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 150)
            val rawHeight = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 70)
            val widthDp = if (rawWidth in 1..2000) rawWidth else 150
            val heightDp = if (rawHeight in 1..2000) rawHeight else 70

            views.setInt(R.id.today_root, "setBackgroundResource", palette.bgRes)
            views.setTextColor(R.id.today_lunar, palette.text)
            views.setTextColor(R.id.today_solar, palette.quiet)
            views.setTextColor(R.id.today_extra, palette.red)

            val byWidth = ((widthDp - 20f) / 7.2f).coerceIn(10f, 30f)
            val byHeight = when {
                heightDp < 55 -> 11f
                heightDp < 90 -> 17f
                heightDp < 140 -> 23f
                else -> 28f
            }
            var lunarSp = min(byWidth, byHeight)
            if (lunar != null && lunar.isLeap) lunarSp *= 0.85f

            val lunarText = if (lunar != null) {
                val lunarName = (if (lunar.isLeap) "윤" else "") + lunar.month + "월"
                "음력 $lunarName ${lunar.day}일"
            } else {
                "음력 달력"
            }
            views.setTextViewText(R.id.today_lunar, lunarText)
            views.setTextViewTextSize(R.id.today_lunar, TypedValue.COMPLEX_UNIT_DIP, lunarSp)

            val dowKo = arrayOf("월", "화", "수", "목", "금", "토", "일")[today.dayOfWeek.value - 1]
            val solarPrefix = if (widthDp >= 220) "양력 " else ""
            val solarText = "${solarPrefix}${today.monthValue}.${today.dayOfMonth} $dowKo"
            views.setTextViewText(R.id.today_solar, solarText)
            views.setTextViewTextSize(
                R.id.today_solar, TypedValue.COMPLEX_UNIT_DIP, (lunarSp * 0.62f).coerceIn(8f, 16f)
            )
            views.setViewVisibility(R.id.today_solar, if (showSolar) View.VISIBLE else View.GONE)

            val extras = ArrayList<String>(2)
            if (holiday != null) extras.add(holiday.name)
            if (handless) extras.add("손없는 날")
            val extraText = extras.joinToString(" · ")
            if (extraText.isNotEmpty()) {
                views.setViewVisibility(R.id.today_extra, View.VISIBLE)
                views.setTextViewText(R.id.today_extra, extraText)
                views.setTextViewTextSize(
                    R.id.today_extra, TypedValue.COMPLEX_UNIT_DIP, (lunarSp * 0.56f).coerceIn(8f, 14f)
                )
            } else {
                views.setViewVisibility(R.id.today_extra, View.GONE)
            }

            val launchIntent = Intent(context, MainActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            }
            val launchPi = PendingIntent.getActivity(
                context, LAUNCH_REQUEST, launchIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.today_root, launchPi)

            appWidgetManager.updateAppWidget(widgetId, views)
        }
    }
}
