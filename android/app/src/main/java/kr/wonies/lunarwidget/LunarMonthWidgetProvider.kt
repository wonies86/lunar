package kr.wonies.lunarwidget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.os.Bundle
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.util.TypedValue
import android.view.View
import android.widget.RemoteViews
import java.time.LocalDate
import kotlin.math.min

/**
 * 월간 음력 달력 위젯 (4×3 기본, 가로·세로 리사이즈)
 * - 상단: 오늘 음력 + < (연·월 / 음력 월) > + 오늘 버튼
 * - 7열 달력: 위 = 양력(크게·굵게), 아래 = 음력(초하루 11.1 / 윤6.1, 명절 동지·설날, 손없는 날 점)
 */
class LunarMonthWidgetProvider : AppWidgetProvider() {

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

    override fun onDeleted(context: Context, appWidgetIds: IntArray) {
        val editor = context.getSharedPreferences(STATE_PREFS, Context.MODE_PRIVATE).edit()
        for (id in appWidgetIds) editor.remove(monthKey(id))
        editor.apply()
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        when (intent.action) {
            ACTION_PREV -> shiftMonth(context, intent, -1)
            ACTION_NEXT -> shiftMonth(context, intent, 1)
            ACTION_TODAY -> goToday(context, intent)
            Intent.ACTION_DATE_CHANGED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
            Intent.ACTION_LOCALE_CHANGED -> WidgetUpdater.updateAll(context)
        }
    }

    private fun shiftMonth(context: Context, intent: Intent, delta: Int) {
        val widgetId = intent.getIntExtra(
            AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID
        )
        if (widgetId == AppWidgetManager.INVALID_APPWIDGET_ID) return
        val (currentYear, currentMonth) = currentMonth(context, widgetId)
        var y = currentYear
        var m = currentMonth + delta
        if (m < 1) {
            m = 12
            y -= 1
        } else if (m > 12) {
            m = 1
            y += 1
        }
        if (y < LunarCalendar.MIN_YEAR || y > LunarCalendar.MAX_YEAR) return
        context.getSharedPreferences(STATE_PREFS, Context.MODE_PRIVATE)
            .edit().putString(monthKey(widgetId), "$y-$m").apply()
        updateWidget(context, AppWidgetManager.getInstance(context), widgetId)
    }

    private fun goToday(context: Context, intent: Intent) {
        val widgetId = intent.getIntExtra(
            AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID
        )
        if (widgetId == AppWidgetManager.INVALID_APPWIDGET_ID) return
        context.getSharedPreferences(STATE_PREFS, Context.MODE_PRIVATE)
            .edit().remove(monthKey(widgetId)).apply()
        updateWidget(context, AppWidgetManager.getInstance(context), widgetId)
    }

    companion object {
        const val ACTION_PREV = "kr.wonies.lunarwidget.ACTION_PREV"
        const val ACTION_NEXT = "kr.wonies.lunarwidget.ACTION_NEXT"
        const val ACTION_TODAY = "kr.wonies.lunarwidget.ACTION_TODAY"

        private const val STATE_PREFS = "lunar_widget_state"
        private const val LAUNCH_REQUEST = 1001

        private val WD_IDS = intArrayOf(
            R.id.wd_0, R.id.wd_1, R.id.wd_2, R.id.wd_3, R.id.wd_4, R.id.wd_5, R.id.wd_6
        )
        private val ROW_IDS = intArrayOf(
            R.id.row_0, R.id.row_1, R.id.row_2, R.id.row_3, R.id.row_4, R.id.row_5
        )

        private fun monthKey(widgetId: Int): String = "month_$widgetId"

        private fun currentMonth(context: Context, widgetId: Int): Pair<Int, Int> {
            val saved = context.getSharedPreferences(STATE_PREFS, Context.MODE_PRIVATE)
                .getString(monthKey(widgetId), null)
            if (saved != null) {
                val parts = saved.split("-")
                if (parts.size == 2) {
                    val y = parts[0].toIntOrNull()
                    val m = parts[1].toIntOrNull()
                    if (y != null && m != null && m in 1..12 && y in LunarCalendar.MIN_YEAR..LunarCalendar.MAX_YEAR) {
                        return Pair(y, m)
                    }
                }
            }
            val today = LocalDate.now()
            var y = today.year
            var m = today.monthValue
            if (y < LunarCalendar.MIN_YEAR) {
                y = LunarCalendar.MIN_YEAR
                m = 1
            } else if (y > LunarCalendar.MAX_YEAR) {
                y = LunarCalendar.MAX_YEAR
                m = 12
            }
            return Pair(y, m)
        }

        fun updateWidget(context: Context, appWidgetManager: AppWidgetManager, widgetId: Int) {
            appWidgetManager.updateAppWidget(widgetId, buildViews(context, widgetId))
        }

        private fun launchPendingIntent(context: Context): PendingIntent {
            val intent = Intent(context, MainActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            }
            return PendingIntent.getActivity(
                context, LAUNCH_REQUEST, intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }

        private fun actionPendingIntent(
            context: Context, widgetId: Int, actionName: String, op: Int
        ): PendingIntent {
            // 명시적 브로드캐스트(자기 자신의 리시버 클래스를 지정)라 인텐트 필터 없이도 전달된다.
            // data URI와 requestCode(widgetId*16+op)를 달리해 위젯·버튼마다 PendingIntent가 서로 덮이지 않게 한다.
            val intent = Intent(context, LunarMonthWidgetProvider::class.java).apply {
                this.action = actionName
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId)
                data = Uri.parse("lunarwidget://month/$widgetId/$op")
                addFlags(Intent.FLAG_RECEIVER_FOREGROUND)
            }
            return PendingIntent.getBroadcast(
                context, widgetId * 16 + op, intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }

        private fun id(context: Context, name: String): Int =
            context.resources.getIdentifier(name, "id", context.packageName)

        private fun withAlpha(color: Int, factor: Float): Int {
            val a = (Color.alpha(color) * factor).toInt().coerceIn(0, 255)
            return Color.argb(a, Color.red(color), Color.green(color), Color.blue(color))
        }

        private fun buildViews(context: Context, widgetId: Int): RemoteViews {
            val views = RemoteViews(context.packageName, R.layout.widget_month)
            val palette = WidgetThemes.byId(WidgetPrefs.theme(context))
            val showSolar = WidgetPrefs.showSolar(context)
            val (viewY, viewM) = currentMonth(context, widgetId)

            val today = LocalDate.now()
            val todayEp = today.toEpochDay()
            val todayLunar = LunarCalendar.lunarFromSolar(today.year, today.monthValue, today.dayOfMonth)

            val options = AppWidgetManager.getInstance(context).getAppWidgetOptions(widgetId)
            val rawWidth = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 250)
            val rawHeight = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 220)
            val widthDp = if (rawWidth in 1..2000) rawWidth else 250
            val heightDp = if (rawHeight in 1..2000) rawHeight else 220
            val wide = widthDp >= 320

            views.setInt(R.id.month_root, "setBackgroundResource", palette.bgRes)
            views.setInt(R.id.month_prev, "setBackgroundResource", palette.btnRes)
            views.setInt(R.id.month_next, "setBackgroundResource", palette.btnRes)
            views.setInt(
                R.id.month_today, "setBackgroundResource",
                if (palette.isDark) R.drawable.widget_cta_dark else R.drawable.widget_cta_light
            )

            views.setTextColor(R.id.month_prev, palette.text)
            views.setTextColor(R.id.month_next, palette.text)
            views.setTextColor(R.id.month_today, palette.onKey)
            views.setTextColor(R.id.month_today_label, palette.quiet)
            views.setTextColor(R.id.month_title, palette.text)
            views.setTextColor(R.id.month_lunar_label, palette.quiet)

            val todayLabel = if (todayLunar != null) {
                val lunarName = (if (todayLunar.isLeap) "윤" else "") + todayLunar.month + "월"
                "오늘 음력 $lunarName ${todayLunar.day}일"
            } else {
                "오늘"
            }
            views.setTextViewText(R.id.month_today_label, todayLabel)
            views.setTextViewText(R.id.month_title, "${viewY}년 ${viewM}월")

            val lunarMonths = LunarCalendar.lunarMonthsInSolarMonth(viewY, viewM)
            val lunarSub = if (lunarMonths.isEmpty()) {
                ""
            } else {
                "음 " + lunarMonths.joinToString("·") { LunarCalendar.lunarMonthShort(it) }
            }
            views.setTextViewText(R.id.month_lunar_label, lunarSub)
            views.setViewVisibility(R.id.month_lunar_label, if (lunarSub.isEmpty()) View.GONE else View.VISIBLE)

            views.setTextViewTextSize(
                R.id.month_today_label, TypedValue.COMPLEX_UNIT_DIP, if (wide) 13f else 12f
            )
            views.setTextViewTextSize(
                R.id.month_title, TypedValue.COMPLEX_UNIT_DIP, if (wide) 16f else 14f
            )
            views.setTextViewTextSize(
                R.id.month_lunar_label, TypedValue.COMPLEX_UNIT_DIP, if (wide) 12f else 11f
            )
            val navSp = if (wide) 16f else 14f
            views.setTextViewTextSize(R.id.month_prev, TypedValue.COMPLEX_UNIT_DIP, navSp)
            views.setTextViewTextSize(R.id.month_next, TypedValue.COMPLEX_UNIT_DIP, navSp)
            views.setTextViewTextSize(R.id.month_today, TypedValue.COMPLEX_UNIT_DIP, if (wide) 14f else 13f)

            val weekdaySp = if (wide) 13f else 12f
            for (i in 0 until 7) {
                val wid = WD_IDS[i]
                views.setTextViewTextSize(wid, TypedValue.COMPLEX_UNIT_DIP, weekdaySp)
                val c = when (i) {
                    0 -> palette.red
                    6 -> palette.blue
                    else -> palette.text
                }
                views.setTextColor(wid, c)
            }

            val first = LocalDate.of(viewY, viewM, 1)
            val daysInMonth = first.lengthOfMonth()
            val firstDow = first.dayOfWeek.value % 7 // 일=0, 월=1 ... 토=6
            val rowCount = (firstDow + daysInMonth + 6) / 7
            val firstEp = first.toEpochDay()

            val gridHeight = (heightDp - 84f).coerceAtLeast(40f)
            val rowHeight = gridHeight / rowCount
            val colWidth = (widthDp - 16f) / 7f
            val solarSp = min(rowHeight * 0.35f, colWidth * 0.44f).coerceIn(8f, 20f)
            val lunarSp = min(rowHeight * 0.26f, colWidth * 0.36f).coerceIn(7f, 16f)
            val noSolSp = min(rowHeight * 0.48f, colWidth * 0.46f).coerceIn(10f, 21f)
            val tagSp = (rowHeight * 0.16f).coerceIn(6f, 10f)

            val launchPi = launchPendingIntent(context)
            views.setOnClickPendingIntent(R.id.month_root, launchPi)
            views.setOnClickPendingIntent(R.id.month_today_label, launchPi)
            views.setOnClickPendingIntent(R.id.month_title, launchPi)
            views.setOnClickPendingIntent(R.id.month_lunar_label, launchPi)
            views.setOnClickPendingIntent(R.id.month_prev, actionPendingIntent(context, widgetId, ACTION_PREV, 1))
            views.setOnClickPendingIntent(R.id.month_next, actionPendingIntent(context, widgetId, ACTION_NEXT, 2))
            views.setOnClickPendingIntent(R.id.month_today, actionPendingIntent(context, widgetId, ACTION_TODAY, 3))

            for (r in 0 until 6) {
                val rowId = ROW_IDS[r]
                if (r >= rowCount) {
                    views.setViewVisibility(rowId, View.GONE)
                    continue
                }
                views.setViewVisibility(rowId, View.VISIBLE)
                for (c in 0 until 7) {
                    val i = r * 7 + c
                    val ep = firstEp - firstDow + i
                    val date = LocalDate.ofEpochDay(ep)
                    val sY = date.year
                    val sM = date.monthValue
                    val sD = date.dayOfMonth
                    val out = sM != viewM
                    val lunar = LunarCalendar.lunarFromEp(ep)
                    val holiday = LunarCalendar.holidayOf(sY, sM, sD, lunar)
                    val handless = LunarCalendar.isHandless(lunar)
                    val isToday = ep == todayEp

                    val cellId = id(context, "cell_${r}_${c}")
                    val solId = id(context, "sol_${r}_${c}")
                    val lunId = id(context, "lun_${r}_${c}")
                    val tagId = id(context, "tag_${r}_${c}")
                    val dotId = id(context, "dot_${r}_${c}")

                    views.setOnClickPendingIntent(cellId, launchPi)

                    if (isToday) {
                        views.setInt(cellId, "setBackgroundResource", palette.todayBgRes)
                    } else {
                        views.setInt(cellId, "setBackgroundResource", android.R.color.transparent)
                    }

                    // 위 = 양력 (크게·굵게)
                    views.setTextViewText(solId, sD.toString())
                    views.setTextViewTextSize(solId, TypedValue.COMPLEX_UNIT_DIP, solarSp)
                    views.setViewVisibility(solId, if (showSolar) View.VISIBLE else View.GONE)

                    // 아래 = 음력 (초하루는 11.1 / 윤6.1)
                    val lunarText = when {
                        lunar == null -> "–"
                        lunar.day == 1 -> (if (lunar.isLeap) "윤" else "") + lunar.month + "." + lunar.day
                        else -> lunar.day.toString()
                    }
                    views.setTextViewText(lunId, lunarText)
                    val baseLunarSp = if (showSolar) lunarSp else noSolSp
                    var lunarSize = baseLunarSp
                    if (lunar != null && lunar.day == 1) {
                        val factor = if (showSolar) {
                            if (lunar.isLeap) 0.68f else 0.82f
                        } else {
                            if (lunar.isLeap) 0.60f else 0.74f
                        }
                        lunarSize *= factor
                    }
                    views.setTextViewTextSize(lunId, TypedValue.COMPLEX_UNIT_DIP, lunarSize)

                    // 색상: 일요일·명절 빨강 / 토요일 파랑 / 오늘 강조 / 다른 달은 흐리게
                    val baseSolar: Int
                    val baseLunar: Int
                    if (c == 6) {
                        baseSolar = palette.blue
                        baseLunar = if (showSolar) palette.quiet else palette.blue
                    } else if (c == 0 || holiday != null) {
                        baseSolar = palette.red
                        baseLunar = if (showSolar) palette.quiet else palette.red
                    } else {
                        baseSolar = palette.text
                        baseLunar = if (showSolar) palette.quiet else palette.text
                    }

                    val solarColor: Int
                    val lunarColor: Int
                    if (isToday) {
                        solarColor = palette.onKey
                        lunarColor = if (showSolar) withAlpha(palette.onKey, 0.86f) else palette.onKey
                    } else if (out) {
                        solarColor = withAlpha(baseSolar, 0.38f)
                        lunarColor = withAlpha(baseLunar, 0.38f)
                    } else {
                        solarColor = baseSolar
                        lunarColor = baseLunar
                    }
                    views.setTextColor(solId, solarColor)
                    views.setTextColor(lunId, lunarColor)

                    // 명절 짧은 이름 (동지·설날·추석·칠석·단오·대보름)
                    if (holiday != null) {
                        views.setViewVisibility(tagId, View.VISIBLE)
                        views.setTextViewText(tagId, holiday.short)
                        views.setTextViewTextSize(tagId, TypedValue.COMPLEX_UNIT_DIP, tagSp)
                        val tagColor = when {
                            isToday -> palette.onKey
                            out -> withAlpha(palette.red, 0.45f)
                            else -> palette.red
                        }
                        views.setTextColor(tagId, tagColor)
                    } else {
                        views.setViewVisibility(tagId, View.GONE)
                    }

                    // 손없는 날 점
                    if (handless) {
                        views.setViewVisibility(dotId, View.VISIBLE)
                        val dotColor = when {
                            isToday -> palette.onKey
                            out -> withAlpha(palette.quiet, 0.38f)
                            else -> palette.quiet
                        }
                        views.setInt(dotId, "setColorFilter", dotColor)
                    } else {
                        views.setViewVisibility(dotId, View.GONE)
                    }
                }
            }

            return views
        }
    }
}
