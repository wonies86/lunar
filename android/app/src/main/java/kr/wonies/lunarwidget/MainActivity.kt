package kr.wonies.lunarwidget

import android.app.Activity
import android.app.AlertDialog
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.View
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.ScrollView
import android.widget.Switch
import android.widget.TextView

/**
 * 앱 화면: assets/index.html (한 화면 음력 달력)을 오프라인 WebView 로 보여주고,
 * 상단 작은 "⚙ 위젯 설정" 버튼으로 위젯 배경색·양력 표시를 바꾸면 모든 홈 화면 위젯을 즉시 갱신한다.
 */
class MainActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val web = findViewById<WebView>(R.id.webView)
        web.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            allowFileAccess = true
            loadWithOverviewMode = true
            useWideViewPort = true
        }
        web.setBackgroundColor(Color.parseColor("#F6F7F9"))
        web.webViewClient = WebViewClient()
        web.webChromeClient = WebChromeClient()
        web.loadUrl("file:///android_asset/index.html")

        findViewById<TextView>(R.id.settingsBtn).setOnClickListener { showWidgetSettings() }
    }

    override fun onResume() {
        super.onResume()
        WidgetUpdater.updateAll(this)
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density + 0.5f).toInt()

    private fun showWidgetSettings() {
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(8), dp(20), dp(4))
        }

        container.addView(TextView(this).apply {
            text = "홈 화면 위젯 설정"
            textSize = 18f
            setTypeface(typeface, Typeface.BOLD)
            setTextColor(Color.parseColor("#111214"))
            setPadding(0, dp(4), 0, dp(6))
        })

        container.addView(TextView(this).apply {
            text = "위젯 배경색"
            textSize = 13f
            setTypeface(typeface, Typeface.BOLD)
            setTextColor(Color.parseColor("#565B63"))
            setPadding(0, dp(4), 0, dp(2))
        })

        val group = RadioGroup(this).apply { orientation = RadioGroup.VERTICAL }
        val currentTheme = WidgetPrefs.theme(this)
        for (theme in WidgetThemes.ALL) {
            val button = RadioButton(this).apply {
                id = View.generateViewId()
                text = theme.label
                textSize = 16f
                tag = theme.id
                isChecked = theme.id == currentTheme
                setPadding(0, dp(2), 0, dp(2))
            }
            group.addView(button)
        }
        group.setOnCheckedChangeListener { _, checkedId ->
            val button = group.findViewById<RadioButton>(checkedId)
            val themeId = button?.tag as? String ?: return@setOnCheckedChangeListener
            WidgetPrefs.setTheme(this, themeId)
            WidgetUpdater.updateAll(this)
        }
        container.addView(group)

        val solarSwitch = Switch(this).apply {
            text = "위젯에 양력 날짜 표시"
            textSize = 16f
            isChecked = WidgetPrefs.showSolar(this@MainActivity)
            setPadding(0, dp(10), 0, dp(4))
        }
        solarSwitch.setOnCheckedChangeListener { _, checked ->
            WidgetPrefs.setShowSolar(this, checked)
            WidgetUpdater.updateAll(this)
        }
        container.addView(solarSwitch)

        container.addView(TextView(this).apply {
            text = "바꾸면 홈 화면 위젯에 바로 적용됩니다."
            textSize = 12f
            setTextColor(Color.parseColor("#7F8691"))
            setPadding(0, dp(2), 0, 0)
        })

        val scroll = ScrollView(this).apply { addView(container) }
        AlertDialog.Builder(this)
            .setView(scroll)
            .setPositiveButton("닫기", null)
            .show()
    }
}
