package kr.wonies.lunarwidget

import android.graphics.Color

/** 위젯 배경 테마 하나의 색상 묶음 */
data class WidgetPalette(
    val id: String,
    val label: String,
    val bgRes: Int,
    val btnRes: Int,
    val isDark: Boolean,
    val text: Int,
    val quiet: Int,
    val faint: Int,
    val key: Int,
    val onKey: Int,
    val red: Int,
    val blue: Int,
    val todayBgRes: Int
)

object WidgetThemes {
    val ALL: List<WidgetPalette> = listOf(
        WidgetPalette(
            id = "white", label = "화이트",
            bgRes = R.drawable.widget_bg_white, btnRes = R.drawable.widget_btn_white, isDark = false,
            text = c("#111214"), quiet = c("#565B63"), faint = c("#7F8691"),
            key = c("#111214"), onKey = c("#FFFFFF"),
            red = c("#C2171D"), blue = c("#1B4BC0"),
            todayBgRes = R.drawable.cell_today_light
        ),
        WidgetPalette(
            id = "dark", label = "다크",
            bgRes = R.drawable.widget_bg_dark, btnRes = R.drawable.widget_btn_dark, isDark = true,
            text = c("#F4F5F7"), quiet = c("#B4BAC4"), faint = c("#7E8592"),
            key = c("#F4F5F7"), onKey = c("#0C0D10"),
            red = c("#FF7B7B"), blue = c("#8FB5FF"),
            todayBgRes = R.drawable.cell_today_dark
        ),
        WidgetPalette(
            id = "cream", label = "크림",
            bgRes = R.drawable.widget_bg_cream, btnRes = R.drawable.widget_btn_cream, isDark = false,
            text = c("#1F1A12"), quiet = c("#5C5343"), faint = c("#8B806C"),
            key = c("#1F1A12"), onKey = c("#FDF9F0"),
            red = c("#B0231A"), blue = c("#1F4C9E"),
            todayBgRes = R.drawable.cell_today_light
        ),
        WidgetPalette(
            id = "navy", label = "네이비",
            bgRes = R.drawable.widget_bg_navy, btnRes = R.drawable.widget_btn_navy, isDark = true,
            text = c("#F1F5FB"), quiet = c("#AEBED2"), faint = c("#7F91A8"),
            key = c("#F1F5FB"), onKey = c("#0D1A2B"),
            red = c("#FF8D85"), blue = c("#8CC4FF"),
            todayBgRes = R.drawable.cell_today_dark
        ),
        WidgetPalette(
            id = "mint", label = "민트",
            bgRes = R.drawable.widget_bg_mint, btnRes = R.drawable.widget_btn_mint, isDark = false,
            text = c("#10201A"), quiet = c("#3E5B4B"), faint = c("#688473"),
            key = c("#10201A"), onKey = c("#F7FBF7"),
            red = c("#A8251B"), blue = c("#1B4C9F"),
            todayBgRes = R.drawable.cell_today_light
        ),
        WidgetPalette(
            id = "translucent", label = "반투명",
            bgRes = R.drawable.widget_bg_translucent, btnRes = R.drawable.widget_btn_translucent, isDark = false,
            text = c("#111214"), quiet = c("#3F444C"), faint = c("#6B727D"),
            key = c("#111214"), onKey = c("#FFFFFF"),
            red = c("#B3261E"), blue = c("#1B4BC0"),
            todayBgRes = R.drawable.cell_today_light
        )
    )

    fun byId(id: String?): WidgetPalette = ALL.firstOrNull { it.id == id } ?: ALL[0]

    private fun c(hex: String): Int = Color.parseColor(hex)
}
